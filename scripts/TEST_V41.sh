#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
mkdir -p build/v41-classes
javac -encoding UTF-8 -d build/v41-classes src/main/java/vn/techstore/*.java src/test/java/vn/techstore/V41SelfTest.java
java -Djava.awt.headless=true -cp build/v41-classes vn.techstore.V41SelfTest
