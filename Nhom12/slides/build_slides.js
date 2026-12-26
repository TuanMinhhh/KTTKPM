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
s.addText("Thiết kế theo kiến trúc Microservices", { placeholder: "body" });
s.addShape(pres.shapes.OVAL, { x: 9.6, y: 0.9, w: 3.2, h: 3.2, fill: { color: C.accent1, transparency: 30 }, line: { color: C.accent1, transparency: 30 }, objectName: "deco1" });
s.addShape(pres.shapes.OVAL, { x: 10.9, y: 3.3, w: 1.9, h: 1.9, fill: { color: C.accent2, transparency: 40 }, line: { color: C.accent2, transparency: 40 }, objectName: "deco2" });
s.addShape(pres.shapes.OVAL, { x: 9.3, y: 4.5, w: 1.0, h: 1.0, fill: { color: C.accent3, transparency: 20 }, line: { color: C.accent3, transparency: 20 }, objectName: "deco3" });
const members = [
  ["Phạm Tuấn Minh", "K24DTCN608"],
  ["Cao Đức Anh", "K24DTCN571"],
  ["Phạm Anh Tú", "K24DTCN629"],
  ["Dương Tất Trường", "B24DTCN498"],
];
text(s, "Nhóm 13", { x: 0.8, y: 4.95, w: 6, h: 0.35, fontSize: 16, bold: true, color: C.background1 });
members.forEach(([n, id], i) => {
  text(s, n, { x: 0.8, y: 5.35 + i * 0.32, w: 4.2, h: 0.3, fontSize: 14, color: C.background1 });
  text(s, id, { x: 5.0, y: 5.35 + i * 0.32, w: 2.2, h: 0.3, fontSize: 14, color: C.accent5 });
});
text(s, "GVHD: ThS. Lâm Duy Quý · Môn Kiến trúc và Thiết kế phần mềm", { x: 0.8, y: 6.75, w: 9, h: 0.3, fontSize: 13, color: C.accent5 });
s.addNotes("[~20 giây] Em chào thầy và các bạn. Em đại diện Nhóm 13 trình bày đề tài: hệ thống quản lý chuỗi cửa hàng giặt ủi, thiết kế theo kiến trúc microservices.");

// 2. Nội dung
s = pres.addSlide({ masterName: "CONTENT", sectionTitle: "Mở đầu" });
title(s, "Nội dung trình bày");
const agenda = [
  ["Bài toán", "Cửa hàng giặt ủi nhiều chi nhánh cần quản lý gì"],
  ["Kiến trúc", "Vì sao chọn microservices và hệ thống được chia ra sao"],
  ["Thiết kế UML", "Use case, luồng tạo đơn"],
  ["Mẫu thiết kế", "10 mẫu GoF đặt vào từng service"],
  ["Kiểm thử và demo", "Hệ thống chạy thật và chịu lỗi thế nào"],
];
agenda.forEach(([t, d], i) => {
  const y = 1.55 + i * 1.0;
  dot(s, 0.8, y, String(i + 1));
  text(s, t, { x: 1.6, y: y - 0.02, w: 6.2, h: 0.35, fontSize: 20, bold: true, color: C.text2 });
  text(s, d, { x: 1.6, y: y + 0.36, w: 6.2, h: 0.3, fontSize: 14, color: C.accent4 });
});
card(s, 8.5, 1.55, 4.2, 4.6, C.background2, "summary");
const stats = [["7", "dịch vụ nghiệp vụ"], ["10", "mẫu thiết kế GoF"], ["45/45", "unit test đạt"]];
stats.forEach(([n, l], i) => {
  text(s, n, { x: 8.8, y: 1.8 + i * 1.45, w: 3.6, h: 0.8, fontSize: 44, bold: true, color: C.accent1, fontFace: THEME.headFontFace });
  text(s, l, { x: 8.8, y: 2.6 + i * 1.45, w: 3.6, h: 0.35, fontSize: 15, color: C.text1 });
});
s.addNotes("[~15 giây] Bài gồm 5 phần như trên. Kết quả chính: 7 dịch vụ, 10 mẫu thiết kế, 45 unit test đều đạt.");

// 3. Bài toán
pres.addSection({ title: "Bài toán" });
s = pres.addSlide({ masterName: "CONTENT", sectionTitle: "Bài toán" });
title(s, "Bài toán: chuỗi cửa hàng giặt ủi nhiều chi nhánh");
[["1", "Nhận đồ", "Khách mang đồ tới cửa hàng, nhân viên tiếp nhận tạo đơn. Khi xong, khách tự đến lấy hoặc được giao tận nhà (miễn phí)."],
 ["2", "Xử lý", "Đồ đi qua các bước giặt → ủi (nếu có) → sẵn sàng → giao → hoàn tất. Mỗi bước do đúng người phụ trách bấm, khách nhận SMS."],
 ["3", "Thanh toán", "Trả tiền mặt, hoặc chuyển khoản bằng mã QR – hệ thống hỏi ngân hàng xác nhận đã nhận đủ tiền."],
 ["4", "Quản lý", "Dịch vụ và bảng giá, nhân viên, nhiều chi nhánh, kho vật tư theo chi nhánh, báo cáo doanh thu."]].forEach(([n, h, d], i) => {
  const x = 0.6 + (i % 2) * 6.15, y = 1.45 + Math.floor(i / 2) * 2.7;
  card(s, x, y, 5.95, 2.45, C.background2, "problem");
  dot(s, x + 0.3, y + 0.3, n, C.accent1, 0.6);
  text(s, h, { x: x + 1.1, y: y + 0.36, w: 4.6, h: 0.5, fontSize: 22, bold: true, color: C.text2 });
  text(s, d, { x: x + 1.1, y: y + 0.95, w: 4.6, h: 1.35, fontSize: 17 });
});
s.addNotes("[~35 giây] Bài toán là một chuỗi cửa hàng giặt ủi có nhiều chi nhánh. Khách mang đồ tới, nhân viên tiếp nhận tạo đơn. Đồ đi qua giặt, ủi, sẵn sàng; xong thì khách tự đến lấy hoặc được giao tận nhà. Mỗi bước chỉ đúng người phụ trách mới được bấm, và mỗi lần đổi trạng thái khách nhận SMS.\nThanh toán bằng tiền mặt hoặc chuyển khoản qua mã QR. Ngoài ra cần quản lý dịch vụ, bảng giá, nhân viên, chi nhánh, kho và báo cáo doanh thu.");

