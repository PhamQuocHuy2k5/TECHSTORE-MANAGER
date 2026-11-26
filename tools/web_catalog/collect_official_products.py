#!/usr/bin/env python3
"""TechStore official-product catalog collector. Preview only: NEVER writes SQL, photos or real inventory.

Default: export research-backed reference rows from reviewed manufacturer URLs.
--fetch: opt-in, respectful fetch of public JSON-LD structured product metadata where robots.txt permits.
Only metadata that matches expected product name is ever considered; never copy prices from overseas
stores as VND, infer warranty, or download unlicensed photos.
"""
import argparse
import csv
from datetime import datetime, timezone
from html.parser import HTMLParser
import json
from pathlib import Path
import re
import sys
import time
from urllib.error import HTTPError, URLError
from urllib.parse import urlparse
from urllib.request import Request, urlopen
from urllib.robotparser import RobotFileParser

HEADERS = ['MaSP','TenSanPham','DanhMuc','ThuongHieu','MaNCC','GiaNhap','GiaBan','TonDau',
           'BaoHanhThang','MoTa','TrangNguon','HinhAnhURL','DangKinhDoanh','LoaiDuLieu','AnhChinh','AnhPhu']
AUDIT = ['MaSP','TrangNguon','XacThucModel','TrangThai','NgayThuThapUTC', 'TieuDeWeb',
         'MoTaWeb', 'GiaGoc','TienTe','GhiChu']
USER_AGENT='TechStoreResearchImporter/1.0 (student desktop catalog; robots.txt compliant; no image downloads)'
ALLOWED_DOMAINS={
 'asus.com','apple.com','dell.com','samsung.com','kingston.com','corsair.com',
 'logitechg.com','razer.com','hyperx.com','msi.com','lg.com','amd.com','intel.com'
}

def allowed_url(url):
 try:
  u=urlparse(url)
  if u.scheme!='https' or not u.hostname or u.username or u.password or u.port not in (None,443):
   return False
  host=u.hostname.lower().strip('.')
  return any(host==d or host.endswith('.'+d) for d in ALLOWED_DOMAINS)
 except ValueError: return False

class ProductHTMLParser(HTMLParser):
 def __init__(self): super().__init__(); self.in_jsonld=False; self.buf=[];self.jsonld=[];self.title=[];self.in_title=False
 def handle_starttag(self, tag, attrs):
  d=dict(attrs)
  if tag=='script' and d.get('type','').lower().strip()=='application/ld+json': self.in_jsonld=True;self.buf=[]
  if tag=='title': self.in_title=True
 def handle_data(self, data):
  if self.in_jsonld:self.buf.append(data)
  if self.in_title:self.title.append(data)
 def handle_endtag(self, tag):
  if tag=='script' and self.in_jsonld:
   self.jsonld.append(''.join(self.buf));self.in_jsonld=False;self.buf=[]
  if tag=='title':self.in_title=False

def product_nodes(node):
 if isinstance(node,list):
  for x in node: yield from product_nodes(x)
 elif isinstance(node,dict):
  types=node.get('@type',[]);types=[types] if isinstance(types,str) else types
  if any(str(x).split('/')[-1].lower()=='product' for x in types): yield node
  for k in ('@graph','mainEntity','itemListElement'):
   if k in node:yield from product_nodes(node[k])

def normalize(s):
 return re.sub(r'[^a-z0-9]+','',str(s).lower())

def extract_web_product(html,expected):
 h=ProductHTMLParser();h.feed(html);matched=[]
 for raw in h.jsonld:
  try:doc=json.loads(raw)
  except (ValueError,TypeError):continue
  for p in product_nodes(doc):
   name=str(p.get('name') or '')
   # Require sufficiently specific page's structured product name, not a sibling recommendation.
   word_parts=re.findall(r'[A-Za-z0-9]+',expected)
   distinct=[w for w in word_parts if len(w)>=4 or (w.isdigit() and len(w)>=3)]
   hits=sum(normalize(w) in normalize(name) for w in distinct)
   if not name or len(distinct)<1 or hits<max(1,len(distinct)-1):continue
   offers=p.get('offers') or {}
   if isinstance(offers,list):offers=next((x for x in offers if isinstance(x,dict)),{})
   price=offers.get('price') or offers.get('lowPrice') or ''
   currency=offers.get('priceCurrency') or ''
   desc=re.sub('<[^>]+>',' ',str(p.get('description') or ''))
   desc=re.sub(r'\s+',' ',desc).strip()[:400]
   matched.append({'name':name[:220],'description':desc,'price':str(price)[:50],'currency':str(currency)[:12]})
 return matched[0] if matched else None

