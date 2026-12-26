# -*- coding: utf-8 -*-
"""
Dựng BẢN RÚT GỌN của báo cáo Nhóm 13 (mục tiêu < 30 trang), theo khung báo cáo của giảng viên.
Dùng bản đầy đủ (report/ban-day-du/...) làm khuôn để giữ nguyên định dạng trang, phông chữ, kiểu gạch đầu dòng.
Chạy: python report/build_report_gon.py  →  report/BaoCao_Nhom13_Microservices.docx
(Sau đó mở bằng Word, cập nhật mục lục và xuất PDF.)
"""
import pathlib
import re

import docx
from docx.oxml import parse_xml as _px

from docx_helpers import (NS, W, _run, bullet, cap_fig, cap_table, chapter, code, heading, image, para, table)

ROOT = pathlib.Path(__file__).resolve().parent.parent
TEMPLATE = ROOT / "report" / "ban-day-du" / "BaoCao_Nhom13_Microservices_ban_day_du.docx"
OUT = ROOT / "report" / "BaoCao_Nhom13_Microservices.docx"
DIA = ROOT / "diagrams"
SHOT = ROOT / "screenshots"

doc = docx.Document(str(TEMPLATE))
body = doc.element.body
for el in list(body.iterchildren()):
    if not el.tag.endswith("}sectPr"):
        body.remove(el)
SECT = body.find(f"{{{W}}}sectPr")


def add(*items):
    for it in items:
        if isinstance(it, (list, tuple)):
            add(*it)
        else:
            SECT.addprevious(it)


def fig(name, caption, h=9.0, folder=DIA):
    return [image(doc, folder / name, max_height_cm=h), cap_fig(caption)]


def tbl(caption, headers, rows, widths):
    return [cap_table(caption), table(headers, rows, widths)]


def centered(text, b=False, sz=None, before=0, after=120):
    return _px(f'<w:p {NS}><w:pPr><w:spacing w:before="{before}" w:after="{after}"/><w:jc w:val="center"/></w:pPr>'
               f'{_run(text, b=b, sz=sz)}</w:p>')


def page_break():
    return _px(f'<w:p {NS}><w:r><w:br w:type="page"/></w:r></w:p>')


# =====================================================================
# BÌA + MỤC LỤC
# =====================================================================
members = table(["STT", "Họ và tên", "Mã sinh viên"], [
    ("1", "Phạm Tuấn Minh (Nhóm trưởng)", "K24DTCN608"),
    ("2", "Cao Đức Anh", "K24DTCN571"),
    ("3", "Phạm Anh Tú", "K24DTCN629"),
    ("4", "Dương Tất Trường", "B24DTCN498"),
], [900, 4500, 2400])
members.find(f"{{{W}}}tblPr").find(f"{{{W}}}tblW").addnext(_px(f'<w:jc {NS} w:val="center"/>'))
add(
    centered("HỌC VIỆN CÔNG NGHỆ BƯU CHÍNH VIỄN THÔNG", b=True, sz=28),
    centered("──────────────", after=1200),
    centered("BÁO CÁO BÀI TẬP NHÓM", b=True, sz=36, after=200),
    centered("MÔN: KIẾN TRÚC VÀ THIẾT KẾ PHẦN MỀM", b=True, sz=28, after=600),
    centered("ĐỀ TÀI", b=True, sz=26, after=120),
    centered("HỆ THỐNG QUẢN LÝ DỊCH VỤ GIẶT ỦI", b=True, sz=34, after=80),
    centered("THEO KIẾN TRÚC MICROSERVICES", b=True, sz=30, after=1000),
    centered("Giảng viên hướng dẫn: ThS. Lâm Duy Quý", sz=26, after=300),
    centered("Nhóm 13", b=True, sz=26, after=120),
    members,
    centered("Tháng 12 năm 2026", sz=26, before=1400),
    page_break(),
    centered("MỤC LỤC", b=True, sz=30, after=240),
    _px(f'<w:p {NS}><w:r><w:fldChar w:fldCharType="begin"/></w:r>'
        f'<w:r><w:instrText xml:space="preserve"> TOC \\o "1-2" \\h \\z \\u </w:instrText></w:r>'
        f'<w:r><w:fldChar w:fldCharType="separate"/></w:r>'
        f'<w:r><w:t>Nhấn chuột phải vào đây, chọn Update Field để tạo mục lục.</w:t></w:r>'
        f'<w:r><w:fldChar w:fldCharType="end"/></w:r></w:p>'),
)

# =====================================================================
# MỞ ĐẦU
# =====================================================================
add(
    chapter("PHẦN MỞ ĐẦU"),
    heading("1. Lý do chọn đề tài"),
    para("Các cửa hàng giặt ủi nhiều chi nhánh thường quản lý đơn hàng, bảng giá, giao nhận và thanh toán bằng sổ sách hoặc phần mềm rời rạc, "
         "dẫn tới sai giá, khó theo dõi trạng thái đồ và khó tổng hợp doanh thu theo chi nhánh. Bài toán có nhiều nhóm nghiệp vụ tách bạch "
         "(bảng giá, đơn hàng, xử lý, giao nhận, thanh toán, thông báo, kho), phù hợp để vận dụng kiến trúc Microservices và các mẫu thiết kế đã học."),
    heading("2. Mục tiêu"),
    para("Đặc tả yêu cầu và thiết kế kiến trúc Microservices cho hệ thống; mô hình hóa bằng các biểu đồ UML (use case, activity, sequence, class, state); "
         "áp dụng 10 mẫu thiết kế GoF và 4 mẫu kiến trúc microservice vào đúng vấn đề của bài toán; cài đặt, kiểm thử và trình diễn các luồng nghiệp vụ chính."),
    heading("3. Phạm vi"),
    para("Hệ thống phục vụ nhân viên cửa hàng (tiếp nhận, xử lý, giao nhận, kho, quản trị). Ngân hàng (xác nhận chuyển khoản), SMS và GPS được mô phỏng; "
         "mỗi service lưu dữ liệu vào một CSDL SQLite riêng (một file, không cần cài máy chủ CSDL). Không xây dựng ứng dụng đặt đơn cho khách hàng."),
    heading("4. Phân công công việc"),
    tbl("Bảng 0.1. Phân công trong nhóm", ["Thành viên", "Service phụ trách", "Mẫu thiết kế", "Nội dung báo cáo"], [
        ("Phạm Tuấn Minh (NT)", "api-gateway, discovery-server, catalog-service", "Composite, Strategy, Prototype; API Gateway, Service Discovery", "Mở đầu, Chương 2, Kết luận"),
        ("Cao Đức Anh", "order-service, branch-service", "Builder, Facade, Saga (bù trừ)", "Chương 1, use case, activity"),
        ("Phạm Anh Tú", "processing-service, notification-service", "State, Observer", "Chương 3"),
        ("Dương Tất Trường", "payment-service, staff-service, laundry-common", "Factory Method, Adapter, Singleton", "Chương 4 (tổng hợp), Chương 5"),
    ], [1900, 2500, 2700, 1970]),
    heading("5. Kết cấu báo cáo"),
    para("Chương 1 đặc tả bài toán và yêu cầu; Chương 2 trình bày kiến trúc Microservices; Chương 3 thiết kế bằng UML; Chương 4 áp dụng mẫu thiết kế; "
         "Chương 5 trình bày cài đặt, kiểm thử và demo; cuối cùng là kết luận, tài liệu tham khảo và phụ lục."),
)

