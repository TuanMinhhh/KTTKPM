# -*- coding: utf-8 -*-
"""
Dựng báo cáo Nhóm 13 (kiến trúc Microservices) từ báo cáo 04/12:
  - giữ: Mở đầu, Chương 1, phần đầu Chương 3 (use case, đặc tả, activity), Chương 4 (sửa vị trí áp dụng)
  - viết lại: Chương 2, Chương 3 (sequence, class, state), Chương 5, Kết luận, Phụ lục
Chạy: python report/build_report.py  →  report/BaoCao_Nhom13_Microservices.docx
"""
import pathlib

import docx
from docx.table import Table
from docx.text.paragraph import Paragraph

from docx_helpers import (add_row_like_last, bullet, cap_fig, cap_table, chapter, code, flatten, heading, image,
                          insert_before, para, set_cell, set_rich, table)

ROOT = pathlib.Path(__file__).resolve().parent.parent
SRC_DOC = ROOT / "tham-khao" / "BaoCao_04_12.docx"
OUT = ROOT / "report" / "ban-day-du" / "BaoCao_Nhom13_Microservices_ban_day_du.docx"
DIA = ROOT / "diagrams"
SHOT = ROOT / "screenshots"

doc = docx.Document(str(SRC_DOC))
E = list(doc.element.body.iterchildren())          # ảnh chụp danh sách phần tử ban đầu (chỉ số như khi khảo sát)


def P(i):
    return E[i]


def T(i):
    return Table(E[i], doc)


def remove_range(a, b):
    """Xóa các phần tử có chỉ số a..b (bao gồm cả hai đầu) theo danh sách ban đầu."""
    for el in E[a:b + 1]:
        el.getparent().remove(el)


def text_of(i):
    return Paragraph(E[i], doc).text


# =====================================================================================
# PHẦN MỞ ĐẦU – chỉnh cho kiến trúc microservices
# =====================================================================================
set_rich(P(12), "**Thiết kế kiến trúc:** Lựa chọn kiến trúc Microservices, tách hệ thống thành các service độc lập "
                "theo nghiệp vụ, có API Gateway làm điểm vào duy nhất và Service Discovery (Eureka) để các service tìm thấy nhau.")
set_rich(P(15), "**Cài đặt và kiểm thử:** Xây dựng 7 microservice bằng Spring Boot cùng API Gateway, Eureka và giao diện web; "
                "kiểm thử đơn vị trong từng service và kiểm thử đầu-cuối qua Gateway, chuẩn bị kịch bản trình diễn.")
set_rich(P(39), "Mỗi service lưu dữ liệu vào một cơ sở dữ liệu SQLite riêng (một file, không cần cài máy chủ CSDL); xác thực người dùng ở mức minh họa "
                "(header sau đăng nhập) thay vì JWT; các service chạy trên một máy, mỗi service là một tiến trình riêng.")
assign = T(42)
set_cell(assign.rows[1].cells[3], "Nhóm trưởng; phụ trách API Gateway, Service Discovery và catalog-service (dịch vụ, bảng giá); "
                                  "mẫu Composite, Strategy, Prototype; viết Mở đầu, Chương 2, tổng hợp Chương 4, Kết luận.")
set_cell(assign.rows[2].cells[3], "Phụ trách order-service (khách hàng, đơn hàng, báo cáo) và branch-service (chi nhánh, kho); "
                                  "mẫu Builder, Facade; viết Chương 1.")
set_cell(assign.rows[3].cells[3], "Phụ trách processing-service (xử lý đơn, giao nhận, GPS) và notification-service; "
                                  "mẫu State, Observer; viết Chương 3.")
set_cell(assign.rows[4].cells[3], "Phụ trách payment-service và staff-service (nhân viên, đăng nhập); mẫu Factory Method, Adapter, "
                                  "Singleton; tích hợp, kiểm thử, viết Chương 5 và Phụ lục.")
set_rich(P(56), "**Chương 2 – Thiết kế kiến trúc phần mềm:** So sánh các phong cách kiến trúc và lựa chọn Microservices; phân rã hệ thống "
                "thành các service, thiết kế API Gateway, Service Discovery, cách các service giao tiếp, quản lý dữ liệu và mô hình triển khai.")
set_rich(P(61), "**Tài liệu tham khảo và phụ lục:** Danh mục tài liệu, hướng dẫn chạy hệ thống, danh sách API, ảnh giao diện và "
                "bảng phân công theo service.")

# =====================================================================================
# CHƯƠNG 1 – bổ sung yêu cầu phi chức năng của kiến trúc phân tán
# =====================================================================================
nfr = T(187)
add_row_like_last(nfr, ["NFR10", "Khả năng chịu lỗi", "Lỗi hoặc ngừng hoạt động của một chức năng phụ trợ (thông báo, xác nhận chuyển khoản với ngân hàng) "
                                                       "không được làm ngừng việc tiếp nhận và xử lý đơn hàng."])
add_row_like_last(nfr, ["NFR11", "Triển khai và mở rộng độc lập", "Có thể nâng cấp, khởi động lại hoặc chạy thêm bản sao của từng nhóm chức năng "
                                                                   "mà không phải dừng toàn bộ hệ thống."])

# =====================================================================================
# CHƯƠNG 2 – viết lại hoàn toàn
# =====================================================================================
CRITERIA = [
    ("Phân chia theo nghiệp vụ", "Thấp – một khối chung", "Thấp – chia theo tầng kỹ thuật", "Cao – mỗi service một nghiệp vụ", "Cao – theo luồng sự kiện"),
    ("Mở rộng từng phần (theo chi nhánh)", "Không – nhân bản cả khối", "Không – nhân bản cả khối", "Có – chạy thêm bản sao service chịu tải", "Có"),
    ("Cô lập lỗi (NFR10)", "Thấp", "Thấp", "Cao – service lỗi không kéo theo service khác", "Cao"),
    ("Triển khai độc lập (NFR11)", "Không", "Không", "Có", "Có"),
    ("Nhất quán dữ liệu", "Dễ – một CSDL", "Dễ – một CSDL", "Khó – dữ liệu phân tán, cần bù trừ", "Khó – nhất quán sau"),
    ("Độ phức tạp xây dựng, vận hành", "Thấp", "Thấp", "Cao – nhiều tiến trình, cần Gateway, Discovery", "Cao – cần message broker"),
    ("Phát triển song song 4 người", "Khó – dễ xung đột mã", "Trung bình", "Tốt – mỗi người một nhóm service", "Trung bình"),
]

SERVICES = [
    ("staff-service", "8081", "M08", "Nhân viên, tài khoản, đăng nhập, vai trò", "Nhân viên", "– (NFR02)"),
    ("branch-service", "8082", "M09", "Chi nhánh; danh mục vật tư, phiếu nhập/xuất, tồn, cảnh báo", "Chi nhánh, vật tư, tồn kho, phiếu nhập/xuất", "QĐ04, QĐ05"),
    ("catalog-service", "8083", "M01", "Dịch vụ, gói dịch vụ, bảng giá, báo giá", "Dịch vụ, gói dịch vụ", "QĐ06 (nguồn giá)"),
    ("order-service", "8084", "M02, M03, M10", "Khách hàng; tạo, tra cứu đơn; điều phối quy trình đơn (Facade); báo cáo", "Khách hàng, đơn hàng, dòng đơn (giá đã chụp)", "QĐ01, QĐ02, QĐ04, QĐ06"),
    ("processing-service", "8085", "M04, M05", "Trạng thái xử lý đơn theo vai trò từng bước; giao tận nhà, GPS mô phỏng", "Hồ sơ xử lý, lịch sử trạng thái, giao nhận, điểm GPS", "QĐ02, QĐ03, QĐ07"),
    ("payment-service", "8086", "M06", "Thanh toán tiền mặt, chuyển khoản qua mã QR", "Thanh toán", "QĐ07"),
    ("notification-service", "8087", "M07", "Gửi và lưu thông báo cho khách", "Thông báo", "–"),
]

CALLS = [
    ("order-service", "catalog-service", "GET /api/catalog/services/{id}/quote", "Lấy giá hiện hành để chụp vào dòng đơn (QĐ06)", "Không tạo được đơn, trả 503 kèm thông báo"),
    ("order-service", "branch-service", "GET /api/branches/{id}", "Kiểm tra chi nhánh đang hoạt động (QĐ04)", "Không tạo được đơn, trả 503"),
    ("order-service", "processing-service", "POST /api/processing (nội bộ)", "Khởi tạo hồ sơ xử lý (và giao nhận) sau khi tạo đơn", "Facade hủy đơn vừa tạo (bù trừ), trả 503"),
    ("order-service", "payment-service", "POST /api/payments (nội bộ); GET /api/payments/order/{id}; GET /api/payments", "Thu tiền; trạng thái thanh toán cho chi tiết đơn; số đã thu cho báo cáo", "Thu tiền báo 503; chi tiết đơn vẫn hiển thị phần còn lại; báo cáo không dùng được"),
    ("order-service", "processing-service", "GET /api/processing/{orderId}", "Trạng thái xử lý cho chi tiết đơn", "Chi tiết đơn ghi \"Không xác định\""),
    ("order-service", "branch-service", "GET /api/branches", "Danh sách chi nhánh cho báo cáo", "Báo cáo không dùng được (503)"),
    ("processing-service", "staff-service", "GET /api/staff/{id}", "Kiểm tra người được phân công là nhân viên giao nhận", "Không phân công được, trả 503"),
    ("processing-service", "notification-service", "POST /api/notifications/order-status (nội bộ)", "Báo khách khi trạng thái đơn đổi (Observer)", "Bỏ qua, ghi nhận số lần gửi lỗi; đơn vẫn chuyển trạng thái"),
]

MATRIX = ["VNNNM", "MNVNV", "MVVNV", "VMVNV", "MNMNM", "MNNNV", "VNNNV", "NNNNM", "NNNMM", "NNNNV"]
MODULES = [("M01 Dịch vụ & Bảng giá", "catalog"), ("M02 Khách hàng", "order"), ("M03 Đơn hàng", "order"),
           ("M04 Xử lý đơn", "processing"), ("M05 Giao nhận & GPS", "processing"), ("M06 Thanh toán", "payment"),
           ("M07 Thông báo", "notification"), ("M08 Nhân viên", "staff"), ("M09 Chi nhánh & Kho", "branch"),
           ("M10 Báo cáo", "order")]
SYM = {"M": "●", "V": "○", "N": "–"}


