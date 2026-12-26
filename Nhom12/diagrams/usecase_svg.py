"""Vẽ hai biểu đồ use case (H3_0, H3_0b) bằng SVG với tọa độ cố định, rồi chụp PNG bằng Edge headless.

Mermaid không có biểu đồ use case và tự xếp vị trí nên đường nối hay cắt nhau; ở đây đặt tay
từng tác nhân / ca sử dụng để đường nối gọn và dùng đúng ký hiệu UML (người que, hình elip).
Chạy: python usecase_svg.py
"""
import math
import pathlib
import subprocess
import tempfile

HERE = pathlib.Path(__file__).resolve().parent
EDGE = r"C:\Program Files (x86)\Microsoft\Edge\Application\msedge.exe"
FONT = "Segoe UI, Arial, sans-serif"


class Diagram:
    def __init__(self, w, h):
        self.w, self.h = w, h
        self.nodes = {}
        self.back, self.front = [], []

    # ---- phần tử ----
    def boundary(self, x, y, w, h, label):
        self.back.append(f'<rect x="{x}" y="{y}" width="{w}" height="{h}" rx="6" fill="#fbfbf3" stroke="#8d8d6e" stroke-width="1.5"/>'
                         f'<text x="{x + w / 2}" y="{y + 28}" text-anchor="middle" font-size="19" font-weight="600" fill="#33332a">{label}</text>')

    def actor(self, key, x, y, label, system=False):
        if system:      # hệ thống ngoài: khối chữ nhật «system»
            w, h = 190, 64
            self.front.append(f'<rect x="{x - w / 2}" y="{y - h / 2}" width="{w}" height="{h}" fill="#eeeeee" stroke="#555" stroke-width="1.5"/>'
                              f'<text x="{x}" y="{y - 6}" text-anchor="middle" font-size="15" fill="#333">«system»</text>'
                              f'<text x="{x}" y="{y + 17}" text-anchor="middle" font-size="17" fill="#222">{label}</text>')
            self.nodes[key] = ("box", x, y, w / 2, h / 2)
            return
        s = '#333'
        self.front.append(
            f'<circle cx="{x}" cy="{y - 38}" r="11" fill="white" stroke="{s}" stroke-width="2"/>'
            f'<line x1="{x}" y1="{y - 27}" x2="{x}" y2="{y + 6}" stroke="{s}" stroke-width="2"/>'
            f'<line x1="{x - 18}" y1="{y - 15}" x2="{x + 18}" y2="{y - 15}" stroke="{s}" stroke-width="2"/>'
            f'<line x1="{x}" y1="{y + 6}" x2="{x - 15}" y2="{y + 30}" stroke="{s}" stroke-width="2"/>'
            f'<line x1="{x}" y1="{y + 6}" x2="{x + 15}" y2="{y + 30}" stroke="{s}" stroke-width="2"/>')
        for i, part in enumerate(label.split("|")):
            self.front.append(f'<text x="{x}" y="{y + 54 + i * 20}" text-anchor="middle" font-size="{17 if i == 0 else 14}" '
                              f'fill="#222" font-weight="{600 if i == 0 else 400}">{part}</text>')
        self.nodes[key] = ("actor", x, y, 22, 40)

    def uc(self, key, x, y, label, rx=150, ry=30):
        lines = label.split("|")
        self.front.append(f'<ellipse cx="{x}" cy="{y}" rx="{rx}" ry="{ry}" fill="#e8f5e9" stroke="#2e7d32" stroke-width="1.6"/>')
        for i, part in enumerate(lines):
            dy = (i - (len(lines) - 1) / 2) * 20 + 6
            self.front.append(f'<text x="{x}" y="{y + dy}" text-anchor="middle" font-size="{17 if i == 0 else 14}" fill="#1b5e20">{part}</text>')
        self.nodes[key] = ("ell", x, y, rx, ry)

    # ---- đường nối ----
    def _edge_point(self, key, tx, ty):
        kind, x, y, a, b = self.nodes[key]
        dx, dy = tx - x, ty - y
        if kind == "ell":
            t = 1 / math.sqrt((dx / a) ** 2 + (dy / b) ** 2)
            return x + dx * t, y + dy * t
        # actor / box: cắt khung chữ nhật
        sx = a / abs(dx) if dx else 1e9
        sy = b / abs(dy) if dy else 1e9
        t = min(sx, sy)
        return x + dx * t, y + dy * t

    def _side(self, key, other_x):
        """Mép trái/phải của elip, phía có tác nhân – đường nối không cắt qua elip khác."""
        _, x, y, a, _ = self.nodes[key]
        return (x - a, y) if other_x < x else (x + a, y)

    def _anchor(self, key, tx, ty):
        """Người que: nối từ vai (không cắt qua tên bên dưới); khối «system»: cắt mép khung."""
        kind, x, y = self.nodes[key][:3]
        if kind == "actor":
            return (x + 24 if tx > x else x - 24), y - 14
        return self._edge_point(key, tx, ty)

    def link(self, a, b):
        ax, ay = self.nodes[a][1:3]
        bx, by = self.nodes[b][1:3]
        if self.nodes[b][0] == "ell" and self.nodes[a][0] != "ell":
            x2, y2 = self._side(b, ax)
            x1, y1 = self._anchor(a, x2, y2)
        elif self.nodes[a][0] == "ell" and self.nodes[b][0] != "ell":
            x1, y1 = self._side(a, bx)
            x2, y2 = self._anchor(b, x1, y1)
        else:
            x1, y1 = self._edge_point(a, bx, by)
            x2, y2 = self._edge_point(b, ax, ay)
        self.back.append(f'<line x1="{x1:.1f}" y1="{y1:.1f}" x2="{x2:.1f}" y2="{y2:.1f}" stroke="#333" stroke-width="1.6"/>')

    def dep(self, a, b, label, lx=0, ly=-10):
        """Mũi tên nét đứt a → b kèm nhãn «include» / «extend»."""
        ax, ay = self.nodes[a][1:3]
        bx, by = self.nodes[b][1:3]
        x1, y1 = self._edge_point(a, bx, by)
        x2, y2 = self._edge_point(b, ax, ay)
        self.back.append(f'<line x1="{x1:.1f}" y1="{y1:.1f}" x2="{x2:.1f}" y2="{y2:.1f}" stroke="#333" stroke-width="1.5" '
                         f'stroke-dasharray="7 5" marker-end="url(#open)"/>')
        mx, my = (x1 + x2) / 2 + lx, (y1 + y2) / 2 + ly
        self.front.append(f'<text x="{mx:.1f}" y="{my:.1f}" text-anchor="middle" font-size="15" fill="#333" '
                          f'style="paint-order:stroke" stroke="#fbfbf3" stroke-width="5">{label}</text>')

    def svg(self):
        defs = ('<defs><marker id="open" viewBox="0 0 12 12" refX="11" refY="6" markerWidth="12" markerHeight="12" orient="auto">'
                '<path d="M1,1 L11,6 L1,11" fill="none" stroke="#333" stroke-width="1.5"/></marker></defs>')
        return (f'<svg xmlns="http://www.w3.org/2000/svg" width="{self.w}" height="{self.h}" viewBox="0 0 {self.w} {self.h}" '
                f'font-family="{FONT}"><rect width="100%" height="100%" fill="white"/>{defs}'
                + "".join(self.back) + "".join(self.front) + "</svg>")


