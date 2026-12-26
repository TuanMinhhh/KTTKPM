# Hệ thống quản lý dịch vụ giặt ủi – Kiến trúc Microservices

Bài tập nhóm môn **Kiến trúc và Thiết kế phần mềm** – Nhóm 13.

Hệ thống gồm **7 microservice nghiệp vụ** + **API Gateway** + **Service Discovery (Eureka)**.
Mỗi service là một ứng dụng Spring Boot riêng, có **cơ sở dữ liệu SQLite riêng** (một file `data/<tên service>.db`), giao tiếp với nhau qua **REST API**.

```
Trình duyệt (UI)
      │  http://localhost:8080
      ▼
 API Gateway (8080) ──── hỏi địa chỉ ────► Eureka – Service Discovery (8761)
      │ định tuyến theo đường dẫn /api/...
      ├─► staff-service        (8081)  M08  Nhân viên, đăng nhập
      ├─► branch-service       (8082)  M09  Chi nhánh, kho vật tư, phiếu nhập/xuất kho
      ├─► catalog-service      (8083)  M01  Dịch vụ, gói, bảng giá     – Composite, Strategy, Prototype
      ├─► order-service        (8084)  M02, M03, M10 Khách hàng, đơn, báo cáo – Builder, Facade
      ├─► processing-service   (8085)  M04, M05 Xử lý đơn, giao nhận, GPS – State, Observer
      ├─► payment-service      (8086)  M06  Thanh toán                 – Factory Method, Adapter
      └─► notification-service (8087)  M07  Thông báo SMS              – Adapter, Singleton
```

## 1. Yêu cầu
- JDK 17+ (`java -version`), Maven 3.9+ (`mvn -v`)
- Lần build đầu cần Internet để Maven tải thư viện
- (Tùy chọn) Python 3 để chạy kiểm thử end-to-end

## 2. Chạy hệ thống (Windows)
1. `build.bat` – build toàn bộ và chạy 45 unit test (TC01–TC30 trừ TC21, cùng TC36, TC37, TC40–TC44 và các ca phân quyền, kiểm tra đầu vào). Chạy khi hệ thống đang tắt.
2. `start-all.bat` – mở 9 cửa sổ, mỗi cửa sổ là một service. Lần chạy đầu, mỗi service tự tạo file CSDL của mình trong thư mục `data/` và nạp dữ liệu mẫu.
3. Đợi khoảng 60 giây, mở:
   - Giao diện: <http://localhost:8080>
   - Eureka dashboard (danh sách service đang chạy): <http://localhost:8761>
4. Tài khoản demo (mật khẩu `123456`): `admin`, `letan`, `xuly`, `giaonhan`, `kho`.
5. `run-e2e.bat` – kiểm thử end-to-end qua Gateway (12 ca: TC21, TC31, TC34, TC35, TC38, TC39, phiếu kho...).
   `run-e2e.bat --failover` thêm TC32, TC33 (script nhắc bạn tắt/bật service).
6. `stop-all.bat` – tắt toàn bộ. Dữ liệu vẫn còn trong `data/`, lần bật sau dùng tiếp.
7. `reset-data.bat` – xóa thư mục `data/` để quay về dữ liệu mẫu ban đầu (chạy sau `stop-all.bat`, ví dụ trước buổi demo).

Linux/macOS: `mvn clean package`, rồi chạy `java -jar <service>/target/<service>.jar` cho discovery-server trước, các service sau.

### Quy trình xử lý đơn
Khách luôn mang đồ đến cửa hàng. Khi lập đơn, lễ tân chọn hình thức nhận lại đồ: **khách tự đến lấy** hoặc **giao tận nhà** (cần địa chỉ giao).
Mỗi bước chỉ một vai trò được chuyển (quy định trong các lớp trạng thái của mẫu State):

| Bước | Ai chuyển | Khi nào có |
|---|---|---|
| Đã tiếp nhận | (lễ tân tạo đơn) | luôn có |
| Đang giặt | NV xử lý | luôn có |
| Đang ủi/hoàn thiện | NV xử lý | đơn có dịch vụ là/ủi |
| Sẵn sàng giao | NV xử lý | luôn có |
| Đang giao | NV giao nhận được phân công | giao tận nhà |
| Hoàn tất | NV giao nhận được phân công | giao tận nhà |
| Hoàn tất | NV tiếp nhận (giao đồ tại quầy) | khách tự đến lấy |

> Phiên bản này đổi cấu trúc CSDL của order-service và processing-service: nếu đã từng chạy bản cũ, chạy `stop-all.bat` rồi `reset-data.bat` trước khi bật lại.

## 3. Cấu trúc thư mục
| Thư mục | Nội dung |
|---|---|
| `laundry-common` | Thư viện dùng chung: ngoại lệ, phân quyền theo vai trò (ma trận Bảng 2.5), định dạng lỗi, cấu hình Feign, `SystemConfig` (Singleton – các thông số cấu hình, mỗi service một thể hiện), kết nối SQLite (`db/Db`, `db/DbConfig`). Không chứa quy tắc nghiệp vụ |
| `discovery-server` | Eureka Server |
| `api-gateway` | Spring Cloud Gateway + giao diện web (`src/main/resources/static`); `InternalApiFilter` chặn API nội bộ |
| `*-service` | 7 microservice nghiệp vụ |
| `e2e` | Script kiểm thử end-to-end |
| `data` | (tạo khi chạy) 7 file CSDL SQLite, mỗi service một file – không đưa lên git |