def chapter2():
    out = [
        chapter("CHƯƠNG 2. THIẾT KẾ KIẾN TRÚC PHẦN MỀM"),
        para("Trên cơ sở các yêu cầu chức năng, yêu cầu phi chức năng và quy tắc nghiệp vụ ở Chương 1, chương này trình bày quá trình "
             "thiết kế kiến trúc cho hệ thống quản lý dịch vụ giặt ủi: cơ sở lựa chọn, so sánh các phong cách kiến trúc, quyết định chọn "
             "kiến trúc Microservices, cách phân rã hệ thống thành các service, cách các service giao tiếp và quản lý dữ liệu, "
             "phân quyền, sơ đồ thành phần và mô hình triển khai."),
        heading("2.1. Cơ sở lựa chọn kiến trúc"),
        para("Kiến trúc phần mềm là cấu trúc tổng thể của hệ thống: các thành phần, trách nhiệm của từng thành phần và cách chúng phối hợp "
             "với nhau. Từ kết quả phân tích ở Chương 1, nhóm rút ra các yếu tố chính ảnh hưởng đến việc lựa chọn kiến trúc:"),
        bullet("**Các nhóm nghiệp vụ có ranh giới rõ:** 12 nhóm yêu cầu (FR01–FR12) tách được thành các khối ít phụ thuộc nhau – dịch vụ và giá, "
               "khách hàng và đơn, xử lý và giao nhận, thanh toán, thông báo, nhân viên, chi nhánh và kho – chúng chỉ liên kết với nhau qua mã đơn hàng."),
        bullet("**Hệ thống nhiều chi nhánh, tải không đều:** khối tiếp nhận và xử lý đơn tăng theo số chi nhánh, trong khi danh mục dịch vụ hay nhân viên "
               "ít thay đổi; cần mở rộng riêng phần chịu tải thay vì nhân bản cả hệ thống."),
        bullet("**Kết nối hệ thống bên ngoài dễ lỗi:** SMS, ngân hàng, GPS. Lỗi ở các phần phụ trợ không được làm ngừng việc tiếp nhận và xử lý đơn (NFR10)."),
        bullet("**Quy tắc dữ liệu có tính cục bộ:** QĐ06 chỉ yêu cầu sao chép giá vào đơn tại thời điểm tạo; QĐ07 yêu cầu trạng thái xử lý và trạng thái "
               "thanh toán độc lập – hai trạng thái này có thể thuộc hai thành phần khác nhau mà không cần giao dịch chung."),
        bullet("**Phát triển song song:** nhóm 4 người, mỗi người phụ trách một nhóm chức năng; cần ranh giới để làm, kiểm thử và triển khai độc lập (NFR09, NFR11)."),
        heading("2.2. Các phong cách kiến trúc được xem xét"),
        para("Dựa trên nội dung học phần, nhóm xem xét bốn phong cách kiến trúc:"),
        bullet("**Monolithic (khối đơn):** toàn bộ chức năng được xây dựng và triển khai thành một khối duy nhất. Đơn giản, nhưng khi lớn dần các thành phần dễ phụ thuộc chặt vào nhau và phải triển khai lại cả khối khi sửa một phần."),
        bullet("**Layered (phân tầng):** chia hệ thống thành các tầng trình bày, nghiệp vụ, dữ liệu; dễ hiểu, dễ kiểm thử từng tầng, nhưng vẫn là một khối khi triển khai và mở rộng."),
        bullet("**Microservices:** ứng dụng gồm nhiều dịch vụ nhỏ, mỗi dịch vụ tập trung vào một chức năng nghiệp vụ, chạy trong tiến trình riêng, có dữ liệu riêng và giao tiếp qua API nhẹ; thường có API Gateway làm điểm vào và Service Discovery để định vị dịch vụ [1]."),
        bullet("**Event-Driven (hướng sự kiện):** các thành phần giao tiếp gián tiếp qua sự kiện, cần message broker; giảm phụ thuộc trực tiếp nhưng luồng xử lý khó theo dõi và khó kiểm thử."),
        para("Mô hình Client-Server trong bài giảng vẫn hiện diện ở mọi phương án: trình duyệt là client, phía máy chủ là phần được so sánh. "
             "Monolithic nói về cách triển khai còn Layered nói về cách tổ chức mã, nên Layered thường được triển khai như một khối; nhóm vẫn tách hai cột "
             "để đối chiếu với phương án phân tầng đã cân nhắc trước đó. Bảng 2.1 so sánh bốn phong cách theo các tiêu chí xuất phát từ yêu cầu của hệ thống [8], [12]."),
        cap_table("Bảng 2.1. So sánh các phong cách kiến trúc theo tiêu chí của hệ thống"),
        table(["Tiêu chí", "Monolithic", "Layered", "Microservices", "Event-Driven"], CRITERIA, [2100, 1700, 1800, 2000, 1760]),
        heading("2.3. Quyết định lựa chọn kiến trúc"),
        para("Từ kết quả so sánh, nhóm lựa chọn **kiến trúc Microservices** với **API Gateway** và **Service Discovery (Eureka)**; các service giao tiếp "
             "đồng bộ qua **REST API**. Lý do chính:"),
        bullet("Đáp ứng tốt nhất khả năng chịu lỗi và triển khai độc lập (NFR10, NFR11): mỗi service là một tiến trình riêng, có thể tắt, khởi động lại hay chạy thêm bản sao mà không ảnh hưởng service khác."),
        bullet("Ranh giới service trùng với ranh giới nghiệp vụ, hỗ trợ bảo trì và mở rộng (NFR06, NFR07): thêm phương thức thanh toán chỉ sửa payment-service, thêm dịch vụ chỉ sửa catalog-service."),
        bullet("Hai quy tắc dữ liệu quan trọng được giải quyết ngay bằng ranh giới service: QĐ06 – order-service sao chép giá từ catalog-service vào dữ liệu của mình; QĐ07 – trạng thái xử lý thuộc processing-service, trạng thái thanh toán thuộc payment-service."),
        bullet("Phù hợp làm việc nhóm: mỗi thành viên sở hữu một nhóm service từ thiết kế đến cài đặt và kiểm thử."),
        para("**Đánh đổi và cách giảm thiểu.** Microservices phức tạp hơn khối đơn; nhóm chủ động giữ thiết kế ở mức đơn giản:"),
        bullet("**Vận hành nhiều tiến trình:** dùng Eureka để các service tự đăng ký, Gateway định tuyến theo tên service, script khởi động toàn bộ một lần."),
        bullet("**Lời gọi qua mạng có thể lỗi:** chỉ gọi đồng bộ ở những chỗ thật sự cần dữ liệu ngay; lỗi của service phụ thuộc được chuyển thành thông báo 503 rõ ràng; Facade hủy đơn vừa tạo nếu bước khởi tạo xử lý thất bại."),
        bullet("**Nhất quán dữ liệu phân tán:** thiết kế ranh giới để hầu hết quy tắc nghiệp vụ nằm gọn trong một service. Trường hợp duy nhất ghi dữ liệu ở hai service là tạo đơn "
               "(order-service lưu đơn, processing-service tạo hồ sơ xử lý): nếu bước sau lỗi, order-service hủy đơn vừa tạo – đây là dạng đơn giản của mẫu Saga điều phối tập trung."),
        bullet("**Không dùng message broker:** ý tưởng hướng sự kiện được áp dụng ở mức mẫu Observer (processing-service phát sự kiện, listener chuyển thành lời gọi REST sang notification-service) để giữ hệ thống dễ hiểu, dễ chạy."),
        para("**Lựa chọn có chủ đích.** Với quy mô một chuỗi vài chi nhánh, một ứng dụng khối phân tầng vẫn đáp ứng được yêu cầu chức năng. Nhóm chọn Microservices "
             "vì định hướng mở rộng nhiều chi nhánh, yêu cầu tích hợp các dịch vụ ngoài dễ lỗi, và mục tiêu học phần là vận dụng kiến trúc này; cách phân rã dựa trên "
             "năng lực nghiệp vụ (business capability) của cửa hàng. Cái giá là độ phức tạp vận hành, được giảm thiểu như trên."),
        heading("2.4. Mô tả kiến trúc tổng thể"),
        heading("2.4.1. Các thành phần chính"),
        para("Hình 2.1 thể hiện kiến trúc tổng thể. Người dùng chỉ làm việc với giao diện web; mọi yêu cầu đi qua API Gateway. Gateway hỏi Eureka "
             "để biết service đích đang chạy ở đâu rồi chuyển tiếp yêu cầu. Mỗi service quản lý dữ liệu riêng của mình."),
        image(doc, DIA / "H2_1_kien_truc_tong_the.png"),
        cap_fig("Hình 2.1. Kiến trúc Microservices tổng thể của hệ thống"),
        cap_table("Bảng 2.2. Trách nhiệm của các thành phần"),
        table(["Thành phần", "Công nghệ", "Trách nhiệm"], [
            ("Giao diện web", "HTML, CSS, JavaScript", "Màn hình theo vai trò; gửi yêu cầu REST tới Gateway kèm thông tin người dùng đã đăng nhập"),
            ("API Gateway (8080)", "Spring Cloud Gateway", "Điểm vào duy nhất; định tuyến /api/** tới service tương ứng; cân bằng tải; trả 503 khi service đích không khả dụng; phục vụ giao diện web"),
            ("Service Discovery (8761)", "Netflix Eureka Server", "Danh bạ dịch vụ: service đăng ký tên và địa chỉ khi khởi động, gửi nhịp tim định kỳ; Gateway và service khác tra cứu theo tên"),
            ("7 microservice nghiệp vụ", "Spring Boot, OpenFeign, Eureka Client", "Mỗi service một nhóm nghiệp vụ, có REST API và kho dữ liệu riêng (Bảng 2.3)"),
            ("Hệ thống bên ngoài (giả lập)", "Lớp mô phỏng trong service", "Ngân hàng, nhà cung cấp SMS, nguồn GPS; được che sau Adapter"),
            ("Thư viện dùng chung laundry-common", "Java", "Ngoại lệ, định dạng lỗi, kiểm tra quyền theo vai trò, cấu hình gọi REST; không chứa nghiệp vụ"),
        ], [2300, 2200, 4860]),
        heading("2.4.2. Các ràng buộc của kiến trúc"),
        bullet("Giao diện chỉ gọi API Gateway, không gọi trực tiếp vào service. Khi triển khai thật chỉ Gateway được mở ra ngoài, các service nằm trong mạng nội bộ "
               "(bản demo chạy trên một máy nên các cổng 8081–8087 vẫn truy cập trực tiếp được – xem hạn chế ở mục 2.8)."),
        bullet("Gateway chặn các API nội bộ chỉ dành cho service gọi service: POST /api/processing, POST /api/payments, POST /api/notifications/order-status."),
        bullet("Mỗi service chỉ đọc, ghi dữ liệu của chính nó. Cần dữ liệu của service khác thì gọi REST API công khai của service đó."),
        bullet("Service gọi nhau theo tên đăng ký trong Eureka (ví dụ catalog-service), không ghi cứng địa chỉ IP, cổng."),
        bullet("Phụ thuộc giữa các service không tạo vòng (Hình 2.2)."),
        bullet("Thư viện dùng chung chỉ chứa phần hạ tầng (ngoại lệ, phân quyền, cấu hình), không chứa lớp nghiệp vụ, để các service không bị ràng buộc với nhau."),
        heading("2.5. Phân rã hệ thống thành các microservice"),
        para("Hệ thống được chia thành 7 service nghiệp vụ dựa trên 10 module chức năng M01–M10 (Bảng 1.4) được gom từ 12 nhóm yêu cầu FR01–FR12, "
             "theo năng lực nghiệp vụ của cửa hàng. Mỗi service gom các module liên quan chặt chẽ và sở hữu dữ liệu riêng (Bảng 2.3)."),
        cap_table("Bảng 2.3. Danh sách microservice"),
        table(["Service", "Cổng", "Module", "Trách nhiệm", "Dữ liệu sở hữu", "Quy tắc / yêu cầu"], SERVICES, [1700, 650, 1000, 2600, 2210, 1200]),
        para("**Lý do gộp module:**"),
        bullet("**Khách hàng (M02) và Đơn hàng (M03) → order-service:** khách hàng chủ yếu phục vụ việc tiếp nhận đơn; tách riêng sẽ làm mọi lần tạo đơn phải gọi thêm một service."),
        bullet("**Xử lý đơn (M04) và Giao nhận (M05) → processing-service:** giao nhận là một phần vòng đời vật lý của đơn sau khi tạo, cùng được khởi tạo một lúc."),
        bullet("**Báo cáo (M10) → order-service:** báo cáo chỉ đọc và gộp dữ liệu đơn hàng với số tiền đã thu từ payment-service, không có dữ liệu riêng."),
        bullet("**Chi nhánh và Kho (M09) → branch-service:** giữ nguyên ranh giới module M09; kho được quản lý theo chi nhánh (QĐ05)."),
        heading("2.6. Giao tiếp giữa các service"),
        heading("2.6.1. Gọi REST qua Gateway và OpenFeign"),
        para("Có hai loại lời gọi: (1) từ giao diện tới service, luôn đi qua API Gateway; (2) giữa các service với nhau, dùng OpenFeign – mỗi service "
             "khai báo một interface Java cho API của service cần gọi (ví dụ CatalogClient), Spring tạo đối tượng cài đặt, hỏi Eureka để tìm địa chỉ "
             "và cân bằng tải nếu service có nhiều bản chạy. Thông tin người dùng (header X-User-*) được chuyển tiếp tự động để service được gọi tự kiểm tra quyền. "
             "Lời gọi giữa service đi thẳng tới service đích qua Eureka, không qua Gateway; vì vậy Gateway có thể chặn các API nội bộ khi chúng bị gọi từ bên ngoài."),
        image(doc, DIA / "H2_2_phu_thuoc_service.png", width_cm=15),
        cap_fig("Hình 2.2. Quan hệ gọi REST giữa các service"),
        cap_table("Bảng 2.4. Các lời gọi giữa service"),
        table(["Bên gọi", "Bên được gọi", "API", "Mục đích", "Khi bên được gọi lỗi"], CALLS, [1550, 1650, 2300, 2160, 1700]),
        heading("2.6.2. Xử lý khi một service gặp sự cố"),
        bullet("Lỗi nghiệp vụ của service được gọi (ví dụ chi nhánh ngừng hoạt động) được trả nguyên thông điệp về cho người dùng."),
        bullet("Service được gọi không phản hồi: lời gọi kết thúc sau thời gian chờ (2 giây kết nối, 5 giây đọc) và trả 503 kèm tên service; service gọi vẫn hoạt động bình thường cho các chức năng khác."),
        bullet("Chức năng phụ trợ (thông báo) lỗi không làm hỏng chức năng chính: lời gọi sang notification-service nằm trong Observer và được bắt lỗi (NFR10). "
               "Vì lời gọi là đồng bộ, khi notification-service treo thì thao tác chuyển trạng thái phải chờ tới hết thời gian chờ (5 giây); hướng khắc phục là gửi bất đồng bộ hoặc qua message broker."),
        bullet("Gateway trả 503 với thông báo dễ hiểu khi service đích đang tắt hoặc chưa đăng ký với Eureka."),
        heading("2.7. Quản lý dữ liệu"),
        bullet("**Database per Service:** mỗi service có một CSDL SQLite riêng (file data/<tên service>.db), chỉ lớp Repository của service đó truy cập; không service nào đọc trực tiếp dữ liệu của service khác, giữa các CSDL không có khóa ngoại."),
        bullet("**Tham chiếu chéo chỉ lưu mã:** đơn hàng lưu mã chi nhánh, mã dịch vụ; hồ sơ xử lý lưu mã đơn. Dữ liệu cần dùng được truyền kèm khi gọi (ví dụ số điện thoại khách gửi sang processing-service để gửi thông báo, tránh gọi ngược)."),
        bullet("**QĐ06:** dòng đơn lưu bản sao đơn giá và thành tiền tại thời điểm tạo đơn trong dữ liệu của order-service; catalog-service đổi giá sau đó không ảnh hưởng đơn cũ."),
        bullet("**QĐ07:** trạng thái xử lý (processing-service) và trạng thái thanh toán (payment-service) nằm ở hai service khác nhau nên luôn độc lập; màn hình chi tiết đơn gộp hai trạng thái qua Facade."),
        bullet("**Bản cài đặt:** Repository dùng Spring JdbcTemplate viết câu SQL trực tiếp và tự tạo bảng khi service khởi động; chọn SQLite vì gói gọn trong một file, chạy demo không cần cài máy chủ CSDL. Chuyển sang PostgreSQL/MySQL chỉ cần thay lớp Repository, không ảnh hưởng tầng nghiệp vụ."),
        heading("2.8. Bảo mật và phân quyền"),
        para("Người dùng đăng nhập qua staff-service. Sau khi đăng nhập, giao diện gửi kèm mã nhân viên, vai trò và chi nhánh trong header của mỗi yêu cầu. "
             "Phân quyền được thực hiện ở ba lớp:"),
        bullet("**API cho người dùng:** mỗi service tự kiểm tra quyền theo ma trận Bảng 2.5 – thao tác ghi cần quyền ●, API đọc cần quyền ○ trở lên (NFR02). "
               "Riêng chuyển bước xử lý đơn chỉ cần ○ ở M04, nhưng người bấm phải đúng vai trò của bước đó do trạng thái hiện tại quy định (NV xử lý giặt/ủi, "
               "NV giao nhận được phân công giao tận nhà, NV tiếp nhận hoàn tất đơn khách tự lấy). Hai thao tác siết thêm theo vai trò: phân công giao hàng chỉ dành cho NV tiếp nhận và quản trị viên (NV giao nhận có ● ở M05 để giao đơn của mình); thêm, khóa chi nhánh chỉ dành cho quản trị viên (NV kho có ● ở M09 để lập phiếu kho). Chưa đăng nhập trả 401, không đủ quyền hoặc sai vai trò trả 403."),
        bullet("**API tra cứu dùng chung:** danh mục dịch vụ và báo giá, danh sách chi nhánh, danh bạ nhân viên (không có mật khẩu) được mở cho mọi người đã vào hệ thống, "
               "vì nhiều service và màn hình cần chúng (ví dụ order-service hỏi chi nhánh khi NV tiếp nhận tạo đơn)."),
        bullet("**API nội bộ:** POST /api/processing, POST /api/payments, POST /api/notifications/order-status chỉ dành cho service gọi service; Gateway chặn khi bị gọi "
               "từ bên ngoài. Riêng khởi tạo hồ sơ xử lý còn kiểm tra quyền tạo đơn tại processing-service."),
        cap_table("Bảng 2.5. Ma trận truy cập module theo vai trò"),
        table(["Module (service)", "NV tiếp nhận", "NV xử lý", "NV giao nhận", "NV kho", "Quản trị"],
              [(f"{m} ({s})",) + tuple(SYM[c] for c in MATRIX[k]) for k, (m, s) in enumerate(MODULES)],
              [3060, 1260, 1260, 1260, 1260, 1260]),
        para("Chú thích: ● thêm, sửa, cập nhật; ○ chỉ xem; – không truy cập. **Hạn chế:** thông tin người dùng gửi bằng header chỉ phù hợp minh họa – ai gọi thẳng "
             "cổng của service (bỏ qua Gateway) có thể tự khai vai trò. Khi triển khai thật cần token có chữ ký (JWT) kiểm tra tại Gateway, tách mạng nội bộ cho các service "
             "và xác thực giữa các service."),
        heading("2.9. Kiến trúc bên trong mỗi service và các nguyên lý thiết kế"),
        para("Bên trong, mọi service được tổ chức theo cùng một cấu trúc phân tầng: controller (REST API) → service (nghiệp vụ, kiểm tra quyền) → "
             "domain (lớp nghiệp vụ, mẫu thiết kế) → repository (dữ liệu riêng); thêm client (gọi service khác) và integration (hệ thống ngoài giả lập). "
             "Như vậy hệ thống là microservices ở mức tổng thể và phân tầng ở mức từng service."),
        cap_table("Bảng 2.6. Áp dụng nguyên lý thiết kế vào kiến trúc"),
        table(["Nguyên lý", "Áp dụng"], [
            ("Single Responsibility", "Mỗi service một nhóm nghiệp vụ; trong service mỗi lớp một trách nhiệm (Controller nhận yêu cầu, Service xử lý, Repository lưu trữ)"),
            ("Open/Closed", "Thêm phương thức thanh toán, cách tính giá, trạng thái xử lý bằng lớp mới (Factory Method, Strategy, State) mà không sửa mã cũ"),
            ("Liskov Substitution", "Các PaymentProcessor, PricingStrategy, OrderState thay thế được cho nhau qua giao diện chung"),
            ("Interface Segregation", "Mỗi Feign client chỉ khai báo đúng API cần dùng của service kia (CatalogClient chỉ có quote)"),
            ("Dependency Inversion", "Nghiệp vụ phụ thuộc giao diện SmsSender, BankGateway, GpsProvider, không phụ thuộc lớp giả lập cụ thể"),
            ("High cohesion", "Các chức năng thay đổi cùng nhau nằm trong cùng service (xử lý và giao nhận)"),
            ("Low coupling", "Service chỉ biết API của nhau, không chia sẻ dữ liệu; phụ thuộc không vòng; thông báo qua Observer"),
        ], [2400, 6960]),
        heading("2.10. Sơ đồ thành phần (Component Diagram)"),
        para("Hình 2.3 xuất phát từ người dùng và giao diện: giao diện dùng interface HTTP của API Gateway; Gateway dùng interface REST mà mỗi service cung cấp "
             "(vòng tròn). Đường nét đứt «use» là interface mà một service yêu cầu từ service khác qua Feign client (ví dụ order-service yêu cầu ICatalogAPI). "
             "Các service đăng ký với Eureka; ba hệ thống ngoài được nối qua Adapter."),
        image(doc, DIA / "H2_3_component_diagram.png", max_height_cm=20),
        cap_fig("Hình 2.3. Sơ đồ thành phần của hệ thống"),
        heading("2.11. Kiến trúc triển khai"),
        para("Mỗi service được đóng gói thành một artifact .jar, triển khai trên một môi trường thực thi «executionEnvironment» JVM riêng (Hình 2.4). Bản demo chạy cả 9 tiến trình trên một máy, 7 service mỗi service đọc/ghi một file CSDL SQLite riêng trong thư mục data/; khi triển khai thật, "
             "các tiến trình có thể đặt ở nhiều máy hoặc container mà không phải sửa mã nhờ Eureka (service đăng ký địa chỉ thật của mình khi khởi động)."),
        image(doc, DIA / "H2_4_deployment.png", width_cm=15.5),
        cap_fig("Hình 2.4. Sơ đồ triển khai"),
        heading("2.12. Đối chiếu với yêu cầu phi chức năng"),
        cap_table("Bảng 2.7. Đối chiếu yêu cầu phi chức năng với quyết định kiến trúc"),
        table(["Mã", "Yêu cầu", "Quyết định kiến trúc đáp ứng"], [
            ("NFR01", "Dễ sử dụng", "Giao diện web theo vai trò, chỉ hiện các màn hình được phép"),
            ("NFR02", "Bảo mật", "Đăng nhập tại staff-service; mỗi service tự kiểm tra quyền theo Bảng 2.5; Gateway chặn API nội bộ (hạn chế: xác thực bằng header)"),
            ("NFR03", "Toàn vẹn dữ liệu", "Mỗi dữ liệu chỉ có một service sở hữu; ràng buộc kiểm tra tại service đó và trong CSDL SQLite (khóa chính, UNIQUE cho SĐT và tên đăng nhập, khóa ngoại trong cùng service); đơn và dòng đơn ghi trong một giao dịch"),
            ("NFR04", "Nhất quán", "QĐ06 bằng sao chép giá vào đơn; QĐ07 bằng hai service độc lập"),
            ("NFR05", "Hiệu năng", "Gateway cân bằng tải qua Eureka nên kiến trúc cho phép chạy thêm bản sao service (hạn chế của bản cài đặt: mã do bộ đếm trong từng tiến trình cấp, muốn chạy nhiều bản cần CSDL máy chủ sinh mã)"),
            ("NFR06", "Bảo trì", "Ranh giới service theo nghiệp vụ; cấu trúc phân tầng thống nhất trong mọi service"),
            ("NFR07", "Mở rộng", "Thêm service mới chỉ cần đăng ký Eureka và thêm route ở Gateway; mẫu thiết kế cho điểm mở rộng trong service"),
            ("NFR08", "Tương thích", "Giao tiếp HTTP/JSON chuẩn, giao diện chạy trên trình duyệt"),
            ("NFR09", "Kiểm thử", "Kiểm thử đơn vị từng service với bản giả của service khác; kiểm thử đầu-cuối qua Gateway"),
            ("NFR10", "Chịu lỗi", "Service lỗi không kéo theo service khác; thông báo qua Observer được bắt lỗi; trả 503 rõ ràng"),
            ("NFR11", "Triển khai độc lập", "Mỗi service một tệp .jar, một tiến trình; tự đăng ký lại với Eureka khi khởi động"),
        ], [900, 1800, 6660]),
        heading("2.13. Vị trí áp dụng mẫu thiết kế trong kiến trúc"),
        cap_table("Bảng 2.8. Vị trí áp dụng các mẫu thiết kế"),
        table(["Mẫu thiết kế", "Service", "Mục đích", "Thành viên"], [
            ("Composite", "catalog-service", "Gói dịch vụ gồm nhiều dịch vụ được tính giá như một dịch vụ", "Minh"),
            ("Strategy", "catalog-service", "Tính giá theo kg hoặc theo món", "Minh"),
            ("Prototype", "catalog-service", "Nhân bản gói dịch vụ mẫu", "Minh"),
            ("Builder", "order-service", "Dựng đơn hàng nhiều thông tin, chụp giá từ catalog-service", "Anh"),
            ("Facade", "order-service", "Một điểm vào điều phối quy trình đơn qua nhiều service", "Anh"),
            ("State", "processing-service", "Hành vi của đơn theo từng trạng thái xử lý", "Tú"),
            ("Observer", "processing-service → notification-service", "Tự động thông báo khi trạng thái đổi, cô lập lỗi", "Tú"),
            ("Factory Method", "payment-service", "Tạo bộ xử lý theo phương thức thanh toán", "Trường"),
            ("Adapter", "payment-service, notification-service", "Đưa API ngân hàng, SMS bên ngoài về giao diện của hệ thống", "Trường"),
            ("Singleton", "laundry-common (dùng ở các service)", "Cấu hình dùng chung trong một service", "Trường"),
            ("API Gateway, Service Discovery", "api-gateway, discovery-server", "Mẫu kiến trúc microservice (mục 4.5)", "Minh"),
            ("Database per Service", "Mọi service", "Mỗi service sở hữu dữ liệu riêng (mục 2.7, 4.5)", "Cả nhóm"),
        ], [2000, 2700, 3660, 1000]),
        heading("2.14. Kết luận chương 2"),
        para("Chương 2 đã phân tích các yếu tố của bài toán, so sánh bốn phong cách kiến trúc và lựa chọn kiến trúc Microservices với API Gateway và "
             "Service Discovery. Hệ thống được chia thành 7 service nghiệp vụ, mỗi service có dữ liệu riêng, giao tiếp qua REST; các quy tắc QĐ06, QĐ07 "
             "được giải quyết ngay bằng ranh giới service. Các đánh đổi của kiến trúc phân tán được giảm thiểu bằng thiết kế đơn giản: chỉ gọi đồng bộ khi cần, "
             "xử lý lỗi rõ ràng và dùng Observer cho thông báo. Kiến trúc này là cơ sở cho các biểu đồ UML ở Chương 3, mẫu thiết kế ở Chương 4 và bản cài đặt ở Chương 5."),
    ]
    return flatten(out)


