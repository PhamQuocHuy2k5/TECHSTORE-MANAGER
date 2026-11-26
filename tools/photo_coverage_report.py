#!/usr/bin/env python3
"""Offline audit. Does not download, copy, or modify product photos."""
import csv, pathlib, sys
root=pathlib.Path(__file__).resolve().parent.parent
manifest=root/'catalog/KIEM_DUYET_ANH_THEO_SKU.csv'
photos=root/'assets/products'
with manifest.open(encoding='utf-8-sig',newline='') as fh: products=list(csv.DictReader(fh))
complete=0; main_count=0
for product in products:
    sku=product['SKU'];primary=next((photos/f'{sku}{ext}' for ext in ('.jpg','.jpeg','.png') if (photos/f'{sku}{ext}').is_file()),None)
    secondary=next((photos/f'{sku}_2{ext}' for ext in ('.jpg','.jpeg','.png') if (photos/f'{sku}_2{ext}').is_file()),None)
    if primary:main_count+=1
    if primary and secondary:complete+=1
    print(f"{sku:12} {'MAIN' if primary else 'MISSING':8} {'EXTRA' if secondary else 'MISSING':8}  {product['TenSanPham']}")
print(f"\nPhoto coverage: {main_count}/{len(products)} main images; {complete}/{len(products)} with >=2 images.")
print('Important: FILE EXISTS does not mean model or commercial-use rights verified.')
