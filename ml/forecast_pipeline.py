#!/usr/bin/env python3
"""Reproducible, leakage-aware ONE-DAY-AHEAD demand benchmark.

This is NOT training Qwen. It creates/compares demand baselines and a small sklearn model.
V4 DEMO output is only a pipeline smoke-test, never a claim about real market demand.
"""
from __future__ import annotations
import argparse
import hashlib
import json
import re
from pathlib import Path
import pandas as pd
import numpy as np
from sklearn.ensemble import RandomForestRegressor
from sklearn.metrics import mean_absolute_error, mean_squared_error
from joblib import dump
import matplotlib
matplotlib.use('Agg')
import matplotlib.pyplot as plt

ORDER_RE = re.compile(r"INSERT dbo\.DemoOrders\([^\n]+? VALUES \(N'([^']+)',N'[^']+',N'(\d{4}-\d{2}-\d{2})',N'(HOAN_THANH)'\)", re.I)
DETAIL_RE = re.compile(r"INSERT dbo\.DemoOrderDetails\([^\n]+? VALUES \(N'([^']+)',N'([^']+)',(\d+),(\d+),(\d+)\)", re.I)
FEATURES = ['lag1','lag7','roll7','roll28','weekday','month','sku_code']


def demo_from_seed(path:Path)->pd.DataFrame:
    s=path.read_text(encoding='utf-8-sig')
    orders={a:b for a,b,c in ORDER_RE.findall(s) if c.upper()=='HOAN_THANH'}
    details=DETAIL_RE.findall(s)
    if not orders or not details: raise ValueError('SQL seed không chứa bộ đơn hàng DEMO hợp lệ')
    records=[]
    for order,sku,units,price,cost in details:
        if order in orders:records.append((orders[order],sku,int(units),'DEMO'))
    return pd.DataFrame(records,columns=['date','sku','units','source'])


def load_csv(path:Path)->pd.DataFrame:
    frame=pd.read_csv(path,dtype={'sku':'str','source':'str'})
    if not {'date','sku','units','source'}.issubset(frame.columns):
        raise ValueError('CSV cần các cột: date,sku,units,source')
    return frame[['date','sku','units','source']]


def prepare(daily:pd.DataFrame):
    if daily.empty: raise ValueError('Không có bản ghi bán hàng')
    x=daily.copy()
    if x.isna().any().any():raise ValueError('Dữ liệu có ô trống')
    x['date']=pd.to_datetime(x['date'],errors='raise')
    x['units']=pd.to_numeric(x['units'],errors='raise')
    if not np.all(np.isfinite(x['units'])) or (x['units']<0).any() or ((x['units']%1)!=0).any():
        raise ValueError('Số lượng phải là số nguyên không âm')
    if not x['sku'].astype(str).str.fullmatch('[A-Za-z0-9_-]{1,30}').all():raise ValueError('SKU không hợp lệ')
    sources=set(x['source'].unique())
    if sources not in ({'DEMO'},{'REAL_UNVERIFIED'}):raise ValueError('Không được trộn DEMO với dữ liệu khác')
    x['units']=x['units'].astype(int)
    x=x.groupby(['date','sku'],as_index=False)['units'].sum()
    daymin=x['date'].min();daymax=x['date'].max()
    days=(daymax-daymin).days+1
    if days<120:raise ValueError('Cần tối thiểu 120 ngày lịch sử để chia train/validation/test')
    skus=sorted(x['sku'].unique())
    if len(skus)<2:raise ValueError('Cần tối thiểu 2 SKU cho thử nghiệm chung')
    idx=pd.MultiIndex.from_product([pd.date_range(daymin,daymax),skus],names=['date','sku'])
    x=x.set_index(['date','sku']).reindex(idx,fill_value=0).reset_index()
    x['sku_code']=pd.Categorical(x['sku'],categories=skus).codes
    x=x.sort_values(['sku','date'])
    gr=x.groupby('sku')['units']
    x['lag1']=gr.shift(1)
    x['lag7']=gr.shift(7)
    x['roll7']=gr.transform(lambda a:a.shift(1).rolling(7,min_periods=7).mean())
    x['roll28']=gr.transform(lambda a:a.shift(1).rolling(28,min_periods=28).mean())
    x['weekday']=x['date'].dt.dayofweek
    x['month']=x['date'].dt.month
    x=x.dropna().reset_index(drop=True)
    return x, sources.pop(),days,skus


def time_split(frame):
    dates=sorted(frame.date.unique())
    n=len(dates);cut_train=round(n*.65);cut_val=round(n*.82)
    if min(cut_train,cut_val-cut_train,n-cut_val)<14:
        raise ValueError('Train/validation/test quá ngắn sau khi tạo đặc trưng')
    a,b=dates[cut_train],dates[cut_val]
    return {'train':frame[frame.date<a].copy(),
            'validation':frame[(frame.date>=a)&(frame.date<b)].copy(),
            'test':frame[frame.date>=b].copy()}


def predict_baseline(split,kind):
    if kind=='naive': return split.lag1.to_numpy()
    if kind=='seasonal_naive':return split.lag7.to_numpy()
    if kind=='moving_average_7':return split.roll7.to_numpy()
    if kind=='weighted_average':return .7*split.roll7.to_numpy()+.3*split.roll28.to_numpy()
    raise ValueError('Unknown model')