anchor_ch3 = P(295)
remove_range(202, 294)
insert_before(anchor_ch3, chapter2())

# =====================================================================================
# CHƯƠNG 3 – cập nhật bảng 3.1, thay sequence / class / state
# =====================================================================================
t31 = T(300)
for row in t31.rows[1:]:
    name = row.cells[0].text.strip()
    if name.startswith("Sequence"):
        set_cell(row.cells[2], "3.4–3.7")
        set_cell(row.cells[3], "FR04–FR09; luồng gọi qua Gateway và giữa các service")
    elif name.startswith("Class"):
        set_cell(row.cells[2], "3.8–3.11")
        set_cell(row.cells[3], "Mô hình lớp của từng service")
    elif name.startswith("State"):
        set_cell(row.cells[2], "3.12–3.13")
        set_cell(row.cells[3], "FR05, FR06, FR08; QĐ07; processing-service, payment-service")


def chapter3_tail():
    out = [
        heading("3.4. Biểu đồ Sequence"),
        para("Bốn biểu đồ tuần tự mô tả các luồng chính theo đúng lời gọi trong mã nguồn: yêu cầu đi từ giao diện qua API Gateway tới service, "
             "và giữa các service với nhau qua REST. Biểu đồ cũng cho thấy vị trí các mẫu thiết kế tham gia ở Chương 4."),
        heading("3.4.1. Tạo đơn hàng"),
        para("NV tiếp nhận gửi yêu cầu tạo đơn. OrderController kiểm tra quyền rồi dùng OrderBuilder: mỗi dòng dịch vụ gọi catalog-service lấy báo giá và chụp giá vào dòng đơn (QĐ06). "
             "OrderProcessFacade gọi OrderService; OrderService kiểm tra quy tắc, hỏi branch-service xem chi nhánh còn hoạt động (QĐ04), rồi mới cấp mã và lưu đơn. "
             "Sau đó Facade yêu cầu processing-service khởi tạo hồ sơ xử lý; processing-service phát sự kiện để notification-service gửi tin nhắn. "
             "Fragment alt thể hiện nhánh lỗi: nếu processing-service lỗi, Facade hủy đơn vừa tạo (bù trừ) để dữ liệu hai service không lệch nhau."),
        image(doc, DIA / "H3_1_seq_tao_don.png", max_height_cm=20),
        cap_fig("Hình 3.4. Biểu đồ tuần tự: tạo đơn hàng"),
        heading("3.4.2. Cập nhật trạng thái xử lý"),
        para("ProcessingService hỏi trạng thái hiện tại bước kế tiếp do vai trò nào thực hiện (nextPerformer); người bấm sai vai trò bị từ chối 403, bước giao tận nhà còn phải đúng NV được phân công. "
             "Sau đó OrderProcessing chuyển trạng thái – trạng thái hiện tại tự quyết định trạng thái kế tiếp (State). "
             "Sau đó OrderStatusPublisher báo cho các Observer; NotificationListener chuyển sự kiện thành lời gọi REST sang notification-service. "
             "Nếu notification-service tắt, lỗi bị bắt lại và đơn vẫn chuyển trạng thái."),
        image(doc, DIA / "H3_2_seq_cap_nhat_trang_thai.png", max_height_cm=20),
        cap_fig("Hình 3.5. Biểu đồ tuần tự: cập nhật trạng thái xử lý"),
        heading("3.4.3. Thanh toán chuyển khoản qua mã QR"),
        para("Chuyển khoản gồm hai bước. Bước 1: Facade ở order-service lấy tổng tiền đã chụp của đơn, payment-service trả thông tin tài khoản và mã QR với nội dung gắn mã đơn; khách quét QR và chuyển tiền. "
             "Bước 2: NV bấm xác nhận, PaymentService chọn Creator theo phương thức (Factory Method); bộ xử lý chuyển khoản hỏi ngân hàng qua BankApiAdapter (Adapter) xem đã nhận đủ tiền chưa. "
             "Chưa nhận hoặc nhận thiếu thì đơn vẫn Chưa thanh toán và có thể xác nhận lại."),
        image(doc, DIA / "H3_3_seq_thanh_toan.png", max_height_cm=20),
        cap_fig("Hình 3.6. Biểu đồ tuần tự: thanh toán chuyển khoản qua mã QR"),
        heading("3.4.4. Phân công và giao tận nhà"),
        para("NV tiếp nhận (hoặc quản trị viên) phân công: DeliveryService hỏi staff-service để chắc chắn người được chọn là nhân viên giao nhận; có thể đổi người khi hồ sơ còn "
             "Chờ phân công hoặc Đã phân công. Khi đơn đã Sẵn sàng giao, NV giao được phân công gọi cùng API chuyển bước PUT /api/processing/{orderId}/next hai lần: "
             "lần đầu đơn sang Đang giao, DeliveryService lấy hành trình mô phỏng 6 điểm từ nguồn GPS; lần sau đơn Hoàn tất và hồ sơ giao thành Đã giao. "
             "Vì xử lý và giao hàng cùng nằm trong processing-service, chưa Sẵn sàng giao thì chưa giao được; chưa phân công trả 400, NV giao khác bấm trả 403."),
        image(doc, DIA / "H3_4_seq_giao_nhan.png", max_height_cm=20),
        cap_fig("Hình 3.7. Biểu đồ tuần tự: phân công và giao tận nhà"),
        heading("3.5. Biểu đồ Class"),
        para("Trong kiến trúc microservices, mỗi service có mô hình lớp riêng; quan hệ giữa các service chỉ là lời gọi qua Feign client (đánh dấu «FeignClient»), "
             "không có quan hệ kế thừa hay liên kết trực tiếp giữa lớp của hai service [9]."),
        heading("3.5.1. Mô hình miền theo service"),
        para("Hình 3.8 là mô hình lớp miền (từ các nhóm dữ liệu ở mục 1.8), mỗi lớp ghi service sở hữu. Liên kết chỉ được vẽ giữa các lớp trong cùng một service; "
             "tham chiếu sang service khác được lưu bằng thuộc tính mã (ví dụ Order.branchId), đúng nguyên tắc Database per Service."),
        image(doc, DIA / "H3_11_domain_model.png", max_height_cm=12),
        cap_fig("Hình 3.8. Mô hình lớp miền, phân theo service sở hữu"),
        heading("3.5.2. catalog-service"),
        image(doc, DIA / "H3_5_class_catalog.png", max_height_cm=17),
        cap_fig("Hình 3.9. Biểu đồ lớp: catalog-service (Composite, Strategy, Prototype)"),
        heading("3.5.3. order-service"),
        image(doc, DIA / "H3_6_class_order.png", max_height_cm=17),
        cap_fig("Hình 3.10. Biểu đồ lớp: order-service (Builder, Facade, Feign client)"),
        heading("3.5.4. processing-service"),
        image(doc, DIA / "H3_7_class_processing.png", max_height_cm=17),
        cap_fig("Hình 3.11. Biểu đồ lớp: processing-service (State, Observer)"),
        heading("3.5.5. payment-service và notification-service"),
        image(doc, DIA / "H3_8_class_payment_notification.png", max_height_cm=17),
        cap_fig("Hình 3.12. Biểu đồ lớp: payment-service (Factory Method, Adapter) và notification-service (Adapter); SystemConfig thuộc laundry-common"),
        heading("3.5.6. branch-service và staff-service"),
        image(doc, DIA / "H3_12_class_branch_staff.png", max_height_cm=15),
        cap_fig("Hình 3.13. Biểu đồ lớp: branch-service (chi nhánh, kho) và staff-service (nhân viên, đăng nhập)"),
        cap_table("Bảng 3.7. Các lớp chính theo service"),
        table(["Service", "Lớp chính", "Vai trò"], [
            ("catalog-service", "ServiceComponent, BasicService, ServicePackage, PricingStrategy", "Dịch vụ, gói dịch vụ và cách tính giá"),
            ("order-service", "Order, OrderLine, OrderBuilder, OrderProcessFacade, Customer", "Đơn hàng với giá đã chụp, điều phối quy trình"),
            ("processing-service", "OrderProcessing, OrderState, OrderStatusPublisher, Delivery", "Trạng thái xử lý, sự kiện, giao nhận"),
            ("payment-service", "Payment, PaymentCreator, PaymentProcessor, TransferInfo, BankApiAdapter", "Thanh toán tiền mặt, chuyển khoản qua mã QR"),
            ("notification-service", "Notification, SmsSender, SmsSenderAdapter", "Thông báo cho khách"),
            ("branch-service", "Branch, Material, StockItem, StockVoucher (phiếu nhập/xuất)", "Chi nhánh và kho theo chi nhánh"),
            ("staff-service", "Employee, StaffService", "Nhân viên và tài khoản"),
        ], [2000, 4400, 2960]),
        heading("3.6. Biểu đồ State"),
        para("Hình 3.14 là máy trạng thái xử lý đơn – bản thiết kế của mẫu State: từ \"Đang giặt\" rẽ sang \"Đang ủi\" hoặc \"Sẵn sàng giao\" tùy đơn có dịch vụ là/ủi; "
             "từ \"Sẵn sàng giao\", đơn giao tận nhà sang \"Đang giao\" rồi \"Hoàn tất\" do NV giao được phân công thực hiện, đơn khách tự lấy sang thẳng \"Hoàn tất\" do NV tiếp nhận thực hiện; "
             "mỗi cạnh ghi vai trò được chuyển bước. Hình 3.15 là hai máy trạng thái thuộc hai service khác nhau: giao nhận (processing-service) "
             "và thanh toán (payment-service), thể hiện QĐ07."),
        image(doc, DIA / "H3_9_state_xu_ly.png", width_cm=15, max_height_cm=14),
        cap_fig("Hình 3.14. Biểu đồ state: trạng thái xử lý đơn"),
        image(doc, DIA / "H3_10_state_giao_nhan_thanh_toan.png", width_cm=15),
        cap_fig("Hình 3.15. Biểu đồ state: giao nhận và thanh toán"),
        heading("3.7. Kết luận chương 3"),
        para("Chương 3 đã xây dựng bộ biểu đồ UML gồm biểu đồ use case (14 ca sử dụng, chia hai nhóm; 4 ca được đặc tả chi tiết), 2 biểu đồ activity có phân làn, "
             "4 biểu đồ sequence thể hiện lời gọi qua Gateway và giữa các service, mô hình miền và 5 biểu đồ class theo service, 2 biểu đồ state. "
             "Tên lớp, phương thức và lời gọi trong biểu đồ khớp với mã nguồn ở Chương 5."),
    ]
    return flatten(out)


