@echo off
chcp 65001 >nul
cd /d %~dp0
echo ===== Build toàn bộ project và chạy unit test =====
echo Lưu ý: hãy chạy stop-all.bat trước nếu hệ thống đang bật (jar đang chạy sẽ bị khóa).
call mvn -B clean package
if errorlevel 1 (
    echo.
    echo BUILD THẤT BẠI - xem lỗi ở trên.
    pause
    exit /b 1
)
echo.
echo BUILD THÀNH CÔNG. Chạy start-all.bat để khởi động hệ thống.
pause