# =====================================================================
# CHƯƠNG 1
# =====================================================================
add(
    chapter("CHƯƠNG 1. ĐẶC TẢ BÀI TOÁN VÀ YÊU CẦU"),
    heading("1.1. Mô tả bài toán"),
    para("Một chuỗi cửa hàng giặt ủi có nhiều chi nhánh, cung cấp dịch vụ giặt, sấy, là/ủi, giặt khô và các gói dịch vụ; giá tính theo kg hoặc theo món. "
         "Khách mang đồ đến cửa hàng và chọn tự đến lấy lại hoặc được giao tận nhà (miễn phí). Đơn đi qua các bước Đã tiếp nhận → Đang giặt → Đang ủi/hoàn thiện → "
         "Sẵn sàng giao → (Đang giao) → Hoàn tất, mỗi bước do đúng vai trò phụ trách thực hiện; mỗi lần đổi trạng thái khách nhận được tin nhắn. Khách thanh toán bằng tiền mặt hoặc chuyển khoản theo mã QR; hệ thống hỏi ngân hàng để xác nhận đã nhận tiền. "
         "Mỗi chi nhánh quản lý kho vật tư riêng qua phiếu nhập/xuất; quản trị viên xem báo cáo doanh thu theo chi nhánh."),
    heading("1.2. Tác nhân"),
    tbl("Bảng 1.1. Các tác nhân của hệ thống", ["Tác nhân", "Vai trò"], [
        ("Nhân viên tiếp nhận", "Quản lý khách hàng, tạo đơn, thu tiền, phân công giao hàng, trả đồ cho khách tự đến lấy (Hoàn tất)"),
        ("Nhân viên xử lý", "Thực hiện giặt, ủi và chuyển đơn tới Sẵn sàng giao"),
        ("Nhân viên giao nhận", "Giao đồ tận nhà cho đơn được phân công (Đang giao → Hoàn tất); hành trình được ghi bằng GPS mô phỏng"),
        ("Nhân viên kho", "Lập phiếu nhập/xuất vật tư và theo dõi tồn kho của chi nhánh"),
        ("Quản trị viên", "Quản lý nhân viên, dịch vụ, bảng giá, chi nhánh; xem báo cáo"),
        ("Khách hàng", "Cung cấp thông tin, nhận thông báo, thanh toán (không trực tiếp dùng hệ thống)"),
        ("Ngân hàng, nhà cung cấp SMS", "Hệ thống bên ngoài (mô phỏng)"),
    ], [2800, 6270]),
    heading("1.3. Quy tắc nghiệp vụ"),
    tbl("Bảng 1.2. Các quy tắc nghiệp vụ", ["Mã", "Nội dung"], [
        ("QĐ01", "Khách mang đồ đến cửa hàng; mỗi đơn chọn một hình thức nhận lại đồ: khách tự đến cửa hàng lấy hoặc giao tận nhà (miễn phí)."),
        ("QĐ02", "Đơn giao tận nhà phải có địa chỉ giao đồ và nhân viên giao nhận được phân công; chỉ người được phân công mới giao đơn đó."),
        ("QĐ03", "Hành trình của nhân viên giao nhận được trình diễn bằng dữ liệu GPS mô phỏng."),
        ("QĐ04", "Mỗi đơn thuộc một chi nhánh đang hoạt động."),
        ("QĐ05", "Mỗi chi nhánh có số liệu kho vật tư riêng; tồn kho chỉ thay đổi qua phiếu nhập/xuất, phiếu đã lập không sửa, không xóa."),
        ("QĐ06", "Giá được lưu tại thời điểm tạo đơn; đổi bảng giá không làm thay đổi đơn đã tạo."),
        ("QĐ07", "Trạng thái xử lý và trạng thái thanh toán được quản lý độc lập."),
    ], [1000, 8070]),
    heading("1.4. Yêu cầu chức năng"),
    tbl("Bảng 1.3. Yêu cầu chức năng và module", ["Mã", "Yêu cầu", "Module"], [
        ("FR01, FR02", "Quản lý dịch vụ, gói dịch vụ và bảng giá theo kg hoặc theo món", "M01 Dịch vụ & bảng giá"),
        ("FR03", "Quản lý khách hàng và lịch sử sử dụng dịch vụ", "M02 Khách hàng"),
        ("FR04", "Tạo, tra cứu và lọc đơn hàng theo khách hàng, trạng thái (dịch vụ, số lượng, ghi chú, lịch hẹn)", "M03 Đơn hàng"),
        ("FR05", "Cập nhật trạng thái xử lý theo đúng vai trò của từng bước, tra cứu lịch sử", "M04 Xử lý đơn"),
        ("FR06, FR07", "Phân công nhân viên giao, giao đồ tận nhà, xem hành trình GPS", "M05 Giao nhận & GPS"),
        ("FR08", "Thanh toán tiền mặt hoặc chuyển khoản qua mã QR (ngân hàng xác nhận)", "M06 Thanh toán"),
        ("FR09", "Thông báo cho khách khi trạng thái đơn thay đổi", "M07 Thông báo"),
        ("FR10", "Quản lý nhân viên, tài khoản và vai trò", "M08 Nhân viên"),
        ("FR11", "Quản lý chi nhánh; phiếu nhập/xuất vật tư nhiều dòng, lịch sử phiếu, tồn kho, cảnh báo sắp hết", "M09 Chi nhánh & kho"),
        ("FR12", "Báo cáo số đơn và doanh thu theo chi nhánh", "M10 Báo cáo"),
    ], [1400, 5170, 2500]),
    heading("1.5. Yêu cầu phi chức năng"),
    tbl("Bảng 1.4. Các yêu cầu phi chức năng chính", ["Mã", "Yêu cầu", "Nội dung"], [
        ("NFR02", "Bảo mật", "Đăng nhập, phân quyền theo vai trò, chặn chức năng không được phép"),
        ("NFR04", "Nhất quán", "Bảo toàn giá cũ (QĐ06); trạng thái xử lý và thanh toán độc lập (QĐ07)"),
        ("NFR06", "Bảo trì", "Chia module rõ ràng, hạn chế phụ thuộc giữa các thành phần"),
        ("NFR07", "Mở rộng", "Dễ bổ sung dịch vụ, phương thức thanh toán, chi nhánh"),
        ("NFR09", "Kiểm thử", "Kiểm thử được từng phần độc lập và kiểm thử tích hợp"),
        ("NFR10", "Chịu lỗi", "Thông báo lỗi hoặc ngân hàng chưa xác nhận không làm ngừng tiếp nhận, xử lý đơn"),
        ("NFR11", "Triển khai độc lập", "Nâng cấp, khởi động lại từng nhóm chức năng mà không dừng cả hệ thống"),
    ], [1000, 1900, 6170]),
    para("Các yêu cầu còn lại (dễ sử dụng, toàn vẹn dữ liệu, hiệu năng, tương thích – NFR01, 03, 05, 08) ở mức thông thường của ứng dụng web nội bộ."),
)

# =====================================================================
# CHƯƠNG 2
# =====================================================================
matrix_codes = ["VNNNM", "MNVNV", "MVVNV", "VMVNV", "MNMNM", "MNNNV", "VNNNV", "NNNNM", "NNNMM", "NNNNV"]
modules = ["M01 Dịch vụ & bảng giá (catalog)", "M02 Khách hàng (order)", "M03 Đơn hàng (order)", "M04 Xử lý đơn (processing)",
           "M05 Giao nhận & GPS (processing)", "M06 Thanh toán (payment)", "M07 Thông báo (notification)", "M08 Nhân viên (staff)",
           "M09 Chi nhánh & kho (branch)", "M10 Báo cáo (order)"]