// 3b. Phạm vi: 12 chức năng, 5 vai trò, 7 quy tắc
s = pres.addSlide({ masterName: "CONTENT", sectionTitle: "Bài toán" });
title(s, "Phạm vi");
text(s, "12 nhóm chức năng", { x: 0.6, y: 1.25, w: 6, h: 0.4, fontSize: 18, bold: true, color: C.text2 });
[["Dịch vụ giặt ủi", "catalog"], ["Gói & bảng giá", "catalog"], ["Khách hàng", "order"], ["Tạo & tra cứu đơn", "order"],
 ["Cập nhật trạng thái", "processing"], ["Phân công giao", "processing"], ["Hành trình GPS", "processing"], ["Thanh toán", "payment"],
 ["Thông báo SMS", "notification"], ["Nhân viên", "staff"], ["Chi nhánh & kho", "branch"], ["Báo cáo doanh thu", "order"]].forEach(([n, svc], i) => {
  const cw = (12.1 - 5 * 0.14) / 6, x = 0.6 + (i % 6) * (cw + 0.14), y = 1.72 + Math.floor(i / 6) * 0.86;
  card(s, x, y, cw, 0.74, C.background2, "fr");
  text(s, [
    { text: (i + 1) + ". " + n, options: { bold: true, color: C.text2, breakLine: true } },
    { text: svc + "-service", options: { italic: true, fontSize: 11, color: C.text1 } },
  ], { x: x + 0.1, y: y + 0.08, w: cw - 0.15, h: 0.6, fontSize: 13 });
});
const tblOpt = (x, w, colW) => ({ x, y: 3.95, w, colW, fontSize: 13, color: C.text1, fontFace: THEME.bodyFontFace,
  border: { type: "solid", pt: 0.75, color: "BFD3D9" }, valign: "middle", margin: 0.06 });
text(s, "5 vai trò nhân viên", { x: 0.6, y: 3.5, w: 5, h: 0.4, fontSize: 18, bold: true, color: C.text2 });
s.addTable([
  ["NV tiếp nhận", "Tạo đơn, thu tiền, phân công giao, trả đồ"],
  ["NV xử lý", "Giặt, ủi, chuyển đơn tới Sẵn sàng giao"],
  ["NV giao nhận", "Giao đồ tận nhà cho đơn được phân công"],
  ["NV kho", "Lập phiếu nhập/xuất, theo dõi tồn kho"],
  ["Quản trị viên", "Nhân viên, bảng giá, chi nhánh, báo cáo"],
].map(([r, d]) => [{ text: r, options: { bold: true, color: C.text2, fill: { color: C.background2 } } }, d]),
  Object.assign(tblOpt(0.6, 5.2, [1.55, 3.65]), { rowH: 0.5 }));
text(s, "7 quy tắc nghiệp vụ", { x: 6.1, y: 3.5, w: 5, h: 0.4, fontSize: 18, bold: true, color: C.text2 });
s.addTable([
  ["QĐ01", "Khách tự đến lấy hoặc được giao tận nhà (miễn phí)"],
  ["QĐ02", "Giao tận nhà phải có địa chỉ và NV giao được phân công"],
  ["QĐ03", "Hành trình giao hàng dùng GPS mô phỏng"],
  ["QĐ04", "Mỗi đơn thuộc một chi nhánh đang hoạt động"],
  ["QĐ05", "Kho chỉ đổi qua phiếu nhập/xuất; phiếu không sửa, không xóa"],
  ["QĐ06", "Giá chốt lúc tạo đơn, đổi bảng giá không ảnh hưởng đơn cũ"],
  ["QĐ07", "Trạng thái xử lý và thanh toán tách riêng"],
].map(([c, d]) => {
  const hl = c === "QĐ06" || c === "QĐ07";
  return [{ text: c, options: { bold: true, color: hl ? C.background1 : C.text2, fill: { color: hl ? C.accent3 : C.background2 } } },
          { text: d, options: hl ? { bold: true, color: C.text2, fill: { color: C.accent5 } } : {} }];
}), Object.assign(tblOpt(6.1, 6.6, [0.85, 5.75]), { rowH: 0.357 }));
s.addNotes("[~40 giây] Slide này nói rõ phạm vi. 12 nhóm chức năng, chữ nhỏ bên dưới là dịch vụ phụ trách – phần kiến trúc sẽ thấy mỗi dịch vụ ôm một nhóm nghiệp vụ.\nCó 5 vai trò nhân viên, mỗi người chỉ làm phần việc của mình – đây là cơ sở để phân quyền. Khách hàng không đăng nhập, chỉ nhận SMS.\n7 quy tắc nghiệp vụ. Hai dòng tô màu ảnh hưởng nhiều nhất tới kiến trúc: QĐ06 – giá chốt lúc tạo đơn, nên đơn phải tự lưu giá chứ không đọc lại bảng giá; QĐ07 – xử lý và thanh toán tách riêng, nên thanh toán nằm ở một dịch vụ riêng. Các quy tắc còn lại đều được kiểm tra trong code và có unit test.");


// 4. So sánh kiến trúc
pres.addSection({ title: "Kiến trúc" });
s = pres.addSlide({ masterName: "CONTENT", sectionTitle: "Kiến trúc" });
title(s, "Lựa chọn kiến trúc");
const hdr = (t, d, hl) => ({
  text: d ? [
    { text: t, options: { bold: true, breakLine: true } },
    { text: "(" + d + ")", options: { bold: false, italic: true, fontSize: 12 } },
  ] : t,
  options: { bold: true, color: hl ? C.background1 : C.text2, fill: { color: hl ? C.accent1 : C.background2 } },
});
const cell = (t, hl) => ({ text: t, options: hl ? { bold: true, color: C.text2, fill: { color: C.accent5 } } : {} });
const heads = [["Tiêu chí", ""], ["Monolithic", "cả hệ thống là một khối"], ["Layered", "một khối, chia tầng"],
  ["Microservices", "nhiều dịch vụ nhỏ, độc lập"], ["Event-Driven", "báo nhau qua sự kiện"]];
