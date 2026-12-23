@echo off
chcp 65001 >nul
cd /d %~dp0
set JAVA_OPTS=-Xmx256m -Dfile.encoding=UTF-8

if not exist discovery-server\target\discovery-server.jar (
    echo Chưa build. Hãy chạy build.bat trước.
    pause
    exit /b 1
)

echo [1/3] Khởi động Service Discovery (Eureka) - cổng 8761...
start "discovery-server :8761" java %JAVA_OPTS% -jar discovery-server\target\discovery-server.jar
timeout /t 15 /nobreak >nul

echo [2/3] Khởi động 7 microservice...
start "staff-service :8081"        java %JAVA_OPTS% -jar staff-service\target\staff-service.jar
start "branch-service :8082"       java %JAVA_OPTS% -jar branch-service\target\branch-service.jar
start "catalog-service :8083"      java %JAVA_OPTS% -jar catalog-service\target\catalog-service.jar
start "order-service :8084"        java %JAVA_OPTS% -jar order-service\target\order-service.jar
start "processing-service :8085"   java %JAVA_OPTS% -jar processing-service\target\processing-service.jar
start "payment-service :8086"      java %JAVA_OPTS% -jar payment-service\target\payment-service.jar
start "notification-service :8087" java %JAVA_OPTS% -jar notification-service\target\notification-service.jar
timeout /t 10 /nobreak >nul

echo [3/3] Khởi động API Gateway - cổng 8080...
start "api-gateway :8080" java %JAVA_OPTS% -jar api-gateway\target\api-gateway.jar

echo.
echo Đợi khoảng 60 giây để các service đăng ký xong, rồi mở:
echo   - Giao diện web:      http://localhost:8080
echo   - Eureka dashboard:   http://localhost:8761
echo Tài khoản demo (mật khẩu 123456): admin, letan, xuly, giaonhan, kho
echo Muốn tắt một service (demo cô lập lỗi): đóng cửa sổ của service đó.
echo Tắt toàn bộ: stop-all.bat
pause
