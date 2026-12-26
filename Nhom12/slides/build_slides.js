// Tạo slide bảo vệ (.pptx) cho đề tài Hệ thống quản lý dịch vụ giặt ủi – Microservices.
// Chạy:  set NODE_PATH=node_modules && node build_slides.js
const fs = require("fs");
const path = require("path");
const pptxgen = require("pptxgenjs");
const { applyTheme } = require(process.env.APPLY_THEME);

const ROOT = path.resolve(__dirname, "..");
const DIA = (f) => path.join(ROOT, "diagrams", f);
const SHOT = (f) => path.join(ROOT, "screenshots", f);
const OUT = path.join(__dirname, "Slide_Nhom13_Microservices.pptx");

const THEME = {
  name: "Giat ui Sach Se",
  headFontFace: "Cambria",
  bodyFontFace: "Calibri",
  colors: {
    dk1: "1B2B34", lt1: "FFFFFF", dk2: "0B4F6C", lt2: "EAF4F6",
    accent1: "1B998B", accent2: "7CC6D6", accent3: "F4A259", accent4: "5C6B73",
    accent5: "BFE3EA", accent6: "E76F51", hlink: "1B998B", folHlink: "5C6B73",
  },
};

const pres = new pptxgen();
pres.layout = "LAYOUT_WIDE"; // 13.333 x 7.5
pres.theme = { headFontFace: THEME.headFontFace, bodyFontFace: THEME.bodyFontFace };
pres.title = "Hệ thống quản lý dịch vụ giặt ủi – Microservices";
pres.author = "Nhóm 13";
const C = pres.SchemeColor;
const W = 13.333;

// ---------- Layouts ----------
pres.defineSlideMaster({
  title: "DARK",
  background: { color: C.text2 },
  objects: [
    { placeholder: { options: { name: "title", type: "title", x: 0.8, y: 2.0, w: 8.6, h: 1.8, fontSize: 42, bold: true,
      color: C.background1, valign: "bottom", align: "left", fontFace: THEME.headFontFace }, text: "" } },
    { placeholder: { options: { name: "body", type: "body", x: 0.8, y: 3.95, w: 8.6, h: 1.0, fontSize: 20,
      color: C.accent5, valign: "top", align: "left" }, text: "" } },
  ],
});
pres.defineSlideMaster({
  title: "CONTENT",
  background: { color: C.background1 },
  margin: [0.5, 0.6, 0.6, 0.6],
  objects: [
    { placeholder: { options: { name: "title", type: "title", x: 0.6, y: 0.35, w: 9.3, h: 0.85, fontSize: 28, bold: true,
      color: C.text2, valign: "middle", align: "left", fontFace: THEME.headFontFace, margin: 0 }, text: "" } },
    { text: { text: "Nhóm 13 · Kiến trúc và Thiết kế phần mềm", options: { x: 0.6, y: 7.0, w: 6, h: 0.3, fontSize: 10,
      color: C.accent4, margin: 0 } } },
  ],
  slideNumber: { x: 12.2, y: 7.0, w: 0.5, h: 0.3, fontSize: 10, color: C.accent4, align: "right" },
});

// ---------- Tiện ích ----------
function pngSize(file) {
  const b = fs.readFileSync(file);
  return { w: b.readUInt32BE(16), h: b.readUInt32BE(20) };
}
function img(slide, file, x, y, w, h, name) {
  const s = pngSize(file);
  let iw = w, ih = (w * s.h) / s.w;
  if (ih > h) { ih = h; iw = (h * s.w) / s.h; }
  slide.addImage({ path: file, x: x + (w - iw) / 2, y: y + (h - ih) / 2, w: iw, h: ih, objectName: name || path.basename(file),
    altText: name || path.basename(file) });
}
function title(slide, t) { slide.addText(t, { placeholder: "title" }); }
function text(slide, t, o) { slide.addText(t, Object.assign({ isTextBox: true, fontSize: 16, color: C.text1, valign: "top", margin: 0 }, o)); }
function card(slide, x, y, w, h, fill, name) {
  slide.addShape(pres.shapes.ROUNDED_RECTANGLE, { x, y, w, h, rectRadius: 0.12, fill: { color: fill || C.background2 },
    line: { color: fill || C.background2 }, objectName: name || "card" });
}
function dot(slide, x, y, label, fill, d) {
  d = d || 0.55;
  slide.addShape(pres.shapes.OVAL, { x, y, w: d, h: d, fill: { color: fill || C.accent1 }, line: { color: fill || C.accent1 }, objectName: "dot" });
  slide.addText(label, { isTextBox: true, x, y, w: d, h: d, align: "center", valign: "middle", fontSize: d > 0.5 ? 16 : 12, bold: true,
    color: C.background1, margin: 0 });
}
function pill(slide, label, x, y, w) {
  w = w || 2.6;
  slide.addShape(pres.shapes.ROUNDED_RECTANGLE, { x, y, w, h: 0.42, rectRadius: 0.21, fill: { color: C.accent3 }, line: { color: C.accent3 }, objectName: "presenter" });
  slide.addText(label, { isTextBox: true, x, y, w, h: 0.42, align: "center", valign: "middle", fontSize: 13, bold: true, color: C.text1, margin: 0 });
}
function bullets(items, size) {
  return items.map((t, i) => {
    const parts = Array.isArray(t) ? t : [t];
    return parts.map((p, j) => ({
      text: typeof p === "string" ? p : p.text,
      options: Object.assign({ fontSize: size || 16, color: C.text1 },
        j === 0 ? { bullet: { indent: 18 }, paraSpaceAfter: 8 } : {},
        typeof p === "string" ? {} : p.options,
        j === parts.length - 1 && i < items.length - 1 ? { breakLine: true } : {}),
    }));
  }).flat();
}
const B = (t) => ({ text: t, options: { bold: true, color: C.text2 } });

