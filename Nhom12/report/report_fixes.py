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
                                   "“Hệ thống quản lý dịch vụ giặt ủi theo kiến trúc Microservices”")
                          .replace("giao nhận tận nơi", "giao đồ tận nhà"))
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
                     "như tác nhân phụ nhận tin nhắn (UC06); ngân hàng (giả lập) là hệ thống bên ngoài xác nhận tiền chuyển khoản (UC07). Quan hệ «include» thể hiện UC03 và "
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
                                      "/ 4b. Đơn giao tận nhà thiếu địa chỉ giao: từ chối (QĐ02). / 4c. Chi nhánh đã ngừng hoạt động: từ chối (QĐ04). "
                                      "/ 4d. NV không đủ quyền: từ chối ngay, trước khi lấy giá. / 5a. catalog-service hoặc processing-service không phản hồi: báo lỗi 503, "
                                      "đơn không được lưu (đơn vừa tạo bị hủy – bù trừ).")
    u05 = T(316)
    row_set(u05, "Tác nhân", 1, "Chính: NV xử lý (Đang giặt, Đang ủi, Sẵn sàng giao); NV giao nhận được phân công (Đang giao, Hoàn tất – đơn giao tận nhà); "
                                "NV tiếp nhận (Hoàn tất – đơn khách tự lấy). Phụ: khách hàng (nhận thông báo).")
    row_set(u05, "Tiền điều kiện", 1, "Đơn đã được tạo và có hồ sơ xử lý; NV có quyền xem M04 và đúng vai trò của bước tiếp theo.")
    row_set(u05, "Luồng chính", 1, "1. NV chọn đơn cần xử lý. / 2. NV yêu cầu chuyển sang bước tiếp theo. / 3. Hệ thống hỏi trạng thái hiện tại bước kế tiếp và vai trò được thực hiện, "
                                   "kiểm tra người bấm đúng vai trò; đơn không có dịch vụ là/ủi bỏ qua bước Đang ủi/hoàn thiện, đơn khách tự lấy không qua bước Đang giao. / 4. Hệ thống ghi lịch sử (trạng thái cũ, trạng thái mới, nhân viên, thời điểm). / 5. processing-service "
                                   "phát sự kiện đổi trạng thái; notification-service gửi tin nhắn cho khách và lưu thông báo (UC06). / 6. Hệ thống hiển thị trạng thái mới.")
    row_set(u05, "Luồng thay thế", 1, "1a. NV không đủ quyền: từ chối. / 3a. Đơn đã Hoàn tất: báo lỗi, không đổi trạng thái. / 3b. Người bấm không đúng vai trò của bước: từ chối (403). "
                                      "/ 3c. Bước giao tận nhà mà đơn chưa được phân công (400) hoặc người bấm không phải NV được phân công (403): từ chối. / 5a. notification-service hoặc dịch vụ SMS lỗi: trạng thái xử lý vẫn đổi, lỗi được ghi nhận.")
    u07 = T(319)
    row_set(u07, "Luồng chính", 1, "1. NV chọn đơn và phương thức thanh toán (tiền mặt hoặc chuyển khoản). / 2. Tiền mặt: order-service gửi tổng tiền đã chụp sang payment-service, ghi nhận "
                                   "Đã thanh toán. / 3. Chuyển khoản: hệ thống hiện mã QR (số tài khoản, số tiền, nội dung \"GIATUI <mã đơn>\"); khách quét và chuyển tiền. / 4. NV bấm xác nhận; "
                                   "payment-service tạo bộ xử lý chuyển khoản, hỏi ngân hàng đã nhận đủ tiền với nội dung đó chưa. / 5. Ngân hàng xác nhận: hệ thống lưu giao dịch, đơn Đã thanh toán.")
    row_set(u07, "Luồng thay thế", 1, "1a. NV không đủ quyền hoặc đơn đã thanh toán: từ chối. / 5a. Ngân hàng chưa nhận hoặc nhận thiếu tiền: báo cho NV, đơn vẫn Chưa thanh toán, có thể xác nhận lại sau.")
    u09 = T(322)
    row_set(u09, "Tác nhân", 1, "Chính: NV giao nhận được phân công. Phụ: NV tiếp nhận hoặc quản trị viên (phân công); NV xử lý (đưa đơn tới Sẵn sàng giao).")
    row_set(u09, "Tiền điều kiện", 1, "Đơn thuộc hình thức giao tận nhà và có hồ sơ giao hàng ở trạng thái Chờ phân công.")
    row_set(u09, "Luồng chính", 1, "1. NV tiếp nhận phân công đơn cho một NV giao nhận (UC08); hồ sơ giao là Đã phân công (đổi người được cho tới khi bắt đầu giao). "
                                   "/ 2. NV xử lý chuyển đơn tới Sẵn sàng giao (UC05). / 3. NV giao nhận được phân công bấm Bắt đầu giao: đơn sang Đang giao, hệ thống ghi "
                                   "hành trình GPS mô phỏng từ chi nhánh tới địa chỉ giao (UC10); hồ sơ giao là Đang giao. / 4. Giao xong, NV giao nhận bấm Đã giao xong: "
                                   "đơn Hoàn tất, hồ sơ giao là Đã giao.")
    row_set(u09, "Luồng thay thế", 1, "1a. Phân công cho nhân viên không thuộc vai trò giao nhận: từ chối. / 1b. Đơn đã bắt đầu giao: không phân công lại được. "
                                      "/ 3a. Đơn chưa được phân công: từ chối (400). / 3b. NV không phải người được phân công: từ chối (403). / 3c. Đơn chưa Sẵn sàng giao: "
                                      "chưa đến lượt bước giao.")
    row_set(u09, "Hậu điều kiện", 1, "Đơn ở trạng thái Hoàn tất; hồ sơ giao ở trạng thái Đã giao và lưu hành trình GPS.")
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
        403: "**Vai trò.** Creator = PaymentCreator (pay() là template, createProcessor() là factory method); ConcreteCreator = PaymentCreators.Cash, BankTransfer; "
             "Product = PaymentProcessor; ConcreteProduct = CashPaymentProcessor, BankTransferPaymentProcessor. Khác Simple Factory (một hàm switch) và Abstract Factory (tạo cả họ đối tượng).",
        422: "**Vai trò.** Builder = OrderBuilder (dạng fluent builder như ví dụ trong bài giảng [1]); Product = Order; Director = OrderController (gọi các bước theo dữ liệu yêu cầu).",
        443: "**Vai trò.** Prototype = giao diện Prototype<T>; ConcretePrototype = ServicePackage; Client = CatalogService.copyPackage().",
        461: "**Vai trò (object adapter).** Target = BankGateway, SmsSender; Adapter = BankApiAdapter, SmsSenderAdapter; Adaptee = ExternalBankApi, ExternalSmsApi; "
             "Client = BankTransferPaymentProcessor, NotificationService.",
        480: "**Vai trò.** Component = ServiceComponent; Leaf = BasicService; Composite = ServicePackage; Client = CatalogService (báo giá).",
        497: "**Vai trò.** Facade = OrderProcessFacade; các hệ thống con = OrderService, CustomerService và các Feign client ProcessingClient, PaymentClient, BranchClient; Client = OrderController.",
        516: "**Vai trò.** Strategy = PricingStrategy; ConcreteStrategy = PerKgPricing, PerItemPricing; Context = ServiceComponent (priceFor()).",
        533: "**Vai trò.** Context = OrderProcessing; State = OrderState; ConcreteState = OrderStates.Received, Washing, Ironing, Ready, Delivering, Completed; mỗi trạng thái còn cài performer() – vai trò được chuyển bước.",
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

    # ================= Đợt rà soát 12/2026: giao tận nhà, phân quyền theo bước, phiếu kho =================
    def runs_replace(i, old, new):
        """Thay chữ trong từng run (giữ nguyên định dạng: in nghiêng, phông mã nguồn...)."""
        p = Paragraph(E[i], doc)
        for r in p.runs:
            if old in r.text:
                r.text = r.text.replace(old, new)
                return
        raise KeyError((i, old))

    def keep_label(i, body):
        """Giữ nhãn in đậm ở đầu đoạn (ví dụ "Khó quản lý giao nhận:") và thay phần sau."""
        label = Paragraph(E[i], doc).runs[0].text.strip()
        set_rich(P(i), f"**{label}** {body}")

    runs_replace(3, "mở rộng hình thức nhận và giao đồ tận nơi", "mở rộng hình thức giao đồ tận nhà")
    t22 = T(22)
    row_set(t22, "5", 2, "Khách mang đồ đến cửa hàng; hỗ trợ hai hình thức nhận lại đồ: khách tự đến cửa hàng lấy hoặc giao tận nhà; lưu địa chỉ giao và nhân viên phụ trách.")
    row_set(t22, "11", 2, "Quản lý danh mục vật tư, phiếu nhập/xuất và tồn kho cơ bản tại từng chi nhánh.")
    set_rich(P(25), "Khách mang đồ đến cửa hàng; mỗi đơn hàng chọn một trong hai hình thức nhận lại đồ: khách tự đến cửa hàng lấy hoặc giao tận nhà. Giao tận nhà miễn phí.")
    set_rich(P(26), "Đối với đơn giao tận nhà, hệ thống lưu địa chỉ giao đồ và nhân viên giao nhận được phân công; chỉ người được phân công mới giao đơn đó.")
    set_rich(P(37), "Quản lý kho chỉ thực hiện theo dõi danh mục vật tư, phiếu nhập/xuất và số lượng tồn cơ bản; không xây dựng nghiệp vụ kế toán hoặc quản lý tồn kho chuyên sâu.")
    set_rich(P(67), "Khách hàng mang đồ đến cửa hàng; sau khi xử lý xong, khách có thể tự đến lấy hoặc được giao tận nhà. Với hình thức giao tận nhà, hệ thống lưu địa chỉ giao, "
                    "nhân viên giao nhận được phân công và hỗ trợ mô phỏng theo dõi hành trình GPS.")
    keep_label(74, "Việc giao đồ tận nhà cần theo dõi địa chỉ, nhân viên phụ trách và tình trạng thực hiện.")
    keep_label(76, "Không có chứng từ nhập, xuất và số liệu tồn cơ bản khiến việc kiểm soát vật tư phục vụ hoạt động giặt ủi gặp khó khăn.")
    set_rich(P(85), "Hỗ trợ hai hình thức nhận lại đồ: khách tự đến cửa hàng lấy hoặc giao tận nhà.")
    t94 = T(94)
    row_set(t94, "2", 2, "Tiếp nhận yêu cầu, quản lý thông tin khách hàng, tạo đơn hàng, thu tiền, phân công giao hàng và trả đồ cho khách tự đến lấy.")
    row_set(t94, "3", 2, "Thực hiện các công đoạn giặt, sấy, là/ủi, hoàn thiện và chuyển đơn tới trạng thái Sẵn sàng giao.")
    row_set(t94, "4", 2, "Giao đồ tận nhà cho đơn được phân công, cập nhật trạng thái Đang giao, Hoàn tất và hành trình GPS mô phỏng.")
    row_set(t94, "6", 2, "Quản lý danh mục vật tư, lập phiếu nhập/xuất và theo dõi tồn kho cơ bản.")
    set_rich(P(102), "Lựa chọn hình thức nhận lại đồ: khách tự đến cửa hàng lấy hoặc giao tận nhà.")
    set_rich(P(108), "Đối với đơn giao tận nhà, nhân viên cần nhập địa chỉ giao đồ. Hệ thống tạo hồ sơ giao hàng ở trạng thái Chờ phân công để phân công nhân viên giao nhận.")
    steps_143 = {
        118: "**1.4.3. Quy trình giao tận nhà**",
        119: "Khách luôn mang đồ đến cửa hàng. Đối với đơn hàng chọn hình thức giao tận nhà, quy trình được thực hiện như sau:",
        120: "Nhân viên tiếp nhận ghi nhận địa chỉ giao đồ khi lập đơn.",
        121: "Hệ thống tạo hồ sơ giao hàng ở trạng thái Chờ phân công.",
        122: "Nhân viên tiếp nhận hoặc quản trị viên phân công một nhân viên giao nhận (có thể đổi người cho tới khi bắt đầu giao).",
        123: "Nhân viên xử lý giặt, ủi và chuyển đơn tới trạng thái “Sẵn sàng giao”.",
        124: "Nhân viên giao nhận được phân công bấm “Bắt đầu giao”: đơn chuyển sang “Đang giao”, hệ thống ghi hành trình GPS mô phỏng và hiển thị trên bản đồ.",
        125: "Giao xong, nhân viên giao nhận bấm “Đã giao xong”: đơn chuyển sang “Hoàn tất”.",
        126: "Với đơn khách tự đến lấy, khi đơn “Sẵn sàng giao”, nhân viên tiếp nhận trao đồ tại quầy và chuyển đơn sang “Hoàn tất”.",
        127: "Mỗi bước chỉ do đúng vai trò phụ trách thực hiện; hệ thống ghi lịch sử và gửi thông báo cho khách.",
        128: "Việc giao tận nhà trong phạm vi đề tài là miễn phí, không phát sinh khoản phí giao hàng riêng.",
    }
    for i, t in steps_143.items():
        set_rich(P(i), t)
    set_rich(P(141), "Lập phiếu nhập kho gồm nhiều dòng vật tư, ghi lý do và người lập.")
    set_rich(P(142), "Lập phiếu xuất kho; một dòng xuất vượt tồn thì cả phiếu bị từ chối; phiếu đã lập không sửa, không xóa.")
    t148 = T(148)
    row_set(t148, "QĐ01", 1, "Hình thức nhận lại đồ")
    row_set(t148, "QĐ01", 2, "Khách mang đồ đến cửa hàng; mỗi đơn hàng chọn một trong hai hình thức nhận lại đồ: khách tự đến cửa hàng lấy hoặc giao tận nhà. Giao tận nhà miễn phí.")
    row_set(t148, "QĐ02", 1, "Thông tin giao tận nhà")
    row_set(t148, "QĐ02", 2, "Đơn giao tận nhà phải có địa chỉ giao đồ và nhân viên giao nhận được phân công; chỉ người được phân công mới giao đơn đó.")
    row_set(t148, "QĐ05", 2, "Mỗi chi nhánh có số liệu kho vật tư cơ bản riêng; tồn kho chỉ thay đổi qua phiếu nhập/xuất, phiếu đã lập không sửa, không xóa.")
    t153 = T(153)
    row_set(t153, "FR06", 1, "Quản lý giao tận nhà")
    row_set(t153, "FR06", 2, "Cho phép ghi nhận địa chỉ giao với đơn giao tận nhà, phân công nhân viên giao nhận, ghi nhận bắt đầu giao và đã giao.")
    row_set(t153, "FR11", 2, "Cho phép quản lý thông tin chi nhánh, danh mục vật tư; lập phiếu nhập/xuất, xem lịch sử phiếu và số lượng tồn tại từng chi nhánh.")
    set_rich(P(167), "Hệ thống hỗ trợ lựa chọn hình thức nhận lại đồ: khách tự đến cửa hàng lấy hoặc giao tận nhà.")
    set_rich(P(168), "Với đơn giao tận nhà, hệ thống lưu địa chỉ giao đồ.")
    set_rich(P(171), "Hệ thống ghi nhận bắt đầu giao và đã giao; chỉ nhân viên được phân công mới thực hiện được.")
    row_set(d, "8", 2, "Đơn hàng, địa chỉ giao, nhân viên phụ trách, trạng thái giao hàng.")
    t195 = T(195)
    row_set(t195, "Giao nhận", 1, "Khách mang đồ đến cửa hàng; hỗ trợ khách tự đến lấy hoặc giao tận nhà.")
    row_set(t195, "Giao nhận", 2, "Giao tận nhà miễn phí.")
    row_set(t195, "Quản lý kho", 1, "Quản lý danh mục vật tư, phiếu nhập/xuất và số lượng tồn cơ bản.")
    set_rich(P(198), text(198).replace("giao nhận tận nơi", "giao tận nhà"))
    row_set(uc, "UC05", 2, "NV xử lý; NV giao nhận (giao tận nhà); NV tiếp nhận (hoàn tất đơn khách tự lấy)")
    row_set(uc, "UC08", 1, "Phân công giao hàng")
    row_set(uc, "UC09", 1, "Giao đồ tận nhà")
    row_set(uc, "UC13", 1, "Quản lý kho vật tư (phiếu nhập/xuất)")
    set_rich(P(311), text(311).replace("lấy trả đồ tận nơi (UC09, kèm UC08)", "giao đồ tận nhà (UC09, kèm UC08)"))
    row_set(u03, "Luồng chính", 1, "1. NV chọn khách hàng, chi nhánh và hình thức nhận lại đồ (khách tự lấy hoặc giao tận nhà). / 2. NV thêm từng dịch vụ kèm khối lượng hoặc số lượng; "
                                   "hệ thống tính tiền từng dòng theo đơn giá hiện hành. / 3. NV nhập ghi chú, thời gian hẹn (nếu có); với đơn giao tận nhà, nhập địa chỉ giao. "
                                   "/ 4. NV xác nhận. Hệ thống kiểm tra QĐ01, QĐ02, QĐ04, lưu đơn cùng đơn giá đã chụp (QĐ06) và tính tổng tiền. / 5. Hệ thống tạo hồ sơ xử lý "
                                   "ở trạng thái Đã tiếp nhận và gửi thông báo cho khách. / 6. Nếu giao tận nhà, hệ thống tạo hồ sơ giao hàng ở trạng thái Chờ phân công. "
                                   "/ 7. Hệ thống hiển thị đơn và tổng tiền.")
    row_set(u03, "Hậu điều kiện", 1, "Đơn được lưu; trạng thái xử lý là Đã tiếp nhận, trạng thái thanh toán là Chưa thanh toán; có hồ sơ giao hàng (Chờ phân công) nếu giao tận nhà.")
    runs_replace(321, "Lấy và trả đồ tận nơi", "Giao đồ tận nhà")
    set_rich(P(421), text(421).replace("Vấn đề. ", "**Vấn đề.** ", 1).replace("(địa chỉ lấy và trả đồ)", "(địa chỉ giao đồ khi giao tận nhà)"))
    runs_replace(431, "if (method == ReceiveMethod.HOME_PICKUP", "if (method == ReceiveMethod.HOME_DELIVERY && isBlank(deliveryAddress)) {")
    E[432].getparent().remove(E[432])
    runs_replace(433, "Đơn lấy đồ tận nơi phải có địa chỉ lấy đồ và địa chỉ trả đồ (QĐ02).", "Đơn giao tận nhà phải có địa chỉ giao đồ (QĐ02).")
    set_rich(P(531), text(531).replace("TC12, TC13, TC14.", "TC12, TC13, TC14, TC37."))
    set_rich(P(532), "**Vấn đề.** Đơn hàng có vòng đời Đã tiếp nhận → Đang giặt → (Đang ủi/hoàn thiện) → Sẵn sàng giao → (Đang giao) → Hoàn tất, với quy tắc rẽ nhánh "
                     "(bỏ qua bước ủi nếu đơn không có dịch vụ là/ủi; chỉ đơn giao tận nhà mới qua Đang giao), mỗi bước chỉ một vai trò được thực hiện và cấm chuyển trạng thái "
                     "khi đã hoàn tất. Dùng kiểu liệt kê kết hợp switch ở nhiều nơi khiến các điều kiện chuyển trạng thái và phân quyền theo bước dài, khó mở rộng.")
    set_rich(P(533), "**Giải pháp.** OrderState là giao diện; mỗi trạng thái là một lớp (OrderStates.Received, Washing, Ironing, Ready, Delivering, Completed) tự quyết định "
                     "trạng thái kế tiếp trong next() và vai trò được chuyển bước trong performer(). OrderProcessing là context giữ trạng thái hiện tại và lịch sử thay đổi, "
                     "ủy quyền việc chuyển trạng thái cho trạng thái hiện tại; ProcessingService từ chối người không đúng vai trò của bước (TC37).")
    for i, r in sorted(roles.items(), reverse=True):
        E[i].addnext(para(r))
    flow = T(573)
    row_set(flow, "3", 1, "order-service điều phối tạo đơn qua nhiều service; hủy đơn nếu processing-service lỗi")
    row_set(flow, "3", 2, "Facade (bù trừ kiểu Saga)")
    cmp_tbl = T(578)
    row_set(cmp_tbl, "Singleton", 2, "Một nguồn cấu hình duy nhất trong mỗi service")