sym = {"M": "●", "V": "○", "N": "–"}
add(
    chapter("CHƯƠNG 2. THIẾT KẾ KIẾN TRÚC PHẦN MỀM"),
    heading("2.1. Lựa chọn kiến trúc"),
    tbl("Bảng 2.1. So sánh các phong cách kiến trúc", ["Tiêu chí", "Monolithic / Layered", "Microservices"], [
        ("Chia theo nghiệp vụ", "Thấp – một khối, chia theo tầng kỹ thuật", "Cao – mỗi service một nhóm nghiệp vụ"),
        ("Cô lập lỗi (NFR10)", "Thấp – một lỗi có thể kéo sập cả khối", "Cao – service lỗi không kéo theo service khác"),
        ("Triển khai độc lập (NFR11)", "Không – sửa một phần phải chạy lại cả khối", "Có – mỗi service một tiến trình"),
        ("Nhất quán dữ liệu", "Dễ – một cơ sở dữ liệu", "Khó – dữ liệu phân tán, cần bù trừ"),
        ("Độ phức tạp", "Thấp", "Cao – nhiều tiến trình, cần Gateway, Discovery"),
        ("Làm song song 4 người", "Dễ xung đột mã", "Tốt – mỗi người một nhóm service"),
    ], [2400, 3335, 3335]),
    para("Nhóm chọn **Microservices** vì: (1) các nhóm nghiệp vụ có ranh giới rõ, chỉ nối với nhau qua mã đơn; (2) đáp ứng trực tiếp NFR10, NFR11; "
         "(3) hai quy tắc khó trở nên tự nhiên – QĐ06 (order-service chép giá từ catalog-service vào đơn) và QĐ07 (trạng thái xử lý và thanh toán nằm ở hai service); "
         "(4) bốn thành viên phát triển song song. **Đánh đổi:** phức tạp hơn, gọi qua mạng có thể lỗi, dữ liệu phân tán. Nhóm giữ thiết kế đơn giản: chỉ dùng REST đồng bộ, "
         "lỗi trả 503 rõ ràng, bước sau lỗi thì hủy bước trước (bù trừ), không dùng message broker. Bên trong mỗi service vẫn tổ chức phân tầng."),
    heading("2.2. Kiến trúc tổng thể"),
    fig("H2_1_kien_truc_tong_the.png", "Hình 2.1. Kiến trúc Microservices tổng thể", h=7.0),
    para("Giao diện web gửi mọi yêu cầu tới **API Gateway** (cổng 8080). Gateway tra **Eureka** (cổng 8761) để biết địa chỉ service rồi chuyển tiếp theo đường dẫn. "
         "Bảy service nghiệp vụ là các ứng dụng Spring Boot độc lập, mỗi service có REST API và dữ liệu riêng; thư viện laundry-common chỉ chứa hạ tầng "
         "(xử lý lỗi, phân quyền, cấu hình gọi REST), không chứa nghiệp vụ."),
    tbl("Bảng 2.2. Danh sách microservice", ["Service", "Cổng", "Module", "Trách nhiệm và dữ liệu sở hữu"], [
        ("staff-service", "8081", "M08", "Nhân viên, tài khoản, đăng nhập, vai trò"),
        ("branch-service", "8082", "M09", "Chi nhánh; vật tư, phiếu nhập/xuất, tồn kho theo chi nhánh (QĐ04, QĐ05)"),
        ("catalog-service", "8083", "M01", "Dịch vụ, gói dịch vụ, bảng giá, báo giá"),
        ("order-service", "8084", "M02, M03, M10", "Khách hàng, đơn hàng với giá đã chụp (QĐ06), điều phối quy trình đơn, báo cáo"),
        ("processing-service", "8085", "M04, M05", "Trạng thái xử lý, lịch sử; giao tận nhà, GPS mô phỏng"),
        ("payment-service", "8086", "M06", "Giao dịch thanh toán (QĐ07)"),
        ("notification-service", "8087", "M07", "Gửi và lưu thông báo cho khách"),
    ], [2100, 800, 1500, 4670]),
    heading("2.3. Các mẫu kiến trúc microservice"),
    tbl("Bảng 2.3. Các mẫu kiến trúc được áp dụng", ["Mẫu", "Vấn đề", "Giải pháp trong hệ thống"], [
        ("API Gateway", "Giao diện phải biết địa chỉ 7 service", "Một cổng vào 8080, định tuyến theo /api/**, trả lỗi 503 thống nhất, chặn API nội bộ"),
        ("Service Discovery", "Địa chỉ service thay đổi, có thể chạy nhiều bản", "Service tự đăng ký với Eureka; Gateway, Feign tra theo tên và cân bằng tải"),
        ("Database per Service", "Dùng chung CSDL làm các service dính nhau", "Mỗi service một file SQLite riêng; cần dữ liệu khác thì gọi API"),
        ("Saga (dạng đơn giản)", "Tạo đơn ghi dữ liệu ở hai service", "Facade điều phối; processing-service lỗi thì hủy đơn vừa tạo (bù trừ)"),
    ], [2100, 2900, 4070]),
    heading("2.4. Giao tiếp và dữ liệu"),
    para("Giao diện chỉ gọi qua Gateway. Service gọi nhau bằng **OpenFeign** (khai báo interface, gọi theo tên service, thời gian chờ đọc 5 giây). "
         "Phụ thuộc giữa các service không tạo vòng: dữ liệu cần thiết được gửi kèm khi gọi (ví dụ order-service gửi số điện thoại khách và tổng tiền đã chụp). "
         "Mỗi service sở hữu dữ liệu của mình (**Database per Service**): một file SQLite riêng (data/<tên service>.db) chỉ lớp Repository của service đó truy cập; giữa các CSDL không có khóa ngoại – đơn hàng chỉ lưu mã chi nhánh, muốn biết thêm thì gọi API của branch-service. Đổi sang CSDL khác chỉ phải viết lại Repository."),
    fig("H2_2_phu_thuoc_service.png", "Hình 2.2. Quan hệ gọi REST giữa các service", h=5.0),
    tbl("Bảng 2.4. Các lời gọi chính giữa service", ["Bên gọi → bên được gọi", "Mục đích", "Khi bên được gọi lỗi"], [
        ("order → catalog", "Lấy giá để chụp vào dòng đơn (QĐ06)", "Không tạo được đơn, trả 503"),
        ("order → branch", "Kiểm tra chi nhánh đang hoạt động (QĐ04)", "Không tạo được đơn, trả 503"),
        ("order → processing", "Khởi tạo hồ sơ xử lý (API nội bộ); lấy trạng thái để xem chi tiết, lọc đơn", "Tạo đơn: hủy đơn vừa tạo (bù trừ), trả 503; lọc theo trạng thái: trả 503"),
        ("order → payment", "Thu tiền (API nội bộ); lấy trạng thái thanh toán", "Thu tiền báo 503; chi tiết đơn vẫn hiện phần còn lại"),
        ("processing → staff", "Kiểm tra người được phân công là NV giao nhận", "Không phân công được"),
        ("processing → notification", "Báo khách khi trạng thái đổi (API nội bộ)", "Bỏ qua, đếm số lần lỗi; đơn vẫn chuyển trạng thái"),
    ], [2500, 3500, 3070]),
    heading("2.5. Bảo mật và phân quyền"),
    para("Người dùng đăng nhập ở staff-service; giao diện gửi kèm mỗi yêu cầu mã và vai trò người dùng (header X-User-Id, X-User-Role). Mỗi service tự kiểm tra quyền "
         "theo ma trận Bảng 2.5: thao tác ghi cần quyền ●, đọc cần ○; chưa đăng nhập trả 401, thiếu quyền trả 403. Riêng chuyển bước xử lý đơn chỉ cần ○ ở M04 "
         "nhưng phải đúng vai trò của bước đó do trạng thái hiện tại quy định (mẫu State): NV xử lý giặt/ủi, NV giao nhận được phân công giao tận nhà, NV tiếp nhận hoàn tất đơn khách tự lấy; sai vai trò trả 403. Hai thao tác siết thêm theo vai trò: phân công giao hàng chỉ dành cho NV tiếp nhận và quản trị viên (NV giao nhận có ● ở M05 để giao đơn của mình); thêm, khóa chi nhánh chỉ dành cho quản trị viên (NV kho có ● ở M09 để lập phiếu kho). Ba API nội bộ (POST /api/processing, POST /api/payments, "
         "POST /api/notifications/order-status) bị Gateway chặn khi gọi từ bên ngoài. Hạn chế: xác thực bằng header chỉ để minh họa; thực tế dùng JWT tại Gateway."),
    tbl("Bảng 2.5. Ma trận truy cập module theo vai trò (● thao tác, ○ xem, – không)",
        ["Module (service)", "Tiếp nhận", "Xử lý", "Giao nhận", "Kho", "Quản trị"],
        [[m] + [sym[c] for c in code_] for m, code_ in zip(modules, matrix_codes)],
        [3570, 1100, 1100, 1100, 1100, 1100]),
    heading("2.6. Kiến trúc bên trong service và nguyên lý thiết kế"),
    para("Mọi service dùng chung cấu trúc phân tầng: controller (nhận yêu cầu) → service (nghiệp vụ, kiểm tra quyền) → domain (lớp nghiệp vụ, mẫu thiết kế) → repository (dữ liệu); "
         "thêm client (Feign) và integration (hệ thống ngoài). Các nguyên lý SOLID được áp dụng: mỗi service và mỗi lớp một trách nhiệm (SRP); thêm phương thức thanh toán, "
         "cách tính giá, trạng thái bằng lớp mới qua Factory Method, Strategy, State (OCP); các PaymentProcessor, PricingStrategy, OrderState thay thế được cho nhau (LSP); "
         "mỗi Feign client chỉ khai báo API cần dùng (ISP); nghiệp vụ phụ thuộc giao diện BankGateway, SmsSender, GpsProvider thay vì lớp giả lập (DIP)."),
    heading("2.7. Sơ đồ thành phần và triển khai"),
    fig("H2_3_component_diagram.png", "Hình 2.3. Sơ đồ thành phần", h=9.0),
    para("Sơ đồ thành phần (Hình 2.3) cho thấy giao diện chỉ phụ thuộc vào Gateway; mỗi service cung cấp giao diện REST và gọi service khác qua Feign client. "
         "Về triển khai (Hình 2.4), mỗi service đóng gói thành một tệp .jar chạy trên một JVM riêng; bản demo chạy 9 tiến trình (Eureka, Gateway, 7 service) "
         "trên một máy bằng start-all.bat, mỗi service kèm một file CSDL SQLite trong thư mục data/; có thể tách ra nhiều máy hoặc container mà không đổi mã nguồn."),
    fig("H2_4_deployment.png", "Hình 2.4. Sơ đồ triển khai", h=7.5),
)

