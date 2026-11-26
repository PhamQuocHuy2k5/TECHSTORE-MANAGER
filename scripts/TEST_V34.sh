#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
mkdir -p build/v34-classes
javac -encoding UTF-8 -d build/v34-classes src/main/java/vn/techstore/*.java src/test/java/vn/techstore/V34SelfTest.java
java -Djava.awt.headless=true -cp build/v34-classes vn.techstore.V34SelfTest