// =====================================================================
// 1. Trang bìa
pres.addSection({ title: "Mở đầu" });
let s = pres.addSlide({ masterName: "DARK", sectionTitle: "Mở đầu" });
s.addText("Hệ thống quản lý dịch vụ giặt ủi", { placeholder: "title" });
s.addText("Thiết kế theo kiến trúc Microservices · API Gateway · Service Discovery", { placeholder: "body" });
s.addShape(pres.shapes.OVAL, { x: 9.6, y: 0.9, w: 3.2, h: 3.2, fill: { color: C.accent1, transparency: 30 }, line: { color: C.accent1, transparency: 30 }, objectName: "deco1" });
s.addShape(pres.shapes.OVAL, { x: 10.9, y: 3.3, w: 1.9, h: 1.9, fill: { color: C.accent2, transparency: 40 }, line: { color: C.accent2, transparency: 40 }, objectName: "deco2" });
s.addShape(pres.shapes.OVAL, { x: 9.3, y: 4.5, w: 1.0, h: 1.0, fill: { color: C.accent3, transparency: 20 }, line: { color: C.accent3, transparency: 20 }, objectName: "deco3" });
text(s, [
  { text: "Nhóm 13", options: { bold: true, color: C.background1, breakLine: true } },
  { text: "Phạm Tuấn Minh (NT) · Cao Đức Anh · Phạm Anh Tú · Dương Tất Trường", options: { color: C.background1, breakLine: true } },
  { text: "GVHD: ThS. Lâm Duy Quý · Môn Kiến trúc và Thiết kế phần mềm", options: { color: C.accent5 } },
], { x: 0.8, y: 5.6, w: 10, h: 1.2, fontSize: 16 });
s.addNotes("Minh mở đầu: giới thiệu nhóm, đề tài và hướng tiếp cận microservices theo gợi ý của thầy.");

// 2. Nội dung
s = pres.addSlide({ masterName: "CONTENT", sectionTitle: "Mở đầu" });
title(s, "Nội dung trình bày");
const agenda = [
  ["Bài toán và yêu cầu hệ thống", "Cao Đức Anh"],
  ["Kiến trúc Microservices", "Phạm Tuấn Minh"],
  ["Thiết kế UML theo service", "Phạm Anh Tú"],
  ["Mẫu thiết kế – mỗi người một nhóm service", "Cả nhóm"],
  ["Cài đặt, kiểm thử và demo", "Dương Tất Trường"],
];
agenda.forEach(([t, who], i) => {
  const y = 1.55 + i * 1.0;
  dot(s, 0.8, y, String(i + 1));
  text(s, t, { x: 1.6, y: y - 0.02, w: 6.2, h: 0.35, fontSize: 20, bold: true, color: C.text2 });
  text(s, who, { x: 1.6, y: y + 0.36, w: 6.2, h: 0.3, fontSize: 14, color: C.accent4 });
});
card(s, 8.5, 1.55, 4.2, 4.6, C.background2, "summary");
const stats = [["7", "microservice nghiệp vụ"], ["10", "mẫu thiết kế GoF"], ["45/45", "unit test đạt"]];
stats.forEach(([n, l], i) => {
  text(s, n, { x: 8.8, y: 1.8 + i * 1.45, w: 3.6, h: 0.8, fontSize: 44, bold: true, color: C.accent1, fontFace: THEME.headFontFace });
  text(s, l, { x: 8.8, y: 2.6 + i * 1.45, w: 3.6, h: 0.35, fontSize: 15, color: C.text1 });
});
s.addNotes("Thứ tự trình bày và người phụ trách từng phần. Mỗi thành viên trình bày đúng service và mẫu thiết kế của mình.");