anchor_ch4 = P(370)
remove_range(330, 369)
insert_before(anchor_ch4, chapter3_tail())

# =====================================================================================
# CHƯƠNG 4 – cập nhật vị trí áp dụng theo service, Facade/Observer qua service, thêm mẫu microservice
# =====================================================================================
t41 = T(375)
POS = {"Singleton": "laundry-common", "Factory Method": "payment-service", "Builder": "order-service",
       "Prototype": "catalog-service", "Adapter": "payment-, notification-service", "Composite": "catalog-service",
       "Facade": "order-service", "Strategy": "catalog-service", "State": "processing-service",
       "Observer": "processing → notification"}
for row in t41.rows[1:]:
    name = row.cells[1].text.strip()
    if name in POS:
        set_cell(row.cells[3], POS[name])
    if name == "Facade":
        set_cell(row.cells[4], "Anh")

set_rich(P(371), "Mẫu thiết kế (Design Pattern) là lời giải đã được kiểm chứng cho một vấn đề thiết kế thường gặp [3]. Chương này trình bày 10 mẫu "
                 "thiết kế được áp dụng bên trong các service, thuộc ba nhóm: khởi tạo, cấu trúc và hành vi; sau đó là các mẫu kiến trúc microservice "
                 "(API Gateway, Service Discovery, Database per Service, Saga dạng đơn giản) được dùng ở mức toàn hệ thống.")
set_rich(P(382), "**Vị trí áp dụng.** Lớp SystemConfig nằm trong thư viện laundry-common. Mỗi service chạy trong một JVM riêng nên có một thể hiện SystemConfig "
                 "của riêng mình: branch-service đọc ngưỡng tồn kho mặc định, processing-service đọc số điểm GPS, notification-service đọc tên cửa hàng và cờ bật/tắt SMS.")
set_rich(P(404), "**Vị trí áp dụng.** payment-service (gói com.laundry.payment.domain). Số tiền do Facade ở order-service gửi sang; dưới đây là một Creator cụ thể và phần đăng ký.")
set_rich(P(423), "**Vị trí áp dụng.** order-service: OrderController dựng builder từ yêu cầu REST; addLine() gọi catalog-service qua CatalogClient để lấy báo giá; "
                 "chi tiết lời gọi ở Hình 3.4.")
set_rich(P(422), "**Giải pháp.** OrderBuilder cho gán từng thông tin bằng các phương thức nối chuỗi. Phương thức addLine() gọi catalog-service lấy báo giá và chụp đơn giá, "
                 "thành tiền vào OrderLine (QĐ06). Phương thức build() kiểm tra QĐ01, QĐ02, QĐ04 rồi mới tạo đối tượng Order bất biến.")
set_rich(P(439), "**Lợi ích và lưu ý.** Mã tạo đơn dễ đọc, các quy tắc kiểm tra tập trung một nơi và đối tượng Order tạo ra luôn hợp lệ, bất biến. Lưu ý Builder "
                 "phụ thuộc CatalogClient (lời gọi qua mạng) khi thêm dòng; nếu catalog-service không phản hồi thì không tạo được đơn và người dùng nhận thông báo 503.")
set_rich(P(444), "**Vị trí áp dụng.** catalog-service: API POST /api/catalog/packages/{id}/copy; ví dụ nhân bản gói \"Combo Giặt-Sấy-Là\" thành \"Combo Mùa hè\" với mức giảm 15%.")
set_rich(P(462), "**Vị trí áp dụng.** Gói integration của payment-service và notification-service; BankTransferPaymentProcessor và NotificationService chỉ làm việc với giao diện.")
set_rich(P(481), "**Vị trí áp dụng.** catalog-service; API báo giá trả về giá của dịch vụ đơn hay gói theo cùng một cách, nên order-service không cần phân biệt.")
set_rich(P(495), "Thành viên phụ trách: Cao Đức Anh. Ca kiểm thử: TC07, TC21, TC29, TC33.")
set_rich(P(496), "**Vấn đề.** Tạo một đơn hàng đòi hỏi phối hợp nhiều service: lấy giá (catalog-service), kiểm tra chi nhánh (branch-service), lưu đơn (order-service), "
                 "khởi tạo hồ sơ xử lý và giao nhận (processing-service), kéo theo thông báo (notification-service). Nếu giao diện tự gọi từng service thì logic điều phối "
                 "bị đặt ở phía trình duyệt, khó kiểm soát lỗi và dễ để lại dữ liệu lệch nhau khi một bước thất bại.")
set_rich(P(497), "**Giải pháp.** OrderProcessFacade trong order-service cung cấp các thao tác mức cao (receiveOrder, pay, summary, search, customerHistory) và che giấu việc phối hợp "
                 "giữa các service. OrderController giao các thao tác nghiệp vụ (tạo đơn, thu tiền, xem chi tiết) cho Facade; chỉ lấy OrderBuilder và đọc đơn trực tiếp qua OrderService. Nếu bước khởi tạo xử lý thất bại, Facade hủy đơn vừa tạo (bù trừ) để hai service không lệch dữ liệu; "
                 "summary() gộp dữ liệu từ processing-service và payment-service, service nào không phản hồi thì vẫn trả phần còn lại.")
set_rich(P(498), "**Vị trí áp dụng.** order-service, gói com.laundry.order.facade; luồng điều phối thể hiện ở Hình 3.4.")
set_rich(P(511), "**Lợi ích và lưu ý.** Giao diện chỉ cần một lời gọi để tạo đơn; quy trình phối hợp và xử lý lỗi nằm ở một chỗ trên máy chủ. Lưu ý Facade chỉ điều phối, "
                 "không chứa quy tắc nghiệp vụ (quy tắc nằm trong OrderBuilder, OrderService và các service khác), để không trở thành một lớp quá lớn.")
set_rich(P(517), "**Vị trí áp dụng.** catalog-service: ServiceComponent.priceFor() được gọi khi trả báo giá cho order-service.")
set_rich(P(534), "**Vị trí áp dụng.** processing-service. Mã của trạng thái Washing (rẽ nhánh theo requiresIroning) đã được trích ở Chương 5; dưới đây là lớp context.")
set_rich(P(549), "**Vấn đề.** Khi trạng thái đơn đổi, khách phải được thông báo (FR09); về sau có thể thêm bên quan tâm khác như ghi nhật ký. Nếu ProcessingService "
                 "gọi thẳng notification-service thì nghiệp vụ xử lý đơn phụ thuộc vào một service khác, và khi notification-service tắt thì việc xử lý đơn cũng lỗi.")
set_rich(P(550), "**Giải pháp.** OrderStatusPublisher (chủ thể) giữ danh sách OrderStatusListener. ProcessingService chỉ phát OrderStatusEvent qua publish(). "
                 "NotificationListener là Observer cụ thể: nó chuyển sự kiện thành lời gọi REST sang notification-service. Hàm publish() bắt lỗi của từng bên nhận "
                 "nên khi notification-service tắt, đơn vẫn chuyển trạng thái (TC16, TC32).")
set_rich(P(551), "**Vị trí áp dụng.** processing-service phát sự kiện (gói domain, observer, config); notification-service nhận yêu cầu; chi tiết lời gọi ở Hình 3.5.")
set_rich(P(569), "**Lợi ích và lưu ý.** ProcessingService không biết notification-service tồn tại; thêm bên nhận mới chỉ cần đăng ký thêm listener; lỗi gửi tin được cô lập. "
                 "Lưu ý thông báo hiện được gửi đồng bộ trong luồng xử lý; khi quy mô lớn có thể thay NotificationListener bằng listener gửi sự kiện vào message broker "
                 "mà không phải sửa ProcessingService.")

# Thay mã minh họa Facade và Observer bằng mã mới
anchor = P(510)
remove_range(502, 509)
insert_before(anchor, code([
    "public Order receiveOrder(CurrentUser actor, OrderBuilder builder) {",
    "    Order order = orders.create(actor, builder);          // lưu đơn ở order-service",
    "    Customer c = customers.get(order.customerId());",
    "    try {",
    "        processing.start(new ProcessingClient.StartRequest(order.id(), c.id(), c.phone(),",
    "            order.branchId(), order.requiresIroning(),",
    "            order.homeDelivery(), order.deliveryAddress())); // REST sang processing-service",
    "    } catch (RuntimeException e) {",
    "        orders.discard(order.id());                         // bù trừ: hủy đơn vừa tạo",
    "        throw e;",
    "    }",
    "    return order;",
    "}"])[:-1])