Bên trong mỗi service chia tầng giống nhau:
`controller` (REST API) → `service` (nghiệp vụ) → `domain` (lớp nghiệp vụ, mẫu thiết kế) → `repository` (đọc/ghi CSDL SQLite riêng bằng `JdbcTemplate`; mỗi Repository tự tạo bảng của mình khi khởi động)
cộng thêm `client` (gọi service khác bằng OpenFeign) và `integration` (hệ thống bên ngoài giả lập).

## 4. Vị trí các mẫu thiết kế
| Mẫu | Service | Lớp chính | Ca kiểm thử |
|---|---|---|---|
| Singleton | laundry-common (dùng ở notification, branch, processing) | `SystemConfig` | TC01 |
| Factory Method | payment-service | `PaymentCreator`, `PaymentCreators`, `PaymentProcessor` | TC18–TC20 |
| Builder | order-service | `OrderBuilder` | TC07–TC10 |
| Prototype | catalog-service | `ServicePackage.copy()` | TC06 |
| Composite | catalog-service | `ServiceComponent`, `BasicService`, `ServicePackage` | TC02, TC03 |
| Adapter | payment-service, notification-service | `BankApiAdapter` (ngân hàng xác nhận chuyển khoản), `SmsSenderAdapter` | TC17, TC19, TC20 |
| Facade | order-service | `OrderProcessFacade` (bù trừ kiểu Saga) | TC07, TC21, TC29, TC36 |
| Strategy | catalog-service | `PricingStrategy`, `PerKgPricing`, `PerItemPricing` | TC04, TC05 |
| State | processing-service | `OrderState`, `OrderStates`, `OrderProcessing` (mỗi trạng thái quyết định bước kế tiếp và vai trò được chuyển) | TC12–TC14, TC23, TC37 |
| Observer | processing-service → notification-service | `OrderStatusPublisher`, `NotificationListener` | TC15, TC16, TC32 |

## 5. Danh sách API chính (gọi qua Gateway, cổng 8080)
| Phương thức | Đường dẫn | Service |
|---|---|---|
| POST | `/api/auth/login` | staff |
| GET/POST | `/api/staff`, GET `/api/staff/{id}` | staff |
| GET/POST | `/api/branches`, PUT `/api/branches/{id}/active?value=` | branch |
| GET | `/api/inventory/{branchId}` (tồn kho), GET/POST `/api/inventory/materials` | branch |
| GET/POST | `/api/inventory/{branchId}/vouchers` (lịch sử / lập phiếu nhập-xuất kho; lọc `?type=IN\|OUT&materialId=`), GET `/api/inventory/{branchId}/vouchers/{id}` | branch |
| GET/POST | `/api/catalog/services`, GET `/api/catalog/services/{id}/quote?quantity=` | catalog |
| PUT | `/api/catalog/services/{id}/price`, POST `/api/catalog/packages`, POST `/api/catalog/packages/{id}/copy` | catalog |
| GET/POST | `/api/customers`, GET `/api/customers/{id}/orders` | order |
| GET/POST | `/api/orders`, GET `/api/orders/{id}/summary`, POST `/api/orders/{id}/payments`, GET `/api/orders/{id}/transfer-qr` (mã QR chuyển khoản) | order |
| GET | `/api/reports/branches`, `/api/reports/service-usage` | order |
| GET/POST | `/api/processing`, PUT `/api/processing/{orderId}/next` (chuyển bước; chỉ vai trò mà trạng thái hiện tại cho phép) | processing |
| GET | `/api/deliveries`, PUT `/api/deliveries/{orderId}/assign` (phân công NV giao đơn giao tận nhà) | processing |
| GET/POST | `/api/payments`, GET `/api/payments/order/{orderId}`, POST `/api/payments/simulate/bank-transfer` (demo: khách chuyển khoản) | payment |
| GET | `/api/notifications`, `/api/notifications/order/{orderId}` | notification |

Sau khi đăng nhập, giao diện gửi kèm header `X-User-Id`, `X-User-Role`, `X-User-Branch`; mỗi service tự kiểm tra quyền (ghi cần ●, đọc cần ○).
Các API **nội bộ** chỉ dành cho service gọi service và bị Gateway chặn khi gọi từ ngoài: `POST /api/processing`, `POST /api/payments`, `POST /api/payments/transfer-info`, `POST /api/notifications/order-status`.
Khi một service gọi service khác, các header này được chuyển tiếp tự động (`FeignSupportConfig`).

## 6. Giới hạn (cố ý giữ đơn giản)
- Mỗi service một file SQLite (Database per Service). SQLite hợp cho demo một máy, không cần cài đặt; khi triển khai thật
  nên dùng CSDL máy chủ riêng cho từng service (PostgreSQL/MySQL) – chỉ phải viết lại các lớp trong `repository`.
- Mã (DH001, KH001...) do bộ đếm trong từng tiến trình cấp, tiếp tục từ mã lớn nhất đã lưu khi khởi động. Vì vậy **không chạy
  hai bản cùng một service** trên cùng dữ liệu (hai bộ đếm riêng có thể cấp trùng mã); thực tế dùng sequence của CSDL hoặc UUID.
- Không có khóa ngoại giữa CSDL của các service khác nhau. Nếu xóa riêng một file `.db` (ví dụ chỉ `order-service.db`), dữ liệu
  giữa các service sẽ lệch nhau → hãy dùng `reset-data.bat` để xóa đồng loạt.
- Xác thực bằng header (minh họa): gọi thẳng cổng 8081–8087 có thể tự khai vai trò. Thực tế nên dùng JWT kiểm tra tại Gateway và đặt service trong mạng nội bộ.
- Khi demo tắt một service, cần chờ khoảng 40–45 giây để Eureka gỡ service khỏi danh bạ.
- Giao tiếp đồng bộ bằng REST. Có thể mở rộng sang message broker (RabbitMQ/Kafka) cho thông báo.
