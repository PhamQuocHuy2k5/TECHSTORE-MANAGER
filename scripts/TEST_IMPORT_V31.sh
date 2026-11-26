#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
mkdir -p build/v31-classes
javac -encoding UTF-8 -d build/v31-classes src/main/java/vn/techstore/*.java src/test/java/vn/techstore/ProductBatchImportSelfTest.java
java -Djava.awt.headless=true -cp build/v31-classes vn.techstore.ProductBatchImportSelfTest docs/test-fixture-import.xlsx
