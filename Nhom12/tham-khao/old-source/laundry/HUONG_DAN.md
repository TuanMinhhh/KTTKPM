# Hệ thống quản lý dịch vụ giặt ủi — Mã nguồn và hướng dẫn thực hiện

Bài tập lớn môn Kiến trúc và thiết kế phần mềm. Mã nguồn cài đặt đúng kiến trúc phân tầng kết hợp
chia module ở Chương 2 của báo cáo, và áp dụng 10 mẫu thiết kế của Bảng 2.8.

## 1. Yêu cầu

- **JDK 17 trở lên** (đã kiểm thử trên JDK 21). Kiểm tra bằng `java -version` và `javac -version`.
- Không cần Maven, Gradle hay thư viện ngoài. Dữ liệu lưu trong bộ nhớ nên không cần cài cơ sở dữ liệu.

## 2. Các bước thực hiện

**Bước 1. Giải nén** file zip. Thư mục gốc chứa `src/`, `build.sh`, `run.sh`, `test.sh` (và bản `.bat` cho Windows).

**Bước 2. Biên dịch**
- Linux/macOS: `./build.sh` (nếu báo thiếu quyền chạy: `chmod +x *.sh`)
- Windows: `build.bat`

Kết quả mong đợi: dòng `Biên dịch thành công.`

**Bước 3. Chạy demo**
- Linux/macOS: `./run.sh`
- Windows: `run.bat` (script đã dùng `chcp 65001` để hiển thị tiếng Việt; nếu vẫn lỗi font, đổi font console sang Consolas)

Demo chạy 9 bước: dịch vụ và tính giá, tạo đơn tại cửa hàng, giá được chụp tại thời điểm tạo đơn,
xử lý đơn và tin nhắn tự động, thanh toán độc lập với xử lý, lấy đồ tận nơi với GPS mô phỏng,
phân quyền, kho vật tư, báo cáo. Kết quả mẫu nằm ở `docs/demo_output.txt`.

**Bước 4. Chạy kiểm thử**
- Linux/macOS: `./test.sh`    Windows: `test.bat`

Mỗi dòng là một ca kiểm thử theo dạng `Mã | Nhóm | Mô tả | Kết quả mong đợi | PASS/FAIL`.
Dòng cuối cho tổng số ca đạt (mong đợi `30/30`). Kết quả mẫu nằm ở `docs/test_results.txt`.

**Bước 5. Mở bằng IDE (tuỳ chọn)**: IntelliJ IDEA hoặc VS Code mở thư mục gốc, đánh dấu `src/main/java`
là Sources Root và `src/test/java` là Test Sources Root. Chạy `com.laundry.Main` để xem demo,
`com.laundry.TestRunner` để chạy kiểm thử.

**Bước 6. Đọc mã theo thứ tự gợi ý**: `Application` (lắp ráp) → `DemoScenario` (kịch bản) →
từng module trong `business/` → `data/` và `integration/` → `TestRunner`.

## 3. Cấu trúc thư mục

| Tầng (Chương 2) | Gói | Nội dung |
|---|---|---|
| Trình bày | `presentation` | `ConsoleView`, `OrderController`, `ReportController`, `DemoScenario` |
| Nghiệp vụ | `business.<module>` | 10 module M01–M10 và `business.facade` |
| Truy cập dữ liệu | `data` | Các `InMemory...Repository` cài đặt giao diện Repository do tầng nghiệp vụ định nghĩa |
| Tích hợp | `integration` | Hệ thống ngoài mô phỏng và các Adapter, nguồn GPS giả lập |
| Dùng chung | `common` | `SystemConfig` (Singleton), `IdGenerator`, `Money`, các lớp ngoại lệ |
| Lắp ráp | `Application`, `DemoData`, `Main` | Tạo đối tượng, dữ liệu mẫu, điểm chạy |

Ánh xạ module: M01 `catalog`, M02 `customer`, M03 `order`, M04 `processing`, M05 `delivery`,
M06 `payment`, M07 `notification`, M08 `staff`, M09 `branch` (chi nhánh và kho), M10 `report`.

## 4. Vị trí các mẫu thiết kế (để trình bày phần của mình)