const rows = [
  ["Chia theo nghiệp vụ", "Ít", "Ít", "Rõ", "Rõ"],
  ["Mở rộng riêng một phần", "Không", "Không", "Được", "Được"],
  ["Một phần lỗi, phần khác vẫn chạy", "Không", "Không", "Được", "Được"],
  ["Cập nhật riêng từng phần", "Không", "Không", "Được", "Được"],
  ["Giữ dữ liệu khớp nhau", "Dễ", "Dễ", "Khó hơn (cần bù trừ)", "Khó"],
  ["Độ phức tạp", "Thấp", "Thấp", "Cao", "Cao (cần broker)"],
  ["Chia việc cho 4 người", "Khó", "Tạm được", "Dễ", "Tạm được"],
];
s.addTable([heads.map(([t, d], j) => hdr(t, d, j === 3))].concat(rows.map((r) => r.map((c, j) => cell(c, j === 3)))), {
  x: 0.6, y: 1.35, w: 12.1, colW: [3.1, 2.1, 2.3, 2.5, 2.1], fontSize: 15, color: C.text1, fontFace: THEME.bodyFontFace,
  border: { type: "solid", pt: 0.75, color: "BFD3D9" }, rowH: [0.72, 0.44, 0.44, 0.44, 0.44, 0.44, 0.44, 0.44], valign: "middle", margin: 0.07, objectName: "comparison",
});
text(s, [
  { text: "Cái giá phải trả: ", options: { bold: true, color: C.text2 } },
  { text: "hệ thống phức tạp hơn và dữ liệu nằm rải ở nhiều nơi. Nhóm giữ mọi thứ đơn giản: chỉ gọi nhau bằng REST, dùng Eureka và Gateway, lỗi thì báo 503 rõ ràng, tạo đơn hỏng giữa chừng thì hủy lại, không dùng message broker." },
], { x: 0.6, y: 5.65, w: 12.1, h: 1.0, fontSize: 15 });
s.addNotes("[~50 giây] Em so sánh 4 kiểu kiến trúc. Monolithic và Layered đều là một khối: dễ làm, nhưng một chỗ lỗi kéo cả hệ thống, sửa nhỏ cũng phải chạy lại toàn bộ. Microservices tách thành nhiều dịch vụ nhỏ, mỗi cái có CSDL riêng: lỗi không lan, cập nhật riêng, chia việc dễ. Event-Driven cũng tách được nhưng phải cài thêm message broker.\nNhóm chọn microservices. Cái giá là phức tạp hơn, nên nhóm giữ đơn giản như dòng dưới cùng.");

// 5. Kiến trúc tổng thể
s = pres.addSlide({ masterName: "CONTENT", sectionTitle: "Kiến trúc" });
title(s, "Kiến trúc tổng thể");
img(s, DIA("H2_1_kien_truc_tong_the.png"), 0.6, 1.3, 12.1, 5.5, "Kiến trúc tổng thể");
s.addNotes("[~40 giây] Người dùng chỉ thấy giao diện web. Mọi yêu cầu đi qua API Gateway ở cổng 8080 – giống quầy lễ tân, nhận yêu cầu rồi chuyển đúng chỗ. Gateway hỏi Eureka – giống danh bạ – xem dịch vụ đang chạy ở đâu. Phía sau là 7 dịch vụ, mỗi cái một chương trình và một CSDL riêng. Thanh toán, SMS, GPS là giả lập.\n— GHI NHỚ —\n7 dịch vụ: catalog (dịch vụ & giá), order (khách, đơn, báo cáo), branch (chi nhánh, kho), processing (xử lý, giao hàng), notification (SMS), payment (thu tiền), staff (nhân viên, đăng nhập).\nNếu bị hỏi vì sao gộp: khách hàng chỉ dùng khi tạo đơn nên gộp vào order; giao hàng là bước cuối của xử lý nên gộp vào processing – tách ra chỉ thêm lời gọi qua mạng.");

// 7. Giao tiếp và dữ liệu
s = pres.addSlide({ masterName: "CONTENT", sectionTitle: "Kiến trúc" });
title(s, "Các dịch vụ nói chuyện với nhau thế nào");
img(s, DIA("H2_2_phu_thuoc_service.png"), 0.6, 1.3, 12.1, 3.0, "Quan hệ gọi REST");
const comm = [
  ["Gọi nhau bằng REST", "Dùng OpenFeign gọi theo tên dịch vụ; thông tin người dùng được chuyển theo để bên nhận tự kiểm tra quyền"],
  ["Mỗi dịch vụ một CSDL", "Mỗi dịch vụ một file SQLite riêng; cần dữ liệu của bên khác thì phải hỏi qua API"],
  ["Giá chốt lúc tạo đơn (QĐ06)", "order-service hỏi giá từ catalog-service rồi lưu luôn vào đơn"],
  ["Xử lý tách thanh toán (QĐ07)", "Trạng thái xử lý ở processing-service, thanh toán ở payment-service"],
];
comm.forEach(([h, d], i) => {
  const x = 0.6 + (i % 2) * 6.15, y = 4.5 + Math.floor(i / 2) * 1.1;
  dot(s, x, y + 0.05, String(i + 1), C.accent1, 0.45);
  text(s, h, { x: x + 0.65, y, w: 5.3, h: 0.35, fontSize: 16, bold: true, color: C.text2 });
  text(s, d, { x: x + 0.65, y: y + 0.36, w: 5.3, h: 0.6, fontSize: 14 });
});
s.addNotes("[~40 giây] Mũi tên là ai gọi ai. order-service ở giữa: hỏi giá catalog, kiểm tra chi nhánh, tạo hồ sơ xử lý, thu tiền. processing gọi staff để kiểm tra người giao và gọi notification để gửi SMS.\nCác dịch vụ gọi nhau bằng REST. Không ai đọc thẳng CSDL của dịch vụ khác. Dịch vụ được gọi bị tắt thì báo 503, phần còn lại vẫn chạy.");