# =====================================================================
# CHƯƠNG 3
# =====================================================================
add(
    chapter("CHƯƠNG 3. THIẾT KẾ HỆ THỐNG BẰNG UML"),
    heading("3.1. Biểu đồ use case"),
    fig("H3_0_use_case.png", "Hình 3.1. Biểu đồ use case (a): các nghiệp vụ đơn hàng", h=10.0),
    fig("H3_0b_use_case_quan_tri.png", "Hình 3.2. Biểu đồ use case (b): quản trị và thống kê", h=8.0),
    para("Hệ thống có 14 ca sử dụng: UC01 quản lý khách hàng, UC02 dịch vụ và bảng giá, UC03 tạo đơn, UC04 tra cứu đơn, UC05 cập nhật trạng thái xử lý, "
         "UC06 gửi thông báo (được UC03, UC05 «include»), UC07 thanh toán, UC08 phân công giao hàng, UC09 giao đồ tận nhà, UC10 theo dõi GPS, "
         "UC11 nhân viên và phân quyền, UC12 chi nhánh, UC13 kho vật tư (phiếu nhập/xuất), UC14 báo cáo. Ca quan trọng nhất được đặc tả ở Bảng 3.1."),
    tbl("Bảng 3.1. Đặc tả ca sử dụng UC03 – Tạo đơn hàng", ["Mục", "Nội dung"], [
        ("Tác nhân", "Chính: NV tiếp nhận. Phụ: khách hàng (nhận thông báo)."),
        ("Tiền điều kiện", "NV đã đăng nhập, có quyền thao tác M03; khách hàng đã có trong hệ thống."),
        ("Luồng chính", "1. NV chọn khách, chi nhánh, hình thức nhận lại đồ (khách tự lấy hoặc giao tận nhà).\n2. NV thêm dịch vụ kèm khối lượng/số lượng; hệ thống tính tiền theo đơn giá hiện hành.\n"
                        "3. Với đơn giao tận nhà, NV nhập địa chỉ giao.\n4. NV xác nhận; hệ thống kiểm tra QĐ01, QĐ02, QĐ04, lưu đơn với giá đã chụp (QĐ06).\n"
                        "5. Hệ thống tạo hồ sơ xử lý (Đã tiếp nhận), hồ sơ giao hàng (Chờ phân công) nếu giao tận nhà, và gửi thông báo cho khách."),
        ("Luồng thay thế", "2a. Số lượng không hợp lệ (không dương, quá 1000, số món lẻ): báo lỗi.\n4a. Đơn rỗng hoặc đơn giao tận nhà thiếu địa chỉ giao (QĐ02), chi nhánh ngừng hoạt động (QĐ04): từ chối.\n"
                           "5a. catalog-service hoặc processing-service lỗi: trả 503, đơn không được lưu (bù trừ)."),
        ("Hậu điều kiện", "Đơn được lưu; trạng thái xử lý Đã tiếp nhận, trạng thái thanh toán Chưa thanh toán."),
    ], [1800, 7270]),
    heading("3.2. Biểu đồ activity"),
    fig("H3_2_activity_tao_don.png", "Hình 3.3. Biểu đồ activity: tiếp nhận và tạo đơn hàng", h=10.0),
    heading("3.3. Biểu đồ sequence"),
    fig("H3_1_seq_tao_don.png", "Hình 3.4. Biểu đồ tuần tự: tạo đơn hàng", h=8.5),
    para("Yêu cầu đi qua Gateway tới OrderController. OrderService kiểm tra quyền rồi tạo OrderBuilder; mỗi dòng dịch vụ gọi catalog-service lấy giá để chụp vào đơn. "
         "OrderProcessFacade lưu đơn (sau khi hỏi branch-service), rồi gọi processing-service khởi tạo hồ sơ; processing-service phát sự kiện để notification-service nhắn tin. "
         "Nếu processing-service lỗi, Facade hủy đơn vừa lưu."),
    fig("H3_2_seq_cap_nhat_trang_thai.png", "Hình 3.5. Biểu đồ tuần tự: cập nhật trạng thái xử lý", h=8.0),
    para("Nhân viên bấm chuyển bước; ProcessingService hỏi trạng thái hiện tại (**State**) bước kế tiếp do vai trò nào làm (nextPerformer), sai vai trò thì trả 403; bước giao tận nhà còn phải đúng NV được phân công. "
         "Sau đó OrderProcessing chuyển sang trạng thái kế tiếp do trạng thái hiện tại quyết định. "
         "Sau đó OrderStatusPublisher phát sự kiện tới NotificationListener (**Observer**), listener gọi notification-service gửi SMS qua SmsSenderAdapter (**Adapter**). "
         "Nếu notification-service lỗi, publisher chỉ đếm số lần lỗi, đơn vẫn chuyển trạng thái."),
    fig("H3_3_seq_thanh_toan.png", "Hình 3.6. Biểu đồ tuần tự: thanh toán chuyển khoản qua mã QR", h=8.0),
    para("Chuyển khoản gồm hai bước. Bước 1: order-service lấy tổng tiền đã chụp của đơn, payment-service trả thông tin chuyển khoản và mã QR với nội dung gắn mã đơn (\"GIATUI DH001\"); "
         "khách quét QR và chuyển tiền. Bước 2: NV bấm xác nhận, PaymentService kiểm tra quyền M06 và đơn chưa thanh toán (QĐ07), Creator tạo bộ xử lý chuyển khoản (**Factory Method**); "
         "bộ xử lý hỏi ngân hàng qua BankApiAdapter (**Adapter**) xem đã nhận đủ tiền với nội dung đó chưa – nhận đủ thì Đã thanh toán, chưa thì đơn vẫn Chưa thanh toán và có thể xác nhận lại. Luồng giao tận nhà dùng chung API chuyển bước: "
         "NV giao được phân công bấm Bắt đầu giao (sinh hành trình GPS 6 điểm), rồi Đã giao xong (đơn Hoàn tất, hồ sơ giao Đã giao)."),
    heading("3.4. Biểu đồ class"),
    para("Mỗi service có mô hình lớp riêng; các lớp thể hiện trực tiếp mẫu thiết kế được trình bày ở Chương 4."),
    fig("H3_5_class_catalog.png", "Hình 3.7. Biểu đồ lớp catalog-service (Composite, Strategy, Prototype)", h=4.0),
    fig("H3_6_class_order.png", "Hình 3.8. Biểu đồ lớp order-service (Builder, Facade, Feign client)", h=7.0),
    fig("H3_7_class_processing.png", "Hình 3.9. Biểu đồ lớp processing-service (State, Observer)", h=8.5),
    fig("H3_8_class_payment_notification.png", "Hình 3.10. Biểu đồ lớp payment-service và notification-service (Factory Method, Adapter)", h=9.5),
    heading("3.5. Biểu đồ state"),
    fig("H3_9_state_xu_ly.png", "Hình 3.11. Biểu đồ state: trạng thái xử lý đơn", h=11.0),
    para("Đơn có 6 trạng thái; từ Đang giặt rẽ sang Đang ủi/hoàn thiện nếu đơn có dịch vụ là/ủi, ngược lại sang thẳng Sẵn sàng giao (các bước này do NV xử lý). "
         "Từ Sẵn sàng giao, đơn giao tận nhà sang Đang giao rồi Hoàn tất (NV giao được phân công); đơn khách tự lấy sang thẳng Hoàn tất (NV tiếp nhận trả đồ tại quầy). Trạng thái thanh toán (Chưa thanh toán → Đã thanh toán, có thể Thất bại rồi thử lại) "
         "nằm ở payment-service, độc lập với trạng thái xử lý (QĐ07). Biểu đồ này là bản thiết kế của mẫu State (mục 4.4.2)."),
)

