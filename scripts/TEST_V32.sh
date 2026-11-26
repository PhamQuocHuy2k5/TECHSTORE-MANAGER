#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
mkdir -p build/v32-classes
javac -encoding UTF-8 -d build/v32-classes src/main/java/vn/techstore/*.java src/test/java/vn/techstore/V32SelfTest.java
java -Djava.awt.headless=true -cp build/v32-classes vn.techstore.V32SelfTest