// 8. Phân quyền và bảo vệ API
s = pres.addSlide({ masterName: "CONTENT", sectionTitle: "Kiến trúc" });
title(s, "Phân quyền: mỗi người chỉ làm đúng việc của mình");
[["Kiểm tra theo vai trò", "Mỗi dịch vụ tự kiểm tra người gọi có được dùng chức năng đó không. Chưa đăng nhập → báo 401; đăng nhập rồi nhưng không đủ quyền → báo 403. Ví dụ NV xử lý không tạo được đơn, NV tiếp nhận không đổi được giá."],
 ["Kiểm tra theo từng bước của đơn", "Đơn đang ở bước nào thì chỉ người phụ trách bước đó được bấm: NV xử lý bấm giặt/ủi, NV giao được phân công bấm giao, NV tiếp nhận bấm hoàn tất khi khách tự đến lấy. Chỉ NV tiếp nhận và quản trị viên được phân công giao hàng."],
 ["Chặn API nội bộ", "Một số API chỉ để các dịch vụ gọi nhau (tạo hồ sơ xử lý, ghi thanh toán, gửi thông báo). Gọi từ bên ngoài qua Gateway sẽ bị chặn 403 – người dùng không thể tự khai số tiền hay gửi SMS giả."]].forEach(([h, d], i) => {
  const y = 1.45 + i * 1.75;
  dot(s, 0.7, y + 0.05, String(i + 1), C.accent1, 0.6);
  text(s, h, { x: 1.6, y, w: 11.1, h: 0.42, fontSize: 19, bold: true, color: C.text2 });
  text(s, d, { x: 1.6, y: y + 0.45, w: 11.1, h: 1.1, fontSize: 16 });
});
s.addNotes("[~30 giây] Phân quyền có 3 lớp. Một: theo vai trò – chưa đăng nhập báo 401, không đủ quyền báo 403. Hai: theo từng bước của đơn – ví dụ chỉ NV giao được phân công mới bấm giao. Ba: các API nội bộ chỉ dành cho dịch vụ gọi nhau, Gateway chặn nếu gọi từ ngoài.\n— GHI NHỚ (nếu bị hỏi về bảo mật) —\nVai trò hiện gửi qua header để minh họa; nếu gọi thẳng vào cổng của dịch vụ thì có thể giả vai trò. Làm thật thì dùng JWT kiểm tra tại Gateway và để các dịch vụ trong mạng nội bộ.");

// 9. UML – use case
pres.addSection({ title: "UML" });
s = pres.addSlide({ masterName: "CONTENT", sectionTitle: "UML" });
title(s, "Use case: 14 chức năng, chia hai nhóm");
img(s, DIA("H3_0_use_case.png"), 0.4, 1.25, 8.6, 5.7, "Use case nghiệp vụ");
img(s, DIA("H3_0b_use_case_quan_tri.png"), 9.1, 1.25, 3.85, 5.7, "Use case quản trị");
s.addNotes("[~30 giây] 14 use case chia hai nhóm. Bên trái là nghiệp vụ hằng ngày của NV tiếp nhận, xử lý, giao nhận; bên phải là quản trị và kho.\nTạo đơn và cập nhật trạng thái đều kéo theo gửi thông báo nên vẽ «include». Giao tận nhà là trường hợp mở rộng của cập nhật trạng thái nên vẽ «extend».");

// 10. UML – luồng tạo đơn
s = pres.addSlide({ masterName: "CONTENT", sectionTitle: "UML" });
title(s, "Luồng tạo đơn đi qua nhiều dịch vụ");
img(s, DIA("H3_1_seq_tao_don.png"), 0.6, 1.3, 12.1, 5.25, "Sequence tạo đơn");
text(s, "Kiểm tra quyền → chốt giá (QĐ06) → kiểm tra khách, chi nhánh → lưu đơn → tạo hồ sơ xử lý → gửi SMS. Tạo hồ sơ lỗi thì xóa đơn vừa lưu.", { x: 0.6, y: 6.55, w: 12.1, h: 0.4, fontSize: 14, color: C.accent4 });
s.addNotes("[~45 giây] Luồng tạo đơn: kiểm tra quyền → hỏi giá từng dòng và chốt vào đơn → kiểm tra khách, chi nhánh → lưu đơn → gọi processing tạo hồ sơ → gửi SMS.\nĐiểm cần nhấn: đơn được lưu ở order-service, hồ sơ xử lý ở processing-service. Nếu bước tạo hồ sơ lỗi thì order-service xóa đơn vừa lưu, để không có đơn nằm đó mà không ai xử lý được. SMS hỏng thì bỏ qua, đơn vẫn tạo được.\n— VÍ DỤ (nếu bị hỏi) —\nLễ tân tạo đơn cho chị An, order-service lưu xong đơn DH016 rồi gọi processing-service mở hồ sơ xử lý, nhưng processing-service đang tắt. Nếu không hủy: DH016 vẫn nằm trong danh sách nhưng không có hồ sơ xử lý, NV xử lý không bấm giặt được – thành đơn rác. Vì vậy order-service xóa DH016, báo lỗi để lễ tân tạo lại sau; đơn tạo lại vẫn lấy mã DH016, mã đơn không bị nhảy (TC36).");