# =====================================================================
# CHƯƠNG 4
# =====================================================================
def pattern(title, problem, solution, roles, benefit, snippet=None):
    items = [heading(title), para("**Vấn đề.** " + problem), para("**Giải pháp.** " + solution), para("**Vai trò.** " + roles)]
    if snippet:
        items.append(code(snippet))
    items.append(para("**Lợi ích và lưu ý.** " + benefit))
    return items


add(
    chapter("CHƯƠNG 4. ÁP DỤNG MẪU THIẾT KẾ"),
    heading("4.1. Tổng quan"),
    para("Mỗi mẫu được chọn vì giải quyết một vấn đề cụ thể của bài toán, không áp dụng cho đủ số lượng. Bảng 4.1 tóm tắt 10 mẫu GoF; các mẫu kiến trúc đã trình bày ở mục 2.3."),
    tbl("Bảng 4.1. Các mẫu thiết kế được áp dụng", ["Nhóm", "Mẫu", "Vấn đề giải quyết", "Service", "Người"], [
        ("Khởi tạo", "Singleton", "Một nguồn cấu hình duy nhất trong mỗi service", "laundry-common", "Trường"),
        ("Khởi tạo", "Factory Method", "Thêm phương thức thanh toán không sửa quy trình chung", "payment", "Trường"),
        ("Khởi tạo", "Builder", "Dựng đơn nhiều thông tin, luôn hợp lệ, chụp giá", "order", "Anh"),
        ("Khởi tạo", "Prototype", "Tạo nhanh gói dịch vụ mới từ gói mẫu", "catalog", "Minh"),
        ("Cấu trúc", "Adapter", "Đưa API ngân hàng, SMS bên ngoài về giao diện hệ thống", "payment, notification", "Trường"),
        ("Cấu trúc", "Composite", "Gói dịch vụ được tính giá như một dịch vụ", "catalog", "Minh"),
        ("Cấu trúc", "Facade", "Một điểm vào điều phối quy trình đơn qua nhiều service", "order", "Anh"),
        ("Hành vi", "Strategy", "Tính giá theo kg hoặc theo món", "catalog", "Minh"),
        ("Hành vi", "State", "Hành vi của đơn theo trạng thái xử lý", "processing", "Tú"),
        ("Hành vi", "Observer", "Tự động thông báo khi trạng thái đổi, cô lập lỗi", "processing → notification", "Tú"),
    ], [1100, 1600, 3670, 1800, 900]),

    heading("4.2. Nhóm mẫu khởi tạo"),
    pattern("4.2.1. Singleton",
            "Các tham số dùng chung (tên cửa hàng, bật/tắt SMS, ngưỡng tồn kho tối thiểu) phải nhất quán giữa các lớp trong một service.",
            "SystemConfig có hàm khởi tạo private, một thể hiện tĩnh và getInstance() kiểm tra hai lần với volatile để an toàn khi nhiều luồng.",
            "Singleton = SystemConfig; Client = InventoryService, DeliveryService, NotificationService.",
            "Thay đổi cấu hình có hiệu lực ngay trong service. Trong microservices, Singleton chỉ duy nhất trong một tiến trình (JVM) – mỗi service có một thể hiện riêng; "
            "cấu hình chung toàn hệ thống thực tế dùng Config Server."),
    pattern("4.2.2. Factory Method",
            "Có hai phương thức thanh toán với cách xử lý khác nhau (tiền mặt ghi nhận ngay, chuyển khoản phải hỏi ngân hàng) và có thể thêm ví điện tử; dùng if/else theo phương thức thì mỗi lần thêm phải sửa quy trình thanh toán.",
            "PaymentCreator định nghĩa quy trình chung pay() (final) và để lớp con quyết định tạo bộ xử lý qua createProcessor().",
            "Creator = PaymentCreator; ConcreteCreator = PaymentCreators.Cash, BankTransfer; Product = PaymentProcessor; ConcreteProduct = các *PaymentProcessor.",
            "Quy trình pay() không phải sửa khi thêm phương thức; cần thêm một Processor, một Creator, một giá trị PaymentMethod và một dòng đăng ký. Cái giá là thêm lớp cho mỗi phương thức.",
            ["public final Payment pay(String orderId, long amount) {",
             "    PaymentProcessor processor = createProcessor();      // lớp con quyết định",
             "    PaymentResult result = processor.process(orderId, amount);",
             "    return new Payment(IdGenerator.next(\"TT\"), orderId, processor.method(), amount,",
             "        result.success() ? PaymentStatus.PAID : PaymentStatus.FAILED, ...);",
             "}"]),
    pattern("4.2.3. Builder",
            "Đơn hàng có nhiều thông tin (khách, chi nhánh, hình thức, địa chỉ, lịch hẹn, nhiều dòng dịch vụ) và nhiều ràng buộc; giá phải được chụp tại thời điểm tạo (QĐ06).",
            "OrderBuilder dựng đơn từng bước bằng các hàm nối chuỗi; addLine() gọi catalog-service lấy giá và chép vào OrderLine; build() kiểm tra QĐ01, QĐ02 rồi tạo Order bất biến.",
            "Builder = OrderBuilder; Product = Order; Director = OrderController (gọi các bước theo dữ liệu yêu cầu). Đây là dạng fluent builder, chỉ một loại sản phẩm nên không cần Builder trừu tượng.",
            "Kiểm tra tập trung một chỗ, đơn tạo ra luôn hợp lệ; đổi giá ở catalog không ảnh hưởng đơn cũ (TC10, TC34)."),
    pattern("4.2.4. Prototype",
            "Quản trị viên cần tạo gói mới gần giống gói có sẵn (ví dụ đổi mức giảm giá) mà không chọn lại từng thành phần.",
            "ServicePackage.copy() tạo bản sao: gói con được nhân bản tiếp, dịch vụ đơn dùng chung để giá gói luôn tính từ giá dịch vụ hiện hành.",
            "Prototype = Prototype<T>; ConcretePrototype = ServicePackage; Client = CatalogService.copyPackage().",
            "Bản sao giảm 15% có giá 45.050 đ trong khi gói gốc vẫn 47.700 đ (TC06)."),

    heading("4.3. Nhóm mẫu cấu trúc"),
    pattern("4.3.1. Adapter",
            "Ngân hàng và nhà cung cấp SMS bên ngoài có giao diện khác hệ thống (ngân hàng chỉ trả danh sách giao dịch tiền vào, số điện thoại dạng +84, mã HTTP).",
            "BankApiAdapter lọc giao dịch của ExternalBankApi theo nội dung chuyển khoản, cộng tiền và trả lời theo giao diện BankGateway (đã nhận đủ hay chưa); SmsSenderAdapter đổi 0901… thành +84901… và dịch mã trả về của ExternalSmsApi về SmsSender.",
            "Target = BankGateway, SmsSender; Adapter = BankApiAdapter, SmsSenderAdapter; Adaptee = ExternalBankApi, ExternalSmsApi.",
            "Đổi nhà cung cấp chỉ cần viết Adapter mới; nghiệp vụ không phụ thuộc API ngoài (TC17, TC19, TC20)."),
    pattern("4.3.2. Composite",
            "Gói dịch vụ gồm nhiều dịch vụ (có thể chứa gói con) nhưng phải được báo giá, tính tiền như một dịch vụ.",
            "BasicService và ServicePackage cùng cài đặt ServiceComponent; giá gói bằng tổng giá thành phần trừ phần trăm giảm; add() chặn trộn dịch vụ khác đơn vị tính.",
            "Component = ServiceComponent; Leaf = BasicService; Composite = ServicePackage.",
            "Nơi báo giá và tính tiền xử lý dịch vụ đơn và gói như nhau. Combo (25.000 + 10.000 + 18.000) giảm 10% = 47.700 đ/kg (TC02).",
            ["public long unitPrice() {",
             "    long sum = 0;",
             "    for (ServiceComponent c : children) {",
             "        sum += c.unitPrice();             // gói con tự cộng tiếp",
             "    }",
             "    return Math.round(sum * (100 - discountPercent) / 100.0);",
             "}"]),
    pattern("4.3.3. Facade",
            "Tạo đơn, thu tiền, xem chi tiết đơn cần phối hợp nhiều service; nếu giao diện tự gọi từng service thì logic điều phối nằm ở trình duyệt và dễ để lại dữ liệu lệch.",
            "OrderProcessFacade cung cấp receiveOrder(), pay(), summary(), search(); khi tạo đơn, nếu processing-service lỗi thì hủy đơn vừa lưu – giao dịch bù trừ, dạng đơn giản của Saga.",
            "Facade = OrderProcessFacade; hệ thống con = OrderService, ProcessingClient, PaymentClient, BranchClient; Client = OrderController.",
            "Điều phối và xử lý lỗi nằm một chỗ; không để lại đơn mồ côi (TC36). Facade chỉ điều phối, không chứa quy tắc nghiệp vụ chính.",
            ["Order order = orders.create(actor, builder);",
             "try {",
             "    processing.start(new ProcessingClient.StartRequest(order.id(), ...));",
             "} catch (RuntimeException e) {",
             "    orders.discard(order.id());           // bù trừ",
             "    throw e;",
             "}"]),

    heading("4.4. Nhóm mẫu hành vi"),
    pattern("4.4.1. Strategy",
            "Dịch vụ tính theo kg (cho phép số lẻ) hoặc theo món (phải nguyên) với quy tắc kiểm tra khác nhau.",
            "PricingStrategy có hai cài đặt PerKgPricing, PerItemPricing; PricingStrategies.forUnit() chọn chiến lược theo đơn vị tính; ServiceComponent.priceFor() dùng chiến lược.",
            "Strategy = PricingStrategy; ConcreteStrategy = PerKgPricing, PerItemPricing; Context = ServiceComponent.",
            "Nơi tính tiền không cần if/else; thêm cách tính mới cần một lớp, một đơn vị tính và một dòng trong forUnit(), phần dùng không đổi (TC04, TC05)."),
    pattern("4.4.2. State",
            "Bước tiếp theo của đơn và vai trò được thực hiện bước đó phụ thuộc trạng thái hiện tại và loại đơn (có ủi hay không, giao tận nhà hay khách tự lấy); viết bằng switch dài ở nhiều nơi thì khó mở rộng.",
            "Mỗi trạng thái là một lớp cài đặt OrderState, tự quyết định trạng thái kế tiếp (next) và vai trò được chuyển bước (performer); OrderProcessing (context) giữ trạng thái hiện tại và lịch sử, ProcessingService từ chối người không đúng vai trò.",
            "Context = OrderProcessing; State = OrderState; ConcreteState = OrderStates.Received, Washing, Ironing, Ready, Delivering, Completed.",
            "Thêm một bước mới trong luồng (ví dụ \"Đang sấy\") chỉ cần thêm một lớp trạng thái cùng mã trạng thái và sửa next() của bước liền trước. "
            "Cái giá là số lớp tăng theo số trạng thái (TC12–TC14, TC37).",
            ["public static final class Ready implements OrderState {",
             "    @Override public StatusCode code() { return StatusCode.READY; }",
             "    @Override public OrderState next(OrderProcessing ctx) {",
             "        return ctx.homeDelivery() ? new Delivering() : new Completed();",
             "    }",
             "    @Override public Role performer(OrderProcessing ctx) {   // ai được chuyển bước",
             "        return ctx.homeDelivery() ? Role.COURIER : Role.RECEPTION;",
             "    }",
             "}"]),
    pattern("4.4.3. Observer",
            "Khi trạng thái đơn đổi, khách phải được thông báo (FR09); nếu ProcessingService gọi thẳng notification-service thì xử lý đơn phụ thuộc và lỗi theo service đó.",
            "OrderStatusPublisher giữ danh sách OrderStatusListener; ProcessingService chỉ phát sự kiện; NotificationListener chuyển sự kiện thành lời gọi REST sang notification-service. "
            "publish() bắt lỗi từng bên nhận nên đơn vẫn chuyển trạng thái khi notification-service tắt.",
            "Subject = OrderStatusPublisher; Observer = OrderStatusListener; ConcreteObserver = NotificationListener.",
            "Thêm bên nhận chỉ cần đăng ký listener; lỗi gửi tin được cô lập (TC15, TC16, TC32). Lưu ý thông báo gửi đồng bộ: notification-service treo thì phải chờ hết 5 giây.",
            ["public void publish(OrderStatusEvent event) {",
             "    for (OrderStatusListener l : listeners) {",
             "        try { l.onStatusChanged(event); }",
             "        catch (RuntimeException ex) { failedDeliveries.incrementAndGet(); }",
             "    }",
             "}"]),

    heading("4.5. Phối hợp các mẫu trong một luồng nghiệp vụ"),
    tbl("Bảng 4.2. Các mẫu tham gia luồng tạo đơn và thanh toán", ["Bước", "Mẫu tham gia"], [
        ("Quản trị tạo, nhân bản gói dịch vụ", "Composite, Prototype"),
        ("NV tiếp nhận dựng đơn, tính tiền từng dòng", "Builder, Strategy, Composite"),
        ("order-service điều phối tạo đơn qua nhiều service, hủy nếu lỗi", "Facade (bù trừ kiểu Saga)"),
        ("Hồ sơ xử lý chuyển trạng thái, đúng vai trò từng bước", "State"),
        ("Sự kiện được phát, khách nhận tin nhắn theo cấu hình bật/tắt SMS", "Observer, Adapter, Singleton"),
        ("Thanh toán chuyển khoản: mã QR, ngân hàng xác nhận", "Factory Method, Adapter"),
    ], [5570, 3500]),
)

