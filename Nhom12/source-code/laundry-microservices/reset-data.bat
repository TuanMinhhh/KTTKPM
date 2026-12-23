@echo off
chcp 65001 >nul
cd /d %~dp0
rem Xóa dữ liệu đã lưu của cả 7 service (thư mục data\). Lần chạy start-all.bat tiếp theo sẽ nạp lại dữ liệu mẫu.
rem Phải tắt hệ thống trước (stop-all.bat), vì service đang chạy sẽ giữ file .db.
echo Xóa toàn bộ dữ liệu đã lưu (thư mục data\) để quay về dữ liệu mẫu ban đầu.
echo Hãy chắc chắn đã tắt hệ thống bằng stop-all.bat.
choice /M "Tiếp tục"
if errorlevel 2 exit /b 0
if exist data rmdir /s /q data
if exist data (
    echo Không xóa được: có service vẫn đang chạy. Hãy chạy stop-all.bat rồi thử lại.
    exit /b 1
)
echo Đã xóa. Chạy start-all.bat để khởi động lại với dữ liệu mẫu.
