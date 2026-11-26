import csv,io,zipfile,collections,datetime,sys,xml.etree.ElementTree as E
from pathlib import Path
base=Path(sys.argv[1]) if len(sys.argv)>1 else Path.cwd(); project=Path(__file__).resolve().parents[1]
with zipfile.ZipFile(base/'TECHSTORE_DEMO_2026_12000_DON_CSV.zip') as z:
 def read(n):return list(csv.DictReader(io.StringIO(z.read(n+'.csv').decode('utf-8-sig'))))
 orders,details,receipts,customers,summary=map(read,['orders','order_details','stock_receipts','customers','monthly_summary'])
with open(project/'src/main/resources/catalog/SAN_PHAM_128_THAM_KHAO_DEMO.csv',encoding='utf-8-sig') as f:products=list(csv.DictReader(f))
checks=[]
def ck(x,msg):
 assert x,msg; checks.append(msg); print('PASS:',msg)
def keys(data,*fields):return {tuple(r[k] for k in fields) for r in data}
for rows,fs in [(orders,('MaDon',)),(details,('MaDon','MaSP')),(receipts,('MaPhieu',)),(customers,('MaKH',)),(products,('MaSP',))]:ck(len(keys(rows,*fs))==len(rows),'Unique '+str(fs)+' ('+str(len(rows))+')')
O={r['MaDon']:r for r in orders}; C={r['MaKH'] for r in customers}; P={r['MaSP'] for r in products}
ck(all(r['MaKH'] in C and r['IsSynthetic']=='1' and r['TrangThai']=='HOAN_THANH' and r['Ngay'].startswith('2026-') for r in orders),'Order/customer references, date, status and source')
ck(all(r['MaDon'] in O and r['MaSP'] in P and int(r['SoLuong'])>0 and int(r['DonGia'])>=int(r['GiaVon'])>0 for r in details),'Detail foreign keys, quantity and monetary constraints')
ck({r['MaDon'] for r in details}==set(O),'Every order has details')
ck(all(r['MaSP'] in P and r['IsSynthetic']=='1' and r['Ngay'].startswith('2026-') and int(r['SoLuong'])>0 and r['Loai'] in ('OPEN','IN') and (r['Loai']!='OPEN' or r['Ngay']=='2026-01-01') for r in receipts),'Receipt references, source and opening period')
ck(len({r['Ngay'] for r in orders})==365,'365 days, 12 months, 4 quarters')
monthly=collections.defaultdict(lambda:[0]*8); delta=collections.defaultdict(int); balance=collections.Counter();
for r in orders:monthly[int(r['Ngay'][5:7])][0]+=1
for r in details:
 dt=O[r['MaDon']]['Ngay']; q=int(r['SoLuong']); v=int(r['DonGia']); c=int(r['GiaVon']); a=monthly[int(dt[5:7])]; a[1]+=1;a[2]+=q;a[3]+=q*v;a[4]+=q*c;a[5]+=q*(v-c);delta[dt,r['MaSP']]-=q
opening=0
for r in receipts:
 q=int(r['SoLuong']);delta[r['Ngay'],r['MaSP']]+=q
 if r['Loai']=='OPEN':opening+=q
 else:monthly[int(r['Ngay'][5:7])][6]+=q
minimum=0; daily_checks=0; previous=0
for day in (datetime.date(2026,1,1)+datetime.timedelta(days=i) for i in range(365)):
 for sku in P:
  balance[sku]+=delta[str(day),sku];minimum=min(minimum,balance[sku]);daily_checks+=1
 if (day+datetime.timedelta(days=1)).month!=day.month:monthly[day.month][7]=sum(balance.values())
ck(minimum>=0,f'{daily_checks} SKU/day balances, no negative closing stock')
fields=['SoDon','ChiTiet','SLBan','DoanhThuMoPhong','GiaVonMoPhong','LaiGopMoPhong','NhapKho','TonCuoi']
for r in summary:
 m=int(r['Thang']);ck(monthly[m]==[int(r[f]) for f in fields],f'Month {m:02} independently reconciles all 8 metrics')
# read report workbook through OOXML; compare actual table values, not chart images.
N={'x':'http://schemas.openxmlformats.org/spreadsheetml/2006/main'}
with zipfile.ZipFile(base/'TECHSTORE_V572_BAO_CAO_2026_NHIEU_BIEU_DO.xlsx') as z:
 wb=E.fromstring(z.read('xl/workbook.xml')); names=[s.attrib['name'] for s in wb.findall('x:sheets/x:sheet',N)]
 def sheet(name):
  root=E.fromstring(z.read(f'xl/worksheets/sheet{names.index(name)+1}.xml'));return [[(c.findtext('x:v',None,N) or c.findtext('x:is/x:t','',N)) for c in row.findall('x:c',N)] for row in root.findall('x:sheetData/x:row',N)]
 print('Workbook sheets:',names); rows=sheet('Theo tháng'); print('Monthly headers:',rows[0]);
 for r in rows[1:13]:
  m=int(r[0]);a=monthly[m];ck([int(float(v)) for v in r[1:6]]==[a[3],a[4],a[5],a[0],a[2]],f'Excel month {m:02}: revenue, COGS, profit, order count, units')
 charts=[n for n in z.namelist() if n.startswith('xl/charts/chart') and n.endswith('.xml')];ck(len(charts)==18,'18 Excel native charts present')
 for n in charts:
  root=E.fromstring(z.read(n)); cn={'c':'http://schemas.openxmlformats.org/drawingml/2006/chart'}; fs=root.findall('.//c:f',cn); assert len(fs)==2 and all('Phân tích biểu đồ' in f.text for f in fs),n
 ck(True,'18 chart pairs of source ranges reference chart data sheet')
tot=[sum(monthly[m][i] for m in range(1,13)) for i in range(7)]
print('TOTAL',dict(zip(fields[:7],tot)),'Opening',opening,'Ending',sum(balance.values()),'zero',sum(v==0 for v in balance.values()),'low',sum(0<v<=5 for v in balance.values()))
print(f'{len(checks)} independent offline checks passed; live SQL not tested.')
