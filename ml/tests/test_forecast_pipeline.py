import sys
from pathlib import Path
import pandas as pd
import numpy as np
import pytest
sys.path.insert(0,str(Path(__file__).parents[1]))
from forecast_pipeline import demo_from_seed,prepare,time_split,evaluate,predict_baseline,run

ROOT=Path(__file__).parents[2]
def test_seed_has_100_orders_128_details():
    x=demo_from_seed(ROOT/'database/01-demo-data.sql')
    assert len(x)==128
    assert len(x.sku.unique())==12
    assert x.source.nunique()==1 and x.source.iloc[0]=='DEMO'

def test_no_future_leakage_in_lags():
    d=pd.date_range('2026-01-01',periods=150)
    x=pd.DataFrame({'date':list(d)*2,'sku':['A']*150+['B']*150,
                    'units':list(range(150))*2,'source':['DEMO']*300})
    z,_,_,_=prepare(x)
    a=z[(z.sku=='A')&(z.date==pd.Timestamp('2026-02-01'))].iloc[0]
    assert a.lag1==30 and a.lag7==24
    assert a.roll7==np.mean(range(24,31))
    assert a.roll28==np.mean(range(3,31))
    groups=time_split(z)
    assert groups['train'].date.max()<groups['validation'].date.min()
    assert groups['validation'].date.max()<groups['test'].date.min()

def test_provenance_not_mixed():
    x=pd.DataFrame({'date':['2026-01-01','2026-02-01'], 'sku':['A','B'], 'units':[1,2], 'source':['DEMO','REAL_UNVERIFIED']})
    with pytest.raises(ValueError,match='trộn'):prepare(x)

def test_no_negative_or_fractional_units():
    x=pd.DataFrame({'date':['2026-01-01','2026-06-01'], 'sku':['A','B'], 'units':[-1,1], 'source':['DEMO','DEMO']})
    with pytest.raises(ValueError):prepare(x)

def test_empty_actual_wape_not_invented():
    z=evaluate([0,0],[0,0])
    assert z['wape'] is None and z['mae']==0

def test_run_output_demolabeled(tmp_path):
    rows=demo_from_seed(ROOT/'database/01-demo-data.sql')
    with pytest.raises(ValueError,match='--allow-demo'):run(rows,tmp_path)
    metrics,best=run(rows,tmp_path,allow_demo=True)
    assert set(metrics.source)=={'DEMO'}
    assert best in set(metrics.model)
    assert (tmp_path/'metrics.csv').exists()
    assert (tmp_path/'forecast_metadata.json').exists()