// 11. Tổng quan mẫu thiết kế
pres.addSection({ title: "Mẫu thiết kế" });
s = pres.addSlide({ masterName: "CONTENT", sectionTitle: "Mẫu thiết kế" });
title(s, "Lựa chọn mẫu thiết kế");
const groups = [
  ["Khởi tạo", [["Singleton", "cấu hình", "Chỉ có đúng một đối tượng, mọi nơi dùng chung"],
                ["Factory Method", "payment", "Quy trình viết sẵn, lớp con chọn tạo đối tượng nào"],
                ["Builder", "order", "Dựng đối tượng phức tạp từng bước, xong mới tạo"],
                ["Prototype", "catalog", "Tạo đối tượng mới bằng cách sao chép cái có sẵn"]]],
  ["Cấu trúc", [["Adapter", "payment, notification", "Bộ chuyển đổi giữa API bên ngoài và hệ thống"],
                ["Composite", "catalog", "Xử lý một nhóm giống hệt như một phần tử lẻ"],
                ["Facade", "order", "Một đầu mối đơn giản che nhiều bước phức tạp phía sau"]]],
  ["Hành vi", [["Strategy", "catalog", "Mỗi cách làm là một lớp riêng, dễ thay, dễ thêm"],
               ["State", "processing", "Mỗi trạng thái là một lớp, tự biết bước tiếp theo"],
               ["Observer", "processing → notification", "Một bên phát tin, các bên đăng ký tự nghe và xử lý"]]],
];
groups.forEach(([g, items], i) => {
  const x = 0.6 + i * 4.1;
  card(s, x, 1.35, 3.9, 5.55, C.background2, "group");
  text(s, g, { x: x + 0.3, y: 1.5, w: 3.3, h: 0.45, fontSize: 20, bold: true, color: C.accent1, fontFace: THEME.headFontFace });
  items.forEach(([p, svc, d], k) => {
    const y = 2.1 + k * 1.18;
    text(s, [
      { text: p, options: { bold: true, color: C.text2, fontSize: 17 } },
      { text: "   " + svc, options: { color: C.accent4, fontSize: 12, italic: true } },
    ], { x: x + 0.3, y, w: 3.4, h: 0.38 });
    text(s, d, { x: x + 0.3, y: y + 0.4, w: 3.4, h: 0.62, fontSize: 14 });
  });
});
s.addNotes("[~15 giây] Nhóm dùng 10 mẫu GoF, mỗi mẫu giải một vấn đề cụ thể. Bốn slide tiếp theo em đi qua từng dịch vụ.\n— GHI NHỚ —\nGoF = 23 mẫu thiết kế hướng đối tượng của 4 tác giả (1994), chia 3 nhóm:\n• Khởi tạo (tạo đối tượng): Builder, Factory Method, Prototype, Singleton.\n• Cấu trúc (ghép lớp): Composite, Adapter, Facade.\n• Hành vi (phối hợp): State, Strategy, Observer.\nKhác mẫu kiến trúc: GoF ở mức lớp bên trong một dịch vụ; Gateway, Discovery… ở mức cả hệ thống.");

// 12–15. Mẫu theo từng dịch vụ
function patternSlide(t, file, imgBox, blocks, notes) {
  const sl = pres.addSlide({ masterName: "CONTENT", sectionTitle: "Mẫu thiết kế" });
  title(sl, t);
  img(sl, DIA(file), imgBox[0], imgBox[1], imgBox[2], imgBox[3], t);
  if (blocks.cols) {                      // hình ngang: chữ chia 3 cột bên dưới
    const cw = (12.1 - 0.4 * 2) / 3;
    blocks.items.forEach(([h, d], i) => {
      const x = 0.6 + i * (cw + 0.4);
      text(sl, h, { x, y: blocks.y, w: cw, h: 0.38, fontSize: 18, bold: true, color: C.accent1 });
      text(sl, d, { x, y: blocks.y + 0.4, w: cw, h: blocks.dh, fontSize: blocks.fs || 15 });
    });
    sl.addNotes(notes);
    return sl;
  }
  let y = blocks.y;
  blocks.items.forEach(([h, d]) => {
    text(sl, h, { x: blocks.x, y, w: blocks.w, h: 0.38, fontSize: 18, bold: true, color: C.accent1 });
    text(sl, d, { x: blocks.x, y: y + 0.4, w: blocks.w, h: blocks.dh, fontSize: blocks.fs || 15 });
    y += 0.45 + blocks.dh;
  });
  sl.addNotes(notes);
  return sl;
}
patternSlide("catalog-service: Composite, Strategy, Prototype", "H3_5_class_catalog.png",
  [0.6, 1.25, 12.1, 2.85],
  { cols: true, y: 4.3, dh: 2.15, fs: 14, items: [
    ["Composite – vì sao chọn", "Cửa hàng bán cả dịch vụ lẻ lẫn combo gồm nhiều dịch vụ, combo còn có thể chứa combo khác. Cần một cách hỏi giá chung cho cả hai, không phải viết riêng cho từng loại. (TC02, TC03)"],
    ["Strategy – vì sao chọn", "Có nhiều cách tính giá (theo kg, theo món) và sau này có thể thêm cách khác. Tách mỗi cách tính thành một lớp để thêm mới mà không sửa code cũ, tránh chuỗi if-else. (TC04, TC05)"],
    ["Prototype – vì sao chọn", "Combo mới thường chỉ khác combo cũ ở mức giảm giá. Sao chép combo có sẵn nhanh hơn tạo lại từ đầu, và combo gốc không bị ảnh hưởng. (TC06)"],
  ] },
  "[~40 giây] catalog-service lo dịch vụ và bảng giá, dùng 3 mẫu. Composite: vì cửa hàng bán cả dịch vụ lẻ lẫn combo, cần hỏi giá chung một cách cho cả hai. Strategy: vì có nhiều cách tính giá và sẽ còn thêm, nên mỗi cách tính là một lớp riêng. Prototype: vì combo mới thường gần giống combo cũ, nên sao chép rồi sửa, combo gốc giữ nguyên.\n— GHI NHỚ: không dùng thì… / dùng rồi thì… —\n• Composite: gói và dịch vụ lẻ phải xử lý hai kiểu khác nhau → dùng chung một cách hỏi giá, gói lồng gói được.\n• Strategy: hàm tính giá đầy if kg / else món, thêm cách tính phải sửa hàm cũ → mỗi cách tính một lớp, thêm mới không động code cũ.\n• Prototype: tạo gói tương tự phải nhập lại từ đầu → sao chép gói có sẵn rồi sửa chỗ khác.\nNếu bị hỏi nhân bản sâu hay nông: sâu, gói con cũng được sao chép.");
