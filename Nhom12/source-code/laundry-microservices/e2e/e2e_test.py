# -*- coding: utf-8 -*-
"""
Kiểm thử end-to-end qua API Gateway (http://localhost:8080) khi toàn bộ hệ thống đang chạy.

    python e2e/e2e_test.py              # các ca không cần tắt service
    python e2e/e2e_test.py --failover   # thêm TC32, TC33: script sẽ nhắc bạn tắt/bật service

Chỉ dùng thư viện chuẩn của Python (không cần cài thêm gì).
"""
import json
import sys
import urllib.error
import urllib.request

GATEWAY = "http://localhost:8080"
EUREKA = "http://localhost:8761/eureka/apps"

USERS = {}  # username -> thông tin đăng nhập
results = []


def call(method, path, body=None, user=None, base=GATEWAY):
    """Gọi REST, trả về (mã HTTP, dữ liệu JSON)."""
    headers = {"Content-Type": "application/json", "Accept": "application/json"}
    if user:
        u = USERS[user]
        headers.update({"X-User-Id": u["id"], "X-User-Role": u["role"], "X-User-Branch": u.get("branchId") or ""})
    data = json.dumps(body).encode("utf-8") if body is not None else None
    req = urllib.request.Request(base + path, data=data, method=method, headers=headers)
    try:
        with urllib.request.urlopen(req, timeout=15) as r:
            text = r.read().decode("utf-8")
            return r.status, (json.loads(text) if text else None)
    except urllib.error.HTTPError as e:
        text = e.read().decode("utf-8")
        try:
            return e.code, json.loads(text)
        except ValueError:
            return e.code, text


def check(code, name, expected, condition, detail=""):
    status = "PASS" if condition else "FAIL"
    results.append((code, name, expected, status))
    print(f"{code} | {name} | {expected} | {status}" + (f"  -- {detail}" if not condition and detail else ""))


def login(username):
    status, body = call("POST", "/api/auth/login", {"username": username, "password": "123456"})
    assert status == 200, f"Đăng nhập {username} thất bại: {body}"
    USERS[username] = body


def create_order(lines, method="AT_STORE", customer="KH001", branch="CN001", **extra):
    body = {"customerId": customer, "branchId": branch, "method": method,
            "lines": [{"serviceId": s, "quantity": q} for s, q in lines]}
    body.update(extra)
    return call("POST", "/api/orders", body, user="letan")