def safe_fetch(url,robot_cache,delay):
 u=urlparse(url);origin=u.scheme+'://'+u.netloc
 if origin not in robot_cache:
  parser=RobotFileParser();parser.set_url(origin+'/robots.txt')
  try:
   req=Request(origin+'/robots.txt',headers={'User-Agent':USER_AGENT})
   with urlopen(req,timeout=10) as r:
    raw=r.read(250_000).decode('utf-8','replace')
   parser.parse(raw.splitlines())
   robot_cache[origin]=parser
  except (HTTPError,URLError,OSError,TimeoutError) as ex:
   robot_cache[origin]=None  # cannot verify robots permission => DO NOT fetch
 if robot_cache[origin] is None:
  return None,'Không lấy được robots.txt: bảo vệ nguồn, bỏ qua'
 if not robot_cache[origin].can_fetch(USER_AGENT,url):
  return None,'robots.txt không cho phép: bỏ qua'
 time.sleep(delay)
 try:
  with urlopen(Request(url,headers={'User-Agent':USER_AGENT,'Accept':'text/html'}),timeout=12) as r:
   if not allowed_url(r.geturl()):return None,'Chuyển hướng ngoài miền nhà sản xuất: bỏ qua'
   if 'text/html' not in r.headers.get('Content-Type',''):
    return None,'Nguồn không phải HTML: bỏ qua'
   payload=r.read(2_000_001)
   if len(payload)>2_000_000:return None,'Trang quá lớn (>2MB): bỏ qua'
   encoding=r.headers.get_content_charset() or 'utf-8'
   return payload.decode(encoding,'replace'),''
 except (HTTPError,URLError,OSError,TimeoutError,ValueError) as ex:
  return None,f'Không tải được: {type(ex).__name__}'

def collect(source, out, fetch=False,delay=2.5):
 out.mkdir(parents=True,exist_ok=True)
 with source.open(encoding='utf-8-sig',newline='') as f: inputs=list(csv.DictReader(f))
 if len(inputs)>300: raise ValueError('Tối đa 300 dòng URL theo đợt')
 robots={}; seen=set(); products=[];audits=[]
 for i,r in enumerate(inputs,1):
  sku=r['MaSP'].strip().upper();name=r['TenSanPham'].strip();url=r['TrangNguon'].strip()
  if not re.fullmatch(r'[A-Z0-9_-]{1,20}',sku) or sku in seen:raise ValueError('SKU không hợp lệ/trùng: '+sku)
  if not name or not allowed_url(url):raise ValueError('URL/tên không hợp lệ: '+sku)
  seen.add(sku)
  status='NGUON_CO_SAN_CHUA_TAI'; note='Nguồn manufacturer được tra cứu công khai; cần duyệt biến thể'
  title='';desc='';price='';currency=''
  if fetch:
   html,error=safe_fetch(url,robots,delay)
   if error: status='BO_QUA_WEB';note=error
   else:
    webp=extract_web_product(html,name)
    if webp:
     title=webp['name'];desc=webp['description'];price=webp['price'];currency=webp['currency']
     status='JSONLD_PRODUCT_KHOP_TAM_THOI';note='JSON-LD đã khớp tên sơ bộ; cần người kiểm tra biến thể, quyền ảnh'
    else:
     status='CHO_XAC_MINH';note='Không có JSON-LD Product đủ khớp; giữ dữ liệu từ nguồn đã tra cứu'
  # A catalog entry is NOT evidence of real selling price, supplier cost, real stock or warranty.
  # Keep zero values and INACTIVE until a manager fills them after review.
  products.append([sku,name,r['DanhMuc'].strip(),r['ThuongHieu'].strip(),'',0,0,0,0,
                   r['MoTa'].strip()[:1200],url,'',0,'DEMO','',''])
  audits.append([sku,url,r.get('XacThucModel',''),status,datetime.now(timezone.utc).strftime('%Y-%m-%dT%H:%M:%SZ'),title,desc,price,currency,note])
  print(f'[{i:03d}/{len(inputs)}] {sku}: {status}',flush=True)
 for filename,fields,rows in [('SAN_PHAM.csv',HEADERS,products),('WEB_SOURCE_AUDIT.csv',AUDIT,audits)]:
  with (out/filename).open('w',encoding='utf-8-sig',newline='') as f:
   w=csv.writer(f);w.writerow(fields);w.writerows(rows)
 manifest={ 'version':'4.1.5', 'source_rows':len(inputs),'exported_rows':len(products),
            'fetch_attempted':fetch,'sql_modified':False,'images_downloaded':False,
            'real_prices_collected':False,'real_inventory_collected':False,
            'note':'Research product catalogue only, prices 0, stock 0, all inactive and DEMO; human approval required.'}
 (out/'manifest.json').write_text(json.dumps(manifest,ensure_ascii=False,indent=2),encoding='utf-8')
 return manifest

def main(argv=None):
 p=argparse.ArgumentParser(description='Export reviewed official product URLs to TechStore Import CSV; optional respectful JSON-LD fetch')
 p.add_argument('--source',type=Path,default=Path(__file__).resolve().parent/'sources'/'OFFICIAL_PRODUCT_PAGES.csv')
 p.add_argument('--out',type=Path,default=Path(__file__).resolve().parent/'output')
 p.add_argument('--fetch',action='store_true',help='Fetch online metadata with robots.txt checks and throttling')
 p.add_argument('--delay',type=float,default=2.5)
 a=p.parse_args(argv)
 if a.delay<2: p.error('--delay must be >=2 seconds')
 result=collect(a.source,a.out,a.fetch,a.delay)
 print('DONE',json.dumps(result,ensure_ascii=False))
 return 0
if __name__=='__main__': sys.exit(main())
