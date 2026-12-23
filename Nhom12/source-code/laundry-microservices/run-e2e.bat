@echo off
chcp 65001 >nul
cd /d %~dp0
echo ===== Kiểm thử end-to-end qua API Gateway (hệ thống phải đang chạy) =====
python e2e\e2e_test.py %*
pause
