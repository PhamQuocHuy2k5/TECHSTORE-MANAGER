#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
mkdir -p build/test-classes
javac -encoding UTF-8 -d build/test-classes src/main/java/vn/techstore/{DomainRules,CsvUtil}.java src/test/java/vn/techstore/SelfTest.java
java -cp build/test-classes vn.techstore.SelfTest
