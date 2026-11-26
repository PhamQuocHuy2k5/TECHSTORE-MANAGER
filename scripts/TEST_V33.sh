#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
mkdir -p build/v33-classes
javac -encoding UTF-8 -d build/v33-classes src/main/java/vn/techstore/*.java src/test/java/vn/techstore/V33SelfTest.java
java -Djava.awt.headless=true -cp build/v33-classes vn.techstore.V33SelfTest
