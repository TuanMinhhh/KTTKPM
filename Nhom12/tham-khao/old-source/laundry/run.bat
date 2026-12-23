@echo off
rem Chay demo (chay build.bat truoc). chcp 65001 de hien thi tieng Viet.
chcp 65001 >nul
cd /d "%~dp0"
java -Dfile.encoding=UTF-8 -cp out com.laundry.Main