anchor = P(568)
remove_range(555, 567)
insert_before(anchor, code([
    "// ObserverConfig – lắp ráp Observer khi processing-service khởi động",
    "@Bean",
    "public OrderStatusPublisher orderStatusPublisher(NotificationListener notificationListener) {",
    "    OrderStatusPublisher publisher = new OrderStatusPublisher();",
    "    publisher.subscribe(notificationListener);",
    "    return publisher;",
    "}",
    "",
    "// NotificationListener – Observer cụ thể, gọi REST sang notification-service",
    "public void onStatusChanged(OrderStatusEvent e) {",
    "    client.orderStatusChanged(new NotificationClient.OrderStatusNotice(",
    "        e.orderId(), e.customerId(), e.customerPhone(), e.to().name(), e.to().label()));",
    "}"])[:-1])


def microservice_patterns():
    rows = [
        ("API Gateway", "Giao diện phải biết địa chỉ của 7 service; mỗi service phải tự xử lý CORS, lỗi kết nối",
         "Một cổng vào duy nhất (8080) định tuyến theo đường dẫn /api/** tới service, trả lỗi 503 thống nhất", "api-gateway"),
        ("Service Discovery", "Địa chỉ, cổng của service có thể thay đổi; có thể chạy nhiều bản sao",
         "Service tự đăng ký tên với Eureka; Gateway và Feign client tra cứu theo tên và cân bằng tải", "discovery-server, mọi service"),
        ("Database per Service", "Dùng chung CSDL làm các service phụ thuộc nhau qua cấu trúc bảng",
         "Mỗi service sở hữu dữ liệu riêng; cần dữ liệu khác thì gọi API; QĐ06 bằng sao chép giá", "Mọi service"),
        ("Saga (dạng đơn giản)", "Tạo đơn ghi dữ liệu ở hai service; bước sau lỗi thì dữ liệu lệch",
         "Facade điều phối; processing-service lỗi thì hủy đơn vừa tạo (giao dịch bù trừ)", "order-service"),
    ]
    out = [
        heading("4.5. Các mẫu kiến trúc microservice"),
        para("Ngoài các mẫu thiết kế ở mức lớp, hệ thống dùng các mẫu kiến trúc microservice ở Bảng 4.2: API Gateway và Service Discovery được giới thiệu trong bài giảng [1]; "
             "Database per Service và Saga tham khảo [13]. Bù trừ hiện chưa xử lý trường hợp processing-service đã tạo hồ sơ nhưng phản hồi quá thời gian chờ "
             "(có thể để lại hồ sơ mồ côi); hướng xử lý là cho processing-service API hủy hồ sơ hoặc dùng Saga qua message broker."),
        cap_table("Bảng 4.2. Các mẫu kiến trúc microservice"),
        table(["Mẫu", "Vấn đề", "Giải pháp trong hệ thống", "Vị trí"], rows, [1700, 2900, 3160, 1600]),
        para("Đoạn cấu hình định tuyến của API Gateway (application.yml) – địa chỉ lb://ten-service nghĩa là Gateway hỏi Eureka để tìm service:"),
        code(["spring.cloud.gateway.routes:",
              "  - id: catalog-service",
              "    uri: lb://catalog-service",
              "    predicates: [ Path=/api/catalog/** ]",
              "  - id: order-service",
              "    uri: lb://order-service",
              "    predicates: [ Path=/api/customers/**,/api/orders/**,/api/reports/** ]"]),
        para("Lời gọi giữa service bằng OpenFeign – chỉ cần khai báo interface theo tên service đăng ký trong Eureka:"),
        code(["@FeignClient(name = \"catalog-service\")",
              "public interface CatalogClient {",
              "    @GetMapping(\"/api/catalog/services/{id}/quote\")",
              "    Quote quote(@PathVariable(\"id\") String serviceId, @RequestParam(\"quantity\") double quantity);",
              "}"]),
    ]
    return flatten(out)


insert_before(P(570), microservice_patterns())
set_rich(P(570), "**4.6. Phối hợp các mẫu trong một luồng nghiệp vụ**")
set_rich(P(575), "**4.7. Đánh giá việc áp dụng**")
set_rich(P(580), "**4.8. Kết luận chương 4**")
set_rich(P(571), "Các mẫu thiết kế không đứng riêng lẻ mà phối hợp với nhau trong cùng một luồng, kể cả khi luồng đi qua nhiều service. "
                 "Bảng 4.3 theo dõi luồng tạo một đơn giao tận nhà rồi thanh toán chuyển khoản, chỉ ra mẫu nào tham gia ở từng bước.")
for i in (572, 577):
    t = text_of(i)
    set_rich(P(i), t.replace("Bảng 4.3", "Bảng 4.4").replace("Bảng 4.2", "Bảng 4.3"))
t = text_of(576)
set_rich(P(576), t.replace("Bảng 4.3", "Bảng 4.4"))
set_rich(P(581), "Chương 4 đã phân tích 10 mẫu thiết kế thuộc ba nhóm, mỗi mẫu gắn với một vấn đề cụ thể và một service cụ thể, có sơ đồ lớp, mã minh họa trích "
                 "từ mã nguồn và ca kiểm thử chứng minh; đồng thời trình bày các mẫu kiến trúc microservice ở mức toàn hệ thống. Các mẫu phối hợp với nhau "
                 "trong cùng luồng nghiệp vụ, kể cả khi luồng đi qua nhiều service.")

# =====================================================================================
# CHƯƠNG 5 – viết lại
# =====================================================================================
UNIT_TESTS = [
    ("TC01", "Singleton", "laundry-common", "getInstance() luôn trả về cùng một đối tượng"),
    ("TC02", "Composite", "catalog", "Giá Combo = (25.000 + 10.000 + 18.000) giảm 10% = 47.700 đ/kg"),
    ("TC03", "Composite", "catalog", "Thêm dịch vụ tính theo món vào gói tính theo kg bị từ chối"),
    ("TC04", "Strategy", "catalog", "2,5 kg giặt thường = 62.500 đ"),
    ("TC05", "Strategy", "catalog", "3 món = 36.000 đ; 2,5 món bị từ chối"),
    ("TC06", "Prototype", "catalog", "Bản sao giảm 15% = 45.050 đ; gói gốc vẫn 47.700 đ"),
    ("TC07", "Builder, Facade", "order", "Đơn giặt 5 kg + ủi 3 món: DH001, 2 dòng, 161.000 đ; được gửi sang processing"),
    ("TC08", "Builder", "order", "Đơn không có dịch vụ bị từ chối"),
    ("TC09", "QĐ02", "order", "Đơn giao tận nhà thiếu địa chỉ giao bị từ chối; đủ địa chỉ thì tạo được và báo sang processing"),
    ("TC10", "QĐ06", "order", "Catalog tăng giá giặt thường lên 28.000 đ/kg: đơn cũ giữ 161.000 đ, đơn mới 1 kg = 28.000 đ"),
    ("TC11", "QĐ04", "order, branch", "Chi nhánh ngừng hoạt động thì không tạo được đơn; chỉ quản trị viên được khóa/thêm chi nhánh"),
    ("TC12", "State", "processing", "Đơn có ủi, khách tự lấy: NV xử lý qua 3 bước, NV tiếp nhận hoàn tất; lịch sử 5 lần"),
    ("TC13", "State", "processing", "Đơn chỉ giặt bỏ qua bước Đang ủi (Đang giặt → Sẵn sàng giao)"),
    ("TC14", "State", "processing", "Chuyển trạng thái khi đã hoàn tất bị từ chối"),
    ("TC15", "Observer, Adapter", "processing, notification", "4 sự kiện → 4 thông báo, 4 SMS tới +84901234567"),
    ("TC16", "Observer", "processing", "Bên nhận lỗi: đơn vẫn chuyển trạng thái, ghi nhận 1 lần lỗi"),
    ("TC17", "Adapter", "notification", "SMS lỗi 500: thông báo ghi nhận chưa gửi được"),
    ("TC18", "Factory Method", "payment", "Tiền mặt, chuyển khoản: Đã thanh toán, mã TM-/CK-"),
    ("TC19", "Adapter", "payment", "Tạo QR đúng số tiền, nội dung; khách chuyển → ngân hàng xác nhận → Đã thanh toán, mã FT..."),
    ("TC20", "Adapter", "payment", "Ngân hàng chưa nhận / nhận thiếu → vẫn Chưa thanh toán; chuyển đủ thì xác nhận thành công"),
    ("TC22", "QĐ07", "payment", "Thanh toán lại đơn đã thanh toán bị từ chối"),
    ("TC23", "Giao tận nhà, GPS", "processing", "Phân công → NV xử lý đến Sẵn sàng giao → NV giao: Đang giao (6 điểm GPS) → Hoàn tất; hồ sơ giao Đã giao"),
    ("TC24", "Giao tận nhà", "processing", "Chỉ NV tiếp nhận/quản trị được phân công; phân công sai vai trò bị từ chối; chưa phân công thì chưa giao được; NV giao khác bị từ chối quyền; đang giao thì không đổi người"),
    ("TC25", "Phân quyền", "laundry-common", "Ma trận khớp Bảng 2.5: 11 thao tác, 13 xem, 26 không"),
    ("TC26", "Phân quyền", "order, catalog", "NV xử lý tạo đơn, NV tiếp nhận đổi giá, NV giao nhận xem báo cáo đều bị từ chối"),
    ("TC27", "Khách hàng", "order", "Trùng số điện thoại bị từ chối; tìm \"Văn\" ra Nguyễn Văn An"),
    ("TC28", "QĐ05", "branch", "Phiếu nhập 20, phiếu xuất 15 → tồn 5 có cảnh báo; phiếu xuất 100 bị từ chối"),
    ("TC29", "QĐ04, báo cáo", "order", "CN1: 2 đơn, doanh thu đã thu 161.000 đ; CN2: 1 đơn, 28.000 đ"),
    ("TC30", "FR03", "order", "Khách An có 2 đơn, khách Bình chưa có đơn"),
    ("TC36", "Facade (bù trừ)", "order", "processing-service lỗi: không để lại đơn; đơn thất bại vì quy tắc không làm nhảy mã đơn"),
    ("TC40", "FR04, Facade", "order", "Lọc đơn: theo khách An ra 2 đơn; theo Đang giặt ra 1 đơn (trạng thái lấy từ processing-service); trạng thái sai bị từ chối"),
    ("TC41", "Database per Service", "order", "Mở lại file SQLite sau khi khởi động lại: đơn, dòng đơn và giá đã chụp còn nguyên; mã đơn mới không trùng"),
    ("TC42", "State + lưu trữ", "processing", "Sau khi khởi động lại: trạng thái, lịch sử, giao nhận và GPS còn nguyên; đơn chuyển tiếp đúng (State được dựng lại)"),
    ("TC37", "Phân quyền theo bước", "processing", "Chỉ NV xử lý giặt/ủi; chỉ NV giao nhận giao tận nhà; chỉ NV tiếp nhận hoàn tất đơn khách tự lấy; sai vai trò → 403"),
    ("TC43", "QĐ05, phiếu kho", "branch", "Phiếu xuất nhiều dòng có một dòng vượt tồn: cả phiếu bị từ chối, không dòng nào bị trừ, không cấp mã phiếu"),
    ("TC44", "Lịch sử phiếu", "branch", "Lịch sử mới nhất trước, có tồn sau phiếu và người lập; lọc theo loại, vật tư; xem chi tiết phiếu"),
    ("–", "Phân quyền", "order, processing, payment, staff", "NV kho không xem được đơn, khách; NV xử lý không thu tiền, không khởi tạo hồ sơ; NV tiếp nhận không lập được phiếu kho; đăng nhập sai trả 401"),
    ("–", "Kiểm tra đầu vào", "catalog, order, processing, staff", "Số lượng NaN/vô cực/>1000, đơn giá quá lớn, phương thức thanh toán sai, mã đơn sai định dạng, trùng tên đăng nhập có dấu cách; phiếu kho thiếu loại, không có dòng, số lượng ≤ 0, vật tư lặp"),
]
E2E_TESTS = [
    ("TC31", "Eureka, Gateway", "8 ứng dụng (7 service + Gateway) đăng ký với Eureka; gọi API qua cổng 8080", "Đạt"),
    ("TC21", "QĐ07 qua 2 service", "Thanh toán khi đơn đang xử lý; xử lý tiếp khi đã thanh toán, NV tiếp nhận hoàn tất đơn khách tự lấy: hai trạng thái độc lập", "Đạt"),
    ("TC34", "QĐ06 qua 2 service", "Đổi giá ở catalog-service: đơn cũ giữ 161.000 đ, đơn mới 28.000 đ", "Đạt"),
    ("TC35", "Phân quyền qua Gateway", "NV xử lý gọi API tạo đơn → 403", "Đạt"),
    ("TC32", "Cô lập lỗi", "Tắt notification-service (chờ Eureka gỡ, khoảng 40 giây) rồi chuyển trạng thái: đơn vẫn sang Đang giặt, số lần gửi thông báo lỗi tăng", "Đạt"),
    ("TC33", "Cô lập lỗi", "Tắt catalog-service rồi tạo đơn: 503 \"Service catalog-service hiện không khả dụng.\"; API khách hàng vẫn 200", "Đạt"),
    ("TC38", "Bảo vệ API nội bộ", "Gọi POST /api/payments, /api/processing, /api/notifications/order-status qua Gateway → 403", "Đạt"),
    ("TC39", "Xác thực", "Không đăng nhập → 401; NV kho xem khách hàng → 403", "Đạt"),
    ("E2E-01..05", "Luồng chính", "Tạo đơn, khởi tạo xử lý, 4 thông báo; giao tận nhà (NV giao bấm bước giặt → 403, chưa phân công → 400) với 6 điểm GPS; báo cáo gộp 3 service", "Đạt"),
    ("E2E-06", "Phiếu kho qua Gateway", "NV kho lập phiếu nhập/xuất, phiếu xuất vượt tồn bị từ chối cả phiếu, lịch sử phiếu đúng", "Đạt"),
]