// 3. Bài toán
pres.addSection({ title: "Bài toán" });
s = pres.addSlide({ masterName: "CONTENT", sectionTitle: "Bài toán" });
title(s, "Bài toán: cửa hàng giặt ủi nhiều chi nhánh");
text(s, bullets([
  "Nhận đồ tại cửa hàng; khách tự đến lấy hoặc giao tận nhà, theo dõi GPS mô phỏng",
  "Giặt → (ủi) → sẵn sàng → (đang giao) → hoàn tất; mỗi bước đúng vai trò, báo khách qua SMS",
  "Thanh toán tiền mặt, chuyển khoản, cổng trực tuyến",
  "Quản lý dịch vụ, bảng giá, nhân viên, chi nhánh, kho (phiếu nhập/xuất), báo cáo",
]), { x: 0.6, y: 1.45, w: 6.6, h: 2.6 });
[["12", "nhóm chức năng"], ["7", "tác nhân"], ["7", "quy tắc nghiệp vụ"]].forEach(([n, l], i) => {
  const x = 7.6 + i * 1.75;
  card(s, x, 1.45, 1.55, 1.9, C.background2, "stat");
  text(s, n, { x, y: 1.6, w: 1.55, h: 0.9, fontSize: 40, bold: true, color: C.accent1, align: "center", fontFace: THEME.headFontFace });
  text(s, l, { x: x + 0.1, y: 2.5, w: 1.35, h: 0.7, fontSize: 13, align: "center" });
});
text(s, "Hai quy tắc định hình kiến trúc", { x: 0.6, y: 4.3, w: 8, h: 0.4, fontSize: 20, bold: true, color: C.text2 });
[["QĐ06", "Lưu giá tại thời điểm tạo đơn", "Đổi bảng giá không làm thay đổi đơn cũ → đơn phải giữ bản sao giá"],
 ["QĐ07", "Trạng thái độc lập", "Trạng thái xử lý và trạng thái thanh toán được quản lý tách rời"]].forEach(([c, t, d], i) => {
  const x = 0.6 + i * 6.15;
  card(s, x, 4.85, 5.95, 1.75, C.background2, "rule");
  dot(s, x + 0.25, 5.1, c, C.accent3, 0.9);
  text(s, t, { x: x + 1.35, y: 5.05, w: 4.4, h: 0.4, fontSize: 17, bold: true, color: C.text2 });
  text(s, d, { x: x + 1.35, y: 5.5, w: 4.4, h: 0.9, fontSize: 14 });
});
s.addNotes("Anh trình bày: phạm vi chức năng và 7 quy tắc nghiệp vụ. Nhấn mạnh QĐ06 và QĐ07 vì chúng quyết định cách tách service.");

// 4. So sánh kiến trúc
pres.addSection({ title: "Kiến trúc" });
s = pres.addSlide({ masterName: "CONTENT", sectionTitle: "Kiến trúc" });
title(s, "Vì sao chọn Microservices");
const hdr = (t, hl) => ({ text: t, options: { bold: true, color: hl ? C.background1 : C.text2, fill: { color: hl ? C.accent1 : C.background2 } } });
const cell = (t, hl) => ({ text: t, options: hl ? { bold: true, color: C.text2, fill: { color: C.accent5 } } : {} });
const rows = [
  ["Tiêu chí", "Monolithic", "Layered", "Microservices", "Event-Driven"],
  ["Tách theo nghiệp vụ", "Thấp", "Thấp", "Cao", "Cao"],
  ["Mở rộng từng phần", "Không", "Không", "Có", "Có"],
  ["Cô lập lỗi", "Thấp", "Thấp", "Cao", "Cao"],
  ["Triển khai độc lập", "Không", "Không", "Có", "Có"],
  ["Nhất quán dữ liệu", "Dễ", "Dễ", "Khó (cần bù trừ)", "Khó"],
  ["Độ phức tạp", "Thấp", "Thấp", "Cao", "Cao (broker)"],
  ["4 người làm song song", "Khó", "Trung bình", "Tốt", "Trung bình"],
];
s.addTable(rows.map((r, i) => r.map((c, j) => (i === 0 ? hdr(c, j === 3) : cell(c, j === 3)))), {
  x: 0.6, y: 1.45, w: 12.1, colW: [3.1, 2.1, 2.1, 2.7, 2.1], fontSize: 15, color: C.text1, fontFace: THEME.bodyFontFace,
  border: { type: "solid", pt: 0.75, color: "BFD3D9" }, rowH: 0.48, valign: "middle", margin: 0.08, objectName: "comparison",
});
text(s, [
  { text: "Đánh đổi: ", options: { bold: true, color: C.text2 } },
  { text: "phức tạp hơn và dữ liệu phân tán. Nhóm giữ đơn giản: chỉ REST, Eureka + Gateway, lỗi trả 503 rõ ràng, bù trừ khi tạo đơn, không dùng message broker. Với một chuỗi vài chi nhánh, monolith vẫn đủ – đây là lựa chọn có chủ đích." },
], { x: 0.6, y: 5.55, w: 12.1, h: 1.0, fontSize: 15 });
s.addNotes("Minh: bốn phong cách theo bài giảng. Microservices thắng ở cô lập lỗi, triển khai độc lập và chia việc. Chủ động nói về đánh đổi và cách giảm.");

// 5. Kiến trúc tổng thể
s = pres.addSlide({ masterName: "CONTENT", sectionTitle: "Kiến trúc" });
title(s, "Kiến trúc tổng thể");
img(s, DIA("H2_1_kien_truc_tong_the.png"), 0.6, 1.3, 12.1, 5.5, "Kiến trúc tổng thể");
s.addNotes("Mọi yêu cầu từ giao diện đi qua API Gateway (8080). Gateway hỏi Eureka (8761) để biết service ở đâu. 7 service, mỗi service một tiến trình và một CSDL SQLite riêng (file .db). Cổng thanh toán, SMS, GPS là giả lập.");

