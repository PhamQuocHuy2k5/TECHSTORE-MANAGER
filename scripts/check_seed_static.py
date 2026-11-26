#!/usr/bin/env python3
"""Offline, independent mathematical validation of the generated SQL seed; NOT SQL Server execution."""
from pathlib import Path
from collections import Counter
import re, sys
root=Path(__file__).resolve().parents[1]
s=(root/'database/01-demo-data.sql').read_text(encoding='utf-8-sig')
pattern=re.compile(r"^INSERT dbo\.(DemoProducts|DemoCustomers|DemoOrders|DemoOrderDetails)\(.*?\) VALUES \((.*)\);$", re.M)
def fields(text):
    # All known seed values are N'...'(no escaped single quotes in this seed) or bare integers.
    tokens=list(re.finditer(r"N'((?:''|[^'])*)'|(-?\d+)", text))
    return [m.group(1).replace("''", "'") if m.group(1) is not None else int(m.group(2)) for m in tokens]
rows={k:[] for k in ['DemoProducts','DemoCustomers','DemoOrders','DemoOrderDetails']}
for m in pattern.finditer(s):rows[m[1]].append(fields(m[2]))
expected={'DemoProducts':12,'DemoCustomers':30,'DemoOrders':100,'DemoOrderDetails':128}
assert {k:len(v) for k,v in rows.items()}==expected, {k:len(v) for k,v in rows.items()}
products={x[0]:x for x in rows['DemoProducts']}
customers={x[0] for x in rows['DemoCustomers']}
orders={x[0]:x for x in rows['DemoOrders']}
assert len(products)==12 and len(customers)==30 and len(orders)==100
assert all(x[1] in customers for x in orders.values())
assert all(x[0] in orders and x[1] in products and x[2]>0 for x in rows['DemoOrderDetails'])
assert len({(x[0],x[1]) for x in rows['DemoOrderDetails']})==128
sales=Counter()
revenue=cost=0
for d in rows['DemoOrderDetails']:
    order_id,product_id,qty,sell,buy=d
    if orders[order_id][3]!='HOAN_THANH':continue
    revenue+=qty*sell;cost+=qty*buy;sales[product_id]+=qty
assert all(sales[pid]<=product[6] for pid,product in products.items())
assert revenue==492_460_000 and revenue-cost==91_290_000,(revenue,revenue-cost)
assert not re.search(r'\bDROP\s+(?:TABLE|DATABASE)\b',s,re.I)
for name in expected:
    assert len(re.findall(rf'IF NOT EXISTS \(SELECT 1 FROM dbo\.{name} WHERE',s))==expected[name]
print('STATIC DATA CHECK PASS: products=12 customers=30 orders=100 details=128; revenue=',revenue, 'profit=',revenue-cost)
print('STATIC DATA CHECK PASS: reference integrity, no negative stock, idempotent INSERT guards, no DROP')
print('NOTICE: SQL scripts have NOT been executed against SQL Server.')