def chapter5():
    out = [
        chapter("CHƯƠNG 5. CÀI ĐẶT, KIỂM THỬ VÀ DEMO"),
        para("Chương này trình bày bản cài đặt hệ thống theo kiến trúc Microservices ở Chương 2: công nghệ sử dụng, cấu trúc mã nguồn, cách cài đặt các điểm kiến trúc "
             "chính, danh sách API, cách các quy tắc nghiệp vụ được thể hiện trong mã, kết quả kiểm thử và kịch bản trình diễn."),
        heading("5.1. Môi trường và công nghệ"),
        cap_table("Bảng 5.1. Công nghệ sử dụng"),
        table(["Thành phần", "Công nghệ", "Ghi chú"], [
            ("Ngôn ngữ, nền tảng", "Java 17, Spring Boot 3.3.4 [14]", "Mỗi service là một ứng dụng Spring Boot độc lập"),
            ("API Gateway", "Spring Cloud Gateway 2023.0.3", "Định tuyến lb://, phục vụ giao diện web"),
            ("Service Discovery", "Netflix Eureka (Spring Cloud)", "Bảng điều khiển tại http://localhost:8761"),
            ("Gọi REST giữa service", "Spring Cloud OpenFeign + LoadBalancer", "Thời gian chờ: kết nối 2 giây, đọc 5 giây"),
            ("Giao diện", "HTML, CSS, JavaScript thuần; Leaflet (bản đồ)", "Một trang, nhiều tab theo vai trò"),
            ("Lưu trữ dữ liệu", "SQLite (sqlite-jdbc 3.45) + Spring JdbcTemplate", "Mỗi service một file data/<tên>.db; reset-data.bat xóa để về dữ liệu mẫu"),
            ("Xây dựng, kiểm thử", "Maven 3.9 (multi-module), JUnit 5, Python 3 (kiểm thử đầu-cuối)", "build.bat, start-all.bat, run-e2e.bat"),
            ("Sơ đồ", "Mermaid", "Mã nguồn sơ đồ trong thư mục diagrams/src"),
        ], [2300, 3300, 3760]),
        heading("5.2. Cấu trúc mã nguồn"),
        para("Mã nguồn là một project Maven gồm 10 module: 7 service nghiệp vụ, API Gateway, Eureka và thư viện dùng chung, tổng cộng 129 tệp Java (khoảng 4.900 dòng) "
             "cùng 9 tệp kiểm thử. Mọi service có cùng cấu trúc gói: controller → service → domain → repository, thêm client (Feign) và integration (hệ thống ngoài giả lập)."),
        cap_table("Bảng 5.2. Các module và lớp chính"),
        table(["Module", "Gói", "Lớp chính"], [
            ("laundry-common", "common, security, web, feign", "SystemConfig, AuthorizationService, AccessPolicy, CurrentUser, GlobalExceptionHandler, FeignSupportConfig"),
            ("discovery-server", "discovery", "DiscoveryServerApplication (@EnableEurekaServer)"),
            ("api-gateway", "gateway; static", "ApiGatewayApplication, InternalApiFilter, GatewayErrorHandler, HomePageNoCacheFilter; index.html, app.js"),
            ("staff-service", "staff.*", "Employee, StaffService, StaffController"),
            ("branch-service", "branch.*", "Branch, StockItem, StockVoucher, BranchService, InventoryService, BranchController"),
            ("catalog-service", "catalog.*", "ServiceComponent, BasicService, ServicePackage, PricingStrategy, CatalogService"),
            ("order-service", "order.*", "OrderBuilder, Order, OrderService, OrderProcessFacade, ReportService, CatalogClient, ProcessingClient, PaymentClient"),
            ("processing-service", "processing.*", "OrderProcessing, OrderStates, OrderStatusPublisher, NotificationListener, DeliveryService, SimulatedGpsProvider"),
            ("payment-service", "payment.*", "PaymentCreator, PaymentCreators, PaymentProcessor, TransferInfo, BankApiAdapter, ExternalBankApi"),
            ("notification-service", "notification.*", "NotificationService, SmsSenderAdapter, ExternalSmsApi"),
        ], [2000, 2100, 5260]),
        heading("5.3. Cài đặt các điểm kiến trúc chính"),
        heading("5.3.1. Đăng ký với Eureka và định tuyến ở Gateway"),
        para("Mỗi service chỉ cần thư viện Eureka Client và địa chỉ Eureka trong application.yml; khi khởi động, service tự đăng ký tên (spring.application.name). "
             "Gateway định tuyến theo bảng route ở mục 4.5 và có GatewayErrorHandler trả 503 kèm thông báo khi service đích không khả dụng."),
        code(["eureka:",
              "  client:",
              "    service-url.defaultZone: http://localhost:8761/eureka",
              "    registry-fetch-interval-seconds: 5",
              "  instance:",
              "    lease-renewal-interval-in-seconds: 5      # nhịp tim mỗi 5 giây"]),
        heading("5.3.2. Chuyển tiếp người dùng và xử lý lỗi khi gọi service khác"),
        para("FeignSupportConfig trong thư viện dùng chung thêm hai điều cho mọi lời gọi Feign: chép header X-User-* của yêu cầu hiện tại sang yêu cầu gọi đi, và đọc "
             "lỗi dạng JSON của service được gọi để ném lại đúng thông điệp. GlobalExceptionHandler chuyển lỗi thành mã HTTP: lỗi nghiệp vụ 400, chưa đăng nhập 401, "
             "không có quyền 403, không tìm thấy 404, service phụ thuộc không phản hồi 503. Ở Gateway, InternalApiFilter chặn các API nội bộ (403)."),
        code(["@Bean",
              "public RequestInterceptor forwardUserHeaders() {",
              "    return template -> {",
              "        if (RequestContextHolder.getRequestAttributes() instanceof ServletRequestAttributes attrs) {",
              "            HttpServletRequest req = attrs.getRequest();",
              "            for (String h : new String[] {UserHeaders.USER_ID, UserHeaders.USER_ROLE, UserHeaders.USER_BRANCH}) {",
              "                String v = req.getHeader(h);",
              "                if (v != null) {",
              "                    template.header(h, v);",
              "                }",
              "            }",
              "        }",
              "    };",
              "}"]),
        heading("5.3.3. Mẫu State trong processing-service"),
        para("Mỗi trạng thái tự quyết định trạng thái kế tiếp; trạng thái Washing rẽ nhánh theo việc đơn có dịch vụ là/ủi (thông tin này do order-service gửi sang khi khởi tạo):"),
        code(["public static final class Washing implements OrderState {",
              "    public StatusCode code() { return StatusCode.WASHING; }",
              "    public OrderState next(OrderProcessing ctx) {",
              "        return ctx.requiresIroning() ? new Ironing() : new Ready();",
              "    }",
              "}"]),
        heading("5.4. Danh sách API"),
        para("Toàn bộ API được gọi qua Gateway tại http://localhost:8080 (Bảng 5.3); ba API ghi chú \"nội bộ\" chỉ dành cho service gọi service. Danh sách đầy đủ ở Phụ lục B."),
        cap_table("Bảng 5.3. API chính của các service"),
        table(["Service", "API", "Chức năng"], [
            ("staff", "POST /api/auth/login; GET /api/staff, /api/staff/{id}", "Đăng nhập; danh sách, tra cứu nhân viên"),
            ("branch", "GET /api/branches; GET /api/inventory/{branchId}; POST, GET .../{branchId}/vouchers; GET .../vouchers/{id}", "Chi nhánh; tồn kho, phiếu nhập/xuất, lịch sử phiếu"),
            ("catalog", "GET /api/catalog/services; GET .../{id}/quote; PUT .../{id}/price; POST /api/catalog/packages/{id}/copy", "Dịch vụ, báo giá, đổi giá, nhân bản gói"),
            ("order", "POST/GET /api/orders; GET /api/orders/{id}/summary; POST /api/orders/{id}/payments; GET /api/reports/branches", "Tạo, tra cứu, lọc đơn (?customerId, ?status); chi tiết đơn; thu tiền; báo cáo"),
            ("processing", "POST /api/processing (nội bộ); PUT /api/processing/{orderId}/next; PUT /api/deliveries/{orderId}/assign", "Khởi tạo hồ sơ; chuyển trạng thái (kể cả bắt đầu giao, đã giao); phân công giao hàng"),
            ("payment", "POST /api/payments (nội bộ); GET /api/payments/order/{orderId}", "Thanh toán; trạng thái thanh toán của đơn"),
            ("notification", "POST /api/notifications/order-status (nội bộ); GET /api/notifications", "Nhận sự kiện đổi trạng thái; lịch sử thông báo"),
        ], [1400, 5100, 2860]),
        heading("5.5. Cài đặt các quy tắc nghiệp vụ"),
        cap_table("Bảng 5.4. Vị trí cài đặt các quy tắc nghiệp vụ"),
        table(["Quy tắc", "Vị trí cài đặt", "Ca kiểm thử"], [
            ("QĐ01 – hình thức nhận lại đồ", "ReceiveMethod AT_STORE, HOME_DELIVERY (order-service); processing-service chỉ tạo hồ sơ giao với HOME_DELIVERY", "TC09, E2E-04"),
            ("QĐ02 – địa chỉ giao, NV phụ trách", "OrderBuilder.build() và DeliveryService.create() bắt buộc địa chỉ giao; checkAssignedCourier() chỉ cho NV được phân công giao", "TC09, TC23, TC24"),
            ("QĐ03 – GPS mô phỏng", "GpsProvider, SimulatedGpsProvider (processing-service) sinh 6 điểm khi bắt đầu giao; bản đồ Leaflet ở giao diện. Vai trò từng bước ở OrderState.performer(), kiểm tra trong ProcessingService.advance()", "TC23, TC37"),
            ("QĐ04 – đơn thuộc chi nhánh", "OrderBuilder bắt buộc chi nhánh; OrderService gọi branch-service kiểm tra đang hoạt động", "TC11, TC29"),
            ("QĐ05 – kho theo chi nhánh, qua phiếu", "StockItem theo cặp (chi nhánh, vật tư); InventoryService.createVoucher() lập StockVoucher nhiều dòng, ghi trọn vẹn, không sửa/xóa", "TC28, TC43, TC44, E2E-06"),
            ("QĐ06 – lưu giá lúc tạo đơn", "OrderBuilder.addLine() chép đơn giá, thành tiền từ catalog-service vào OrderLine của order-service", "TC10, TC34"),
            ("QĐ07 – trạng thái độc lập", "Trạng thái xử lý ở processing-service, thanh toán ở payment-service", "TC21, TC22"),
        ], [2300, 5360, 1700]),
        heading("5.6. Kiểm thử"),
        heading("5.6.1. Kiểm thử đơn vị trong từng service"),
        para("Các ca TC01–TC30 xây dựng ở giai đoạn thiết kế được giữ nguyên mã và kết quả mong đợi, chuyển sang JUnit 5 trong service tương ứng (riêng TC21 cần hai service "
             "nên được kiểm ở mức đầu-cuối). Khi kiểm thử một service, các service khác được thay bằng bản giả (fake) cài đặt cùng interface Feign, nên mỗi service kiểm thử "
             "được độc lập. CSDL trong kiểm thử là SQLite trong bộ nhớ (mỗi ca một CSDL sạch); riêng TC41, TC42 dùng file tạm để kiểm tra dữ liệu còn sau khi khởi động lại. Kết quả: **45/45 phương thức JUnit đạt** (mvn clean package), bao phủ 29 mã TC01–TC30 (trừ TC21), bảy ca bổ sung TC36, TC37, TC40, TC41, TC42, TC43, TC44 và các ca về phân quyền, "
             "kiểm tra đầu vào; một số mã (TC11, TC15, TC26) được kiểm ở hai service."),
        cap_table("Bảng 5.5. Kết quả kiểm thử đơn vị"),
        table(["Mã", "Nhóm", "Service", "Nội dung và kết quả mong đợi", "Kết quả"],
              [r + ("Đạt",) for r in UNIT_TESTS], [700, 1500, 1500, 4860, 800]),
        heading("5.6.2. Kiểm thử đầu-cuối và kiểm thử kiến trúc"),
        para("Khi toàn bộ hệ thống đang chạy, script e2e/e2e_test.py gọi API qua Gateway như người dùng thật. Các ca TC32, TC33 kiểm tra khả năng cô lập lỗi bằng cách tắt hẳn "
             "một service (chạy với tham số --failover). Kết quả: **12/12 ca tự động đạt**, TC32 và TC33 đạt."),
        cap_table("Bảng 5.6. Kết quả kiểm thử đầu-cuối"),
        table(["Mã", "Nhóm", "Nội dung và kết quả quan sát", "Kết quả"], E2E_TESTS, [1200, 1900, 5360, 900]),
        heading("5.7. Demo"),
        cap_table("Bảng 5.7. Kịch bản demo"),
        table(["Bước", "Thao tác", "Điểm minh họa"], [
            ("1", "Chạy start-all.bat, mở Eureka dashboard", "8 ứng dụng đã đăng ký (Service Discovery)"),
            ("2", "Đăng nhập NV tiếp nhận (tài khoản letan), tạo đơn giặt 5 kg + ủi 3 món", "API Gateway, Builder, chụp giá từ catalog-service"),
            ("3", "Quản trị đổi giá giặt thường, xem lại đơn cũ", "QĐ06 qua hai service"),
            ("4", "Đăng nhập NV xử lý (xuly), chuyển trạng thái đơn tới Sẵn sàng giao; NV tiếp nhận hoàn tất đơn khách tự lấy; mở tab Thông báo", "State (vai trò từng bước), Observer, Adapter SMS"),
            ("5", "NV tiếp nhận chọn chuyển khoản, hiện mã QR; xác nhận trước khi khách chuyển → chưa nhận được tiền; giả lập khách chuyển rồi xác nhận → thành công", "Factory Method, Adapter; QĐ07"),
            ("6", "Tạo đơn giao tận nhà; NV tiếp nhận phân công; NV xử lý giặt đến Sẵn sàng giao; NV giao bấm Bắt đầu giao → Đã giao xong, xem bản đồ", "Giao tận nhà, gọi staff-service, GPS, phân quyền theo bước"),
            ("7", "Đóng cửa sổ notification-service, chuyển trạng thái đơn", "Cô lập lỗi (NFR10)"),
            ("8", "Đóng cửa sổ catalog-service, thử tạo đơn; bật lại", "Thông báo 503, các chức năng khác vẫn chạy; triển khai độc lập"),
            ("9", "NV kho lập phiếu nhập/xuất, xem lịch sử phiếu; quản trị xem báo cáo", "QĐ05; báo cáo gộp dữ liệu từ 3 service"),
        ], [700, 4860, 3800]),
        image(doc, SHOT / "02_don_hang_chi_tiet.png", width_cm=15.5),
        cap_fig("Hình 5.1. Màn hình đơn hàng và chi tiết đơn (Facade gộp trạng thái xử lý và thanh toán)"),
        image(doc, SHOT / "03_xu_ly_don_state.png", width_cm=15.5),
        cap_fig("Hình 5.2. Màn hình xử lý đơn (State)"),
        image(doc, SHOT / "04_giao_nhan_gps.png", width_cm=15.5),
        cap_fig("Hình 5.3. Màn hình giao nhận và hành trình GPS mô phỏng"),
        image(doc, SHOT / "05_dich_vu_composite.png", width_cm=15.5),
        cap_fig("Hình 5.4. Màn hình dịch vụ, gói dịch vụ và bảng giá (Composite, Prototype)"),
        image(doc, SHOT / "06_thong_bao_observer.png", width_cm=15.5),
        cap_fig("Hình 5.5. Thông báo gửi cho khách (Observer, Adapter SMS)"),
        image(doc, SHOT / "10_eureka_dashboard.png", width_cm=15.5),
        cap_fig("Hình 5.6. Eureka dashboard: các service đã đăng ký"),
        heading("5.8. Đánh giá mức đáp ứng yêu cầu"),
        cap_table("Bảng 5.8. Mức đáp ứng các yêu cầu chức năng"),
        table(["Mã", "Yêu cầu", "Mức đáp ứng", "Service"], [
            ("FR01, FR02", "Dịch vụ, bảng giá", "Một phần: thêm dịch vụ, đổi giá, tạo và nhân bản gói, tính giá kg/món; chưa có sửa tên, tìm kiếm, ngừng cung cấp dịch vụ", "catalog"),
            ("FR03", "Khách hàng", "Đầy đủ: thêm, sửa, tìm kiếm, lịch sử đơn", "order"),
            ("FR04", "Tiếp nhận đơn", "Đầy đủ: tạo đơn hai hình thức trả đồ (khách tự lấy, giao tận nhà), chụp giá, kiểm tra chi nhánh; tra cứu theo mã đơn; lọc đơn theo khách hàng và trạng thái xử lý", "order"),
            ("FR05", "Xử lý đơn", "Đầy đủ: 6 trạng thái (Đang giao chỉ có ở đơn giao tận nhà), mỗi bước đúng vai trò, lịch sử", "processing"),
            ("FR06, FR07", "Giao nhận, GPS", "Đầy đủ ở mức mô phỏng: phân công, giao tận nhà, bản đồ hành trình", "processing"),
            ("FR08", "Thanh toán", "Đầy đủ ở mức mô phỏng: tiền mặt, chuyển khoản qua mã QR, ngân hàng giả lập", "payment"),
            ("FR09", "Thông báo", "Đầy đủ ở mức mô phỏng: SMS giả lập, lưu lịch sử", "notification"),
            ("FR10", "Nhân viên", "Một phần: đăng nhập, thêm, xem nhân viên; chưa có sửa/khóa tài khoản", "staff"),
            ("FR11", "Chi nhánh, kho", "Một phần: thêm chi nhánh, bật/tắt hoạt động (chưa sửa thông tin); kho: phiếu nhập/xuất nhiều dòng, lịch sử phiếu, tồn, cảnh báo", "branch"),
            ("FR12", "Báo cáo", "Đầy đủ ở mức cơ bản: doanh thu, số đơn theo chi nhánh, mức sử dụng dịch vụ", "order"),
        ], [1300, 1900, 4860, 1300]),
        heading("5.9. Kết luận chương 5"),
        para("Hệ thống được cài đặt đúng theo kiến trúc Microservices của Chương 2: 7 service nghiệp vụ, API Gateway, Eureka và giao diện web; 10 mẫu thiết kế, 7 quy tắc "
             "nghiệp vụ và ma trận phân quyền được thể hiện trong mã nguồn. 45 phương thức kiểm thử đơn vị và 12 ca kiểm thử đầu-cuối đều đạt, trong đó có các ca chứng minh "
             "lợi ích của kiến trúc: dữ liệu giá giữ đúng giữa hai service, trạng thái xử lý và thanh toán độc lập, và một service tắt không làm hệ thống ngừng hoạt động."),
    ]
    return flatten(out)