patternSlide("order-service: Builder, Facade", "H3_6_class_order.png",
  [0.6, 1.2, 12.1, 3.75],
  { cols: true, y: 5.05, dh: 1.55, fs: 14, items: [
    ["Builder – dựng đơn từng bước", "Giống điền form: chọn khách → chi nhánh → thêm từng dòng (mỗi dòng hỏi giá catalog và ghi luôn vào đơn). Cuối cùng build() kiểm tra; thiếu dòng hay thiếu địa chỉ thì không tạo. (TC07–TC09)"],
    ["Facade – một đầu mối", "Controller chỉ gọi một hàm \"tạo đơn\". Facade tự lo phần còn lại: hỏi giá, kiểm tra chi nhánh, lưu đơn, mở hồ sơ xử lý ở processing-service. (TC07, TC21)"],
    ["Hủy khi hỏng giữa chừng", "Đơn đã lưu mà processing-service lỗi thì Facade xóa đơn vừa tạo và báo lỗi: không để lại đơn rác, mã đơn không bị nhảy. (TC36)"],
  ] },
  "[~40 giây] Builder: đơn được dựng từng bước – chọn khách, chi nhánh, thêm từng dòng; mỗi dòng hỏi giá catalog rồi chốt vào đơn; build() kiểm tra quy tắc rồi mới tạo đơn. Facade: thao tác tạo đơn, thu tiền, xem chi tiết đi qua một đầu mối, bên trong tự phối hợp nhiều dịch vụ; processing lỗi thì Facade hủy đơn.\n— GHI NHỚ: không dùng thì… / dùng rồi thì… —\n• Builder: hàm tạo đơn nhiều tham số, dễ truyền sai, đơn thiếu thông tin vẫn tạo được → dựng từng bước, xong mới kiểm tra và tạo.\n• Facade: Controller phải tự gọi lần lượt catalog, branch, processing… rất rối → một đầu mối lo phối hợp, bước sau lỗi thì tự hủy đơn.\nNếu bị hỏi Facade khác Controller: Controller chỉ nhận yêu cầu HTTP, Facade gói phần phối hợp nhiều dịch vụ.");
(() => {
  const sl = pres.addSlide({ masterName: "CONTENT", sectionTitle: "Mẫu thiết kế" });
  title(sl, "processing-service: State, Observer");
  img(sl, DIA("H3_9_state_xu_ly.png"), 0.6, 1.3, 2.95, 5.65, "State");
  img(sl, DIA("H4_10_observer.png"), 3.7, 1.3, 3.75, 5.65, "Observer");
  const items = [
    ["State – mỗi trạng thái một lớp", "Đã tiếp nhận → Đang giặt → Đang ủi → Sẵn sàng giao → Đang giao → Hoàn tất. Mỗi trạng thái tự biết bước kế tiếp (đơn không ủi thì bỏ qua Đang ủi) và ai được bấm; bấm sai người → 403. (TC12–TC14, TC37)"],
    ["Observer – phát tin, ai cần thì nghe", "Mỗi lần đổi trạng thái, processing chỉ \"phát tin\". Bộ nghe nhận tin rồi gọi notification-service gửi SMS cho khách. (TC15)"],
    ["Không kéo nhau cùng lỗi", "Tắt hẳn notification-service: SMS không gửi được nhưng đơn vẫn chuyển trạng thái bình thường. (TC16, TC32)"],
  ];
  items.forEach(([h, d], i) => {
    const y = [1.35, 3.35, 4.95][i];
    text(sl, h, { x: 7.75, y, w: 4.95, h: 0.38, fontSize: 18, bold: true, color: C.accent1 });
    text(sl, d, { x: 7.75, y: y + 0.4, w: 4.95, h: [1.5, 1.1, 1.0][i], fontSize: 14 });
  });
  sl.addNotes("[~50 giây] State: mỗi trạng thái là một lớp, tự biết bước tiếp theo và ai được bấm. Ví dụ Đang giặt tự quyết sang Đang ủi hay Sẵn sàng tùy đơn có ủi – không cần chuỗi if-else dài. Người bấm sai vai trò bị từ chối 403.\nObserver: đổi trạng thái thì phát sự kiện, người nghe gửi SMS; processing không cần biết SMS gửi thế nào. SMS lỗi thì đơn vẫn chuyển trạng thái.\n— GHI NHỚ: không dùng thì… / dùng rồi thì… —\n• State: chuyển trạng thái bằng chuỗi if-else dài, thêm trạng thái phải sửa khắp nơi → mỗi trạng thái một lớp, thêm trạng thái chỉ thêm lớp.\n• Observer: code xử lý đơn gọi thẳng code gửi SMS, dính chặt nhau → chỉ phát tin, ai quan tâm tự nghe; SMS lỗi đơn vẫn chạy.\nNếu bị hỏi vì sao không dùng RabbitMQ: nhóm giữ đơn giản, Observer trong một dịch vụ là đủ.");
})();
patternSlide("payment, notification: Factory Method, Adapter", "H4_5_adapter.png",
  [0.6, 1.3, 6.0, 5.5],
  { x: 7.0, y: 1.35, w: 5.7, dh: 1.4, fs: 14, items: [
    ["Factory Method – mỗi cách trả tiền một lớp", "Các bước chung (kiểm tra, ghi giao dịch) viết một lần. Tiền mặt ghi nhận ngay; chuyển khoản tạo bộ xử lý riêng đi hỏi ngân hàng. Thêm ví điện tử thì thêm một lớp. (TC18)"],
    ["Adapter – ổ cắm chuyển đổi", "Ngân hàng chỉ trả danh sách tiền vào; Adapter lọc theo nội dung \"GIATUI DH001\", cộng tiền, trả lời \"đã nhận đủ chưa\". SMS cũng có Adapter riêng. (TC17, TC19, TC20)"],
    ["Singleton – một bản cấu hình", "Cấu hình chung chỉ có đúng một đối tượng trong mỗi dịch vụ, mọi nơi dùng chung, không bị lệch nhau. (TC01)"],
  ] },
  "[~35 giây] Factory Method: quy trình thu tiền viết một lần trong pay(); tiền mặt và chuyển khoản mỗi loại tự tạo bộ xử lý riêng – tiền mặt ghi nhận ngay, chuyển khoản phải hỏi ngân hàng. Adapter: chọn chuyển khoản thì hiện mã QR có số tiền và nội dung GIATUI + mã đơn; khách chuyển xong, nhân viên bấm xác nhận, hệ thống hỏi ngân hàng qua Adapter – ngân hàng chỉ trả danh sách tiền vào, Adapter lọc đúng nội dung và cộng tiền. Đủ tiền thì Đã thanh toán, chưa thì vẫn Chưa thanh toán. Singleton: mỗi dịch vụ có một bản cấu hình chung.\n— GHI NHỚ: không dùng thì… / dùng rồi thì… —\n• Factory Method: mỗi phương thức thanh toán viết lại cả quy trình thu tiền → quy trình viết một lần, mỗi phương thức chỉ tạo phần xử lý riêng.\n• Adapter: code dính chặt API của ngân hàng/nhà mạng, đổi nhà cung cấp phải sửa nhiều chỗ → chỉ cần đổi Adapter.\n• Singleton: mỗi nơi tự tạo cấu hình, có thể không khớp → cả dịch vụ dùng đúng một bản.");

