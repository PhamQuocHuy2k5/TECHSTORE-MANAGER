#!/usr/bin/env python3
"""Copies ONLY human-approved real photos, with per-file provenance, into Product Studio.
Never changes the SQL database or automatically accepts manufacturer website photos.
"""
import csv,hashlib,os,re,shutil,sys
from pathlib import Path
HERE=Path(__file__).resolve().parent
ROOT=HERE.parents[1]
STAGE=HERE/'REVIEW_FIRST'
DEST=ROOT/'assets'/'products'
APPROVALS=HERE/'PHOTO_APPROVALS.csv'
SOURCES=HERE/'PHOTO_REVIEW.csv'
FIELDS=['SKU','RelativeFile','ExactModelVerified','RightsVerified','LicenseOrPermission','SourceUrl','ApprovedBy']

def under(path,parent):
    path=path.resolve();parent=parent.resolve()
    if not path.is_relative_to(parent):raise ValueError('Path outside approved staging directory')
    return path

def main():
    try:from PIL import Image,ImageOps
    except ImportError:
        print('Missing Pillow: py -3 -m pip install Pillow');return 2
    if not SOURCES.exists():
        print('No PHOTO_REVIEW.csv. Run 02_TAI_ANH_SAN_PHAM_THAT.bat first.');return 2
    with SOURCES.open(encoding='utf-8-sig',newline='') as f: candidates=list(csv.DictReader(f))
    allowed={r['File']:r for r in candidates if r.get('File')}
    if not APPROVALS.exists():
        with APPROVALS.open('w',encoding='utf-8-sig',newline='') as f:
            w=csv.DictWriter(f,fieldnames=FIELDS);w.writeheader()
            for r in candidates:
                if not r.get('File'):continue
                w.writerow({'SKU':r['SKU'],'RelativeFile':r['File'],
                            'ExactModelVerified':'NO','RightsVerified':'NO',
                            'LicenseOrPermission':'','SourceUrl':r.get('Page',''),
                            'ApprovedBy':''})
        print('Created PHOTO_APPROVALS.csv. Verify exact SKU & permission for each row; set YES in both columns.')
        return 0
    count=0;skipped=0
    with APPROVALS.open(encoding='utf-8-sig',newline='') as f:rows=list(csv.DictReader(f))
    for r in rows:
        if (r.get('ExactModelVerified') or '').strip().upper()!='YES' or (r.get('RightsVerified') or '').strip().upper()!='YES':
            skipped+=1;continue
        rel=(r.get('RelativeFile') or '').strip();sku=(r.get('SKU') or '').strip()
        if rel not in allowed or allowed[rel]['SKU']!=sku or not re.fullmatch(r'[A-Za-z0-9_-]{1,30}',sku):
            raise ValueError('SKU/path mismatch: '+rel)
        lic=(r.get('LicenseOrPermission') or '').strip();who=(r.get('ApprovedBy') or '').strip()
        if len(lic)<8 or not who or not (r.get('SourceUrl') or '').startswith('https://'):
            raise ValueError('Missing rights evidence/reviewer/HTTPS source for '+sku)
        inp=under(HERE/rel,STAGE)
        if not inp.is_file() or inp.stat().st_size>14_000_000:raise ValueError('Missing/oversized image: '+str(inp))
        with Image.open(inp) as im:
            im.load();w,h=im.size
            if w<300 or h<250 or w*h>35_000_000:raise ValueError('Invalid dimensions: '+str(inp))
            im=ImageOps.exif_transpose(im).convert('RGB')
            im.thumbnail((1400,1400))
            DEST.mkdir(parents=True,exist_ok=True)
            basename=inp.name
            if not re.fullmatch(re.escape(sku)+r'(?:_[2-9])?\.jpg',basename,re.I):
                raise ValueError('Invalid filename: '+basename)
            outfile=DEST/basename
            if outfile.exists():
                print('Skipped existing:',outfile.name);skipped+=1;continue
            tmp=DEST/('.'+basename+'.part')
            try:
                im.save(tmp,format='JPEG',quality=92,optimize=True)
                os.replace(tmp,outfile)
            finally:tmp.unlink(missing_ok=True)
        digest=hashlib.sha256(outfile.read_bytes()).hexdigest()
        (DEST/(basename+'.origin.txt')).write_text(
            'kind=approved\nsource='+r['SourceUrl'].strip()+'\nlicense='+lic+
            '\napprovedBy='+who+'\nmodelVerified=YES\nsha256='+digest+'\n',encoding='utf-8')
        print('IMPORTED:',sku,basename);count+=1
    print('Approved imported:',count,'| skipped:',skipped)
    print('Images stay in assets/products; restart Product Studio to refresh image cache.')
    return 0
if __name__=='__main__':sys.exit(main())
