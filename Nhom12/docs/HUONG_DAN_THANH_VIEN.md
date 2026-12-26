# Hướng dẫn cho từng thành viên – chuẩn bị bảo vệ

> **Đọc thế nào?** Ai cũng đọc **Phần chung** (15 phút), sau đó đọc kỹ **phần của mình**.
> Muốn hiểu sâu hơn, mở bộ tài liệu HTML trong thư mục `docs/ban-do-doc-code/` (nháy đúp `index.html`). Ở đó có ví dụ đời thường, từ điển thuật ngữ và code thật có chú thích từng dòng.
>
> **Chưa học kỹ môn này?** Đọc trang **2. Kiến thức nền** (`kien-thuc-nen.html`, khoảng 45 phút) trước. Trang này giải thích từ đầu: phần mềm web hoạt động thế nào, kiến trúc phần mềm và microservice là gì, hướng đối tượng, mẫu thiết kế, nguyên lý SOLID, cách đọc từng loại sơ đồ UML trong báo cáo, kiểm thử, xác thực và phân quyền. Cuối trang có 10 câu tự kiểm tra kèm đáp án.
>
> **Muốn thấy toàn cảnh hệ thống?** Đọc trang **3. Kiến trúc hệ thống** (`kien-truc.html`, khoảng 30 phút): 9 thành phần và nhiệm vụ, Gateway chuyển yêu cầu ra sao, các service gọi nhau thế nào, dữ liệu nằm ở đâu, ma trận phân quyền, chuyện gì xảy ra khi một service bị tắt, kèm 4 sơ đồ (bấm vào hình để phóng to).
>
> **Khi bảo vệ**, mỗi người trình bày phần của mình theo 5 bước: **yêu cầu** (làm gì) → **sơ đồ** (hình trong báo cáo) → **code** (mở file) → **test** (chứng minh chạy đúng) → **demo** (thao tác trên giao diện).

---

## Phần chung – ai cũng phải nắm

### 1. Hệ thống trong 1 phút

**Phần mềm làm gì?** Quản lý chuỗi cửa hàng giặt ủi nhiều chi nhánh: lập đơn, theo dõi giặt/ủi, giao tận nhà, thu tiền, nhắn SMS cho khách, quản lý bảng giá, kho và báo cáo.

**Được xây thế nào?** Hãy hình dung một cửa hàng lớn chia thành **7 phòng**, mỗi phòng một việc và giữ sổ sách riêng. Khách luôn đi qua **quầy lễ tân**. Các phòng gọi điện cho nhau và tra số trong **danh bạ**. Phần mềm làm y như vậy:

| Trong cửa hàng | Trong phần mềm | Tên gọi kỹ thuật |
|---|---|---|
| 7 phòng, mỗi phòng một việc | 7 chương trình nhỏ chạy riêng | **Microservices** (mỗi chương trình là một *service*) |
| Mỗi phòng có sổ sách riêng | Mỗi service tự giữ dữ liệu, muốn biết thì phải hỏi | **Database per Service** |
| Quầy lễ tân chuyển khách đến đúng phòng | Một chương trình đứng trước, nhận mọi yêu cầu rồi chuyển cho service đúng (cổng 8080) | **API Gateway** |
| Danh bạ nội bộ | Service khởi động thì tự ghi tên, địa chỉ vào danh bạ (cổng 8761) | **Service Discovery** (phần mềm **Eureka**) |
| Gọi điện nội bộ | Service gọi nhau qua mạng bằng HTTP | **REST**, dùng thư viện **OpenFeign** |

Mỗi service lưu dữ liệu vào **một file cơ sở dữ liệu SQLite riêng** (thư mục `data/`, ví dụ `data/order-service.db`). Tắt rồi bật lại, dữ liệu vẫn còn. Lần chạy đầu tiên mỗi service tự tạo file và nạp dữ liệu mẫu.

**Ai phụ trách phần nào:**

| Service (phòng) | Làm gì | Cổng | Module trong báo cáo | Người phụ trách |
|---|---|---|---|---|
| api-gateway, discovery-server | Quầy lễ tân, danh bạ | 8080, 8761 | – | Minh |
| catalog-service | Bảng giá, gói dịch vụ | 8083 | M01 | Minh |
| order-service | Khách hàng, đơn hàng, báo cáo | 8084 | M02, M03, M10 | Đức Anh |
| branch-service | Chi nhánh, kho vật tư | 8082 | M09 | Đức Anh |
| processing-service | Giặt/ủi, giao tận nhà | 8085 | M04, M05 | Anh Tú |
| notification-service | Nhắn tin SMS | 8087 | M07 | Anh Tú |
| payment-service | Thu tiền | 8086 | M06 | Tất Trường |
| staff-service | Nhân viên, đăng nhập | 8081 | M08 | Tất Trường |

### 2. Vì sao chọn Microservices? (câu hỏi gần như chắc chắn bị hỏi)

1. **Nghiệp vụ tách bạch sẵn**: bảng giá, đơn hàng, giặt, thu tiền… mỗi phần một việc, chỉ nối với nhau qua mã đơn.
2. **Một phần hỏng, phần khác vẫn chạy** (*cô lập lỗi*): tắt notification-service thì đơn vẫn chuyển trạng thái được (TC32).
3. **Sửa phần nào, chạy lại phần đó** (*triển khai độc lập*): sửa thanh toán chỉ cần build lại payment-service.
4. **Hai quy định khó trở nên tự nhiên**:
   - **QĐ06** (giá trên đơn không đổi khi bảng giá đổi): order-service chép giá từ catalog vào đơn ngay lúc lập đơn.
   - **QĐ07** (trạng thái giặt và trạng thái thanh toán độc lập): hai thứ này nằm ở hai service khác nhau nên không thể dính vào nhau.