// 6. Phân rã 7 service
s = pres.addSlide({ masterName: "CONTENT", sectionTitle: "Kiến trúc" });
title(s, "Phân rã thành 7 service theo nghiệp vụ");
const svcs = [
  ["catalog-service", ":8083", "M01 Dịch vụ, bảng giá", "Minh"],
  ["order-service", ":8084", "M02 Khách · M03 Đơn · M10 Báo cáo", "Anh"],
  ["branch-service", ":8082", "M09 Chi nhánh, kho (phiếu)", "Anh"],
  ["processing-service", ":8085", "M04 Xử lý · M05 Giao nhận", "Tú"],
  ["notification-service", ":8087", "M07 Thông báo", "Tú"],
  ["payment-service", ":8086", "M06 Thanh toán", "Trường"],
  ["staff-service", ":8081", "M08 Nhân viên", "Trường"],
];
svcs.forEach(([n, p, m, who], i) => {
  const col = i % 4, row = Math.floor(i / 4);
  const x = 0.6 + col * 3.07, y = 1.45 + row * 2.05;
  card(s, x, y, 2.87, 1.85, C.background2, "service");
  text(s, n, { x: x + 0.2, y: y + 0.18, w: 2.5, h: 0.4, fontSize: 16, bold: true, color: C.text2 });
  text(s, p, { x: x + 0.2, y: y + 0.55, w: 1.2, h: 0.3, fontSize: 13, color: C.accent4 });
  text(s, m, { x: x + 0.2, y: y + 0.85, w: 2.5, h: 0.55, fontSize: 14 });
  text(s, who, { x: x + 0.2, y: y + 1.42, w: 2.5, h: 0.3, fontSize: 13, bold: true, color: C.accent1 });
});
card(s, 0.6 + 3 * 3.07, 1.45 + 2.05, 2.87, 1.85, C.text2, "merge-note");
text(s, [
  { text: "Lý do gộp", options: { bold: true, color: C.background1, breakLine: true } },
  { text: "Khách hàng chỉ phục vụ tạo đơn; giao nhận là một phần vòng đời xử lý đơn.", options: { color: C.background1 } },
], { x: 0.6 + 3 * 3.07 + 0.2, y: 1.45 + 2.05 + 0.18, w: 2.5, h: 1.5, fontSize: 14 });
text(s, "10 module phân tích (M01–M10) → 7 service; phụ thuộc giữa các service không tạo vòng.", { x: 0.6, y: 5.8, w: 12, h: 0.4, fontSize: 15, color: C.accent4 });
s.addNotes("Mỗi service sở hữu dữ liệu riêng. Giải thích vì sao gộp khách hàng vào order-service và giao nhận vào processing-service.");

// 7. Giao tiếp và dữ liệu
s = pres.addSlide({ masterName: "CONTENT", sectionTitle: "Kiến trúc" });
title(s, "Giao tiếp REST và dữ liệu riêng từng service");
img(s, DIA("H2_2_phu_thuoc_service.png"), 0.6, 1.3, 12.1, 3.0, "Quan hệ gọi REST");
const comm = [
  ["REST + OpenFeign", "Gọi theo tên service; header người dùng được chuyển tiếp để service đích tự kiểm tra quyền"],
  ["Database per Service", "Mỗi service một file SQLite riêng; cần dữ liệu khác thì gọi API"],
  ["QĐ06 tự nhiên", "order-service chép giá từ catalog-service vào dòng đơn của mình"],
  ["QĐ07 tự nhiên", "Xử lý ở processing-service, thanh toán ở payment-service"],
];
comm.forEach(([h, d], i) => {
  const x = 0.6 + (i % 2) * 6.15, y = 4.5 + Math.floor(i / 2) * 1.1;
  dot(s, x, y + 0.05, String(i + 1), C.accent1, 0.45);
  text(s, h, { x: x + 0.65, y, w: 5.3, h: 0.35, fontSize: 16, bold: true, color: C.text2 });
  text(s, d, { x: x + 0.65, y: y + 0.36, w: 5.3, h: 0.6, fontSize: 14 });
});
s.addNotes("Lời gọi đồng bộ giữa 6 cặp service. Service gọi lỗi → 503 kèm tên service, các chức năng khác vẫn chạy. Facade hủy đơn nếu processing lỗi (bù trừ).");