def business():
    d = Diagram(1500, 960)
    d.boundary(230, 30, 1040, 900, "Hệ thống quản lý chuỗi giặt ủi – (a) nghiệp vụ đơn hàng")
    d.actor("LT", 100, 430, "NV tiếp nhận")
    d.actor("XL", 100, 800, "NV xử lý")
    d.actor("GN", 1400, 720, "NV giao nhận")
    d.actor("KH", 1400, 460, "Khách hàng|(tác nhân phụ – nhận tin)")
    d.actor("PAY", 1385, 230, "Ngân hàng (giả lập)", system=True)
    d.uc("UC01", 500, 110, "UC01 Quản lý khách hàng")
    d.uc("UC03", 500, 215, "UC03 Tạo đơn hàng")
    d.uc("UC07", 500, 320, "UC07 Thanh toán đơn hàng")
    d.uc("UC08", 500, 425, "UC08 Phân công giao hàng")
    d.uc("UC10", 500, 530, "UC10 Theo dõi hành trình GPS", rx=165)
    d.uc("UC04", 500, 640, "UC04 Tra cứu đơn hàng")
    d.uc("UC05", 500, 800, "UC05 Cập nhật trạng thái xử lý|(đúng vai trò từng bước)", rx=170, ry=40)
    d.uc("UC06", 1010, 480, "UC06 Gửi thông báo trạng thái", rx=170)
    d.uc("UC09", 1010, 860, "UC09 Giao đồ tận nhà")
    for u in ("UC01", "UC03", "UC07", "UC08", "UC10", "UC04", "UC05"):
        d.link("LT", u)
    for u in ("UC04", "UC05"):
        d.link("XL", u)
    for u in ("UC10", "UC04", "UC05", "UC09"):
        d.link("GN", u)
    d.link("UC06", "KH")
    d.link("UC07", "PAY")
    d.dep("UC03", "UC06", "«include»", lx=30, ly=-6)
    d.dep("UC05", "UC06", "«include»", lx=40, ly=10)
    d.dep("UC09", "UC05", "«extend»", ly=-12)
    return d


def admin():
    d = Diagram(1180, 1000)
    d.boundary(230, 30, 640, 940, "Hệ thống quản lý chuỗi giặt ủi – (b) quản trị và thống kê")
    d.actor("QT", 100, 480, "Quản trị viên")
    d.actor("KHO", 1060, 420, "NV quản lý kho")
    items = [("UC02", "UC02 Quản lý dịch vụ và bảng giá"), ("UC11", "UC11 Quản lý nhân viên"), ("UC12", "UC12 Quản lý chi nhánh"),
             ("UC13", "UC13 Quản lý kho vật tư"), ("UC14", "UC14 Xem báo cáo thống kê"), ("UC01", "UC01 Quản lý khách hàng (xem)"),
             ("UC04", "UC04 Tra cứu đơn hàng"), ("UC08", "UC08 Phân công giao hàng"), ("UC10", "UC10 Theo dõi hành trình GPS")]
    for i, (k, label) in enumerate(items):
        d.uc(k, 550, 110 + i * 100, label, rx=190)
        d.link("QT", k)
    d.link("UC13", "KHO")
    return d


def render(d, name):
    tmp = pathlib.Path(tempfile.mkdtemp())
    svg = tmp / f"{name}.svg"
    svg.write_text(d.svg(), encoding="utf-8")
    out = HERE / f"{name}.png"
    subprocess.run([EDGE, "--headless=new", "--disable-gpu", "--hide-scrollbars", f"--user-data-dir={tmp / 'p'}",
                    "--force-device-scale-factor=2", f"--window-size={d.w},{d.h}", f"--screenshot={out}", svg.as_uri()],
                   check=True, capture_output=True)
    print("OK ", out.name)


if __name__ == "__main__":
    render(business(), "H3_0_use_case")
    render(admin(), "H3_0b_use_case_quan_tri")