// 16. Mẫu kiến trúc microservice
s = pres.addSlide({ masterName: "CONTENT", sectionTitle: "Mẫu thiết kế" });
title(s, "Các mẫu kiến trúc microservice");
[["API Gateway", "Giao diện không nên phải nhớ địa chỉ của 7 dịch vụ.", "Một cổng duy nhất 8080 nhận mọi yêu cầu, chuyển tới đúng dịch vụ và chặn API nội bộ."],
 ["Service Discovery", "Dịch vụ có thể đổi cổng, đổi máy hoặc chạy nhiều bản – không thể ghi cứng địa chỉ.", "Eureka như cuốn danh bạ: dịch vụ bật lên tự ghi tên và địa chỉ. Bên gọi chỉ cần biết tên (vd. \"catalog-service\"), hỏi Eureka để lấy địa chỉ."],
 ["Database per Service", "Dùng chung một CSDL thì các dịch vụ dính chặt vào nhau.", "Mỗi dịch vụ một CSDL riêng; cần dữ liệu của bên khác thì phải gọi API."],
 ["Saga (đơn giản)", "Tạo đơn ghi dữ liệu ở 2 CSDL khác nhau (đơn ở order, hồ sơ xử lý ở processing) – không thể gói chung một giao dịch.", "Làm lần lượt từng bước; bước sau hỏng thì chạy bước \"bù trừ\" hủy bước trước (xóa đơn vừa tạo) để hai bên không lệch."]].forEach(([n, prob, sol], i) => {
  const x = 0.6 + i * 3.07;
  card(s, x, 1.35, 2.87, 5.55, C.background2, "pattern");
  dot(s, x + 0.25, 1.55, String(i + 1), C.accent1, 0.5);
  text(s, n, { x: x + 0.25, y: 2.2, w: 2.45, h: 0.45, fontSize: 18, bold: true, color: C.text2, fontFace: THEME.headFontFace });
  text(s, "Vấn đề", { x: x + 0.25, y: 2.75, w: 2.45, h: 0.3, fontSize: 13, bold: true, color: C.accent4 });
  text(s, prob, { x: x + 0.25, y: 3.05, w: 2.45, h: 1.35, fontSize: 13 });
  text(s, "Cách làm", { x: x + 0.25, y: 4.45, w: 2.45, h: 0.3, fontSize: 13, bold: true, color: C.accent4 });
  text(s, sol, { x: x + 0.25, y: 4.75, w: 2.45, h: 2.0, fontSize: 13 });
});
s.addNotes("[~40 giây] Bốn mẫu kiến trúc, mỗi mẫu là một vấn đề và một cách làm.\nGateway – một cổng vào duy nhất cho giao diện.\nService Discovery – giống danh bạ điện thoại: mỗi dịch vụ khi khởi động tự đăng ký tên và địa chỉ với Eureka. Khi order-service cần gọi catalog-service, nó chỉ cần biết tên, hỏi Eureka là ra địa chỉ. Đổi cổng hay chạy thêm bản thì không phải sửa code bên gọi.\nDatabase per Service – mỗi dịch vụ một CSDL.\nSaga – tạo đơn ghi vào hai CSDL khác nhau nên không dùng được một giao dịch chung. Nhóm làm từng bước: lưu đơn, rồi mở hồ sơ xử lý; nếu bước hai hỏng thì chạy bước bù trừ – xóa đơn vừa lưu. Kết quả là hoặc cả hai bên đều có, hoặc cả hai đều không.");

