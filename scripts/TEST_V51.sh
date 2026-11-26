#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
mkdir -p build/v51-classes
javac --release 21 -encoding UTF-8 -d build/v51-classes src/main/java/vn/techstore/*.java src/test/java/vn/techstore/V51PremiumSelfTest.java
java -Djava.awt.headless=true -cp build/v51-classes vn.techstore.V51PremiumSelfTest
