#!/usr/bin/env bash
# Chạy toàn bộ ca kiểm thử (chạy ./build.sh trước). Mã thoát khác 0 nếu có ca thất bại.
cd "$(dirname "$0")"
java -Dfile.encoding=UTF-8 -cp out:out-test com.laundry.TestRunner
