#!/usr/bin/env bash
# Biên dịch mã nguồn chính và mã kiểm thử. Yêu cầu JDK 17 trở lên (lệnh javac).
set -e
cd "$(dirname "$0")"
JAVAC="${JAVAC:-javac}"
FLAGS="${JAVAC_FLAGS:---release 17}"
rm -rf out out-test
mkdir -p out out-test
$JAVAC $FLAGS -encoding UTF-8 -d out $(find src/main -name '*.java')
$JAVAC $FLAGS -encoding UTF-8 -cp out -d out-test src/test/java/com/laundry/TestRunner.java
echo "Biên dịch thành công."
