#!/usr/bin/env python3
"""Official-site image candidate fetcher. Never calls a URL search service or changes SQL.
No photo is declared to match the exact SKU/rights until reviewed by a person.
"""
import csv, html, io, json, os, re, shutil, sys, time, urllib.parse, urllib.request
from html.parser import HTMLParser
from pathlib import Path

ROOT = Path(__file__).resolve().parents[2]
HERE = Path(__file__).resolve().parent
STAGE = HERE / 'REVIEW_FIRST'
PHOTOS = ROOT / 'assets' / 'products'
USER_AGENT = 'Mozilla/5.0 (compatible; TechStoreEduCatalog/1.0; local classroom reference photo evaluation)'

class Images(HTMLParser):
    def __init__(self):
        super().__init__(); self.items=[]; self.js=[]; self.in_js=False; self.buf=[]
    def handle_starttag(self, tag, attrs):
        a=dict(attrs)
        if tag=='meta':
            field=(a.get('property') or a.get('name') or '').lower()
            if field in ('og:image','og:image:url','twitter:image','twitter:image:src') and a.get('content'):
                self.items.append(('metadata',a['content']))
        # Some manufacturers expose multiple product angles via alt-tagged img tags.
        # These remain UNAPPROVED candidates (alt text is not proof of exact variant).
        if tag=='img':
            alt=(a.get('alt') or '').lower()
            if len(alt)>6 and not any(w in alt for w in ('logo','banner','icon','footer')):
                for field in ('data-src','data-zoom-image','src'):
                    if a.get(field) and any(w in a[field].lower() for w in ('product','media','gallery','image','assets','cdn')):
                        self.items.append(('product_img_alt_'+alt[:50],a[field]))
                        break
        if tag=='script' and a.get('type','').lower()=='application/ld+json':
            self.in_js=True;self.buf=[]
    def handle_endtag(self, tag):
        if tag=='script' and self.in_js:
            self.js.append(''.join(self.buf));self.in_js=False
    def handle_data(self,data):
        if self.in_js:self.buf.append(data)

def nested_images(value):
    if isinstance(value,dict):
        for k,v in value.items():
            if k.lower()=='image':
                if isinstance(v,str):yield ('jsonld',v)
                elif isinstance(v,list):
                    for e in v:
                        if isinstance(e,str):yield ('jsonld',e)
                        elif isinstance(e,dict) and isinstance(e.get('url'),str):yield ('jsonld',e['url'])
                elif isinstance(v,dict) and isinstance(v.get('url'),str):yield ('jsonld',v['url'])
            elif isinstance(v,(dict,list)):
                yield from nested_images(v)
    elif isinstance(value,list):
        for x in value:yield from nested_images(x)

def fetch(url, limit):
    req=urllib.request.Request(url,headers={'User-Agent':USER_AGENT,'Accept':'text/html,image/avif,image/webp,image/*,*/*;q=0.8'})
    with urllib.request.urlopen(req,timeout=16) as r:
        data=r.read(limit+1)
        if len(data)>limit:raise ValueError('response too large')
        return data,r.headers.get('Content-Type',''),r.geturl()

def candidates(source):
    raw,ctype,real=fetch(source, 3_000_000)
    if 'html' not in ctype.lower() and not raw.lstrip().startswith(b'<!'):
        raise ValueError('Product page does not look like HTML')
    p=Images();p.feed(raw.decode('utf-8','replace'))
    found=list(p.items)
    for script in p.js:
        try:found.extend(nested_images(json.loads(script)))
        except (ValueError,TypeError):continue
    unique=[];seen=set()
    for kind,uri in found:
        uri=urllib.parse.urljoin(real,html.unescape(uri))
        parsed=urllib.parse.urlsplit(uri)
        if parsed.scheme!='https' or not parsed.hostname:continue
        if uri not in seen:
            seen.add(uri);unique.append((kind,uri))
    return unique[:24]

def run():
    try:from PIL import Image,ImageOps
    except ImportError:
        print('[STOP] Pillow missing. Run: py -3 -m pip install Pillow',flush=True);return 2
    STAGE.mkdir(parents=True,exist_ok=True)
    rows=list(csv.DictReader((HERE/'PRODUCT_SOURCES.csv').open(encoding='utf-8-sig',newline='')))
    findings=[]; counts={'ok':0,'fail':0}
    for row in rows:
        sku,page=row['SKU'],row['OfficialPage']
        print(f'[{sku}] source: {page}',flush=True)
        sku_dir=STAGE/sku;sku_dir.mkdir(exist_ok=True)
        try:
            items=candidates(page)
            if not items:raise RuntimeError('No OpenGraph/JSONLD photo candidate: choose photo manually from official page')
            got=0
            for idx,(kind,uri) in enumerate(items,1):
                if got>=6:break
                try:
                    raw,ctype,actual=fetch(uri,14_000_000)
                    if not ctype.lower().startswith('image/'):continue
                    picture=Image.open(io.BytesIO(raw));picture.load()
                    if picture.width<300 or picture.height<250 or picture.width*picture.height>35_000_000:continue
                    if picture.format and picture.format.upper()=='SVG':continue
                    picture=ImageOps.exif_transpose(picture)
                    picture.thumbnail((1400,1400))
                    # JPEG is what Java image loader expects (not WebP/AVIF)
                    output=sku_dir/f'{sku}{"" if got==0 else "_"+str(got+1)}.jpg'
                    picture.convert('RGB').save(output,'JPEG',quality=92,optimize=True)
                    (sku_dir/(output.name+'.source.txt')).write_text(
                        f'SKU={sku}\nProduct={row["Product"]}\nPage={page}\nImage={actual}\nMethod={kind}\n'
                        'ExactModelVerified=NO\nImageUsePermissionVerified=NO\n'
                        'Status=CANDIDATE_REQUIRES_PERSON_REVIEW\n',encoding='utf-8')
                    got+=1
                    findings.append({'SKU':sku,'File':str(output.relative_to(HERE)),'Page':page,'DirectImage':actual,'Status':'NEED_MODEL_AND_RIGHTS_REVIEW'})
                except Exception as exc:
                    print('  Candidate skipped:',str(exc)[:120],flush=True)
            if not got:raise RuntimeError('No valid JPG candidate extracted; use official page manually')
            counts['ok']+=1;print('  Saved',got,'real-photo candidates (NOT APPROVED)',flush=True)
        except Exception as exc:
            counts['fail']+=1;print('  FAILED:',str(exc)[:160],flush=True)
            findings.append({'SKU':sku,'File':'','Page':page,'DirectImage':'','Status':'FAILED: '+str(exc)[:120]})
        time.sleep(0.35)
    with (HERE/'PHOTO_REVIEW.csv').open('w',encoding='utf-8-sig',newline='') as f:
        w=csv.DictWriter(f,fieldnames=['SKU','File','Page','DirectImage','Status']);w.writeheader();w.writerows(findings)
    print('\nSaved:',counts['ok'],'SKUs; failed:',counts['fail'])
    print('NEXT: review REVIEW_FIRST/<SKU> and PHOTO_REVIEW.csv; approved photos can be copied to assets/products.')
    return 0 if counts['fail']==0 else 1

if __name__=='__main__':sys.exit(run())