anchor_kl = P(698)
remove_range(582, 697)
insert_before(anchor_kl, chapter5())

# =====================================================================================
# KẾT LUẬN, TÀI LIỆU THAM KHẢO, PHỤ LỤC
# =====================================================================================
conclusion = [
    heading("1. Kết quả đạt được"),
    bullet("**Áp dụng kiến trúc và mẫu thiết kế:** so sánh bốn phong cách kiến trúc và chọn Microservices với API Gateway, Service Discovery; áp dụng 10 mẫu thiết kế "
           "bên trong các service và 3 mẫu kiến trúc microservice, mỗi mẫu gắn với một vấn đề cụ thể."),
    bullet("**Thực hiện các hoạt động trong pha thiết kế:** đặc tả yêu cầu (Chương 1), thiết kế kiến trúc (Chương 2), thiết kế bằng UML (Chương 3), áp dụng mẫu thiết kế "
           "(Chương 4) và kiểm chứng bằng cài đặt (Chương 5)."),
    bullet("**Sản phẩm kiểm chứng được:** 10 module Maven, giao diện web, CSDL SQLite riêng cho từng service, 45/45 phương thức kiểm thử đơn vị và 12/12 ca kiểm thử đầu-cuối đạt, kịch bản demo 9 bước."),
    bullet("**Kết quả của từng thành viên:** mỗi thành viên sở hữu một nhóm service cùng các mẫu thiết kế bên trong (Phụ lục D), trình bày được từ yêu cầu, sơ đồ đến mã và kiểm thử."),
    heading("2. Hạn chế"),
    bullet("SQLite chỉ phù hợp chạy trên một máy; mã do bộ đếm trong từng tiến trình cấp nên chưa chạy được nhiều bản sao của một service."),
    bullet("Xác thực bằng header sau đăng nhập chỉ ở mức minh họa: gọi thẳng cổng của service (bỏ qua Gateway) có thể tự khai vai trò; ngân hàng, SMS và GPS đều là giả lập; mã QR chưa theo chuẩn VietQR."),
    bullet("Các service giao tiếp đồng bộ; khi một service phụ thuộc tắt thì chức năng cần nó tạm thời không dùng được (dù không làm sập service khác), và khi notification-service treo "
           "thì chuyển trạng thái phải chờ hết thời gian chờ."),
    bullet("Bù trừ khi tạo đơn chưa xử lý trường hợp processing-service đã tạo hồ sơ nhưng phản hồi quá thời gian chờ."),
    bullet("Chưa kiểm thử hiệu năng, chưa đóng gói container."),
    heading("3. Hướng phát triển"),
    bullet("Chuyển Repository từ SQLite sang CSDL máy chủ riêng cho từng service (PostgreSQL/MySQL), sinh mã bằng sequence/UUID để chạy nhiều bản sao."),
    bullet("Dùng JWT kiểm tra tại API Gateway; bổ sung quản lý tài khoản đầy đủ."),
    bullet("Chuyển thông báo sang message broker (RabbitMQ/Kafka) bằng cách thay NotificationListener; thêm Circuit Breaker cho các lời gọi đồng bộ."),
    bullet("Đóng gói Docker, triển khai nhiều bản sao service chịu tải; thêm giám sát và truy vết yêu cầu qua nhiều service."),
]
anchor_tltk = P(715)
remove_range(699, 714)
insert_before(anchor_tltk, flatten(conclusion))

refs = [
    para("[12] S. Newman, Building Microservices: Designing Fine-Grained Systems, 2nd ed., O’Reilly Media, 2021."),
    para("[13] C. Richardson, Microservices Patterns, Manning, 2018; microservices.io."),
    para("[14] Spring, Spring Cloud Gateway, Netflix Eureka và OpenFeign Reference Documentation, https://spring.io/projects/spring-cloud."),
]
anchor_pl = P(727)
insert_before(anchor_pl, refs)


def appendix():
    out = [
        heading("Phụ lục A. Hướng dẫn cài đặt và chạy hệ thống"),
        para("**Bước 1. Chuẩn bị môi trường.** Cài JDK 17 trở lên và Maven 3.9 trở lên; kiểm tra bằng java -version và mvn -v. Lần build đầu cần Internet để Maven tải thư viện. "
             "(Tùy chọn) Python 3 để chạy kiểm thử đầu-cuối."),
        para("**Bước 2. Build.** Trong thư mục laundry-microservices chạy build.bat (hoặc mvn clean package) khi hệ thống đang tắt. Kết quả mong đợi: BUILD SUCCESS, 45 phương thức kiểm thử đạt."),
        para("**Bước 3. Khởi động.** Chạy start-all.bat: mở Eureka trước, sau đó 7 service và cuối cùng API Gateway, mỗi tiến trình một cửa sổ. Đợi khoảng 60 giây."),
        para("**Bước 4. Sử dụng.** Mở http://localhost:8080; tài khoản demo (mật khẩu 123456): admin, letan, xuly, giaonhan, kho. Eureka: http://localhost:8761."),
        para("**Bước 5. Kiểm thử đầu-cuối.** Chạy run-e2e.bat; thêm tham số --failover để chạy TC32, TC33 (script nhắc tắt/bật service)."),
        para("**Bước 6. Demo cô lập lỗi.** Đóng cửa sổ của notification-service hoặc catalog-service, chờ khoảng 45 giây để Eureka gỡ service, rồi thao tác bình thường; mở lại bằng lệnh "
             "java -jar <service>/target/<service>.jar. Không khởi động lại riêng order-service (mã đơn sẽ trùng dữ liệu cũ ở service khác)."),
        para("**Bước 7. Tắt hệ thống.** Chạy stop-all.bat."),
        heading("Phụ lục B. Danh sách API đầy đủ"),
        table(["Phương thức", "Đường dẫn (qua Gateway)", "Service"], [
            ("POST", "/api/auth/login", "staff"), ("GET, POST", "/api/staff", "staff"), ("GET", "/api/staff/{id}", "staff"),
            ("GET, POST", "/api/branches", "branch"), ("GET", "/api/branches/{id}", "branch"), ("PUT", "/api/branches/{id}/active?value=", "branch"),
            ("GET, POST", "/api/inventory/materials", "branch"), ("GET", "/api/inventory/{branchId}", "branch"),
            ("POST, GET", "/api/inventory/{branchId}/vouchers (?type=&materialId=)", "branch"), ("GET", "/api/inventory/{branchId}/vouchers/{voucherId}", "branch"),
            ("GET, POST", "/api/catalog/services", "catalog"), ("GET", "/api/catalog/services/{id}", "catalog"),
            ("GET", "/api/catalog/services/{id}/quote?quantity=", "catalog"), ("PUT", "/api/catalog/services/{id}/price", "catalog"),
            ("POST", "/api/catalog/packages", "catalog"), ("POST", "/api/catalog/packages/{id}/copy", "catalog"),
            ("GET, POST", "/api/customers?keyword=", "order"), ("GET, PUT", "/api/customers/{id}", "order"), ("GET", "/api/customers/{id}/orders", "order"),
            ("GET, POST", "/api/orders", "order"), ("GET", "/api/orders/{id}", "order"), ("GET", "/api/orders/{id}/summary", "order"),
            ("POST", "/api/orders/{id}/payments", "order"), ("GET", "/api/reports/branches, /api/reports/service-usage", "order"),
            ("GET, POST", "/api/processing", "processing"), ("GET", "/api/processing/{orderId}", "processing"),
            ("PUT", "/api/processing/{orderId}/next", "processing"), ("GET", "/api/processing/stats/failed-notifications", "processing"),
            ("GET", "/api/deliveries, /api/deliveries/{orderId}, /track", "processing"),
            ("PUT", "/api/deliveries/{orderId}/assign", "processing"),
            ("GET, POST", "/api/payments", "payment"), ("GET", "/api/payments/order/{orderId}", "payment"),
            ("GET", "/api/orders/{id}/transfer-qr", "order"),
            ("POST", "/api/payments/simulate/bank-transfer (demo)", "payment"),
            ("GET", "/api/notifications, /api/notifications/order/{orderId}, /sms-outbox", "notification"),
            ("POST", "/api/notifications/order-status", "notification"), ("POST", "/api/notifications/simulate/sms-failing?value= (demo)", "notification"),
        ], [1500, 6060, 1800]),
        heading("Phụ lục C. Cấu trúc thư mục nộp bài"),
        code(["Nhom13/",
              "├─ report/          báo cáo (.docx)",
              "├─ source-code/laundry-microservices/",
              "│   ├─ laundry-common, discovery-server, api-gateway",
              "│   ├─ staff-, branch-, catalog-, order-, processing-, payment-, notification-service",
              "│   ├─ e2e/e2e_test.py",
              "│   └─ build.bat, start-all.bat, stop-all.bat, run-e2e.bat, README.md",
              "├─ diagrams/        sơ đồ (.png) và mã nguồn sơ đồ Mermaid (src/*.mmd)",
              "└─ screenshots/     ảnh giao diện"]),
        heading("Phụ lục D. Phân công theo service và mẫu thiết kế"),
        table(["Thành viên", "Service", "Mẫu thiết kế", "Lớp / tệp chính", "Ca kiểm thử"], [
            ("Phạm Tuấn Minh", "api-gateway, discovery-server, catalog-service", "Composite, Strategy, Prototype; API Gateway, Service Discovery",
             "ServiceComponent, ServicePackage, PricingStrategy; application.yml của gateway", "TC02–TC06, TC31, TC34"),
            ("Cao Đức Anh", "order-service, branch-service", "Builder, Facade (Saga đơn giản)", "OrderBuilder, OrderProcessFacade, ReportService, InventoryService",
             "TC07–TC11, TC21, TC27–TC30, TC36, TC40, TC41, TC43, TC44"),
            ("Phạm Anh Tú", "processing-service, notification-service", "State, Observer", "OrderStates, OrderProcessing, OrderStatusPublisher, NotificationListener, DeliveryService",
             "TC12–TC16, TC23, TC24, TC32, TC37, TC42"),
            ("Dương Tất Trường", "payment-service, staff-service, laundry-common", "Factory Method, Adapter, Singleton",
             "PaymentCreator, BankApiAdapter, SmsSenderAdapter, SystemConfig, FeignSupportConfig, Db, InternalApiFilter", "TC01, TC17–TC22, TC25, TC26, TC33, TC35, TC38, TC39"),
        ], [1500, 1900, 1900, 2560, 1500]),
    ]
    return flatten(out)


remove_range(728, len(E) - 2)          # giữ phần tử cuối (sectPr)
sect = doc.element.body[-1]
insert_before(sect, appendix())

