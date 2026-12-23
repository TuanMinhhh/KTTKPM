# -*- coding: utf-8 -*-
"""
Các chỉnh sửa nội dung cho phần GIỮ LẠI từ báo cáo 04/12 (Mở đầu, Chương 1, đầu Chương 3, Chương 4)
sau đợt rà soát: thống nhất với kiến trúc microservices và mã nguồn hiện tại.
Được build_report.py gọi trước khi lưu tệp.
"""
from docx.table import Table
from docx.text.paragraph import Paragraph

from docx_helpers import cap_fig, cap_table, image, para, set_cell, set_rich, table


def apply(doc, E, DIA):
    def P(i):
        return E[i]

    def T(i):
        return Table(E[i], doc)

    def text(i):
        return Paragraph(E[i], doc).text

    def row_set(tbl, key, col, value, key_col=0):
        for row in tbl.rows:
            if row.cells[key_col].text.strip().startswith(key):
                set_cell(row.cells[col], value)
                return
        raise KeyError(key)

    def after(i, elements):
        anchor = E[i]
        for el in reversed(elements):
            anchor.addnext(el)

    # ================= Mở đầu =================
    set_rich(P(1), "**Đề tài: HỆ THỐNG QUẢN LÝ DỊCH VỤ GIẶT ỦI THEO KIẾN TRÚC MICROSERVICES**")
    set_rich(P(5), text(5).replace("“Kiến trúc và thiết kế Hệ thống quản lý dịch vụ giặt ủi”",
                                   "“Hệ thống quản lý dịch vụ giặt ủi theo kiến trúc Microservices”"))
    set_rich(P(39), "Mỗi service lưu dữ liệu vào một cơ sở dữ liệu SQLite riêng (một file, không cần cài máy chủ CSDL); xác thực người dùng ở mức minh họa "
                    "(header sau đăng nhập) thay vì JWT; các service chạy trên một máy, mỗi service là một tiến trình riêng.")
    a = T(42)
    set_cell(a.rows[1].cells[3], "Nhóm trưởng; API Gateway, Service Discovery, catalog-service; mẫu Composite, Strategy, Prototype; "
                                 "sơ đồ kiến trúc, component, deployment (Hình 2.1–2.4) và lớp catalog (Hình 3.9); viết Mở đầu, Chương 2, tổng hợp Chương 4, Kết luận.")
    set_cell(a.rows[2].cells[3], "order-service, branch-service; mẫu Builder, Facade (bù trừ kiểu Saga); use case, activity (Hình 3.1–3.3), "
                                 "lớp order, branch/staff (Hình 3.10, 3.13); viết Chương 1.")
    set_cell(a.rows[3].cells[3], "processing-service, notification-service; mẫu State, Observer; sequence (Hình 3.4–3.7), mô hình miền, "
                                 "lớp processing, state (Hình 3.8, 3.11, 3.14, 3.15); viết Chương 3.")
    set_cell(a.rows[4].cells[3], "payment-service, staff-service, thư viện laundry-common; mẫu Factory Method, Adapter, Singleton; "
                                 "lớp payment/notification (Hình 3.12), sơ đồ mẫu Chương 4; tích hợp, kiểm thử, viết Chương 5 và Phụ lục.")

    # ================= Chương 1 =================
    for i in range(62, 202):
        el = E[i]
        if not el.tag.endswith('}p'):
            continue
        t = text(i)
        if "theo hướng quản lý tập trung, phân chia thành các module chức năng rõ ràng" in t:
            set_rich(el, t.replace("theo hướng quản lý tập trung, phân chia thành các module chức năng rõ ràng",
                                   "theo hướng quản lý thống nhất cho mọi chi nhánh (thống nhất về nghiệp vụ, không đồng nghĩa với dùng chung một cơ sở dữ liệu), "
                                   "chia thành các nhóm chức năng có ranh giới rõ ràng"))
    captions = {94: "Bảng 1.1. Các tác nhân của hệ thống", 148: "Bảng 1.2. Các quy tắc nghiệp vụ",
                153: "Bảng 1.3. Các nhóm yêu cầu chức năng", 187: "Bảng 1.5. Các yêu cầu phi chức năng",
                191: "Bảng 1.6. Các nhóm dữ liệu nghiệp vụ", 195: "Bảng 1.7. Phạm vi và giới hạn triển khai"}
    for i, c in captions.items():
        E[i].addprevious(cap_table(c))
    modules = [
        ("M01", "Dịch vụ và bảng giá", "FR01, FR02"), ("M02", "Khách hàng", "FR03"), ("M03", "Đơn hàng", "FR04"),
        ("M04", "Xử lý đơn", "FR05"), ("M05", "Giao nhận và GPS", "FR06, FR07"), ("M06", "Thanh toán", "FR08"),
        ("M07", "Thông báo", "FR09"), ("M08", "Nhân viên và phân quyền", "FR10"), ("M09", "Chi nhánh và kho", "FR11"),
        ("M10", "Báo cáo thống kê", "FR12"),
    ]
    after(153, [
        para("Để thuận tiện phân công và thiết kế, 12 nhóm yêu cầu được gom thành 10 module chức năng (Bảng 1.4): yêu cầu về giá gắn trực tiếp với dịch vụ, "
             "GPS phục vụ trực tiếp cho giao nhận, chi nhánh và kho cùng do quản trị chi nhánh quản lý. Chương 2 dựa trên các module này để phân rã thành service."),
        cap_table("Bảng 1.4. Các module chức năng"),
        table(["Mã", "Module", "Yêu cầu chức năng"], modules, [1200, 4560, 3600]),
    ])
    d = T(191)
    row_set(d, "5", 2, "Dịch vụ, đơn giá hiện hành, đơn vị tính (giá cũ được bảo toàn bằng bản sao trong dòng đơn – QĐ06).")
    row_set(d, "6", 2, "Mã đơn, khách hàng, chi nhánh, nhân viên tiếp nhận, thời gian tạo, hình thức, tổng tiền (trạng thái xử lý và thanh toán được quản lý riêng – QĐ07).")
    set_rich(P(192), "Mỗi nhóm dữ liệu trên do đúng một service sở hữu (Bảng 2.3, mục 2.7). Mô hình lớp miền phân theo service được trình bày ở Hình 3.8.")
    set_rich(P(200), text(200).replace("phân chia các module chức năng và xác định mối quan hệ giữa các thành phần trong Chương 2",
                                       "phân rã hệ thống thành các service trong Chương 2"))

    # ================= Chương 3 – phần đầu =================
    set_rich(P(298), text(298).replace("Hình 2.1 và Hình 2.3", "Hình 2.3 và Hình 2.4"))
    t31 = T(300)
    for row in t31.rows[1:]:
        name = row.cells[0].text.strip()
        if name.startswith("Use"):
            set_cell(row.cells[2], "3.1")
        elif name.startswith("Activity"):
            set_cell(row.cells[2], "3.2, 3.3")
        elif name.startswith("Class"):
            set_cell(row.cells[2], "3.8–3.13")
            set_cell(row.cells[3], "Mô hình miền và mô hình lớp từng service")
        elif name.startswith("State"):
            set_cell(row.cells[2], "3.14, 3.15")
    set_rich(P(304), "Hình 3.1 thể hiện 14 ca sử dụng (UC01–UC14), chia thành hai sơ đồ để dễ đọc: (a) nghiệp vụ đơn hàng và (b) quản trị, thống kê. "
                     "Năm tác nhân chính là nhân viên các vai trò và quản trị viên. Khách hàng không thao tác trực tiếp trên hệ thống mà thông qua nhân viên, nên chỉ được vẽ "
                     "như tác nhân phụ nhận tin nhắn (UC06); cổng thanh toán là hệ thống bên ngoài tham gia thanh toán trực tuyến (UC07). Quan hệ «include» thể hiện UC03 và "
                     "UC05 luôn kéo theo UC06 (tạo đơn hoặc đổi trạng thái thì gửi thông báo). Việc ghi hành trình GPS là một bước bên trong UC09; UC10 là ca xem hành trình "
                     "dành cho NV tiếp nhận, NV giao nhận và quản trị viên.")
    for k, p in enumerate(doc.paragraphs):
        if p.text.startswith("Hình 3.1. "):
            old = doc.paragraphs[k - 1]._p
            old.addprevious(image(doc, DIA / "H3_0_use_case.png", max_height_cm=14))
            old.addprevious(image(doc, DIA / "H3_0b_use_case_quan_tri.png", width_cm=13, max_height_cm=10))
            old.getparent().remove(old)
            set_rich(p._p, "Hình 3.1. Biểu đồ use case: (a) nghiệp vụ đơn hàng, (b) quản trị và thống kê")
            break
    uc = T(308)
    row_set(uc, "UC06", 2, "Khách hàng (nhận tin); được UC03, UC05 «include»")
    row_set(uc, "UC10", 2, "NV tiếp nhận, NV giao nhận, quản trị viên (xem)")
    u03 = T(313)
    row_set(u03, "Tác nhân", 1, "Chính: NV tiếp nhận. Phụ: khách hàng (cung cấp thông tin, nhận thông báo).")
    row_set(u03, "Luồng thay thế", 1, "2a. Khối lượng không dương, quá 1000 hoặc số lượng món không nguyên: báo lỗi, NV nhập lại. / 4a. Đơn chưa có dịch vụ nào: báo lỗi. "
                                      "/ 4b. Đơn lấy tận nơi thiếu địa chỉ lấy hoặc trả: từ chối (QĐ02). / 4c. Chi nhánh đã ngừng hoạt động: từ chối (QĐ04). "
                                      "/ 4d. NV không đủ quyền: từ chối ngay, trước khi lấy giá. / 5a. catalog-service hoặc processing-service không phản hồi: báo lỗi 503, "
                                      "đơn không được lưu (đơn vừa tạo bị hủy – bù trừ).")
    u05 = T(316)
    row_set(u05, "Luồng chính", 1, "1. NV chọn đơn cần xử lý. / 2. NV yêu cầu chuyển sang bước tiếp theo. / 3. Hệ thống xác định trạng thái kế tiếp; đơn không có dịch vụ "
                                   "là/ủi bỏ qua bước Đang ủi/hoàn thiện. / 4. Hệ thống ghi lịch sử (trạng thái cũ, trạng thái mới, nhân viên, thời điểm). / 5. processing-service "
                                   "phát sự kiện đổi trạng thái; notification-service gửi tin nhắn cho khách và lưu thông báo (UC06). / 6. Hệ thống hiển thị trạng thái mới.")
    row_set(u05, "Luồng thay thế", 1, "1a. NV không đủ quyền: từ chối. / 3a. Đơn đã Hoàn tất: báo lỗi, không đổi trạng thái. / 3b. Đơn lấy tận nơi chưa lấy đồ (khi bắt đầu giặt) "
                                      "hoặc chưa trả đồ (khi hoàn tất): từ chối. / 5a. notification-service hoặc dịch vụ SMS lỗi: trạng thái xử lý vẫn đổi, lỗi được ghi nhận.")
    u07 = T(319)
    row_set(u07, "Luồng chính", 1, "1. NV chọn đơn và phương thức thanh toán (tiền mặt, chuyển khoản hoặc trực tuyến). / 2. order-service lấy tổng tiền đã chụp của đơn và gửi "
                                   "sang payment-service. / 3. payment-service tạo bộ xử lý tương ứng với phương thức và thực hiện thanh toán. / 4. Tiền mặt, chuyển khoản: ghi nhận "
                                   "Đã thanh toán. Trực tuyến: gửi yêu cầu tới cổng thanh toán, nhận kết quả. / 5. Hệ thống lưu giao dịch và cập nhật trạng thái thanh toán của đơn.")
    u09 = T(322)
    row_set(u09, "Tiền điều kiện", 1, "Đơn thuộc hình thức lấy tận nơi và có hồ sơ giao nhận ở trạng thái Chờ phân công.")
    row_set(u09, "Luồng chính", 1, "1. NV tiếp nhận phân công đơn cho một NV giao nhận (UC08); trạng thái giao nhận là Đã phân công. / 2. NV giao nhận được phân công xác nhận "
                                   "đã lấy đồ; hệ thống ghi hành trình GPS mô phỏng từ chi nhánh tới địa chỉ lấy đồ; trạng thái là Đã lấy đồ. / 3. Đơn được xử lý (UC05); khi "
                                   "trạng thái xử lý là Sẵn sàng giao, NV giao nhận xác nhận đã trả đồ; hệ thống ghi hành trình tới địa chỉ trả đồ; trạng thái là Đã trả đồ. "
                                   "/ 4. NV xử lý chuyển đơn sang Hoàn tất.")
    row_set(u09, "Luồng thay thế", 1, "1a. Phân công cho nhân viên không thuộc vai trò giao nhận: từ chối. / 2a. NV không phải người được phân công: từ chối. / 2b. Thực hiện "
                                      "sai thứ tự trạng thái (ví dụ trả đồ khi chưa lấy đồ): báo lỗi. / 3a. Đơn chưa Sẵn sàng giao: từ chối trả đồ.")
    for i in range(323, 330):
        if E[i].tag.endswith('}p') and text(i).startswith("Quy trình nghiệp vụ được chia thành hai biểu đồ"):
            set_rich(E[i], "Quy trình nghiệp vụ được chia thành hai biểu đồ có phân làn (swimlane) theo vai trò và service. Hình 3.2 mô tả giai đoạn tiếp nhận và tạo đơn. "
                           "Hình 3.3 mô tả giai đoạn sau khi đơn được tạo: nút fork tách thành hai nhánh chạy độc lập – nhánh xử lý, giao nhận và nhánh thanh toán (QĐ07); "
                           "mỗi nhánh kết thúc bằng nút kết thúc luồng (flow final, ⊗) nên nhánh này kết thúc không làm dừng nhánh kia.")

    # ================= Chương 4 =================
    row_set(T(375), "Singleton", 2, "Cấu hình dùng chung phải nhất quán trong một service", key_col=1)
    row_set(T(375), "Facade", 2, "Một điểm vào cho các thao tác phối hợp nhiều service", key_col=1)
    set_rich(P(380), "**Vấn đề.** Trong một service có nhiều lớp cùng đọc một số thông số cấu hình (tên cửa hàng, ngưỡng cảnh báo tồn kho mặc định, bật hoặc tắt gửi SMS, "
                     "số điểm của hành trình GPS mô phỏng). Nếu mỗi lớp tự tạo một bản cấu hình thì các bản có thể lệch nhau và thay đổi ở một chỗ không có hiệu lực ở chỗ khác.")
    set_rich(P(399), "**Lợi ích và lưu ý.** Trong một service chỉ có một điểm truy cập cấu hình và thay đổi có hiệu lực ngay cho mọi lớp của service đó. Trong kiến trúc "
                     "microservices, \"duy nhất\" chỉ đúng trong một tiến trình: mỗi service chạy JVM riêng nên có một thể hiện riêng; muốn cấu hình nhất quán giữa các service "
                     "cần cấu hình tập trung (ví dụ Spring Cloud Config), ngoài phạm vi đề tài. Singleton là trạng thái toàn cục nên khó kiểm thử; resetDefaults() được gọi trong "
                     "hàm khởi tạo và sau ca TC01 để trả lại giá trị mặc định. Khác với bean phạm vi singleton của Spring (do container quản lý), ở đây lớp tự bảo đảm tính duy nhất.")
    roles = {
        381: "**Vai trò.** Singleton = SystemConfig (hàm khởi tạo private, thuộc tính tĩnh instance, getInstance()); Client = InventoryService, DeliveryService, NotificationService.",
        403: "**Vai trò.** Creator = PaymentCreator (pay() là template, createProcessor() là factory method); ConcreteCreator = PaymentCreators.Cash, BankTransfer, Online; "
             "Product = PaymentProcessor; ConcreteProduct = Cash-, BankTransfer-, OnlinePaymentProcessor. Khác Simple Factory (một hàm switch) và Abstract Factory (tạo cả họ đối tượng).",
        422: "**Vai trò.** Builder = OrderBuilder (dạng fluent builder như ví dụ trong bài giảng [1]); Product = Order; Director = OrderController (gọi các bước theo dữ liệu yêu cầu).",
        443: "**Vai trò.** Prototype = giao diện Prototype<T>; ConcretePrototype = ServicePackage; Client = CatalogService.copyPackage().",
        461: "**Vai trò (object adapter).** Target = PaymentGateway, SmsSender; Adapter = PaymentGatewayAdapter, SmsSenderAdapter; Adaptee = ExternalPayApi, ExternalSmsApi; "
             "Client = OnlinePaymentProcessor, NotificationService.",
        480: "**Vai trò.** Component = ServiceComponent; Leaf = BasicService; Composite = ServicePackage; Client = CatalogService (báo giá).",
        497: "**Vai trò.** Facade = OrderProcessFacade; các hệ thống con = OrderService, CustomerService và các Feign client ProcessingClient, PaymentClient, BranchClient; Client = OrderController.",
        516: "**Vai trò.** Strategy = PricingStrategy; ConcreteStrategy = PerKgPricing, PerItemPricing; Context = ServiceComponent (priceFor()).",
        533: "**Vai trò.** Context = OrderProcessing; State = OrderState; ConcreteState = OrderStates.Received, Washing, Ironing, Ready, Completed.",
        550: "**Vai trò.** Subject = OrderStatusPublisher (bộ phát sự kiện riêng thay cho chính OrderProcessing); Observer = OrderStatusListener; "
             "ConcreteObserver = NotificationListener (gọi REST sang notification-service).",
    }
    set_rich(P(422), "**Giải pháp.** OrderBuilder cho gán từng thông tin bằng các phương thức nối chuỗi. Phương thức addLine() gọi catalog-service lấy báo giá và chụp đơn giá, "
                     "thành tiền vào OrderLine (QĐ06). build() kiểm tra QĐ01, QĐ02 và sự có mặt của khách hàng, chi nhánh, dịch vụ rồi tạo Order bất biến; việc chi nhánh còn "
                     "hoạt động (QĐ04) cần hỏi branch-service nên do OrderService kiểm tra. Builder phụ thuộc CatalogClient là đánh đổi để chụp giá ngay khi thêm dòng.")
    set_rich(P(443), "**Giải pháp.** ServicePackage cài đặt giao diện Prototype với phương thức copy() nhân bản sâu theo cấu trúc gói: gói con được nhân bản, dịch vụ đơn lẻ (lá) "
                     "được dùng chung. CatalogService.copyPackage() gọi copy() rồi đặt mã, tên và mức giảm mới cho bản sao. (Có thể đưa copy() lên ServiceComponent để bỏ "
                     "kiểm tra kiểu trong copy(); nhóm giữ cách hiện tại cho đơn giản.)")
    set_rich(P(495), "Thành viên phụ trách: Cao Đức Anh. Ca kiểm thử: TC07, TC21, TC29, TC36, TC40.")
    set_rich(P(496), "**Vấn đề.** Một số thao tác cần phối hợp nhiều service: tạo đơn (OrderService lưu đơn và hỏi branch-service, sau đó processing-service khởi tạo hồ sơ "
                     "và kéo theo thông báo), thu tiền (lấy tổng tiền đã chụp rồi gửi payment-service), xem chi tiết đơn (gộp dữ liệu từ processing-service, payment-service, "
                     "branch-service). Nếu giao diện tự gọi từng service thì logic điều phối nằm ở trình duyệt, khó kiểm soát lỗi và dễ để lại dữ liệu lệch nhau khi một bước thất bại.")
    set_rich(P(497), "**Giải pháp.** OrderProcessFacade trong order-service cung cấp các thao tác mức cao (receiveOrder, pay, summary, search, customerHistory) và che giấu việc phối hợp. "
                     "Các thao tác điều phối của OrderController đều đi qua Facade. Vì tạo đơn ghi dữ liệu ở hai service, Facade hủy đơn vừa tạo nếu processing-service lỗi – "
                     "đây là giao dịch bù trừ, dạng đơn giản của mẫu Saga điều phối tập trung; Facade (GoF) là mặt tiện ích ở mức lớp của cơ chế này. summary() gộp dữ liệu và "
                     "vẫn trả phần còn lại khi một service không phản hồi.")
    set_rich(P(529), "**Lợi ích và lưu ý.** Mỗi chiến lược tự kiểm tra điều kiện của mình (ví dụ số món phải là số nguyên, không quá 1000) và nơi tính tiền không cần if/else. "
                     "Lưu ý chiến lược hiện được chọn theo đơn vị tính trong PricingStrategies.forUnit(); thêm cách tính mới (ví dụ giá bậc thang) cần thêm một lớp và sửa "
                     "forUnit() hoặc tiêm chiến lược vào dịch vụ qua hàm khởi tạo.")
    set_rich(P(534), "**Vị trí áp dụng.** processing-service. Mã của trạng thái Washing (rẽ nhánh theo requiresIroning) được trích ở mục 5.3.3; dưới đây là lớp context.")
    set_rich(P(546), text(546).replace("Hình 3.11", "Hình 3.14"))
    set_rich(P(550), "**Giải pháp.** OrderStatusPublisher (chủ thể) giữ danh sách OrderStatusListener. ProcessingService chỉ phát OrderStatusEvent qua publish(). "
                     "NotificationListener là Observer cụ thể: nó chuyển sự kiện thành lời gọi REST sang notification-service. Observer giúp ProcessingService không phụ thuộc "
                     "notification-service; việc cô lập lỗi do publish() bắt ngoại lệ của từng bên nhận đảm nhận, nên khi notification-service tắt đơn vẫn chuyển trạng thái (TC16, TC32).")
    set_rich(P(569), "**Lợi ích và lưu ý.** ProcessingService không biết notification-service tồn tại; thêm bên nhận mới chỉ cần đăng ký thêm listener; lỗi gửi tin được cô lập. "
                     "Lưu ý thông báo được gửi đồng bộ trong luồng xử lý: nếu notification-service treo thì chuyển trạng thái phải chờ hết thời gian chờ (5 giây). Khi cần, có thể "
                     "thay NotificationListener bằng listener gửi bất đồng bộ hoặc qua message broker mà không phải sửa ProcessingService.")
    # State: ví dụ "Đã hủy" không đúng với code (hủy là nhánh rẽ, phải sửa mọi trạng thái) -> đổi sang bước tuyến tính "Đang sấy"
    for i in range(len(E)):
        if E[i].tag.endswith("}p") and '"Đã hủy"' in text(i):
            set_rich(P(i), '**Lợi ích và lưu ý.** Quy tắc chuyển trạng thái nằm trong từng trạng thái; thêm một bước mới trong luồng (ví dụ "Đang sấy" giữa "Đang giặt" và "Đang ủi") chỉ cần thêm một lớp trạng thái cùng mã trạng thái tương ứng và sửa next() của bước liền trước, các trạng thái khác không phải sửa. Cái giá là số lớp tăng theo số trạng thái. Biểu đồ trạng thái ở Hình 3.14 là bản thiết kế tương ứng của mẫu này.')
    for i, r in sorted(roles.items(), reverse=True):
        E[i].addnext(para(r))
    flow = T(573)
    row_set(flow, "3", 1, "order-service điều phối tạo đơn qua nhiều service; hủy đơn nếu processing-service lỗi")
    row_set(flow, "3", 2, "Facade (bù trừ kiểu Saga)")
    cmp_tbl = T(578)
    row_set(cmp_tbl, "Singleton", 2, "Một nguồn cấu hình duy nhất trong mỗi service")
