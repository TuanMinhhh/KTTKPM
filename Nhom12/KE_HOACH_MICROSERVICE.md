# KẾ HOẠCH THỰC HIỆN – HỆ THỐNG QUẢN LÝ DỊCH VỤ GIẶT ỦI (MICROSERVICES) – v3 (chốt)

> **Nguyên tắc chốt:** đơn giản, dễ tiếp cận cho sinh viên, **bám sát slide B1–B3** của thầy, xong trong **3 ngày**.
> Chỉ dùng những gì slide có: Microservices, **API Gateway**, **Service Discovery (Eureka)**, mỗi service một kho dữ liệu riêng,
> giao tiếp qua **REST API**, component diagram xuất phát từ UI, và 10 mẫu thiết kế GoF đã có.
> Bỏ khỏi v2 (quá sức sinh viên, ngoài slide): RabbitMQ, outbox, idempotency, DLQ, saga, Flyway, Testcontainers, JWT, Docker bắt buộc.

---

## 1. Quyết định kỹ thuật (góc nhìn senior)

| Hạng mục | Chọn | Vì sao chọn cách đơn giản này |
|---|---|---|
| Nền tảng | Java 17, Spring Boot 3.3.4, Spring Cloud 2023.0.3, Maven multi-module | Máy đã có sẵn; code cũ là Java |
| API Gateway | Spring Cloud Gateway (port 8080), phục vụ luôn giao diện web | Slide B1/B2: “API Gateway là điểm vào duy nhất” |
| Service Discovery | Eureka (port 8761) | Slide B1: Netflix dùng Zuul + Eureka |
| Giao tiếp | **Chỉ REST** (OpenFeign gọi qua tên service) | Slide B2: “giao tiếp qua API nhẹ”; dễ hiểu, dễ debug |
| Dữ liệu | **Mỗi service một CSDL SQLite riêng** (file `data/<service>.db`, Repository dùng JdbcTemplate) – *ban đầu in-memory, chuyển sang SQLite ngày 23/12* | Nguyên tắc Database per Service (slide B2); việc chuyển chỉ đổi lớp Repository, controller/service/domain giữ nguyên (DIP) |
| Phân quyền | Đăng nhập ở staff-service → UI gửi header `X-User-Id`, `X-User-Role`; mỗi service kiểm tra theo ma trận Bảng 2.5 | Giữ nguyên AccessPolicy cũ; ghi rõ hạn chế (thực tế dùng JWT) |
| Observer giữa service | processing-service giữ danh sách listener; listener gọi REST sang notification-service; lỗi bị bắt lại | Giữ đúng mẫu Observer GoF đã học, vẫn cô lập lỗi |
| Giao diện | 1 trang HTML/JS thuần, nhiều tab | Component diagram bắt đầu từ UI |
| Chạy | `build.bat` + `start-all.bat` (mỗi service một cửa sổ) | Không bắt buộc Docker; ít rủi ro khi demo |
| Sơ đồ | PlantUML | Sơ đồ dạng text, khớp code |

## 2. Các service

| Service | Port | Module cũ | Dữ liệu riêng | Mẫu thiết kế | Gọi tới |
|---|---|---|---|---|---|
| discovery-server | 8761 | – | – | (Service Discovery) | – |
| api-gateway | 8080 | Presentation | – | (API Gateway) | tất cả |
| staff-service | 8081 | M08 | nhân viên | – | – |
| branch-service | 8082 | M09 | chi nhánh, vật tư, tồn kho | Singleton (ngưỡng tồn kho) | – |
| catalog-service | 8083 | M01 | dịch vụ, gói | Composite, Strategy, Prototype | – |
| order-service | 8084 | M02, M03, M10 + Facade | khách hàng, đơn hàng | Builder, Facade | catalog, branch, processing, payment |
| processing-service | 8085 | M04, M05 | hồ sơ xử lý, giao nhận | State, Observer, Adapter (GPS) | staff, notification |
| payment-service | 8086 | M06 | thanh toán | Factory Method, Adapter (ngân hàng) | – |
| notification-service | 8087 | M07 | thông báo | Adapter (SMS), Singleton (SystemConfig) | – |

**Lý do gộp (đưa vào Ch2):** khách hàng chỉ phục vụ tạo đơn → chung order-service; giao nhận là một phần vòng đời xử lý đơn → chung processing-service;
báo cáo chỉ đọc đơn + thanh toán → đặt ở order-service. Phụ thuộc giữa các service **không có vòng**.

**Luồng chính (Facade ở order-service điều phối):**
- Tạo đơn: UI → Gateway → order-service → catalog (lấy giá, QĐ06) + branch (chi nhánh hoạt động, QĐ04) → lưu đơn → processing-service khởi tạo hồ sơ (+ giao nhận nếu giao tận nhà) → Observer → notification-service gửi SMS.
- Chuyển trạng thái: UI → Gateway → processing-service (State) → Observer → notification-service.
- Thanh toán: UI → Gateway → order-service (Facade lấy tổng tiền) → payment-service (Factory Method + Adapter).
- Chi tiết đơn / báo cáo: order-service gộp dữ liệu từ processing + payment.