// 7b. Phân quyền và bảo vệ API
s = pres.addSlide({ masterName: "CONTENT", sectionTitle: "Kiến trúc" });
title(s, "Phân quyền và bảo vệ API nội bộ");
[["API cho người dùng", "Mỗi service tự kiểm tra quyền theo ma trận vai trò × module: ghi cần ●, đọc cần ○. Chưa đăng nhập 401, thiếu quyền 403."],
 ["API tra cứu dùng chung", "Danh mục dịch vụ, báo giá, chi nhánh, danh bạ nhân viên – nhiều service và màn hình cùng cần."],
 ["API nội bộ", "POST /api/processing, /api/payments, /api/notifications/order-status chỉ cho service gọi service – Gateway chặn (403)."]].forEach(([h, d], i) => {
  const y = 1.5 + i * 1.45;
  dot(s, 0.7, y + 0.05, String(i + 1), C.accent1, 0.55);
  text(s, h, { x: 1.5, y, w: 6.3, h: 0.4, fontSize: 18, bold: true, color: C.text2 });
  text(s, d, { x: 1.5, y: y + 0.42, w: 6.3, h: 0.9, fontSize: 15 });
});
card(s, 8.3, 1.5, 4.4, 4.35, C.background2, "limit");
text(s, [
  { text: "Hạn chế (nói trước khi bị hỏi)", options: { bold: true, color: C.text2, breakLine: true } },
  { text: "Xác thực bằng header chỉ để minh họa: gọi thẳng cổng 8081–8087 có thể tự khai vai trò.", options: { breakLine: true } },
  { text: " ", options: { breakLine: true } },
  { text: "Thực tế: JWT kiểm tra tại Gateway, service nằm trong mạng nội bộ, xác thực giữa các service." },
], { x: 8.55, y: 1.75, w: 3.9, h: 3.9, fontSize: 15 });
s.addNotes("Trường: ba lớp phân quyền. TC35 (NV xử lý tạo đơn → 403), TC38 (API nội bộ → 403), TC39 (không đăng nhập → 401). Chủ động nêu hạn chế.");

// 8. Component diagram
s = pres.addSlide({ masterName: "CONTENT", sectionTitle: "Kiến trúc" });
title(s, "Sơ đồ thành phần – xuất phát từ giao diện");
img(s, DIA("H2_3_component_diagram.png"), 0.6, 1.25, 5.9, 5.65, "Component diagram");
const howto = [
  [B("Giao diện"), " → API Gateway → Controller của service"],
  [B("Trong service: "), "Controller → Service → Repository"],
  [B("Vòng tròn: "), "interface REST mà mỗi service cung cấp"],
  [B("Nét đứt «use»: "), "interface yêu cầu từ service khác qua Feign client"],
  [B("Eureka, hệ thống ngoài: "), "service đăng ký với Eureka; SMS, cổng thanh toán, GPS qua Adapter"],
];
text(s, bullets(howto, 17), { x: 7.0, y: 1.6, w: 5.7, h: 3.2 });
card(s, 7.0, 5.0, 5.7, 1.5, C.background2, "note");
text(s, "Chi tiết: Hình 2.3 trong báo cáo", { x: 7.0, y: 4.45, w: 5.7, h: 0.35, fontSize: 14, color: C.accent4 });
text(s, "Microservices ở mức hệ thống, phân tầng ở mức từng service – mọi service có cùng cấu trúc gói.", { x: 7.25, y: 5.2, w: 5.2, h: 1.1, fontSize: 16, italic: true, color: C.text2 });
s.addNotes("Component diagram theo yêu cầu của thầy: bắt đầu từ UI. Đọc từ trên xuống.");

// 9a. UML – use case
pres.addSection({ title: "UML" });
s = pres.addSlide({ masterName: "CONTENT", sectionTitle: "UML" });
title(s, "Use case: 14 ca sử dụng, chia hai nhóm");
pill(s, "Trình bày: Cao Đức Anh", 10.15, 0.57, 2.55);
img(s, DIA("H3_0_use_case.png"), 0.6, 1.3, 7.3, 5.6, "Use case nghiệp vụ");
img(s, DIA("H3_0b_use_case_quan_tri.png"), 8.1, 1.3, 4.6, 5.6, "Use case quản trị");
s.addNotes("Anh: (a) nghiệp vụ đơn hàng, (b) quản trị. Khách hàng là tác nhân phụ nhận tin; UC03 và UC05 include UC06. Ghi GPS là bước bên trong UC09.");

// 9. UML – luồng tạo đơn
s = pres.addSlide({ masterName: "CONTENT", sectionTitle: "UML" });
title(s, "Luồng tạo đơn qua nhiều service");
pill(s, "Trình bày: Phạm Anh Tú", 10.15, 0.57, 2.55);
img(s, DIA("H3_1_seq_tao_don.png"), 0.6, 1.3, 12.1, 5.25, "Sequence tạo đơn");
text(s, "Kiểm tra quyền → Builder lấy giá (QĐ06) → OrderService kiểm tra chi nhánh, cấp mã, lưu → processing khởi tạo hồ sơ → SMS; lỗi thì hủy đơn (alt)", { x: 0.6, y: 6.55, w: 12.1, h: 0.4, fontSize: 14, color: C.accent4 });
s.addNotes("Tú: các biểu đồ UML gồm use case, activity (giữ từ phân tích), 4 sequence, 4 class theo service, 2 state. Đi qua luồng tạo đơn từng bước.");

