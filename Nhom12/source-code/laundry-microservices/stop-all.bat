@echo off
chcp 65001 >nul
echo Tắt toàn bộ service của hệ thống giặt ủi...
for %%s in (discovery-server staff-service branch-service catalog-service order-service processing-service payment-service notification-service api-gateway) do (
    taskkill /FI "WINDOWTITLE eq %%s*" /T /F >nul 2>&1
)
echo Đã tắt.
timeout /t 2 >nul
