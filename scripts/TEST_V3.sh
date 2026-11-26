#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
mkdir -p build/v3-classes
javac -encoding UTF-8 -d build/v3-classes src/main/java/vn/techstore/*.java src/test/java/vn/techstore/{SelfTest,BulkPhotoImportSelfTest,ProductImagesSelfTest,V3SelfTest,GuiSmokeTest}.java
for t in SelfTest ProductImagesSelfTest BulkPhotoImportSelfTest; do java -Djava.awt.headless=true -cp build/v3-classes vn.techstore.$t; done
java -cp build/v3-classes vn.techstore.V3SelfTest build/test-export.xlsx
python scripts/check_seed_static.py