# =====================================================================
# CHƯƠNG 5
# =====================================================================
add(
    chapter("CHƯƠNG 5. CÀI ĐẶT, KIỂM THỬ VÀ DEMO"),
    heading("5.1. Công nghệ và cấu trúc mã nguồn"),
    tbl("Bảng 5.1. Công nghệ sử dụng", ["Thành phần", "Công nghệ"], [
        ("Ngôn ngữ, nền tảng", "Java 17, Spring Boot 3.3.4; mỗi service một ứng dụng độc lập"),
        ("Gateway, Discovery, gọi REST", "Spring Cloud Gateway, Netflix Eureka, OpenFeign + LoadBalancer (Spring Cloud 2023.0.3)"),
        ("Giao diện", "HTML, CSS, JavaScript; bản đồ Leaflet; một trang, nhiều tab theo vai trò"),
        ("Lưu trữ dữ liệu", "SQLite (sqlite-jdbc) + Spring JdbcTemplate; mỗi service một file CSDL, Repository tự tạo bảng khi khởi động"),
        ("Xây dựng, kiểm thử", "Maven multi-module, JUnit 5; Python cho kiểm thử đầu-cuối"),
        ("Sơ đồ", "Mermaid (mã nguồn trong diagrams/src)"),
    ], [2700, 6370]),
    para("Mã nguồn gồm 10 module Maven: laundry-common, discovery-server, api-gateway và 7 service; mỗi service theo cùng cấu trúc gói controller, service, domain, repository, "
         "client, integration, config (tổng cộng 129 tệp Java, khoảng 4.900 dòng). Các script build.bat, start-all.bat, stop-all.bat, run-e2e.bat dùng để biên dịch, chạy và kiểm thử; reset-data.bat xóa dữ liệu để quay về dữ liệu mẫu."),
    heading("5.2. Cài đặt các quy tắc nghiệp vụ"),
    tbl("Bảng 5.2. Vị trí cài đặt các quy tắc nghiệp vụ", ["Quy tắc", "Vị trí cài đặt", "Kiểm thử"], [
        ("QĐ01, QĐ02", "ReceiveMethod (AT_STORE, HOME_DELIVERY); OrderBuilder.build() bắt buộc địa chỉ giao với đơn giao tận nhà; DeliveryService chỉ tạo hồ sơ giao cho đơn giao tận nhà, kiểm tra đúng NV được phân công", "TC09, TC23, TC24"),
        ("QĐ03", "SimulatedGpsProvider sinh hành trình 6 điểm khi bắt đầu giao; vai trò từng bước ở OrderState.performer(), kiểm tra trong ProcessingService.advance()", "TC23, TC37"),
        ("QĐ04", "OrderService gọi branch-service kiểm tra chi nhánh đang hoạt động", "TC11, TC29"),
        ("QĐ05", "StockItem theo cặp (chi nhánh, vật tư); InventoryService.createVoucher() lập phiếu StockVoucher nhiều dòng, ghi trọn vẹn trong một giao dịch", "TC28, TC43, TC44"),
        ("QĐ06", "OrderBuilder.addLine() chép đơn giá từ catalog-service vào OrderLine", "TC10, TC34"),
        ("QĐ07", "Trạng thái xử lý ở processing-service, thanh toán ở payment-service", "TC21, TC22"),
    ], [1400, 6170, 1500]),
    heading("5.3. Kiểm thử"),
    para("Kiểm thử đơn vị dùng JUnit 5 cho từng service, các service khác được thay bằng bản giả, CSDL là SQLite trong bộ nhớ nên chạy độc lập: **45/45 ca đạt**. "
         "Kiểm thử đầu-cuối (e2e_test.py) chạy trên hệ thống thật qua Gateway: **12/12 đạt**; chế độ --failover thêm 2 ca tắt service: **2/2 đạt**."),
    tbl("Bảng 5.3. Kết quả kiểm thử đơn vị (tóm tắt)", ["Mã", "Nội dung và kết quả mong đợi", "Kết quả"], [
        ("TC01", "Singleton: getInstance() luôn trả cùng một đối tượng", "Đạt"),
        ("TC02–TC06", "Composite, Strategy, Prototype: Combo 47.700 đ/kg; trộn kg với món bị từ chối; 2,5 kg = 62.500 đ; 2,5 món bị từ chối; bản sao 45.050 đ", "Đạt"),
        ("TC07–TC11", "Builder, Facade: đơn 161.000 đ; đơn rỗng, thiếu địa chỉ, chi nhánh ngừng hoạt động bị từ chối; đơn cũ giữ giá khi đổi giá", "Đạt"),
        ("TC12–TC16", "State, Observer: NV xử lý qua các bước, NV tiếp nhận hoàn tất đơn khách tự lấy; đơn chỉ giặt bỏ bước ủi; 4 sự kiện → 4 SMS; bên nhận lỗi đơn vẫn chuyển trạng thái", "Đạt"),
        ("TC17–TC20, TC22", "Adapter, Factory Method: SMS lỗi được ghi nhận; tiền mặt; chuyển khoản qua mã QR được ngân hàng xác nhận; chưa nhận hoặc nhận thiếu tiền thì vẫn Chưa thanh toán; không thanh toán lại", "Đạt"),
        ("TC23, TC24, TC37", "Giao tận nhà: phân công → Đang giao (6 điểm GPS) → Hoàn tất; phân công sai vai trò, chưa phân công, NV giao khác, đổi người khi đang giao bị từ chối; mỗi bước chỉ đúng vai trò được chuyển", "Đạt"),
        ("TC25, TC26", "Phân quyền: ma trận 11 thao tác, 13 xem, 26 không; thao tác sai vai trò bị từ chối", "Đạt"),
        ("TC27–TC30", "Khách hàng, kho, báo cáo: trùng SĐT bị từ chối; phiếu nhập 20, xuất 15 → tồn 5 có cảnh báo, phiếu xuất quá tồn bị từ chối; doanh thu theo chi nhánh", "Đạt"),
        ("TC36, TC40", "Facade: processing-service lỗi thì không để lại đơn; lọc đơn theo khách hàng và trạng thái xử lý đúng", "Đạt"),
        ("TC41, TC42", "Lưu SQLite: mở lại file CSDL sau khi “khởi động lại” – đơn và giá đã chụp, trạng thái, lịch sử, GPS còn nguyên; mã đơn mới không trùng; đơn chuyển tiếp đúng", "Đạt"),
        ("TC43, TC44", "Phiếu kho: một dòng xuất vượt tồn thì cả phiếu bị từ chối, không dòng nào bị trừ; lịch sử phiếu mới nhất trước, có tồn sau phiếu, lọc theo loại và vật tư", "Đạt"),
    ], [1700, 6370, 1000]),
    tbl("Bảng 5.4. Kết quả kiểm thử đầu-cuối", ["Mã", "Nội dung và kết quả quan sát", "Kết quả"], [
        ("TC31", "8 ứng dụng (7 service + Gateway) đăng ký với Eureka; gọi API qua cổng 8080", "Đạt"),
        ("E2E-01..06", "Tạo đơn, khởi tạo xử lý, 4 thông báo; giao tận nhà (NV giao bấm bước giặt → 403, chưa phân công → 400) với 6 điểm GPS; báo cáo gộp từ 3 service; phiếu nhập/xuất kho qua Gateway", "Đạt"),
        ("TC21, TC34", "QĐ07 (thu tiền không đổi trạng thái xử lý; NV tiếp nhận hoàn tất đơn khách tự lấy) và QĐ06 qua hai service", "Đạt"),
        ("TC35, TC38, TC39", "NV xử lý tạo đơn → 403; gọi API nội bộ qua Gateway → 403; chưa đăng nhập → 401", "Đạt"),
        ("TC32", "Tắt notification-service: đơn vẫn chuyển trạng thái, số lần gửi lỗi tăng", "Đạt"),
        ("TC33", "Tắt catalog-service: tạo đơn trả 503 có thông báo rõ; API khách hàng vẫn hoạt động", "Đạt"),
    ], [1700, 6370, 1000]),
    heading("5.4. Demo"),
    tbl("Bảng 5.5. Kịch bản demo", ["Bước", "Thao tác", "Điểm minh họa"], [
        ("1", "Chạy start-all.bat, mở Eureka dashboard", "Service Discovery"),
        ("2", "Lễ tân tạo đơn giặt 5 kg + ủi 3 món (161.000 đ); quản trị đổi giá, xem lại đơn cũ", "API Gateway, Builder, QĐ06"),
        ("3", "NV xử lý chuyển trạng thái tới Sẵn sàng giao; lễ tân hoàn tất đơn khách tự lấy; xem tab Thông báo", "State, Observer, Adapter"),
        ("4", "Lễ tân chọn chuyển khoản, hiện mã QR; xác nhận khi khách chưa chuyển → chưa nhận được tiền; giả lập khách chuyển rồi xác nhận → thành công", "Factory Method, Adapter, QĐ07"),
        ("5", "Đơn giao tận nhà: lễ tân phân công, NV xử lý giặt xong, NV giao bấm Bắt đầu giao → Đã giao xong, xem bản đồ GPS", "Giao tận nhà, phân quyền theo bước"),
        ("6", "Tắt notification-service rồi catalog-service, thao tác tiếp", "Cô lập lỗi (NFR10)"),
        ("7", "NV kho lập phiếu nhập/xuất, xem lịch sử phiếu; quản trị xem báo cáo", "QĐ05, gộp dữ liệu từ 3 service"),
    ], [700, 5370, 3000]),
    fig("03_xu_ly_don_state.png", "Hình 5.1. Màn hình xử lý đơn (State)", h=6.5, folder=SHOT),
    fig("10_eureka_dashboard.png", "Hình 5.2. Eureka dashboard: các service đã đăng ký", h=7.5, folder=SHOT),
)

