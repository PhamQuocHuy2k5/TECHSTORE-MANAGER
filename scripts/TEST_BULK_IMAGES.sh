#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
mkdir -p build/test-classes
javac -encoding UTF-8 -d build/test-classes src/main/java/vn/techstore/{ProductImages,BulkPhotoImport}.java src/test/java/vn/techstore/BulkPhotoImportSelfTest.java
java -Djava.awt.headless=true -cp build/test-classes vn.techstore.BulkPhotoImportSelfTest