5. **4 người làm song song**, mỗi người một nhóm service.

**Cái giá phải trả** (nên tự nói ra trước khi thầy hỏi): phức tạp hơn một chương trình to duy nhất (*monolith*); gọi nhau qua mạng thì có thể lỗi; dữ liệu nằm rải rác. Cách nhóm giữ cho đơn giản:
- chỉ dùng REST, không dùng hàng đợi tin nhắn (message broker);
- service tắt thì báo lỗi 503 rõ ràng;
- bước sau lỗi thì hủy bước trước (*bù trừ* – dạng đơn giản của mẫu Saga).

**Nếu thầy hỏi "Tiệm giặt nhỏ có cần microservices không?"**: Thật ra một chương trình chia tầng là đủ. Nhóm chọn microservices có chủ đích, vì ba lý do: định hướng nhiều chi nhánh, cần nối với dịch vụ bên ngoài (ngân hàng, SMS) vốn dễ lỗi, và mục tiêu của học phần.

### 3. Chạy demo

Máy cần có **JDK 17** và **Maven**; muốn chạy test cả hệ thống (`run-e2e.bat`) thì cần thêm **Python**.

1. Nháy đúp `build.bat` (chỉ cần lần đầu, phải thấy chữ **BUILD SUCCESS**), rồi nháy đúp `start-all.bat`. Sẽ mở 9 cửa sổ đen; đợi khoảng 60 giây.
2. Mở http://localhost:8761: thấy **8 ứng dụng** đã đăng ký (7 service + Gateway) là sẵn sàng. Sau đó mở http://localhost:8080.
3. Đăng nhập nhanh bằng các nút (mật khẩu đều là `123456`). Tên nút và tên vai trò trong tài liệu ứng với nhau như sau:

   | Nút trên màn hình | Vai trò trong báo cáo |
   |---|---|
   | Lễ tân | Nhân viên tiếp nhận |
   | Xử lý | Nhân viên xử lý (giặt, ủi) |
   | Giao nhận | Nhân viên giao nhận |
   | Kho | Nhân viên kho |
   | Quản trị | Quản trị viên |

4. **Lần chạy đầu tiên chưa có đơn nào** (chỉ có khách hàng mẫu). Trước khi demo, đăng nhập Lễ tân và tạo sẵn 3 đơn. Đơn được lưu vào CSDL nên có thể tạo từ hôm trước, hôm demo bật lên vẫn còn:
   - một đơn giặt 5 kg + ủi 3 món (161.000 đ);
   - một đơn **chỉ giặt**, không ủi (để thấy bước ủi bị bỏ qua);
   - một đơn **giao tận nhà**, nhập địa chỉ giao (để demo giao hàng).
5. Demo cô lập lỗi: đóng cửa sổ của notification-service hoặc catalog-service, **chờ khoảng 45 giây** rồi mới thao tác. Lúc nhóm chạy thử, danh bạ Eureka mất khoảng 40–44 giây mới gạch tên service đã tắt.
6. Muốn **xóa sạch, quay về dữ liệu mẫu**: chạy `stop-all.bat`, rồi `reset-data.bat` (xóa thư mục `data/`), rồi `start-all.bat`. Muốn chứng minh dữ liệu được lưu thật: `stop-all.bat` rồi `start-all.bat` – các đơn vẫn còn, đơn mới được cấp mã tiếp theo (không trùng).
7. `run-e2e.bat` tự tạo thêm đơn (và các đơn này được lưu lại), nên chạy nó **sau** khi demo trên giao diện, hoặc chạy xong thì `reset-data.bat`.
8. Slide: `slides/Slide_Nhom13_Microservices.pptx` (mỗi slide có ghi chú thuyết trình).
9. Báo cáo: `report/BaoCao_Nhom13_Microservices.pdf` (bản nộp, 27 trang). Bản đầy đủ, chi tiết hơn nằm ở `report/ban-day-du/` để tra cứu khi bị hỏi sâu.

**Hình và mục trong báo cáo mỗi người cần trình bày** (bước "sơ đồ" khi bảo vệ):

| Người | Chương 2–3 (sơ đồ) | Chương 4 (mẫu thiết kế) |
|---|---|---|
| Minh | Hình 2.1 kiến trúc tổng thể, Hình 2.2 quan hệ gọi, Hình 2.3 thành phần, Hình 2.4 triển khai, Bảng 2.3 mẫu kiến trúc, Hình 3.7 lớp catalog | 4.2.4 Prototype, 4.3.2 Composite, 4.4.1 Strategy |
| Đức Anh | Hình 3.1, 3.2 use case, Bảng 3.1 đặc tả UC03, Hình 3.3 activity, Hình 3.4 tuần tự tạo đơn, Hình 3.8 lớp order | 4.2.3 Builder, 4.3.3 Facade, 4.5 phối hợp các mẫu |
| Anh Tú | Hình 3.5 tuần tự cập nhật trạng thái, Hình 3.9 lớp processing, Hình 3.11 state | 4.4.2 State, 4.4.3 Observer |
| Tất Trường | Bảng 2.5 ma trận phân quyền, Hình 3.6 tuần tự thanh toán, Hình 3.10 lớp payment + notification, Chương 5 (Bảng 5.3–5.5) | 4.2.1 Singleton, 4.2.2 Factory Method, 4.3.1 Adapter |