# =====================================================================
# KẾT LUẬN, TÀI LIỆU, PHỤ LỤC
# =====================================================================
add(
    chapter("KẾT LUẬN"),
    heading("1. Kết quả đạt được"),
    para("Nhóm đã đặc tả bài toán, thiết kế và cài đặt hệ thống quản lý dịch vụ giặt ủi theo kiến trúc Microservices gồm API Gateway, Eureka và 7 service; "
         "mô hình hóa bằng 5 loại biểu đồ UML; áp dụng 10 mẫu GoF và 4 mẫu kiến trúc vào đúng vấn đề của bài toán. Hệ thống chạy được các luồng chính, "
         "đạt 45/45 ca kiểm thử đơn vị, 12/12 ca đầu-cuối, chứng minh được cô lập lỗi khi tắt service và dữ liệu còn nguyên sau khi khởi động lại."),
    heading("2. Hạn chế"),
    bullet("SQLite phù hợp chạy trên một máy; mã do bộ đếm trong từng tiến trình cấp nên chưa chạy được nhiều bản sao của một service – cần CSDL máy chủ (PostgreSQL) và sequence/UUID."),
    bullet("Xác thực bằng header chỉ để minh họa; gọi thẳng cổng service có thể tự khai vai trò."),
    bullet("Gọi REST đồng bộ: service đích treo thì bên gọi phải chờ hết thời gian chờ; bù trừ chưa xử lý trường hợp trả lời chậm."),
    heading("3. Hướng phát triển"),
    para("Chuyển từ SQLite sang CSDL máy chủ riêng cho từng service (PostgreSQL) để chạy nhiều bản sao; xác thực JWT tại Gateway; gửi thông báo bất đồng bộ qua message broker; đóng gói Docker; "
         "bổ sung ứng dụng đặt đơn cho khách hàng và tích hợp ngân hàng (VietQR), SMS thật."),
    heading("TÀI LIỆU THAM KHẢO"),
    para("[1] Lâm Duy Quý, Bài giảng Kiến trúc và Thiết kế phần mềm (Bài 01–03), Học viện Công nghệ Bưu chính Viễn thông, 2026."),
    para("[2] E. Gamma, R. Helm, R. Johnson, J. Vlissides, Design Patterns: Elements of Reusable Object-Oriented Software, Addison-Wesley, 1994."),
    para("[3] R. C. Martin, Clean Architecture: A Craftsman’s Guide to Software Structure and Design, Prentice Hall, 2017."),
    para("[4] L. Bass, P. Clements, R. Kazman, Software Architecture in Practice, 4th ed., Addison-Wesley, 2021."),
    para("[5] M. Richards, N. Ford, Fundamentals of Software Architecture: An Engineering Approach, O’Reilly Media, 2020."),
    para("[6] C. Larman, Applying UML and Patterns, 3rd ed., Prentice Hall, 2004."),
    para("[7] S. Newman, Building Microservices: Designing Fine-Grained Systems, 2nd ed., O’Reilly Media, 2021."),
    para("[8] C. Richardson, Microservices Patterns, Manning, 2018; microservices.io."),
    para("[9] Spring, Spring Boot và Spring Cloud Reference Documentation, https://spring.io/projects."),
    heading("PHỤ LỤC"),
    heading("Phụ lục A. Hướng dẫn chạy hệ thống"),
    bullet("Yêu cầu: JDK 17, Maven 3.9; Python 3 nếu chạy kiểm thử đầu-cuối."),
    bullet("Trong thư mục source-code/laundry-microservices: chạy build.bat (biên dịch, chạy 45 test), sau đó start-all.bat; đợi khoảng 60 giây. Muốn quay về dữ liệu mẫu: stop-all.bat rồi reset-data.bat."),
    bullet("Mở http://localhost:8761 (Eureka, thấy 8 ứng dụng) và http://localhost:8080 (giao diện); đăng nhập nhanh theo vai trò, mật khẩu 123456."),
    bullet("Chạy run-e2e.bat để kiểm thử đầu-cuối; stop-all.bat để tắt toàn bộ."),
    heading("Phụ lục B. Cấu trúc thư mục nộp bài"),
    bullet("report/ – báo cáo (bản đầy đủ chi tiết ở report/ban-day-du/); slides/ – slide thuyết trình."),
    bullet("source-code/laundry-microservices/ – mã nguồn, script chạy, kiểm thử đầu-cuối (e2e/)."),
    bullet("diagrams/ – mã nguồn và ảnh các sơ đồ; screenshots/ – ảnh màn hình; docs/ – tài liệu hướng dẫn cho thành viên."),
)