# ---------- Chương 4: thay các sơ đồ lớp cũ không còn khớp mã nguồn microservice ----------
import report_fixes
report_fixes.apply(doc, E, DIA)

NEW_FIG = {"Hình 3.2.": "H3_2_activity_tao_don.png", "Hình 3.3.": "H3_3_activity_xu_ly.png",
           "Hình 4.1.": "H4_1_singleton.png",
           "Hình 4.3.": "H4_3_builder.png", "Hình 4.5.": "H4_5_adapter.png",
           "Hình 4.7.": "H4_7_facade.png", "Hình 4.9.": "H4_9_state.png", "Hình 4.10.": "H4_10_observer.png"}
paras = doc.paragraphs
for k, p in enumerate(paras):
    for prefix, fname in NEW_FIG.items():
        if p.text.startswith(prefix):
            old = paras[k - 1]._p
            tall = fname.startswith("H3_")
            old.addprevious(image(doc, DIA / fname, width_cm=15 if tall else 14, max_height_cm=21 if tall else 16))
            old.getparent().remove(old)

for tbl in doc.tables:
    for row in tbl.rows:
        for c in row.cells:
            if c.text.strip().startswith("M04 gọi trực tiếp M07"):
                set_cell(c, "processing-service gọi thẳng notification-service; notification tắt làm hỏng xử lý đơn")

# ---------- Thanh toán: chỉ còn tiền mặt và chuyển khoản qua mã QR (ngân hàng xác nhận) ----------
def _set_text(p, text):
    if "**" in text:
        set_rich(p._p, text)
        return
    runs = p.runs
    if not runs:
        p.add_run(text)
        return
    runs[0].text = text
    for r in runs[1:]:
        r._r.getparent().remove(r._r)


PAYMENT_TEXT = {
    "Bên cạnh các chức năng quản lý thông thường, nhóm còn đưa vào chức năng mô phỏng":
        "Bên cạnh các chức năng quản lý thông thường, nhóm còn đưa vào chức năng mô phỏng theo dõi vị trí GPS của nhân viên giao nhận, "
        "mô phỏng xác nhận chuyển khoản với ngân hàng (thanh toán bằng mã QR) và thông báo SMS nhằm minh họa khả năng kết nối giữa hệ thống với các dịch vụ bên ngoài.",
    "Mô phỏng tích hợp: Minh họa chức năng theo dõi GPS, cổng thanh toán trực tuyến":
        "Mô phỏng tích hợp: Minh họa chức năng theo dõi GPS, xác nhận chuyển khoản với ngân hàng và gửi thông báo SMS.",
    "Cổng thanh toán và dịch vụ SMS chỉ được mô phỏng":
        "Ngân hàng và dịch vụ SMS chỉ được mô phỏng, không yêu cầu tích hợp giao dịch hoặc gửi tin nhắn thực tế.",
    "Thanh toán bằng chuyển khoản.":
        "Thanh toán bằng chuyển khoản: hệ thống hiện mã QR (số tài khoản, số tiền, nội dung gắn mã đơn) để khách quét và chuyển tiền.",
    "Đối với thanh toán trực tuyến, hệ thống gửi yêu cầu":
        "Đối với chuyển khoản, nhân viên bấm xác nhận; hệ thống hỏi ngân hàng (mô phỏng) xem đã nhận đủ tiền với đúng nội dung chưa. "
        "Chỉ khi ngân hàng xác nhận, hệ thống mới cập nhật trạng thái thanh toán thành “Đã thanh toán”; chưa nhận thì đơn vẫn chưa thanh toán và có thể xác nhận lại.",
    "Hệ thống mô phỏng kết nối với cổng thanh toán trực tuyến.":
        "Hệ thống tạo mã QR chuyển khoản và mô phỏng kết nối với ngân hàng để xác nhận tiền đã về.",
    "Vấn đề. FR08 yêu cầu nhiều phương thức thanh toán":
        "**Vấn đề.** FR08 yêu cầu hai phương thức thanh toán (tiền mặt, chuyển khoản) có cách xử lý khác nhau: tiền mặt ghi nhận ngay, chuyển khoản phải hỏi ngân hàng; "
        "về sau có thể thêm ví điện tử. Nếu PaymentService dùng chuỗi if/else theo phương thức thì mỗi lần thêm phương thức phải sửa lớp này, vi phạm nguyên lý Open/Closed.",
    "Vấn đề. Các hệ thống bên ngoài có giao diện khác":
        "**Vấn đề.** Các hệ thống bên ngoài có giao diện khác với mong muốn của hệ thống: API ngân hàng chỉ trả danh sách giao dịch tiền vào (số tiền, nội dung) "
        "chứ không trả lời \"đơn này đã trả chưa\"; API SMS yêu cầu số điện thoại dạng quốc tế (+84...) và trả mã trạng thái HTTP (200). Nếu nghiệp vụ gọi trực tiếp "
        "thì chi tiết giao thức lan vào module Thanh toán và Thông báo, và đổi nhà cung cấp phải sửa nghiệp vụ.",
    "Giải pháp. Hệ thống định nghĩa các giao diện theo nhu cầu của mình (PaymentGateway":
        "**Giải pháp.** Hệ thống định nghĩa các giao diện theo nhu cầu của mình (BankGateway, SmsSender). BankApiAdapter bao bọc ExternalBankApi: lọc giao dịch theo nội dung "
        "chuyển khoản, cộng số tiền và trả lời đã nhận đủ hay chưa; SmsSenderAdapter bao bọc ExternalSmsApi, ví dụ đổi số 0901... thành +84901....",
    "Hình 4.5. Sơ đồ lớp: mẫu Adapter (cổng thanh toán và SMS)": "Hình 4.5. Sơ đồ lớp: mẫu Adapter (ngân hàng và SMS)",
    "public static final class Online extends PaymentCreator {": "public static final class BankTransfer extends PaymentCreator {",
    "    private final PaymentGateway gateway;": "    private final BankGateway bank;",
    "    public Online(PaymentGateway gateway) { this.gateway = gateway; }": "    public BankTransfer(BankGateway bank) { this.bank = bank; }",
    "    @Override protected PaymentProcessor createProcessor() { return new OnlinePaymentProcessor(gateway); }":
        "    @Override protected PaymentProcessor createProcessor() { return new BankTransferPaymentProcessor(bank); }",
    "creators.put(PaymentMethod.BANK_TRANSFER, new PaymentCreators.BankTransfer());":
        "creators.put(PaymentMethod.BANK_TRANSFER, new PaymentCreators.BankTransfer(bank));",
    "public GatewayResponse charge(String orderId, long amount) {": "public TransferCheck checkTransfer(String content, long amount) {",
    "    ExternalPayApi.ChargeResult r = api.makeCharge(orderId, amount);":
        "    List<IncomingTxn> matched = api.listIncoming(ACCOUNT_NO).stream().filter(t -> t.remark().contains(content)).toList();",
    "    return new GatewayResponse(\"00\".equals(r.code()), r.txnId(), r.message());":
        "    long received = matched.stream().mapToLong(IncomingTxn::creditVnd).sum();   // đủ tiền → received = true",
}
PAYMENT_DELETE = {"Thanh toán trực tuyến thông qua cổng thanh toán mô phỏng.",
                  "creators.put(PaymentMethod.ONLINE, new PaymentCreators.Online(gateway));"}
for p in list(doc.paragraphs):
    t = p.text
    if t in PAYMENT_DELETE:
        p._p.getparent().remove(p._p)
        continue
    for prefix, new in PAYMENT_TEXT.items():
        if t.startswith(prefix):
            _set_text(p, new)
            break

PAYMENT_CELLS = {
    "Ghi nhận thanh toán bằng tiền mặt, chuyển khoản và mô phỏng thanh toán qua cổng trực tuyến.":
        "Ghi nhận thanh toán bằng tiền mặt hoặc chuyển khoản qua mã QR (ngân hàng mô phỏng xác nhận).",
    "Cổng thanh toán": "Ngân hàng (mô phỏng)",
    "Là tác nhân bên ngoài, mô phỏng việc tiếp nhận yêu cầu thanh toán và trả kết quả giao dịch cho hệ thống.":
        "Là tác nhân bên ngoài, mô phỏng việc nhận tiền chuyển khoản và trả lời hệ thống đơn đã được chuyển đủ tiền hay chưa.",
    "Cho phép ghi nhận thanh toán bằng tiền mặt, chuyển khoản và mô phỏng thanh toán trực tuyến; cập nhật trạng thái thanh toán.":
        "Cho phép ghi nhận thanh toán bằng tiền mặt hoặc chuyển khoản qua mã QR (ngân hàng xác nhận); cập nhật trạng thái thanh toán.",
    "Tiền mặt, chuyển khoản và cổng thanh toán mô phỏng.": "Tiền mặt; chuyển khoản qua mã QR, ngân hàng mô phỏng xác nhận.",
    "Không triển khai giao dịch tài chính thực tế qua ngân hàng hoặc cổng thanh toán.":
        "Không triển khai giao dịch tài chính thực tế; mã QR chưa theo chuẩn VietQR.",
    "NV tiếp nhận; khách hàng; cổng thanh toán": "NV tiếp nhận; khách hàng; ngân hàng",
    "Chính: NV tiếp nhận. Phụ: khách hàng; cổng thanh toán (khi thanh toán trực tuyến).":
        "Chính: NV tiếp nhận. Phụ: khách hàng; ngân hàng (xác nhận khi thanh toán chuyển khoản).",
    "Thanh toán trực tuyến qua cổng bên ngoài": "Thanh toán chuyển khoản: hiện mã QR, ngân hàng xác nhận",
    "PaymentCreators.Online, PaymentGatewayAdapter": "PaymentCreators.BankTransfer, BankApiAdapter",
}
for tbl in doc.tables:
    for row in tbl.rows:
        for c in row.cells:
            new = PAYMENT_CELLS.get(c.text.strip())
            if new:
                set_cell(c, new)

# ---------- Cấp đề mục (để Word tạo mục lục) ----------
import re
from docx.oxml import parse_xml as _px
from docx_helpers import NS, W, _run

TOP = re.compile(r"^(PHẦN MỞ ĐẦU|CHƯƠNG \d|KẾT LUẬN$|TÀI LIỆU THAM KHẢO$|PHỤ LỤC$)")
L2 = re.compile(r"^(\d+\.\d+\. |Phụ lục [A-D]\. )")
L3 = re.compile(r"^\d+\.\d+\.\d+\. ")
L2_INTRO = re.compile(r"^\d\. ")          # "1. Lý do chọn đề tài" ở Mở đầu / Kết luận


def is_bold_heading(p):
    runs = p.runs
    return bool(runs) and runs[0].bold and len(p.text) < 140 and not p._p.findall(f".//{{{W}}}numPr")


for p in doc.paragraphs:
    t = p.text.strip()
    if not t or not is_bold_heading(p):
        continue
    lvl = 0 if TOP.match(t) else 2 if L3.match(t) else 1 if (L2.match(t) or L2_INTRO.match(t)) else None
    if lvl is None:
        continue
    ppr = p._p.get_or_add_pPr()
    for old in ppr.findall(f"{{{W}}}outlineLvl"):
        ppr.remove(old)
    new = _px(f'<w:outlineLvl {NS} w:val="{lvl}"/>')
    rpr = ppr.find(f"{{{W}}}rPr")              # outlineLvl phải đứng trước rPr theo lược đồ OOXML
    if rpr is not None:
        rpr.addprevious(new)
    else:
        ppr.append(new)

# ---------- Trang bìa + mục lục ----------
def centered(text, b=False, sz=None, before=0, after=120):
    return _px(f'<w:p {NS}><w:pPr><w:spacing w:before="{before}" w:after="{after}"/><w:jc w:val="center"/></w:pPr>'
               f'{_run(text, b=b, sz=sz)}</w:p>')


def page_break():
    return _px(f'<w:p {NS}><w:r><w:br w:type="page"/></w:r></w:p>')


cover = [
    centered("HỌC VIỆN CÔNG NGHỆ BƯU CHÍNH VIỄN THÔNG", b=True, sz=28),
    centered("──────────────", after=1200),
    centered("BÁO CÁO BÀI TẬP NHÓM", b=True, sz=36, after=200),
    centered("MÔN: KIẾN TRÚC VÀ THIẾT KẾ PHẦN MỀM", b=True, sz=28, after=600),
    centered("ĐỀ TÀI", b=True, sz=26, after=120),
    centered("HỆ THỐNG QUẢN LÝ DỊCH VỤ GIẶT ỦI", b=True, sz=34, after=80),
    centered("THEO KIẾN TRÚC MICROSERVICES", b=True, sz=30, after=1000),
    centered("Giảng viên hướng dẫn: ThS. Lâm Duy Quý", sz=26, after=300),
    centered("Nhóm 13", b=True, sz=26, after=120),
    table(["STT", "Họ và tên", "Mã sinh viên"], [
        ("1", "Phạm Tuấn Minh (Nhóm trưởng)", "K24DTCN608"),
        ("2", "Cao Đức Anh", "K24DTCN571"),
        ("3", "Phạm Anh Tú", "K24DTCN629"),
        ("4", "Dương Tất Trường", "B24DTCN498"),
    ], [900, 4500, 2400]),
    centered("Tháng 12 năm 2026", sz=26, before=1400),
    page_break(),
    centered("MỤC LỤC", b=True, sz=30, after=240),
    _px(f'<w:p {NS}><w:r><w:fldChar w:fldCharType="begin"/></w:r>'
        f'<w:r><w:instrText xml:space="preserve"> TOC \\o "1-3" \\h \\z \\u </w:instrText></w:r>'
        f'<w:r><w:fldChar w:fldCharType="separate"/></w:r>'
        f'<w:r><w:t>Nhấn chuột phải vào đây, chọn Update Field để tạo mục lục.</w:t></w:r>'
        f'<w:r><w:fldChar w:fldCharType="end"/></w:r></w:p>'),
    page_break(),
]
first = doc.element.body[0]
for el in cover:
    first.addprevious(el)
# căn giữa bảng thành viên trên trang bìa
cover_tbl = cover[9]
tblpr = cover_tbl.find(f"{{{W}}}tblPr")
tblpr.find(f"{{{W}}}tblW").addnext(_px(f'<w:jc {NS} w:val="center"/>'))   # jc ngay sau tblW

OUT.parent.mkdir(parents=True, exist_ok=True)
doc.save(str(OUT))
print("Đã tạo", OUT)