### 4. Câu hỏi chung hay gặp

- **API Gateway để làm gì?**
  Là cổng vào duy nhất. Giao diện chỉ cần biết một địa chỉ thay vì 7. Gateway chuyển yêu cầu đến đúng service, chia đều yêu cầu nếu một service chạy nhiều bản (*cân bằng tải*), và báo lỗi theo một kiểu thống nhất.

- **Eureka để làm gì?**
  Là danh bạ. Service khởi động thì tự ghi tên và địa chỉ, rồi cứ 5 giây báo "tôi còn chạy" một lần. Ai cần gọi thì tra theo tên. Nhờ vậy service đổi cổng hay đổi máy cũng không phải sửa code.

- **Database per Service là gì? Sao không dùng chung một cơ sở dữ liệu?**
  Nếu dùng chung, các service phụ thuộc nhau qua cấu trúc bảng: sửa bảng của service này có thể làm hỏng service kia. Ở đây mỗi service có **file SQLite riêng** (`data/<tên service>.db`) và chỉ lớp *repository* của chính nó mở file đó; cần dữ liệu của service khác thì gọi API của nó. Giữa các file không có khóa ngoại: đơn hàng chỉ ghi mã chi nhánh `CN001`, không "nối bảng" sang CSDL của branch-service.

- **Dữ liệu lưu ở đâu? Sao chọn SQLite?**
  Mỗi service một file SQLite. SQLite là cơ sở dữ liệu nằm gọn trong một file, không phải cài máy chủ CSDL, nên `start-all.bat` vẫn chạy được ngay trên máy bất kỳ – hợp với demo. Mỗi lớp Repository tự tạo bảng của mình khi service khởi động (`CREATE TABLE IF NOT EXISTS`) và đọc/ghi bằng câu SQL qua `JdbcTemplate` của Spring. Phần `controller`, `service`, `domain` không đổi gì khi chuyển từ lưu trong bộ nhớ sang SQLite – đúng như *nguyên lý DIP*: phụ thuộc vào giao diện, không phụ thuộc vào cách làm cụ thể. Ví dụ rõ nhất: `StaffService` chỉ biết interface `EmployeeRepository`; lớp cài đặt đổi từ `InMemoryEmployeeRepository` sang `SqliteEmployeeRepository` mà `StaffService` không phải sửa dòng nào. Khi triển khai thật sẽ dùng PostgreSQL/MySQL riêng cho từng service – lại chỉ phải viết lại Repository.

- **Phân quyền làm thế nào?**
  Đăng nhập ở staff-service. Sau đó giao diện gửi kèm mỗi yêu cầu một "thẻ nhân viên" (header `X-User-Id`, `X-User-Role`). Các API được chia thành 3 loại:
  1. **API cho người dùng**: mỗi service tự kiểm tra theo ma trận quyền ở Bảng 2.5. Muốn ghi phải có quyền thao tác (●), muốn đọc phải có quyền xem (○). Ngoại lệ: chuyển bước xử lý đơn chỉ cần ○ ở M04, nhưng phải đúng vai trò của bước (NV xử lý giặt/ủi; NV giao được phân công giao tận nhà; lễ tân hoàn tất đơn khách tự lấy), sai vai trò trả 403. Hai thao tác siết thêm theo vai trò: phân công giao hàng chỉ lễ tân và quản trị viên làm được; thêm/khóa chi nhánh chỉ quản trị viên (NV kho vẫn lập phiếu kho bình thường). Chưa đăng nhập trả **401**, thiếu quyền trả **403**.
  2. **API tra cứu dùng chung** (danh mục dịch vụ, chi nhánh, danh sách nhân viên): ai cũng xem được.
  3. **API nội bộ** (`POST /api/processing`, `POST /api/payments`, `POST /api/payments/transfer-info`, `POST /api/notifications/order-status`): chỉ dành cho service gọi service. Gọi từ bên ngoài qua Gateway sẽ bị chặn (`InternalApiFilter`).

  Khi service gọi service, thẻ nhân viên được tự động chuyển theo (`FeignSupportConfig`).
  **Hạn chế** (đã ghi trong báo cáo): ai gọi thẳng vào cổng 8081–8087 thì có thể tự khai vai trò. Thực tế sẽ dùng mã đăng nhập có chữ ký (JWT) kiểm tra ở Gateway, và để các service trong mạng nội bộ.

- **Bên trong mỗi service tổ chức ra sao?**
  Chia tầng: `controller` (nhận yêu cầu) → `service` (quyết định, kiểm tra quy định) → `domain` (khái niệm nghiệp vụ, mẫu thiết kế) → `repository` (cất dữ liệu). Ngoài ra có `client` (gọi service khác) và `integration` (hệ thống bên ngoài).
  Câu chốt: *"Microservices ở mức hệ thống, chia tầng ở mức từng service."*

- **Thư viện dùng chung `laundry-common` có làm các service hết độc lập không?**
  Không. Nó chỉ chứa phần hạ tầng (báo lỗi, phân quyền, cấu hình), không chứa nghiệp vụ của service nào.
  Đánh đổi (nên tự nói ra): ma trận quyền nằm trong thư viện này, nên khi đổi quyền phải build lại các service. Hệ thống lớn sẽ tách phần phân quyền ra một service riêng hoặc kiểm tra ở Gateway.