// 10. Tổng quan mẫu thiết kế
pres.addSection({ title: "Mẫu thiết kế" });
s = pres.addSlide({ masterName: "CONTENT", sectionTitle: "Mẫu thiết kế" });
title(s, "10 mẫu thiết kế, đặt trong từng service");
const groups = [
  ["Khởi tạo", [["Singleton", "laundry-common"], ["Factory Method", "payment"], ["Builder", "order"], ["Prototype", "catalog"]]],
  ["Cấu trúc", [["Adapter", "payment, notification"], ["Composite", "catalog"], ["Facade", "order"]]],
  ["Hành vi", [["Strategy", "catalog"], ["State", "processing"], ["Observer", "processing → notification"]]],
];
groups.forEach(([g, items], i) => {
  const x = 0.6 + i * 4.1;
  card(s, x, 1.45, 3.9, 4.9, C.background2, "group");
  text(s, g, { x: x + 0.3, y: 1.65, w: 3.3, h: 0.45, fontSize: 20, bold: true, color: C.accent1, fontFace: THEME.headFontFace });
  items.forEach(([p, svc], k) => {
    text(s, p, { x: x + 0.3, y: 2.35 + k * 0.95, w: 3.3, h: 0.35, fontSize: 17, bold: true, color: C.text2 });
    text(s, svc, { x: x + 0.3, y: 2.7 + k * 0.95, w: 3.3, h: 0.3, fontSize: 14, color: C.accent4 });
  });
});
text(s, "Cộng thêm mẫu kiến trúc: API Gateway · Service Discovery · Database per Service · Saga (dạng đơn giản)", { x: 0.6, y: 6.5, w: 12.1, h: 0.4, fontSize: 15, color: C.accent4 });
s.addNotes("Mỗi mẫu gắn với một vấn đề cụ thể. Sau đây mỗi thành viên trình bày mẫu trong service của mình.");

// 11–14. Mỗi thành viên
function memberSlide(t, who, file, imgBox, blocks, notes) {
  const sl = pres.addSlide({ masterName: "CONTENT", sectionTitle: "Mẫu thiết kế" });
  title(sl, t);
  pill(sl, "Trình bày: " + who, 10.15, 0.57, 2.55);
  img(sl, DIA(file), imgBox[0], imgBox[1], imgBox[2], imgBox[3], t);
  let y = blocks.y;
  blocks.items.forEach(([h, d]) => {
    text(sl, h, { x: blocks.x, y, w: blocks.w, h: 0.38, fontSize: 18, bold: true, color: C.accent1 });
    text(sl, d, { x: blocks.x, y: y + 0.4, w: blocks.w, h: blocks.dh, fontSize: 15 });
    y += 0.45 + blocks.dh;
  });
  sl.addNotes(notes);
  return sl;
}
memberSlide("catalog: Composite, Strategy, Prototype", "Phạm Tuấn Minh", "H3_5_class_catalog.png",
  [0.6, 1.3, 12.1, 2.9],
  { x: 0.6, y: 4.4, w: 12.1, dh: 0.38, items: [
    ["Composite", "Gói dịch vụ và dịch vụ đơn cùng giao diện ServiceComponent: Combo = (25.000 + 10.000 + 18.000) − 10% = 47.700 đ/kg"],
    ["Strategy", "PerKgPricing / PerItemPricing: 2,5 kg = 62.500 đ; 2,5 món bị từ chối"],
    ["Prototype", "ServicePackage.copy(): bản sao giảm 15% = 45.050 đ, gói gốc vẫn 47.700 đ (TC06)"],
  ] },
  "Minh: demo tab Dịch vụ & giá – nhân bản gói, đổi giá. Câu hỏi hay gặp: nhân bản sâu hay nông, vì sao gói không trộn kg với món.");
memberSlide("order-service: Builder, Facade", "Cao Đức Anh", "H3_6_class_order.png",
  [0.6, 1.3, 7.0, 5.5],
  { x: 8.0, y: 1.5, w: 4.7, dh: 1.2, items: [
    ["Builder", "OrderBuilder dựng đơn từng bước; addLine() gọi catalog lấy giá và chụp vào OrderLine (QĐ06); build() kiểm tra QĐ01, QĐ02"],
    ["Facade", "OrderProcessFacade là điểm vào cho tạo đơn, thu tiền, chi tiết đơn – phối hợp OrderService, processing, payment, branch"],
    ["Bù trừ (Saga đơn giản)", "processing-service lỗi → hủy đơn vừa tạo, trả 503; đơn sai quy định không tốn mã (TC36)"],
  ] },
  "Anh: demo tạo đơn 161.000 đ, xem chi tiết đơn, đơn giao tận nhà thiếu địa chỉ bị từ chối. Câu hỏi: Facade khác Controller thế nào.");