// 17. Kiểm thử
pres.addSection({ title: "Kết quả" });
s = pres.addSlide({ masterName: "CONTENT", sectionTitle: "Kết quả" });
title(s, "Kiểm thử: đúng nghiệp vụ và đúng kiến trúc");
[["45/45", "unit test JUnit", "Kiểm từng quy tắc, từng mẫu thiết kế và phân quyền; dịch vụ khác được thay bằng bản giả"],
 ["12/12", "kiểm thử đầu-cuối", "Gọi qua Gateway giống người dùng thật"],
 ["2/2", "kiểm thử cô lập lỗi", "Tắt hẳn notification (TC32) và catalog (TC33) – phần còn lại vẫn chạy"]].forEach(([n, l, d], i) => {
  const x = 0.6 + i * 4.1;
  text(s, n, { x, y: 1.45, w: 3.9, h: 1.0, fontSize: 54, bold: true, color: C.accent1, fontFace: THEME.headFontFace });
  text(s, l, { x, y: 2.5, w: 3.9, h: 0.4, fontSize: 18, bold: true, color: C.text2 });
  text(s, d, { x, y: 2.95, w: 3.7, h: 0.9, fontSize: 14, color: C.text1 });
});
const tc = [
  ["Mã", "Kiểm thử kiến trúc", "Kết quả"],
  ["TC34", "Đổi giá ở catalog: đơn cũ vẫn giữ 161.000 đ (QĐ06 qua 2 dịch vụ)", "Đạt"],
  ["TC21", "Thanh toán và xử lý thay đổi độc lập (QĐ07 qua 2 dịch vụ)", "Đạt"],
  ["TC35", "Mỗi vai trò chỉ thấy chức năng của mình; NV xử lý cố gọi API tạo đơn qua Gateway → bị chặn 403", "Đạt"],
];
s.addTable(tc.map((r, i) => r.map((c) => (i === 0 ? { text: c, options: { bold: true, color: C.text2, fill: { color: C.background2 } } } : c))), {
  x: 0.6, y: 4.2, w: 12.1, colW: [1.2, 9.4, 1.5], fontSize: 14, color: C.text1, border: { type: "solid", pt: 0.75, color: "BFD3D9" },
  rowH: 0.44, valign: "middle", margin: 0.08, objectName: "tests",
});
s.addNotes("[~30 giây] 45 unit test đều đạt, kiểm từng quy tắc và từng mẫu thiết kế. 12 kịch bản đầu-cuối gọi qua Gateway như người dùng thật. Hai ca cô lập lỗi: tắt hẳn notification và catalog, phần còn lại vẫn chạy. Bảng dưới là các ca kiểm tra riêng phần kiến trúc.\n— CÁCH DEMO (nếu thầy yêu cầu) —\n• TC34: đăng nhập admin → Dịch vụ và giá → đổi giá Giặt thường 25.000 → 28.000 → mở đơn cũ vẫn 161.000 đ; tạo đơn mới 1 kg ra 28.000 đ. Nhớ đổi lại giá cũ.\n• TC21: chọn một đơn đang giặt → thu tiền → thanh toán thành Đã thanh toán nhưng trạng thái xử lý vẫn Đang giặt; xử lý tiếp bình thường.\n• TC35: đăng nhập lần lượt từng vai trò để thấy giao diện khác nhau – Lễ tân có khung Tạo đơn và nút Thu tiền; NV xử lý không có khung Tạo đơn, chỉ có Đơn hàng, Xử lý đơn; NV kho chỉ thấy Kho; Quản trị thấy thêm Báo cáo. Server cũng chặn: NV xử lý gọi API tạo đơn vẫn bị 403.\n• Dự phòng: chạy run-e2e.bat, cả 12 ca in ra PASS.");

// 18. Demo
s = pres.addSlide({ masterName: "CONTENT", sectionTitle: "Kết quả" });
title(s, "Demo");
img(s, SHOT("02_don_hang_chi_tiet.png"), 0.6, 1.3, 6.4, 5.5, "Giao diện đơn hàng");
const steps = [
  "Eureka: 8 ứng dụng đã đăng ký",
  "Tạo đơn 161.000 đ",
  "Đổi giá – đơn cũ vẫn giữ giá",
  "Chuyển trạng thái đúng vai trò, khách nhận SMS",
  "Chuyển khoản QR: chưa nhận tiền → khách chuyển → xác nhận",
  "Giao tận nhà: phân công → đang giao, xem GPS",
  "Tắt notification-service – vẫn xử lý được",
  "Tắt catalog-service – tạo đơn báo 503",
  "Lập phiếu kho; xem báo cáo",
];
steps.forEach((t, i) => {
  const y = 1.4 + i * 0.6;
  dot(s, 7.4, y, String(i + 1), i === 6 || i === 7 ? C.accent3 : C.accent1, 0.44);
  text(s, t, { x: 8.0, y: y + 0.05, w: 4.7, h: 0.38, fontSize: 15 });
});
s.addNotes("[~3 phút] Demo theo 9 bước. Nếu thiếu giờ thì ưu tiên bước 2 (tạo đơn), 4 (chuyển trạng thái), 6 (giao tận nhà) và 7 (tắt notification). Hai bước màu cam là demo cô lập lỗi.\nBước 5: mở một đơn chưa thanh toán → \"Chuyển khoản (mã QR)\" → bấm \"Xác nhận đã nhận tiền\" ngay → báo ngân hàng chưa nhận được tiền → bấm \"Giả lập: khách đã chuyển khoản\" → xác nhận lại → Đã thanh toán, mã FT….\nChuẩn bị: chạy start-all.bat trước, đăng nhập sẵn các tài khoản. Máy lỗi thì dùng video dự phòng.");

// 20. Hỏi đáp
s = pres.addSlide({ masterName: "DARK", sectionTitle: "Kết quả" });
s.addText("Cảm ơn thầy và các bạn đã lắng nghe", { placeholder: "title" });
s.addText("Mời thầy và các bạn đặt câu hỏi", { placeholder: "body" });
s.addNotes("[~10 giây] Em xin hết phần trình bày. Tóm lại nhóm đã làm đủ 7 dịch vụ, 10 mẫu thiết kế, kiểm thử đều đạt. Mời thầy và các bạn đặt câu hỏi.\n— GHI NHỚ (nếu bị hỏi hướng phát triển) —\nPostgreSQL thay SQLite, đăng nhập JWT tại Gateway, message broker cho thông báo, đóng gói Docker.");
s.addShape(pres.shapes.OVAL, { x: 9.6, y: 1.4, w: 3.0, h: 3.0, fill: { color: C.accent1, transparency: 30 }, line: { color: C.accent1, transparency: 30 }, objectName: "deco" });
s.addShape(pres.shapes.OVAL, { x: 10.8, y: 3.8, w: 1.6, h: 1.6, fill: { color: C.accent2, transparency: 40 }, line: { color: C.accent2, transparency: 40 }, objectName: "deco" });

(async () => {
  await pres.writeFile({ fileName: OUT });
  await applyTheme(OUT, THEME);
  console.log("Đã tạo", OUT);
})();