---

## Phạm Tuấn Minh – API Gateway, Eureka, catalog-service

**Phần của bạn:** quầy lễ tân (Gateway), danh bạ (Eureka) và phòng bảng giá (catalog-service).

**Mẫu thiết kế:** 3 mẫu GoF và 3 mẫu kiến trúc (mẫu kiến trúc thứ 4 là Saga do Đức Anh trình bày).

| Mẫu | Hiểu nôm na | Trong project |
|---|---|---|
| **Composite** | Thư mục chứa file và chứa cả thư mục con | Gói combo chứa dịch vụ đơn và gói con |
| **Strategy** | Nhiều cách làm cùng một việc, chọn cách phù hợp | Tính tiền theo kg hoặc theo món |
| **Prototype** | Photo bản mẫu rồi sửa, khỏi làm lại từ đầu | Nhân bản một gói dịch vụ |
| API Gateway, Service Discovery | Quầy lễ tân, danh bạ | `api-gateway`, `discovery-server` |
| Database per Service | Mỗi phòng giữ sổ sách riêng | Mỗi service một file SQLite riêng, chỉ repository của nó được mở |

**File cần mở khi trình bày** (theo thứ tự):
1. `api-gateway/src/main/resources/application.yml` – bảng chỉ đường. `lb://catalog-service` nghĩa là "tra Eureka xem catalog-service ở đâu rồi chuyển tới".
2. `discovery-server/.../DiscoveryServerApplication.java` – chỉ cần nhãn `@EnableEurekaServer` là thành danh bạ.
3. `catalog-service/.../domain/ServiceComponent.java` (hợp đồng chung), `BasicService.java` (dịch vụ đơn), `ServicePackage.java` (gói; hàm `copy()` là Prototype).
4. `catalog-service/.../domain/PricingStrategy.java`, `PerKgPricing.java`, `PerItemPricing.java`, `PricingStrategies.java` – các cách tính tiền.
5. Test: `CatalogServiceTest` – TC02–TC06, TC26 (phần catalog), và kiểm tra số lượng không hợp lệ.

