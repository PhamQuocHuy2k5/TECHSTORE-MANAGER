#!/usr/bin/env python3
"""Verifies operational-mode safety invariants without SQL/network/GUI."""
from pathlib import Path
import csv,re,sys
root=Path(__file__).resolve().parents[1]
main=(root/'src/main/java/vn/techstore/Main.java').read_text(encoding='utf-8')
sale=(root/'src/main/java/vn/techstore/SalesService.java').read_text(encoding='utf-8')
advisor=(root/'src/main/java/vn/techstore/InventoryAdvisor.java').read_text(encoding='utf-8')
sched=(root/'src/main/java/vn/techstore/ScheduledReports.java').read_text(encoding='utf-8')
checks={
    'dashboard: operational by default':'dashboardSynthetic=false' in main,
    'period reports: operational by default':'reportSynthetic=false' in main,
    'market: operational by default':'marketSynthetic=false' in main,
    'inventory pro: operational by default':'stockProSynthetic=false' in main,
    'orders list excludes synthetic':'WHERE o.IsSynthetic=0 GROUP BY' in main,
    'customers list excludes synthetic':'FROM DemoCustomers WHERE IsSynthetic=0 ORDER BY' in main,
    'new POS order is operational':"VALUES(?,?,?,N'HOAN_THANH',0)" in sale,
    'new customers are operational':'INSERT INTO DemoCustomers(MaKH,HoTen,Email,IsSynthetic) VALUES (?,?,?,0)' in main,
    'new products are operational':'DangKinhDoanh,IsDemo) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,0)' in main,
    'inventory AI excludes synthetic':'AND o.IsSynthetic=0 AND o.Ngay' in advisor,
    'reports disabled until user opts in':'new Settings(false,LocalTime.of(7,0),false' in sched,
    'legacy seeding launch disabled':'[BLOCKED]' in (root/'INITIALIZE_DEMO_DB.bat').read_text(),
    'new release launcher exists':(root/'00_CHAY_TECHSTORE_V5.bat').is_file(),
    'photo approval gate exists':(root/'tools/real_photo_pipeline/approve_reviewed_photos.py').is_file(),
}
with (root/'tools/real_photo_pipeline/PRODUCT_SOURCES.csv').open(encoding='utf-8-sig',newline='') as f:
    rows=list(csv.DictReader(f))
checks['40 candidate product references (not photos)']=len(rows)>=40
checks['unique SKU photo references']=len({r['SKU'] for r in rows})==len(rows)
for name,passed in checks.items():print(('[PASS]' if passed else '[FAIL]'),name)
print('V5 OFFLINE AUDIT',sum(checks.values()),'/',len(checks))
sys.exit(0 if all(checks.values()) else 1)