def main():
    failover = "--failover" in sys.argv
    if hasattr(sys.stdout, "reconfigure"):
        sys.stdout.reconfigure(encoding="utf-8")

    # ---------- TC31: Service Discovery + API Gateway ----------
    req = urllib.request.Request(EUREKA, headers={"Accept": "application/json"})
    with urllib.request.urlopen(req, timeout=10) as r:
        apps = json.loads(r.read().decode("utf-8"))["applications"]["application"]
    names = sorted(a["name"].lower() for a in apps)
    expected_names = sorted(["api-gateway", "staff-service", "branch-service", "catalog-service", "order-service",
                             "processing-service", "payment-service", "notification-service"])
    check("TC31", "Eureka + Gateway", "8 ứng dụng (7 service + Gateway) đăng ký; gọi API qua cổng 8080",
          names == expected_names, f"Eureka thấy: {names}")

    for u in ["admin", "letan", "xuly", "giaonhan", "kho"]:
        login(u)

    # ---------- Luồng chính: tạo đơn → xử lý → thông báo → thanh toán ----------
    status, order = create_order([("DV001", 5), ("DV004", 3)])
    ok = status == 201 and order["total"] == 161000
    check("E2E-01", "Tạo đơn qua Gateway (Builder + chụp giá từ catalog)", "201, tổng 161.000 đ", ok, str(order))
    oid = order["id"]

    status, proc = call("GET", f"/api/processing/{oid}", user="letan")
    check("E2E-02", "order-service gọi processing-service khởi tạo hồ sơ", "Trạng thái Đã tiếp nhận",
          status == 200 and proc["status"] == "RECEIVED", str(proc))

    for _ in range(3):
        call("PUT", f"/api/processing/{oid}/next", user="xuly")
    status, notes = call("GET", f"/api/notifications/order/{oid}", user="letan")
    check("E2E-03", "Observer: processing → notification-service", "4 thông báo cho đơn",
          status == 200 and len(notes) == 4, f"{len(notes) if isinstance(notes, list) else notes}")

    # ---------- TC21: QĐ07 – trạng thái xử lý và thanh toán độc lập (qua 2 service) ----------
    status, summary = call("GET", f"/api/orders/{oid}/summary", user="letan")
    before = summary["processingStatus"], summary["paymentStatus"]
    status, pay = call("POST", f"/api/orders/{oid}/payments", {"method": "CASH"}, user="letan")
    status2, summary2 = call("GET", f"/api/orders/{oid}/summary", user="letan")
    call("PUT", f"/api/processing/{oid}/next", user="xuly")
    status3, summary3 = call("GET", f"/api/orders/{oid}/summary", user="letan")
    ok = (before == ("Sẵn sàng giao", "Chưa thanh toán")
          and summary2["processingStatus"] == "Sẵn sàng giao" and summary2["paymentStatus"] == "Đã thanh toán"
          and summary3["processingStatus"] == "Hoàn tất" and summary3["paymentStatus"] == "Đã thanh toán")
    check("TC21", "QĐ07: thanh toán khi đang xử lý, xử lý tiếp khi đã thanh toán",
          "Hai trạng thái thay đổi độc lập", ok, f"{before} / {summary2} / {summary3}")

    # ---------- TC34: QĐ06 giữa hai service ----------
    status, before = call("GET", "/api/catalog/services/DV001")
    original_price = before["unitPrice"]
    try:
        call("PUT", "/api/catalog/services/DV001/price", {"unitPrice": 28000}, user="admin")
        status, old = call("GET", f"/api/orders/{oid}", user="letan")
        status, fresh = create_order([("DV001", 1)])
        check("TC34", "QĐ06: đổi giá ở catalog-service sau khi tạo đơn",
              "Đơn cũ giữ 161.000 đ; đơn mới (1 kg) 28.000 đ", old["total"] == 161000 and fresh["total"] == 28000,
              f"cũ={old.get('total')}, mới={fresh.get('total')}")
    finally:
        call("PUT", "/api/catalog/services/DV001/price", {"unitPrice": original_price}, user="admin")

    # ---------- TC35: phân quyền qua Gateway ----------
    status, body = call("POST", "/api/orders", {"customerId": "KH001", "branchId": "CN001",
                                                "lines": [{"serviceId": "DV001", "quantity": 1}]}, user="xuly")
    check("TC35", "NV xử lý gọi API tạo đơn qua Gateway", "403 Forbidden", status == 403, f"{status} {body}")

    # ---------- Giao nhận tận nơi + GPS ----------
    status, pick = create_order([("DV001", 2)], method="HOME_PICKUP",
                                pickupAddress="12 Cầu Giấy", returnAddress="12 Cầu Giấy")
    pid = pick["id"]
    call("PUT", f"/api/deliveries/{pid}/assign", {"courierId": USERS["giaonhan"]["id"]}, user="letan")
    early, _ = call("PUT", f"/api/processing/{pid}/next", user="xuly")          # chưa lấy đồ → bị từ chối
    call("PUT", f"/api/deliveries/{pid}/pickup", user="giaonhan")
    call("PUT", f"/api/processing/{pid}/next", user="xuly")                     # Đang giặt
    call("PUT", f"/api/processing/{pid}/next", user="xuly")                     # Sẵn sàng giao
    status, d = call("PUT", f"/api/deliveries/{pid}/deliver", user="giaonhan")
    check("E2E-04", "Giao nhận tận nơi: lấy đồ → giặt xong → trả đồ (gọi staff-service kiểm tra vai trò)",
          "Chưa lấy đồ thì chưa giặt (400); cuối cùng Đã trả đồ, 12 điểm GPS",
          early == 400 and status == 200 and d["status"] == "DELIVERED" and len(d["track"]) == 12, str(d)[:200])

    # ---------- Báo cáo (order-service gộp dữ liệu branch + payment) ----------
    status, report = call("GET", "/api/reports/branches", user="admin")
    cn1 = next(r for r in report if r["branchId"] == "CN001")
    check("E2E-05", "Báo cáo chi nhánh gộp từ 3 service", "CN001 có doanh thu 161.000 đ",
          status == 200 and cn1["revenue"] >= 161000, str(report))

    # ---------- TC38: Gateway chặn API nội bộ ----------
    s1, _ = call("POST", "/api/payments", {"orderId": oid, "amount": 1, "method": "CASH"}, user="letan")
    s2, _ = call("POST", "/api/processing", {"orderId": "DH999", "customerId": "KH001", "customerPhone": "0901234567",
                                            "branchId": "CN001", "receiveMethod": "AT_STORE"}, user="letan")
    s3, _ = call("POST", "/api/notifications/order-status", {"orderId": oid, "statusLabel": "x"}, user="admin")
    check("TC38", "Gọi API nội bộ từ bên ngoài qua Gateway", "403 cho cả 3 API nội bộ",
          (s1, s2, s3) == (403, 403, 403), f"{s1} {s2} {s3}")

    # ---------- TC39: chưa đăng nhập ----------
    s1, _ = call("GET", "/api/orders")
    s2, _ = call("GET", "/api/customers", user="kho")
    check("TC39", "Gọi API khi chưa đăng nhập; NV kho xem khách hàng", "401; 403", (s1, s2) == (401, 403), f"{s1} {s2}")

    if failover:
        # ---------- TC32: cô lập lỗi khi notification-service tắt ----------
        input("\n>>> Hãy TẮT notification-service (đóng cửa sổ của nó), chờ ~45 giây (để Eureka gỡ service) rồi nhấn Enter...")
        _, before = call("GET", "/api/processing/stats/failed-notifications", user="xuly")
        status, o = create_order([("DV002", 1)])
        status, p = call("PUT", f"/api/processing/{o['id']}/next", user="xuly")
        _, after = call("GET", "/api/processing/stats/failed-notifications", user="xuly")
        failed = after["failedNotifications"] - before["failedNotifications"]
        check("TC32", "Tắt notification-service rồi tạo đơn và chuyển trạng thái",
              "Đơn vẫn sang Đang giặt; 2 lần gửi thông báo thất bại được ghi nhận",
              status == 200 and p["status"] == "WASHING" and failed == 2, f"{status} {p} failed={failed}")
        input(">>> Hãy BẬT lại notification-service rồi nhấn Enter...")

        # ---------- TC33: catalog-service tắt ----------
        input(">>> Hãy TẮT catalog-service, chờ ~45 giây (để Eureka gỡ service) rồi nhấn Enter...")
        status, body = create_order([("DV001", 1)])
        status2, _ = call("GET", "/api/customers", user="letan")
        msg = body.get("message", "") if isinstance(body, dict) else ""
        check("TC33", "Tắt catalog-service rồi tạo đơn", "503, thông báo nêu tên catalog-service; order-service vẫn phục vụ API khác",
              status == 503 and "catalog-service" in msg and status2 == 200, f"{status} {body}")
        input(">>> Hãy BẬT lại catalog-service rồi nhấn Enter...")

    passed = sum(1 for r in results if r[3] == "PASS")
    print(f"\nTỔNG KẾT: {passed}/{len(results)} ca kiểm thử end-to-end đạt.")
    sys.exit(0 if passed == len(results) else 1)


if __name__ == "__main__":
    main()
