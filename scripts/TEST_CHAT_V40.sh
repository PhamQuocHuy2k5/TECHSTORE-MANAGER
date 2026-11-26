#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
mkdir -p build/v40-classes
javac -encoding UTF-8 -d build/v40-classes src/main/java/vn/techstore/*.java src/test/java/vn/techstore/V40CopilotBenchmark.java
java -Djava.awt.headless=true -cp build/v40-classes vn.techstore.V40CopilotBenchmark
