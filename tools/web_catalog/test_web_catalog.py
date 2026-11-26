import csv
import json
from pathlib import Path
import tempfile
import unittest
from collect_official_products import allowed_url, extract_web_product, collect, HEADERS

ROOT=Path(__file__).parent

class CatalogTests(unittest.TestCase):
    def test_01_allow_only_manufacturer_https(self):
        self.assertTrue(allowed_url('https://www.samsung.com/vn/memory-storage/'))
        self.assertFalse(allowed_url('http://www.samsung.com/vn/'))
        self.assertFalse(allowed_url('https://samsung.com.attacker.tld/bad'))
        self.assertFalse(allowed_url('https://127.0.0.1/private'))
        self.assertFalse(allowed_url('https://evil.tld/samsung.com'))
        self.assertFalse(allowed_url('file:///etc/passwd'))

    def test_02_extract_matching_product(self):
        body='''<html><script type="application/ld+json">{"@context":"https://schema.org","@type":"Product","name":"Logitech G502 X Wired","offers":{"price":"60","priceCurrency":"USD"}}</script></html>'''
        p=extract_web_product(body,'Logitech G502 X Wired')
        self.assertIsNotNone(p)
        self.assertEqual(p['currency'],'USD')

    def test_03_reject_wrong_model(self):
        body='''<script type="application/ld+json">{"@type":"Product","name":"Logitech G305 LIGHTSPEED"}</script>'''
        self.assertIsNone(extract_web_product(body,'Logitech G502 X LIGHTSPEED Wireless'))

    def test_04_export_no_real_price_stock(self):
        with tempfile.TemporaryDirectory() as temp:
            r=collect(ROOT/'sources'/'OFFICIAL_PRODUCT_PAGES.csv',Path(temp))
            self.assertEqual(r['exported_rows'],28)
            with open(Path(temp)/'SAN_PHAM.csv',encoding='utf-8-sig',newline='') as f:
                reader=csv.DictReader(f);rows=list(reader)
            self.assertEqual(reader.fieldnames, HEADERS)
            self.assertEqual(len(rows),28)
            for row in rows:
                self.assertEqual(row['GiaBan'],'0')
                self.assertEqual(row['TonDau'],'0')
                self.assertEqual(row['DangKinhDoanh'],'0')
                self.assertEqual(row['LoaiDuLieu'],'DEMO')
                self.assertFalse(row['HinhAnhURL'])

    def test_05_duplicates_blocked(self):
        with tempfile.TemporaryDirectory() as temp:
            source=Path(temp)/'src.csv'
            orig=(ROOT/'sources'/'OFFICIAL_PRODUCT_PAGES.csv').read_text(encoding='utf-8-sig')
            source.write_text(orig+orig.splitlines()[1]+'\n',encoding='utf-8')
            with self.assertRaises(ValueError):collect(source,Path(temp)/'out')

    def test_06_all_real_official_sources_have_https(self):
        with open(ROOT/'sources'/'OFFICIAL_PRODUCT_PAGES.csv',encoding='utf-8-sig') as f:
            rows=list(csv.DictReader(f))
        self.assertEqual(len(rows),28)
        self.assertGreaterEqual(len({x['ThuongHieu'] for x in rows}),10)
        self.assertGreaterEqual(len({x['DanhMuc'] for x in rows}),9)
        self.assertTrue(all(allowed_url(x['TrangNguon']) for x in rows))

if __name__=='__main__':unittest.main(verbosity=2)
