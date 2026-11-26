#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
python3 -m unittest discover -s tools/web_catalog -p 'test_web_catalog.py' -v
mkdir -p build/v415-classes
javac -encoding UTF-8 -d build/v415-classes src/main/java/vn/techstore/*.java src/test/java/vn/techstore/WebCatalogImportSelfTest.java
java -Djava.awt.headless=true -cp build/v415-classes vn.techstore.WebCatalogImportSelfTest