## 3. Lịch 3 ngày

### Ngày 1 – Code chạy được
- [ ] Parent pom, `laundry-common` (ngoại lệ, phân quyền, xử lý lỗi, chuyển header khi gọi Feign)
- [ ] discovery-server, api-gateway
- [ ] 7 service: chuyển code mẫu cũ + REST API + dữ liệu mẫu (DemoData cũ)
- [ ] Unit test TC01–TC30 trong từng service
- [ ] Script build/chạy; kiểm tra luồng end-to-end qua Gateway

### Ngày 2 – Giao diện, kiểm thử, sơ đồ
- [ ] Giao diện web (đăng nhập, dịch vụ, khách hàng, tạo đơn, xử lý, giao nhận, thanh toán, thông báo, kho, báo cáo)
- [ ] Kiểm thử kiến trúc TC31–TC35 + chụp ảnh màn hình
- [ ] Sơ đồ PlantUML: kiến trúc tổng thể, component (từ UI), deployment, sequence ×4, class theo service, state
- [ ] README + docs hướng dẫn cho thành viên

### Ngày 3 – Báo cáo, slide
- [ ] Báo cáo Word: sửa Mở đầu, Ch1; **viết lại Ch2**; cập nhật Ch3, Ch4, **Ch5**; Kết luận
- [ ] Slide bảo vệ + kịch bản demo
- [ ] Tài liệu cho từng thành viên (service của mình, mẫu thiết kế, câu hỏi hay gặp)
- [ ] Đóng gói nộp

## 4. Kiểm thử
- TC01–TC30: giữ nguyên mã và kết quả mong đợi của báo cáo 04/12, chuyển vào service tương ứng (JUnit 5).
- TC mới cho kiến trúc:

| Mã | Nội dung | Mong đợi |
|---|---|---|
| TC31 | Mọi service đăng ký Eureka; gọi qua Gateway | Eureka thấy 8 service; API trả đúng qua cổng 8080 |
| TC32 | Tắt notification-service rồi chuyển trạng thái đơn | Đơn vẫn chuyển trạng thái (cô lập lỗi) |
| TC33 | Tắt catalog-service rồi tạo đơn | Báo lỗi 503 rõ ràng; order-service không sập |
| TC34 | Đổi giá ở catalog sau khi tạo đơn | Đơn cũ giữ giá (QĐ06 giữa 2 service) |
| TC35 | NV xử lý gọi API tạo đơn qua Gateway | 403 |

## 5. Báo cáo (theo khung của thầy)
- **Mở đầu:** mục tiêu microservices; bảng phân công hình thức (mục 6).
- **Ch1:** giữ; bổ sung NFR: triển khai/mở rộng độc lập, lỗi một service không làm sập hệ thống.
- **Ch2 (viết lại):** so sánh 4 kiến trúc → chọn Microservices; kiến trúc tổng thể (Gateway, Eureka, 7 service); bảng ánh xạ M01–M10 → service + lý do gộp; giao tiếp REST và sơ đồ phụ thuộc; dữ liệu riêng từng service (QĐ06, QĐ07); phân quyền; kiến trúc phân tầng bên trong mỗi service; component diagram từ UI; deployment; đối chiếu NFR.
- **Ch3:** giữ use case, activity, đặc tả UC; vẽ lại sequence qua Gateway/service; class diagram theo service; state.
- **Ch4:** 10 mẫu GoF (giữ nội dung, đổi vị trí lớp sang service) + mục ngắn về API Gateway, Service Discovery, Database per Service.
- **Ch5:** công nghệ, cấu trúc mã, danh sách API, cách chạy, TC01–TC35, demo + ảnh, đánh giá, hạn chế & hướng phát triển (CSDL thật, JWT, message broker, Docker).

## 6. Phân công hình thức
| Thành viên | Service | Mẫu thiết kế | Chương |
|---|---|---|---|
| Phạm Tuấn Minh (TN) | api-gateway, discovery-server, catalog-service | Composite, Strategy, Prototype | Mở đầu, Ch2, Ch4 (tổng hợp), Kết luận |
| Cao Đức Anh | order-service, branch-service | Builder, Facade | Ch1 |
| Phạm Anh Tú | processing-service, notification-service | State, Observer | Ch3 |
| Dương Tất Trường | payment-service, staff-service | Factory Method, Adapter, Singleton | Ch5, Phụ lục |

## 7. Cấu trúc thư mục Nhom12
```
Nhom12/
├─ KE_HOACH_MICROSERVICE.md
├─ source-code/laundry-microservices/   (code)
├─ diagrams/                            (puml + png)
├─ docs/                                (hướng dẫn, tài liệu cho thành viên)
├─ report/  slides/  screenshots/
└─ tham-khao/                           (báo cáo 04/12 + code cũ)
```
