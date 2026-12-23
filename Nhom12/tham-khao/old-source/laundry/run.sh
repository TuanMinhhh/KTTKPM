#!/usr/bin/env bash
# Chạy kịch bản demo (chạy ./build.sh trước).
cd "$(dirname "$0")"
java -Dfile.encoding=UTF-8 -cp out com.laundry.Main