(() => {
  const sl = pres.addSlide({ masterName: "CONTENT", sectionTitle: "Mẫu thiết kế" });
  title(sl, "processing-service: State, Observer");
  pill(sl, "Trình bày: Phạm Anh Tú", 10.15, 0.57, 2.55);
  img(sl, DIA("H3_9_state_xu_ly.png"), 0.6, 1.3, 2.95, 5.65, "State");
  img(sl, DIA("H4_10_observer.png"), 3.7, 1.3, 3.75, 5.65, "Observer");
  const items = [
    ["State", "6 trạng thái; mỗi trạng thái tự quyết định bước kế tiếp và vai trò được chuyển (performer()): giặt/ủi do NV xử lý, giao tận nhà do NV giao được phân công, khách tự lấy do NV tiếp nhận (TC12–TC14, TC37)"],
    ["Observer", "OrderStatusPublisher báo cho NotificationListener → REST sang notification-service"],
    ["Cô lập lỗi", "publish() bắt lỗi từng Observer: tắt notification-service thì đơn vẫn chuyển trạng thái (TC16, TC32)"],
  ];
  items.forEach(([h, d], i) => {
    const y = [1.4, 3.1, 4.5][i];
    text(sl, h, { x: 7.75, y, w: 4.95, h: 0.38, fontSize: 18, bold: true, color: C.accent1 });
    text(sl, d, { x: 7.75, y: y + 0.4, w: 4.95, h: i === 0 ? 1.15 : 1.2, fontSize: 15 });
  });
  sl.addNotes("Tú: demo NV xử lý chuyển tới Sẵn sàng giao, NV khác bấm thì bị từ chối (403), xem thông báo, rồi đóng cửa sổ notification-service và chuyển tiếp. Câu hỏi: vì sao không dùng RabbitMQ.");
})();
memberSlide("payment, notification: Factory Method, Adapter", "Dương Tất Trường", "H4_5_adapter.png",
  [0.6, 1.3, 6.0, 5.5],
  { x: 7.0, y: 1.5, w: 5.7, dh: 1.15, items: [
    ["Factory Method", "PaymentCreator.pay() là quy trình chung; mỗi Creator tạo bộ xử lý riêng (tiền mặt, chuyển khoản, trực tuyến)"],
    ["Adapter", "PaymentGatewayAdapter, SmsSenderAdapter dịch API bên ngoài về giao diện của hệ thống"],
    ["Singleton (laundry-common)", "SystemConfig duy nhất trong một tiến trình – mỗi service có một thể hiện riêng; cấu hình chung toàn hệ thống cần Config Server"],
  ] },
  "Trường: bật giả lập cổng từ chối, thu tiền trực tuyến thất bại rồi thành công, thu lần nữa bị từ chối (QĐ07).");

// 15. Mẫu kiến trúc microservice
s = pres.addSlide({ masterName: "CONTENT", sectionTitle: "Mẫu thiết kế" });
title(s, "Các mẫu kiến trúc microservice");
[["API Gateway", "Giao diện không phải biết địa chỉ 7 service", "Một cổng 8080 định tuyến theo tên service, chặn API nội bộ, trả 503 thống nhất"],
 ["Service Discovery", "Địa chỉ, cổng có thể đổi; có thể chạy nhiều bản", "Service tự đăng ký với Eureka; Gateway và Feign tra theo tên, cân bằng tải"],
 ["Database per Service", "CSDL chung làm các service dính nhau", "Mỗi service một CSDL SQLite riêng; cần dữ liệu khác thì gọi API"],
 ["Saga (đơn giản)", "Tạo đơn ghi dữ liệu ở 2 service", "processing lỗi thì order-service hủy đơn vừa tạo (bù trừ)"]].forEach(([n, prob, sol], i) => {
  const x = 0.6 + i * 3.07;
  card(s, x, 1.45, 2.87, 4.9, C.background2, "pattern");
  dot(s, x + 0.25, 1.7, String(i + 1), C.accent1, 0.55);
  text(s, n, { x: x + 0.25, y: 2.45, w: 2.45, h: 0.7, fontSize: 18, bold: true, color: C.text2, fontFace: THEME.headFontFace });
  text(s, "Vấn đề", { x: x + 0.25, y: 3.2, w: 2.45, h: 0.3, fontSize: 13, bold: true, color: C.accent4 });
  text(s, prob, { x: x + 0.25, y: 3.5, w: 2.45, h: 0.9, fontSize: 14 });
  text(s, "Giải pháp", { x: x + 0.25, y: 4.5, w: 2.45, h: 0.3, fontSize: 13, bold: true, color: C.accent4 });
  text(s, sol, { x: x + 0.25, y: 4.8, w: 2.45, h: 1.4, fontSize: 14 });
});
s.addNotes("Minh: API Gateway và Service Discovery có trong bài giảng (Netflix dùng Zuul + Eureka); Database per Service và Saga tham khảo microservices.io.");