# =====================================================================
# Đánh dấu cấp tiêu đề cho mục lục (outlineLvl)
# =====================================================================
TOP = re.compile(r"^(PHẦN MỞ ĐẦU|CHƯƠNG \d|KẾT LUẬN$|TÀI LIỆU THAM KHẢO$|PHỤ LỤC$)")
L2 = re.compile(r"^(\d+\.\d+\. |\d\. |Phụ lục [A-D]\. )")
L3 = re.compile(r"^\d+\.\d+\.\d+\. ")
for p in doc.paragraphs:
    t = p.text.strip()
    if not t or not p.runs or not p.runs[0].bold or len(t) > 120 or p._p.findall(f".//{{{W}}}numPr"):
        continue
    lvl = 0 if TOP.match(t) else 2 if L3.match(t) else 1 if L2.match(t) else None
    if lvl is None:
        continue
    ppr = p._p.get_or_add_pPr()
    new = _px(f'<w:outlineLvl {NS} w:val="{lvl}"/>')
    rpr = ppr.find(f"{{{W}}}rPr")
    if rpr is not None:
        rpr.addprevious(new)
    else:
        ppr.append(new)

# Giữ Bảng 2.5 (ma trận phân quyền) trên cùng một trang: mọi dòng trừ dòng cuối "đi cùng dòng sau"
for t in doc.tables:
    if t.rows[0].cells[0].text.strip() == "Module (service)":
        for row in t.rows[:-1]:
            for c in row.cells:
                for p in c.paragraphs:
                    p.paragraph_format.keep_with_next = True

doc.save(str(OUT))
print("Đã tạo", OUT)
