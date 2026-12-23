@echo off
rem Bien dich ma nguon chinh va ma kiem thu. Yeu cau JDK 17 tro len (lenh javac).
rem Dung duong dan tuong doi + -sourcepath de chay duoc ca khi thu muc co dau cach hoac chu co dau.
cd /d "%~dp0"
if exist out rmdir /s /q out
if exist out-test rmdir /s /q out-test
mkdir out
mkdir out-test
javac --release 17 -encoding UTF-8 -sourcepath src\main\java -d out src\main\java\com\laundry\Main.java || goto :error
javac --release 17 -encoding UTF-8 -sourcepath src\main\java -cp out -d out-test src\test\java\com\laundry\TestRunner.java || goto :error
echo Bien dich thanh cong.
exit /b 0
:error
echo Bien dich that bai. Kiem tra lai JDK (javac -version).
exit /b 1