**Demo phần mình:**
1. Mở Eureka (http://localhost:8761), chỉ ra 8 ứng dụng đã đăng ký.
2. Đăng nhập Quản trị → tab "Dịch vụ & giá": gói Combo hiện các thành phần bên trong.
3. Bấm "Nhân bản" gói, đặt giảm 15% → bản sao giá 45.050 đ, gói gốc vẫn 47.700 đ.
4. Bấm "Đổi giá" dịch vụ Giặt thường → đơn đã lập trước đó (đơn 161.000 đ tạo lúc chuẩn bị) không đổi giá (QĐ06).

**Câu hỏi dự kiến:**
1. *Composite giải quyết gì?* – Gói và dịch vụ đơn cùng thực hiện một giao diện `ServiceComponent`. Vì vậy nơi báo giá (`CatalogService.quote()`) và nơi tính tiền (`priceFor()`) xử lý gói hay dịch vụ đơn đều như nhau, không cần if/else. order-service chỉ gọi API báo giá và không cần biết đó là gói hay dịch vụ đơn. Gói còn có thể chứa gói con.
2. *Vì sao không cho trộn dịch vụ tính theo kg với dịch vụ tính theo món trong một gói?* – Hàm `add()` kiểm tra các thành phần phải cùng đơn vị tính, vì một gói chỉ có một đơn giá (TC03).
3. *Prototype sao chép sâu hay nông?* – Kết hợp: gói con được sao chép tiếp (sâu), còn dịch vụ đơn thì bản sao dùng chung với gói gốc. Nhờ vậy đổi giá một dịch vụ thì cả gói gốc lẫn bản sao cùng đổi, đúng ý "giá gói tính từ giá các thành phần". *Lưu ý:* chú thích trong code `ServicePackage.java` ghi "nhân bản sâu (gói con được nhân bản, dịch vụ đơn dùng chung)" – nghĩa là sâu theo cấu trúc gói; nếu thầy hỏi thì giải thích như trên.
4. *Strategy khác viết if/else thế nào?* – Mỗi cách tính nằm trong một lớp riêng và tự kiểm tra điều kiện của mình (ví dụ theo món thì phải là số nguyên). Nơi tính tiền (`priceFor()`) chỉ gọi `calculate()` và không phải sửa. Muốn thêm cách tính mới (ví dụ theo m² cho chăn) thì cần: 1 lớp chiến lược mới + 1 giá trị mới trong `PricingUnit` + 1 dòng chọn trong `PricingStrategies.forUnit()`. Phần tính tiền không đổi – gần với *nguyên lý Open/Closed* (mở để mở rộng, hạn chế sửa code cũ).
5. *Gateway biết service ở đâu bằng cách nào?* – Thấy `lb://catalog-service` thì hỏi Eureka, rồi chọn một bản đang chạy.
6. *Nếu chạy 2 bản catalog-service?* – Cả hai đăng ký cùng một tên; Gateway và Feign tự chia đều yêu cầu cho hai bản. Hai bản trên cùng máy sẽ mở chung file `catalog-service.db`, nên đổi giá ở bản này thì bản kia thấy. **Nhưng** bộ đếm mã (DV001, DV002…) nằm trong từng tiến trình, nên hai bản cùng thêm dịch vụ có thể cấp trùng mã. Muốn chạy nhiều bản thật sự thì dùng CSDL máy chủ (PostgreSQL) và để CSDL sinh mã (sequence) hoặc dùng UUID.

---

## Cao Đức Anh – order-service, branch-service

**Phần của bạn:** phòng đơn hàng (khách hàng, đơn hàng, báo cáo) và phòng chi nhánh & kho.

**Mẫu thiết kế:**

| Mẫu | Hiểu nôm na | Trong project |
|---|---|---|
| **Builder** | Điền phiếu từng ô; lúc nộp mới kiểm tra cả phiếu rồi đóng dấu | Lập đơn hàng (`OrderBuilder`) |
| **Facade** | Một nhân viên lo hết thủ tục với các phòng, khách chỉ nói chuyện với một người | `OrderProcessFacade`: tạo đơn, thu tiền, xem chi tiết đơn |
| Bù trừ (Saga đơn giản) | Phòng sau từ chối thì xé phiếu vừa lập | Xưởng giặt lỗi thì hủy đơn vừa tạo |

**File cần mở khi trình bày:**
1. `order-service/.../domain/OrderBuilder.java` – `addLine()` gọi catalog lấy giá và **chép giá vào đơn** (QĐ06); `build()` kiểm tra QĐ01, QĐ02.
2. `order-service/.../service/OrderService.java` – `newOrder(actor)` kiểm tra quyền trước khi gọi catalog; `create()` kiểm tra chi nhánh còn hoạt động (QĐ04), qua hết mới cấp mã đơn.
3. `order-service/.../facade/OrderProcessFacade.java` – `receiveOrder()` (tạo đơn, có bù trừ), `pay()` (thu tiền), `summary()` (chi tiết đơn gộp từ nhiều service).
4. `order-service/.../client/*.java` – 4 "số điện thoại" (Feign client) để gọi catalog, branch, processing, payment.
5. `branch-service/.../service/InventoryService.java` – lập phiếu nhập/xuất kho (PN…/PX…, nhiều dòng, ghi trọn vẹn, không sửa/xóa, lưu tồn sau phiếu) theo từng chi nhánh (QĐ05), cảnh báo sắp hết.
6. Test: `OrderServiceTest` (TC07–TC11, TC26 phần đơn hàng, TC27, TC29, TC30, TC36, TC40, TC41, kiểm tra quyền xem). TC41 = lưu đơn vào file SQLite, "khởi động lại", đơn và giá đã chụp vẫn còn, mã đơn mới không trùng và `BranchServiceTest` (TC11, TC28, TC43, TC44).

**Demo phần mình:**
1. Đăng nhập Lễ tân, tạo đơn giặt 5 kg + ủi 3 món → tổng 161.000 đ. (Phần demo này bạn có thể làm luôn bước "tạo sẵn 3 đơn" ở Phần chung.)
2. Bấm vào đơn để xem chi tiết: Facade gộp thông tin đơn, trạng thái giặt và trạng thái thanh toán từ nhiều service.
3. Tạo đơn chọn "Giao tận nhà" nhưng bỏ trống địa chỉ giao → bị từ chối (QĐ02).
4. Đăng nhập Kho → tab Kho: lập phiếu nhập/xuất, xem lịch sử phiếu, thấy cảnh báo sắp hết; thử phiếu xuất có một dòng vượt tồn → cả phiếu bị từ chối.

**Câu hỏi dự kiến:**
1. *Builder giải quyết gì?* – Đơn có nhiều thông tin, nhiều thông tin không bắt buộc. Lập đơn từng bước, `build()` kiểm tra quy định một chỗ, nên đơn tạo ra luôn hợp lệ và không sửa được nữa (*bất biến*).
1b. *Builder này có đúng như sơ đồ GoF không (có Builder trừu tượng, nhiều ConcreteBuilder)?* – Đây là dạng Builder **gọi nối chuỗi** (fluent builder) hay dùng trong Java. Vì chỉ có một loại sản phẩm (`Order`) nên không cần Builder trừu tượng. `OrderController` đóng vai Director: nó quyết định gọi những bước nào theo dữ liệu người dùng gửi lên.
2. *QĐ06 cài đặt ở đâu?* – Trong `addLine()`: đơn giá và thành tiền từ catalog được chép vào dòng đơn (`OrderLine`) lưu ở order-service. Catalog đổi giá sau đó không ảnh hưởng đơn cũ (TC10, TC34).
3. *Facade khác Controller và khác API Gateway?* – Controller chỉ nhận yêu cầu HTTP. Facade điều phối nhiều service và xử lý lỗi tập trung một chỗ. Facade gần như không chứa quy định nghiệp vụ, chỉ kiểm tra đầu vào đơn giản (ví dụ hình thức thanh toán phải là tiền mặt hoặc chuyển khoản). Gateway là cổng vào **ở mức cả hệ thống** (chuyển yêu cầu), còn Facade là điểm vào **ở mức lớp** bên trong order-service.
4. *Nếu processing-service lỗi khi tạo đơn?* – Facade xóa đơn vừa lưu rồi báo lỗi 503, nên không còn đơn dở dang (TC36). Mã đơn đã cấp cho đơn bị hủy thì không dùng lại (đơn sau sẽ nhảy sang mã kế tiếp); còn đơn bị từ chối vì sai quy định (ví dụ chi nhánh ngừng hoạt động) thì chưa được cấp mã, nên không làm nhảy số. Đây là *giao dịch bù trừ* – dạng đơn giản của mẫu Saga. **Hạn chế:** nếu processing đã tạo hồ sơ nhưng trả lời chậm quá 5 giây (order-service coi là lỗi) thì bên processing có thể còn một hồ sơ thừa.
5. *Xem chi tiết đơn khi payment-service tắt?* – `summary()` vẫn trả thông tin đơn; phần thanh toán ghi "Không xác định (payment-service không phản hồi)". Nếu người xem không có quyền xem thanh toán thì ghi "Không có quyền xem".
6. *Báo cáo lấy dữ liệu từ đâu?* – Đơn hàng (của order-service) + tên chi nhánh (hỏi branch-service) + số tiền đã thu (hỏi payment-service).
7. *Lọc đơn theo trạng thái làm thế nào, khi trạng thái không nằm ở order-service?* – Gọi `GET /api/orders?customerId=…&status=…`. Hàm `search()` của Facade lọc theo khách hàng ngay trên dữ liệu đơn; muốn lọc theo trạng thái xử lý thì hỏi processing-service danh sách trạng thái rồi giữ lại các đơn khớp (TC40). Nếu processing-service tắt: không lọc theo trạng thái được (báo 503), nhưng xem danh sách và lọc theo khách hàng vẫn chạy. Demo: tab Đơn hàng, chọn ô "Lọc theo trạng thái xử lý".

---

## Phạm Anh Tú – processing-service, notification-service

**Phần của bạn:** xưởng giặt & giao nhận (processing-service) và phòng tin nhắn (notification-service).

**Mẫu thiết kế:**

| Mẫu | Hiểu nôm na | Trong project |
|---|---|---|
| **State** | Tấm thẻ treo trên túi đồ; mỗi thẻ ghi sẵn bước tiếp theo | Đã tiếp nhận → Đang giặt → [Đang ủi] → Sẵn sàng giao → [Đang giao] → Hoàn tất; mỗi trạng thái còn khai báo `performer()` – vai trò được chuyển bước |
| **Observer** | Bấm "đăng ký kênh": có video mới thì tự được báo | Đơn đổi trạng thái → tự gửi SMS |

**File cần mở khi trình bày:**
1. `processing-service/.../domain/OrderState.java`, `OrderStates.java` – mỗi trạng thái là một lớp; "Đang giặt" rẽ sang "Đang ủi" hoặc thẳng "Sẵn sàng giao" tùy đơn có ủi không; "Sẵn sàng giao" rẽ sang "Đang giao" (giao tận nhà, NV giao nhận) hoặc thẳng "Hoàn tất" (khách tự lấy, lễ tân). `performer()` cho biết vai trò nào được chuyển bước.
2. `processing-service/.../domain/OrderProcessing.java` – hồ sơ giặt của một đơn (*Context*): giữ trạng thái hiện tại và lịch sử.
3. `processing-service/.../domain/OrderStatusPublisher.java` – người "hô" (*Subject*): báo cho mọi người đã đăng ký, bắt lỗi riêng từng người.
4. `processing-service/.../observer/NotificationListener.java` – người nghe (*Observer*): nghe thấy thì gọi sang notification-service. `config/ObserverConfig.java` – đăng ký người nghe lúc khởi động.
5. `processing-service/.../service/DeliveryService.java` – giao tận nhà: phân công (hỏi staff-service xem người được cử có phải nhân viên giao nhận không), kiểm tra đúng người được phân công, ghi hành trình GPS giả lập khi bắt đầu giao.
6. `notification-service/.../service/NotificationService.java` – soạn và gửi tin, lưu lịch sử.
7. Test: `ProcessingServiceTest` (TC12–TC16, TC23, TC24, TC37, TC42 – khởi động lại vẫn còn trạng thái, lịch sử, giao nhận, GPS và đơn chuyển tiếp đúng) và `NotificationServiceTest` (TC15, TC17). TC15 = tạo đơn + 3 lần chuyển trạng thái → 4 sự kiện, 4 tin nhắn.

**Demo phần mình** (cần 3 đơn tạo sẵn ở Phần chung):
1. Đăng nhập **Xử lý**, tab Xử lý đơn, chọn đơn và bấm "Chuyển sang: …" nhiều lần. Chỉ ra đơn chỉ giặt thì bỏ qua bước ủi, và nút chỉ hiện tới "Sẵn sàng giao". Đơn khách tự lấy: đăng nhập **Lễ tân** bấm "Chuyển sang: Hoàn tất".
2. Đăng nhập **Lễ tân** → tab Thông báo: thấy tin nhắn đã gửi.
3. **Đóng cửa sổ notification-service, chờ khoảng 45 giây**, đăng nhập Xử lý, chuyển trạng thái tiếp → vẫn được (cô lập lỗi).
4. Đơn giao tận nhà, mỗi bước do một vai trò làm:
   - **Lễ tân** (hoặc Quản trị) vào tab Giao nhận, chọn nhân viên ở ô "Phân công...".
   - **Xử lý** chuyển trạng thái đến "Sẵn sàng giao".
   - **Giao nhận** bấm "Bắt đầu giao", rồi "Đã giao xong"; bấm "Bản đồ" xem hành trình GPS.
   - (Tùy chọn) **Giao nhận** mở một đơn đang "Đã tiếp nhận": không có nút chuyển bước, gọi API thì bị 403.

**Câu hỏi dự kiến:**
1. *State khác viết switch-case thế nào?* – Mỗi trạng thái tự quyết định trạng thái sau, không dồn hết vào một khối switch dài. Ví dụ muốn thêm bước "Đang sấy" giữa "Đang giặt" và "Đang ủi": thêm 1 lớp trạng thái + 1 giá trị trong `StatusCode`, rồi sửa đúng một chỗ là `Washing.next()` để trỏ sang bước mới. Các trạng thái khác không phải sửa.
2. *Ai biết đơn có ủi hay không?* – order-service gửi thông tin `requiresIroning` sang lúc mở hồ sơ giặt.
3. *Observer ở đây gồm những gì?* – `OrderStatusPublisher` là *Subject* (người hô), `NotificationListener` là *Observer* (người nghe). ProcessingService không hề biết notification-service tồn tại.
4. *Subject sao lại là một lớp riêng?* – Nhóm dùng một bộ phát sự kiện riêng (`OrderStatusPublisher`) thay vì để chính `OrderProcessing` làm Subject như ví dụ gốc của GoF, để hồ sơ giặt chỉ lo trạng thái.
5. *notification-service tắt thì sao?* – Lời gọi sang đó bị lỗi, `publish()` bắt lỗi, tăng bộ đếm `failedDeliveries`, và đơn vẫn chuyển trạng thái (TC16, TC32). Cô lập lỗi là nhờ try/catch trong `publish()`; còn Observer giúp ProcessingService không phụ thuộc notification-service. **Hạn chế:** nếu notification-service bị treo (chưa tắt hẳn) thì phải chờ hết 5 giây, vì lời gọi chờ trả lời mới chạy tiếp (*gọi đồng bộ*).
6. *Ai được chuyển bước nào?* – Mỗi bước chỉ một vai trò được chuyển (trạng thái khai báo qua `performer()`); bước giao chỉ NV được phân công làm được; đang giao thì không đổi người. Giặt và giao nhận cùng nằm trong processing-service nên chưa "Sẵn sàng giao" thì chưa giao được (TC24, TC37).
7. *Sao không dùng hàng đợi tin nhắn như RabbitMQ, Kafka?* – Để đơn giản và bám bài giảng. Muốn chuyển thì chỉ thay `NotificationListener` bằng một người nghe gửi tin vào hàng đợi, ProcessingService không phải sửa.
8. *Số điện thoại khách ở đâu ra để gửi SMS?* – order-service gửi kèm lúc mở hồ sơ giặt, nên processing-service không phải gọi ngược lại order-service (tránh hai service gọi vòng tròn nhau).

---

## Dương Tất Trường – payment-service, staff-service, thư viện dùng chung

**Phần của bạn:** phòng thu ngân (payment-service), phòng nhân sự (staff-service – đăng nhập) và phần dùng chung `laundry-common` (phân quyền, cấu hình). Bạn cũng phụ trách Chương 5 (chạy, kiểm thử).

**Mẫu thiết kế:**

| Mẫu | Hiểu nôm na | Trong project |
|---|---|---|
| **Factory Method** | Quy trình thu tiền cố định; chỉ khâu "gọi ai xử lý" do từng hình thức trả tiền quyết định | `PaymentCreator` và các lớp con Cash / BankTransfer |
| **Adapter** | Đầu chuyển phích cắm 3 chân sang ổ 2 lỗ | `BankApiAdapter` (ngân hàng – xác nhận chuyển khoản), `SmsSenderAdapter` (nhà mạng SMS) |
| **Singleton** | Mỗi phòng chỉ có một tấm bảng thông báo chung | `SystemConfig` (tên cửa hàng, bật/tắt SMS, mức tồn kho tối thiểu) |

**File cần mở khi trình bày:**
1. `payment-service/.../domain/PaymentCreator.java` – `pay()` là quy trình chung; `createProcessor()` là "factory method" để lớp con điền vào. Tiếp theo là `PaymentCreators.java` và các lớp `*PaymentProcessor`.
2. `payment-service/.../integration/BankApiAdapter.java` + `ExternalBankApi.java` (ngân hàng giả lập – *Adaptee*); `domain/TransferInfo.java` (thông tin chuyển khoản và nội dung mã QR).
3. `notification-service/.../integration/SmsSenderAdapter.java` – đổi số 0901… thành +84901….
4. `laundry-common/.../SystemConfig.java` (Singleton); `security/AuthorizationService.java`, `AccessPolicy.java` (phân quyền); `feign/FeignSupportConfig.java` (chuyển thẻ nhân viên khi service gọi service); `db/Db.java`, `db/DbConfig.java` (mở file SQLite riêng của từng service). Ở staff-service: `repository/SqliteEmployeeRepository.java` – cài đặt interface `EmployeeRepository` bằng SQLite.
5. `api-gateway/.../InternalApiFilter.java` – chặn API nội bộ khi bị gọi từ bên ngoài.
6. Test đơn vị: `PaymentServiceTest` (TC18–TC20, TC22), `CommonPatternTest` (TC01, TC25), `StaffServiceTest` (đăng nhập đúng/sai, chỉ quản trị viên được tạo nhân viên).
7. Test chạy cả hệ thống `e2e/e2e_test.py` (chạy bằng `run-e2e.bat`, gọi qua Gateway): 12 phép kiểm tra gồm TC31, 6 luồng E2E-01..06, TC21, TC34, TC35, TC38, TC39. Chạy thêm tùy chọn `--failover` thì có thêm TC32, TC33 (tắt service), tổng 14.

**Demo phần mình:**
1. Đăng nhập **Lễ tân**, mở một đơn chưa thanh toán, bấm "Chuyển khoản (mã QR)" → hiện mã QR, số tài khoản, số tiền và nội dung "GIATUI <mã đơn>".
2. Bấm "Xác nhận đã nhận tiền" ngay → báo "Ngân hàng chưa nhận được tiền", đơn vẫn "Chưa thanh toán".
3. Bấm "Giả lập: khách đã chuyển khoản" (thay cho việc khách quét QR), rồi bấm "Xác nhận đã nhận tiền" → thành công, hình thức "Chuyển khoản – mã FT…". Tiền mặt thì ghi nhận ngay.
4. Đơn đã thanh toán thì nút "Thu tiền" biến mất, không thu lần hai được. Ở mức service, test TC22 chứng minh gọi thanh toán lần hai bị từ chối (QĐ07).
5. Phân quyền: đăng nhập **Xử lý** → chỉ xem được đơn, khung tạo đơn bị ẩn. Chạy `run-e2e.bat` để chỉ ra gọi API nội bộ qua Gateway bị 403 (TC38).

**Câu hỏi dự kiến:**
1. *Factory Method giải quyết gì?* – Quy trình thu tiền `pay()` viết một lần, không phải sửa. Muốn thêm ví điện tử thì thêm: 1 lớp xử lý (Processor) + 1 lớp con (Creator) + 1 giá trị trong `PaymentMethod` + 1 dòng đăng ký trong `PaymentService`, cộng thêm tên hình thức mới vào danh sách cho phép ở `OrderProcessFacade` và nhãn hiển thị trên giao diện.
2. *Factory Method khác Simple Factory và Abstract Factory?* – Simple Factory là một hàm dùng switch để chọn loại. Factory Method để lớp con quyết định tạo đối tượng nào. Abstract Factory tạo cả một bộ nhiều đối tượng đi cùng nhau. Ở đây chỉ cần tạo một loại (người xử lý thanh toán) nên dùng Factory Method.
3. *Adapter ở đâu, vì sao cần?* – Hệ thống bên ngoài "nói" theo kiểu khác: ngân hàng chỉ trả danh sách giao dịch tiền vào (không trả lời "đơn này trả chưa"), nhà mạng đòi số dạng +84. Adapter dịch về đúng kiểu hệ thống mình cần. Đổi nhà cung cấp chỉ cần viết Adapter mới.
4. *Trong microservices, Singleton có duy nhất toàn hệ thống không?* – Không. Chỉ duy nhất **trong một chương trình đang chạy** (một tiến trình Java – JVM). Mỗi service có một bản `SystemConfig` riêng. Thực tế muốn cấu hình chung cho cả hệ thống thì dùng Config Server.
5. *Spring vốn đã tạo mỗi bean một bản, sao còn tự viết Singleton?* – Bean do Spring quản lý. Singleton GoF là lớp tự bảo đảm chỉ có một bản (hàm khởi tạo `private`, lấy qua `getInstance()`), dùng được cả khi không có Spring. Nhóm viết để minh họa đúng mẫu.
6. *Vì sao payment-service không tự hỏi order-service số tiền? Người dùng có tự khai số tiền được không?* – Facade ở order-service gửi sẵn số tiền đã chép trong đơn, nên payment-service không phụ thuộc order-service và không có gọi vòng tròn. Người dùng không tự khai được: `POST /api/payments` là API nội bộ, Gateway chặn khi gọi từ ngoài (TC38). Người dùng chỉ thu tiền được qua `/api/orders/{id}/payments`.
7. *Kiểm tra quyền đặt ở đâu?* – Trong từng service (`AuthorizationService.require`), nên dù gọi qua Gateway hay service gọi service đều bị kiểm tra. Ngoại lệ là API nội bộ gửi thông báo (`POST /api/notifications/order-status`): API này không kiểm tra quyền trong service, mà được bảo vệ bằng cách Gateway chặn khi gọi từ bên ngoài.
8. *Lỗi giữa các service xử lý thế nào?* – `FeignSupportConfig` đọc nội dung lỗi của service được gọi và giữ nguyên câu thông báo (ví dụ 503 "Service … hiện không khả dụng."). Nếu không kết nối được tới service đó (service đã tắt), `GlobalExceptionHandler` trả 503 "Không kết nối được tới … Vui lòng thử lại sau.".
9. *Dữ liệu lưu thế nào? Sao không dùng JPA/Hibernate?* – Mỗi service một file SQLite; lớp `Db` trong `laundry-common` mở file đó (thư mục `data/`), mỗi Repository tự tạo bảng và viết câu SQL bằng `JdbcTemplate`. Không dùng JPA vì phải gắn chú thích `@Entity` lên các lớp domain – đúng những lớp đang minh họa mẫu thiết kế (Composite, State...) – và Hibernate không hỗ trợ sẵn SQLite. Mã mới không trùng sau khi khởi động lại nhờ `IdGenerator.seen()`: lúc khởi động, Repository báo các mã đã có để bộ đếm chạy tiếp từ số lớn nhất.