| Mẫu | Thành viên | Lớp / tệp chính |
|---|---|---|
| Composite | Minh | `catalog/ServiceComponent`, `BasicService`, `ServicePackage` |
| Strategy | Minh | `catalog/PricingStrategy`, `PerKgPricing`, `PerItemPricing` |
| Prototype | Minh | `catalog/Prototype`, `ServicePackage.copy()`, `CatalogService.copyPackage` |
| Builder | Anh | `order/OrderBuilder` |
| State | Tú | `processing/OrderState`, `OrderStates`, `OrderProcessing` |
| Observer | Tú | `processing/OrderStatusPublisher`, `OrderStatusListener`; `notification/NotificationService` |
| Factory Method | Trường | `payment/PaymentCreator`, `PaymentCreators`, `PaymentProcessor` |
| Adapter | Trường | `integration/PaymentGatewayAdapter`, `SmsSenderAdapter` |
| Singleton | Trường | `common/SystemConfig` |
| Facade | Trường | `facade/OrderProcessFacade` |

## 5. Ghi chú thiết kế

- Quy tắc nghiệp vụ: QĐ01–QĐ03 ở `OrderBuilder` và `DeliveryService`; QĐ04 ở `OrderService` và `ReportService`;
  QĐ05 ở `InventoryService`; QĐ06 ở `OrderBuilder.addLine` (chụp đơn giá); QĐ07 ở việc tách `ProcessingService` và `PaymentService`.
- Phân quyền cài đặt đúng Bảng 2.5 tại `staff/AccessPolicy`.
- Nguyên lý đảo ngược phụ thuộc: các giao diện Repository, `PaymentGateway`, `SmsSender`, `GpsProvider`
  nằm ở tầng nghiệp vụ; tầng dữ liệu và tầng tích hợp cài đặt chúng. Muốn chuyển sang cơ sở dữ liệu thật
  (ví dụ Spring Data JPA) chỉ cần viết lớp Repository mới và thay ở `Application`.

## 6. Giới hạn của bản demo

Giao diện là console, dữ liệu lưu trong bộ nhớ (mất khi tắt chương trình), cổng thanh toán, SMS và GPS đều là mô phỏng.
Các giới hạn này được nêu trong Chương 5 của báo cáo.

## 7. Windows 11: cài JDK và xử lý lỗi thường gặp

**Cài JDK (chọn một cách):**
- Cách nhanh: mở Windows Terminal (hoặc PowerShell) và chạy `winget install EclipseAdoptium.Temurin.21.JDK`.
- Cách thủ công: tải bộ cài JDK 21 (hoặc 17) từ trang adoptium.net, cài đặt, chọn tuỳ chọn thêm vào PATH.
- Sau khi cài, **đóng và mở lại** cửa sổ terminal, rồi kiểm tra: `java -version` và `javac -version` (phải hiện số phiên bản 17 trở lên).

**Chạy chương trình:** giải nén zip, mở Terminal tại thư mục `laundry` (chuột phải vào thư mục, chọn "Open in Terminal"), rồi chạy lần lượt `build.bat`, `run.bat`, `test.bat`. Dùng được cả khi đường dẫn có dấu cách hoặc chữ có dấu.

| Lỗi thường gặp | Nguyên nhân | Cách xử lý |
|---|---|---|
| `'javac' is not recognized` | Chưa cài JDK hoặc chưa có trong PATH, hoặc chưa mở lại terminal | Cài JDK, đóng và mở lại terminal, kiểm tra `javac -version` |
| `error: release version 17 not supported` | JDK cũ hơn 17 | Cài JDK 17 trở lên |
| Chữ tiếng Việt hiển thị ?? hoặc ô vuông | Console dùng bảng mã cũ hoặc font không hỗ trợ | Dùng Windows Terminal; `run.bat` đã đặt `chcp 65001`; đổi font sang Consolas hoặc Cascadia Mono |
| `.bat` chạy rồi đóng ngay | Nhấp đúp để mở | Mở bằng terminal để đọc được kết quả |
| `Could not find or load main class` | Chưa chạy `build.bat` hoặc build lỗi | Chạy lại `build.bat`, đọc thông báo lỗi phía trên |
| Windows SmartScreen chặn `.bat` | Tệp tải từ Internet | Chuột phải vào zip, Properties, chọn Unblock trước khi giải nén |
