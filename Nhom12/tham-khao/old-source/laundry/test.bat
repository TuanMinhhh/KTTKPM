@echo off
rem Chay cac ca kiem thu (chay build.bat truoc).
chcp 65001 >nul
cd /d "%~dp0"
java -Dfile.encoding=UTF-8 -cp out;out-test com.laundry.TestRunner