// 16. Kiểm thử
pres.addSection({ title: "Kết quả" });
s = pres.addSlide({ masterName: "CONTENT", sectionTitle: "Kết quả" });
title(s, "Kiểm thử: đúng nghiệp vụ và đúng kiến trúc");
[["45/45", "unit test JUnit", "TC01–TC30 (trừ TC21) cùng TC36, TC37, TC40–TC44, phân quyền, kiểm tra đầu vào; service khác dùng bản giả"],
 ["12/12", "kiểm thử đầu-cuối", "Gọi qua Gateway như người dùng thật"],
 ["2/2", "kiểm thử cô lập lỗi", "Tắt notification (TC32) và catalog (TC33) – hệ thống vẫn chạy"]].forEach(([n, l, d], i) => {
  const x = 0.6 + i * 4.1;
  text(s, n, { x, y: 1.45, w: 3.9, h: 1.0, fontSize: 54, bold: true, color: C.accent1, fontFace: THEME.headFontFace });
  text(s, l, { x, y: 2.5, w: 3.9, h: 0.4, fontSize: 18, bold: true, color: C.text2 });
  text(s, d, { x, y: 2.95, w: 3.7, h: 0.9, fontSize: 14, color: C.text1 });
});
const tc = [
  ["Mã", "Kiểm thử kiến trúc", "Kết quả"],
  ["TC31", "8 ứng dụng (7 service + Gateway) đăng ký Eureka, gọi API qua cổng 8080", "Đạt"],
  ["TC34", "Đổi giá ở catalog: đơn cũ giữ 161.000 đ (QĐ06 qua 2 service)", "Đạt"],
  ["TC21", "Thanh toán và xử lý thay đổi độc lập (QĐ07 qua 2 service)", "Đạt"],
  ["TC38", "Gọi API nội bộ (POST /api/payments, /api/processing...) qua Gateway → 403", "Đạt"],
];
s.addTable(tc.map((r, i) => r.map((c) => (i === 0 ? { text: c, options: { bold: true, color: C.text2, fill: { color: C.background2 } } } : c))), {
  x: 0.6, y: 4.2, w: 12.1, colW: [1.2, 9.4, 1.5], fontSize: 14, color: C.text1, border: { type: "solid", pt: 0.75, color: "BFD3D9" },
  rowH: 0.44, valign: "middle", margin: 0.08, objectName: "tests",
});
s.addNotes("Trường: mvn clean package chạy 45 test; e2e_test.py chạy 12 ca qua Gateway; TC32/TC33 tắt hẳn service (chờ Eureka gỡ ~40 giây) để chứng minh cô lập lỗi.");

// 17. Demo
s = pres.addSlide({ masterName: "CONTENT", sectionTitle: "Kết quả" });
title(s, "Demo");
img(s, SHOT("02_don_hang_chi_tiet.png"), 0.6, 1.3, 6.4, 5.5, "Giao diện đơn hàng");
const steps = [
  "Eureka: 8 ứng dụng đã đăng ký",
  "NV tiếp nhận tạo đơn 161.000 đ (Builder)",
  "Quản trị đổi giá – đơn cũ không đổi",
  "Chuyển trạng thái đúng vai trò – SMS",
  "Thu tiền online: thất bại rồi thành công",
  "Giao tận nhà: phân công → đang giao, GPS",
  "Tắt notification-service – vẫn xử lý được",
  "Tắt catalog-service – tạo đơn báo 503",
  "Phiếu nhập/xuất kho; báo cáo từ 3 service",
];
steps.forEach((t, i) => {
  const y = 1.4 + i * 0.6;
  dot(s, 7.4, y, String(i + 1), i === 6 || i === 7 ? C.accent3 : C.accent1, 0.44);
  text(s, t, { x: 8.0, y: y + 0.05, w: 4.7, h: 0.38, fontSize: 15 });
});
s.addNotes("Chạy start-all.bat trước giờ bảo vệ. Nếu máy lỗi, dùng video dự phòng.");

// 18. Kết luận
s = pres.addSlide({ masterName: "DARK", sectionTitle: "Kết quả" });
s.addText("Kết luận", { placeholder: "title" });
s.addText("Microservices giúp hệ thống chịu lỗi, triển khai độc lập và chia việc rõ ràng – với thiết kế giữ ở mức đơn giản", { placeholder: "body" });
const done = ["7 service + Gateway + Eureka, giao diện web", "10 mẫu GoF (mỗi mẫu có test) + 4 mẫu kiến trúc", "45/45 unit test, 12/12 E2E, cô lập lỗi đạt"];
const next = ["PostgreSQL thay SQLite để chạy nhiều bản", "JWT tại Gateway", "Message broker cho thông báo, Docker"];
[["Đạt được", done], ["Hướng phát triển", next]].forEach(([h, list], i) => {
  const x = 0.8 + i * 4.6;
  text(s, h, { x, y: 5.05, w: 4.3, h: 0.4, fontSize: 18, bold: true, color: C.accent3 });
  text(s, list.map((t, k) => ({ text: t, options: { bullet: { indent: 16 }, color: C.background1, breakLine: k < list.length - 1 } })),
    { x, y: 5.5, w: 4.3, h: 1.5, fontSize: 15 });
});
s.addNotes("Minh tổng kết.");

// 19. Hỏi đáp
s = pres.addSlide({ masterName: "DARK", sectionTitle: "Kết quả" });
s.addText("Cảm ơn thầy và các bạn", { placeholder: "title" });
s.addText("Nhóm 13 sẵn sàng trả lời câu hỏi", { placeholder: "body" });
s.addShape(pres.shapes.OVAL, { x: 9.6, y: 1.4, w: 3.0, h: 3.0, fill: { color: C.accent1, transparency: 30 }, line: { color: C.accent1, transparency: 30 }, objectName: "deco" });
s.addShape(pres.shapes.OVAL, { x: 10.8, y: 3.8, w: 1.6, h: 1.6, fill: { color: C.accent2, transparency: 40 }, line: { color: C.accent2, transparency: 40 }, objectName: "deco" });

(async () => {
  await pres.writeFile({ fileName: OUT });
  await applyTheme(OUT, THEME);
  console.log("Đã tạo", OUT);
})();