def evaluate(actual,pred):
    actual=np.asarray(actual,dtype=float);pred=np.maximum(np.asarray(pred,dtype=float),0)
    mae=float(mean_absolute_error(actual,pred))
    rmse=float(np.sqrt(mean_squared_error(actual,pred)))
    denominator=float(np.abs(actual).sum())
    wape=float(np.abs(actual-pred).sum()/denominator*100) if denominator>0 else None
    bias=float(np.mean(pred-actual))
    return {'mae':mae,'rmse':rmse,'wape':wape,'bias':bias,'observations':int(len(actual))}


def run(input_data,output:Path, allow_demo:bool=False):
    df,source,days,skus=prepare(input_data)
    if source=='DEMO' and not allow_demo:raise ValueError('DEMO yêu cầu --allow-demo; không coi là dữ liệu thật')
    groups=time_split(df)
    models=['naive','seasonal_naive','moving_average_7','weighted_average','random_forest']
    rf=RandomForestRegressor(n_estimators=90,min_samples_leaf=5,max_depth=12,random_state=42,n_jobs=1)
    rf.fit(groups['train'][FEATURES],groups['train']['units'])
    results=[];predictions={}
    for splitname in ['validation','test']:
        group=groups[splitname];y=group.units.to_numpy()
        for model in models:
            pred=rf.predict(group[FEATURES]) if model=='random_forest' else predict_baseline(group,model)
            score=evaluate(y,pred)
            results.append(dict(model=model,split=splitname,**score,source=source))
            predictions[(splitname,model)]=pred
    metrics=pd.DataFrame(results)
    # Choose by VALIDATION MAE only, never by test. No model is deployed automatically.
    best=str(metrics[metrics['split']=='validation'].sort_values(['mae','model']).iloc[0]['model'])
    output.mkdir(parents=True,exist_ok=True)
    metrics[['model','split','mae','rmse','wape','bias','observations','source']].to_csv(output/'metrics.csv',index=False,float_format='%.6f',na_rep='')
    with (output/'forecast_metadata.json').open('w',encoding='utf8') as f:
        json.dump({'pipeline_version':'TS-FORECAST-LAB-4.0','source':source,'data_days':days,'sku_count':len(skus),
            'training_observations':len(groups['train']),'validation_observations':len(groups['validation']),
            'test_observations':len(groups['test']),'train_end':str(groups['train'].date.max().date()),
            'validation_end':str(groups['validation'].date.max().date()),
            'test_end':str(groups['test'].date.max().date()),
            'selection_metric':'validation_mae','best_on_validation':best,'deployed':False,
            'input_sha256':hashlib.sha256(input_data.sort_values(['date','sku']).to_csv(index=False).encode()).hexdigest(),
            'note':'One-day-ahead and known previous-day sales. DEMO is synthetic and does not prove future real-world accuracy.'},f,indent=2,ensure_ascii=False)
    # A trained model artifact, not loaded by Java unless later independently approved.
    models_dir=output.parent/'models';models_dir.mkdir(exist_ok=True)
    dump({'model':rf,'feature_names':FEATURES,'sku_codes':skus,'trained_source':source,'deployed':False},models_dir/'random_forest_trial.joblib')
    hold=groups['test'][['date','sku','units']].copy();hold['predicted']=predictions[('test',best)]
    daily=hold.groupby('date',as_index=False)[['units','predicted']].sum()
    fig,ax=plt.subplots(figsize=(11,4.8));ax.plot(daily.date,daily.units,label='Actual (synthetic)' if source=='DEMO' else 'Actual (unverified)')
    ax.plot(daily.date,daily.predicted,label='Forecast — '+best)
    ax.set_ylabel('Units per day — all SKUs');ax.set_title('TechStore ML Lab / ONE-day-ahead / '+source)
    ax.legend();fig.autofmt_xdate();fig.tight_layout();fig.savefig(output/'forecast_validation.png',dpi=130);plt.close(fig)
    print('SOURCE',source,'records',len(input_data),'SKUs',len(skus),'days',days)
    print('TRAIN/VALIDATION/TEST',*[len(groups[k]) for k in ('train','validation','test')])
    print('BEST_VALIDATION',best)
    print(metrics[['model','split','mae','rmse','wape']].to_string(index=False))
    return metrics,best


def main():
    parser=argparse.ArgumentParser()
    src=parser.add_mutually_exclusive_group(required=True)
    src.add_argument('--demo-seed',type=Path,help='Parse SQL Server DEMO seed, never connect to production')
    src.add_argument('--input',type=Path,help='CSV with date,sku,units,source; source=DEMO or REAL_UNVERIFIED')
    parser.add_argument('--allow-demo',action='store_true',help='Explicitly permit synthetic pipeline test')
    parser.add_argument('--output',type=Path,default=Path('ml/results'))
    args=parser.parse_args()
    rows=demo_from_seed(args.demo_seed) if args.demo_seed else load_csv(args.input)
    run(rows,args.output,args.allow_demo)

if __name__=='__main__':main()
