/*
 * Giao diện web của hệ thống giặt ủi.
 * Mọi lời gọi đều đi tới API Gateway (cùng địa chỉ trang web, đường dẫn /api/...).
 * Sau khi đăng nhập, mỗi yêu cầu gửi kèm header X-User-Id / X-User-Role / X-User-Branch
 * để từng service tự kiểm tra quyền theo ma trận phân quyền.
 */
'use strict';

const state = { user: null, services: [], customers: [], branches: [], staff: [], map: null, mapLayer: null };

const ROLE_LABEL = {
    RECEPTION: 'Nhân viên tiếp nhận', PROCESSOR: 'Nhân viên xử lý', COURIER: 'Nhân viên giao nhận',
    WAREHOUSE: 'Nhân viên kho', ADMIN: 'Quản trị viên'
};
const TABS = [
    // vai trò được thấy tab = vai trò có quyền xem (○) hoặc thao tác (●) theo ma trận Bảng 2.5
    { id: 'orders', label: 'Đơn hàng', roles: ['RECEPTION', 'PROCESSOR', 'COURIER', 'ADMIN'] },
    { id: 'processing', label: 'Xử lý đơn', roles: ['RECEPTION', 'PROCESSOR', 'COURIER', 'ADMIN'] },
    { id: 'deliveries', label: 'Giao nhận', roles: ['RECEPTION', 'COURIER', 'ADMIN'] },
    { id: 'customers', label: 'Khách hàng', roles: ['RECEPTION', 'COURIER', 'ADMIN'] },
    { id: 'catalog', label: 'Dịch vụ & giá', roles: ['RECEPTION', 'ADMIN'] },
    { id: 'inventory', label: 'Kho', roles: ['WAREHOUSE', 'ADMIN'] },
    { id: 'notifications', label: 'Thông báo', roles: ['RECEPTION', 'ADMIN'] },
    { id: 'reports', label: 'Báo cáo', roles: ['ADMIN'] },
    { id: 'system', label: 'Hệ thống', roles: ['RECEPTION', 'PROCESSOR', 'COURIER', 'WAREHOUSE', 'ADMIN'] }
];
const METHOD_LABEL = { CASH: 'Tiền mặt', BANK_TRANSFER: 'Chuyển khoản', ONLINE: 'Trực tuyến' };

// ---------- Tiện ích ----------
const $ = (sel) => document.querySelector(sel);
const money = (v) => (Math.round(v || 0)).toLocaleString('vi-VN') + ' đ';
const esc = (s) => String(s ?? '').replace(/[&<>"']/g, (c) => ({ '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' }[c]));
const time = (t) => t ? new Date(t).toLocaleString('vi-VN') : '';
const can = (...roles) => state.user && roles.includes(state.user.role);
/**
 * Đọc số nguyên người dùng gõ: "28000", "28.000", "28,000" → 28000.
 * Dấu chấm/phẩy chỉ được coi là phân cách hàng nghìn khi đúng nhóm 3 chữ số; "1.5" là sai định dạng (NaN).
 */
const parseIntVN = (s) => {
    const t = String(s ?? '').trim();
    if (/^\d+$/.test(t)) return Number(t);
    if (/^\d{1,3}([.,]\d{3})+$/.test(t)) return Number(t.replace(/[.,]/g, ''));
    return NaN;
};
const canViewCustomers = () => can('RECEPTION', 'COURIER', 'ADMIN');   // M02: ○ hoặc ● theo Bảng 2.5

function toast(message, isError = false) {
    const el = $('#toast');
    el.textContent = message;
    el.className = 'toast' + (isError ? ' err' : '');
    el.hidden = false;
    clearTimeout(el._t);
    el._t = setTimeout(() => { el.hidden = true; }, isError ? 6000 : 3000);
}

/** Gọi REST qua API Gateway. Lỗi trả về dạng ApiError {message} sẽ được ném thành Error. */
async function api(method, path, body) {
    const headers = { 'Content-Type': 'application/json' };
    if (state.user) {
        headers['X-User-Id'] = state.user.id;
        headers['X-User-Role'] = state.user.role;
        headers['X-User-Branch'] = state.user.branchId || '';
    }
    const res = await fetch(path, { method, headers, body: body === undefined ? undefined : JSON.stringify(body) });
    const text = await res.text();
    let data = null;
    try { data = text ? JSON.parse(text) : null; } catch (e) { data = text; }
    if (!res.ok) {
        const err = new Error((data && data.message) || ('Lỗi HTTP ' + res.status));
        err.status = res.status;
        throw err;
    }
    return data;
}

async function run(action, okMessage) {
    try {
        const r = await action();
        if (okMessage) toast(okMessage);
        return r;
    } catch (e) {
        toast(e.message, true);
        return undefined;
    }
}

function table(el, headers, rows) {
    const head = '<tr>' + headers.map((h) => `<th class="${h.num ? 'num' : ''}">${h.label ?? h}</th>`).join('') + '</tr>';
    el.innerHTML = head + (rows.length ? rows.join('') : `<tr><td colspan="${headers.length}" class="muted">Chưa có dữ liệu</td></tr>`);
}

function statusBadge(status, label) {
    const cls = { COMPLETED: 'ok', READY: 'ok', DELIVERED: 'ok', PAID: 'ok', FAILED: 'err', PENDING: 'warn', UNPAID: 'warn' }[status] || '';
    return `<span class="badge ${cls}">${esc(label || status)}</span>`;
}

// ---------- Đăng nhập ----------
async function login(username, password) {
    try {
        state.user = await api('POST', '/api/auth/login', { username, password });
        try { localStorage.setItem('laundryUser', JSON.stringify(state.user)); } catch (e) { /* bỏ qua */ }
        startApp();
    } catch (e) {
        $('#login-error').textContent = e.message;
    }
}

function logout() {
    state.user = null;
    state.staff = [];
    state.branches = [];
    state.customers = [];
    $('#order-detail').innerHTML = 'Chọn một đơn trong danh sách bên dưới.';
    $('#customer-history').innerHTML = '';
    $('#inv-branch').innerHTML = '';
    $('#o-lines').innerHTML = '';
    try { localStorage.removeItem('laundryUser'); } catch (e) { /* bỏ qua */ }
    $('#app').hidden = true;
    $('#login-screen').hidden = false;
}

function startApp() {
    $('#login-screen').hidden = true;
    $('#app').hidden = false;
    $('#user-info').textContent = `${state.user.name} – ${ROLE_LABEL[state.user.role]}`;
    document.querySelectorAll('.admin-only').forEach((el) => { el.hidden = !can('ADMIN'); });
    $('#customer-form').querySelector('button[type=submit]').disabled = !can('RECEPTION');
    const tabs = TABS.filter((t) => t.roles.includes(state.user.role));
    $('#tabs').innerHTML = tabs.map((t) => `<button data-tab="${t.id}">${t.label}</button>`).join('');
    showTab(tabs[0].id);
}

function showTab(id) {
    document.querySelectorAll('#tabs button').forEach((b) => b.classList.toggle('active', b.dataset.tab === id));
    document.querySelectorAll('.page').forEach((p) => p.classList.toggle('active', p.dataset.page === id));
    const loaders = {
        orders: loadOrdersPage, processing: loadProcessing, deliveries: loadDeliveries, customers: loadCustomers,
        catalog: loadCatalog, inventory: loadInventoryPage, notifications: loadNotifications, reports: loadReports,
        system: loadSystem
    };
    loaders[id]();
}

// ---------- Dữ liệu dùng chung ----------
async function loadReference() {
    const [services, customers, branches] = await Promise.all([
        api('GET', '/api/catalog/services').catch(() => []),
        canViewCustomers() ? api('GET', '/api/customers').catch(() => []) : Promise.resolve([]),
        api('GET', '/api/branches').catch(() => [])
    ]);
    state.services = services;
    state.customers = customers;
    state.branches = branches;
}

const customerName = (id) => (state.customers.find((c) => c.id === id) || {}).name || id;

// ---------- Đơn hàng ----------
async function loadOrdersPage() {
    await loadReference();
    $('#o-customer').innerHTML = state.customers.map((c) => `<option value="${esc(c.id)}">${esc(c.name)} – ${esc(c.phone)}</option>`).join('');
    $('#o-branch').innerHTML = state.branches.map((b) => `<option value="${esc(b.id)}">${esc(b.name)}${b.active ? '' : ' (ngừng hoạt động)'}</option>`).join('');
    const picked = $('#of-customer').value;
    $('#of-customer').innerHTML = '<option value="">Tất cả khách hàng</option>' +
        state.customers.map((c) => `<option value="${esc(c.id)}">${esc(c.name)} – ${esc(c.phone)}</option>`).join('');
    $('#of-customer').value = state.customers.some((c) => c.id === picked) ? picked : '';
    if (!$('#o-lines').children.length) addLine();
    $('#order-form').querySelector('button[type=submit]').disabled = !can('RECEPTION');
    await loadOrders();
}

function addLine() {
    const row = document.createElement('div');
    row.className = 'line-row';
    row.innerHTML = `<select class="l-service">${state.services.map((s) =>
        `<option value="${esc(s.id)}">${esc(s.name)} (${money(s.unitPrice)}/${esc(s.unitLabel)})</option>`).join('')}</select>
        <input class="l-qty" type="number" min="0.5" step="0.5" value="1">
        <button type="button" class="l-del" title="Xóa">×</button>`;
    row.querySelector('.l-del').onclick = () => { row.remove(); estimate(); };
    const setStep = () => {
        const s = state.services.find((x) => x.id === row.querySelector('.l-service').value);
        const qty = row.querySelector('.l-qty');
        qty.step = s && s.unit === 'ITEM' ? '1' : '0.5';
        qty.min = qty.step;
    };
    row.querySelector('.l-service').onchange = () => { setStep(); estimate(); };
    row.querySelector('.l-qty').oninput = estimate;
    setStep();
    $('#o-lines').appendChild(row);
    estimate();
}

function estimate() {
    let total = 0;
    document.querySelectorAll('#o-lines .line-row').forEach((row) => {
        const s = state.services.find((x) => x.id === row.querySelector('.l-service').value);
        const q = parseFloat(row.querySelector('.l-qty').value) || 0;
        if (s) total += s.unit === 'KG' ? Math.round(s.unitPrice * q) : s.unitPrice * Math.floor(q);
    });
    $('#o-estimate').textContent = money(total);
}

async function submitOrder(ev) {
    ev.preventDefault();
    const lines = [...document.querySelectorAll('#o-lines .line-row')].map((row) => ({
        serviceId: row.querySelector('.l-service').value,
        quantity: parseFloat(row.querySelector('.l-qty').value)
    }));
    const body = {
        customerId: $('#o-customer').value, branchId: $('#o-branch').value, method: $('#o-method').value,
        pickupAddress: $('#o-pickup').value, returnAddress: $('#o-return').value, note: $('#o-note').value, lines
    };
    const order = await run(() => api('POST', '/api/orders', body));
    if (order) {
        toast(`Đã tạo đơn ${order.id} – tổng ${money(order.total)}`);
        await loadOrders();
        showOrderDetail(order.id);
    }
}

async function loadOrders() {
    // Lọc theo khách hàng và trạng thái xử lý: order-service (Facade) hỏi processing-service để lọc theo trạng thái.
    const q = new URLSearchParams();
    if ($('#of-customer').value) q.set('customerId', $('#of-customer').value);
    if ($('#of-status').value) q.set('status', $('#of-status').value);
    const orders = await run(() => api('GET', '/api/orders' + (q.toString() ? '?' + q : ''))) || [];
    table($('#orders-table'), ['Mã đơn', 'Khách hàng', 'Chi nhánh', 'Hình thức', { label: 'Tổng tiền', num: true }, 'Tạo lúc'],
        orders.slice().reverse().map((o) => `<tr class="clickable" data-order="${esc(o.id)}">
            <td>${esc(o.id)}</td><td>${esc(customerName(o.customerId))}</td><td>${esc(o.branchId)}</td>
            <td>${o.method === 'HOME_PICKUP' ? 'Lấy tận nơi' : 'Tại cửa hàng'}</td>
            <td class="num">${money(o.total)}</td><td>${time(o.createdAt)}</td></tr>`));
    document.querySelectorAll('#orders-table tr[data-order]').forEach((tr) => { tr.onclick = () => showOrderDetail(tr.dataset.order); });
}

async function showOrderDetail(orderId) {
    const s = await run(() => api('GET', `/api/orders/${orderId}/summary`));
    if (!s) return;
    const paid = s.paymentCode === 'PAID';
    $('#order-detail').innerHTML = `
        <div class="detail-grid">
            <span class="muted">Mã đơn</span><b>${esc(s.orderId)}</b>
            <span class="muted">Khách hàng</span><span>${esc(s.customerName)} – ${esc(s.customerPhone)}</span>
            <span class="muted">Chi nhánh</span><span>${esc(s.branchName)}</span>
            <span class="muted">Hình thức</span><span>${esc(s.method)}</span>
            <span class="muted">Trạng thái xử lý</span><span>${esc(s.processingStatus)}</span>
            <span class="muted">Thanh toán</span><span>${esc(s.paymentStatus)}${s.paidAmount ? ' (' + money(s.paidAmount) + ')' : ''}</span>
        </div>
        <table><tr><th>Dịch vụ</th><th class="num">SL</th><th class="num">Đơn giá lúc tạo đơn</th><th class="num">Thành tiền</th></tr>
        ${s.lines.map((l) => `<tr><td>${esc(l.serviceName)}</td><td class="num">${l.quantity} ${l.unit === 'KG' ? 'kg' : 'món'}</td>
            <td class="num">${money(l.unitPrice)}</td><td class="num">${money(l.amount)}</td></tr>`).join('')}
        <tr><th colspan="3">Tổng</th><th class="num">${money(s.total)}</th></tr></table>
        ${can('RECEPTION') && !paid && s.paymentCode !== 'UNKNOWN' ? `<h3>Thu tiền</h3><div class="actions">
            ${Object.entries(METHOD_LABEL).map(([k, v]) => `<button data-pay="${k}">${v}</button>`).join('')}</div>` : ''}`;
    document.querySelectorAll('#order-detail [data-pay]').forEach((b) => {
        b.onclick = async () => {
            const p = await run(() => api('POST', `/api/orders/${orderId}/payments`, { method: b.dataset.pay }));
            if (p) toast(p.status === 'PAID' ? `Thanh toán thành công (${p.reference})` : `Thanh toán thất bại: ${p.message}`, p.status !== 'PAID');
            showOrderDetail(orderId);
        };
    });
}

// ---------- Xử lý đơn ----------
async function loadProcessing() {
    await loadReference();
    const list = await run(() => api('GET', '/api/processing')) || [];
    table($('#processing-table'), ['Mã đơn', 'Khách hàng', 'Có ủi', 'Trạng thái', 'Lịch sử', ''],
        list.slice().reverse().map((p) => `<tr>
            <td>${esc(p.orderId)}</td><td>${esc(customerName(p.customerId))}</td><td>${p.requiresIroning ? 'Có' : 'Không'}</td>
            <td>${statusBadge(p.status, p.statusLabel)}</td>
            <td class="small muted">${p.history.map((h) => esc(h.toLabel)).join(' → ')}</td>
            <td>${can('PROCESSOR') && p.status !== 'COMPLETED' ? `<button data-next="${esc(p.orderId)}">Chuyển trạng thái</button>` : ''}</td></tr>`));
    document.querySelectorAll('[data-next]').forEach((b) => {
        b.onclick = async () => {
            const r = await run(() => api('PUT', `/api/processing/${b.dataset.next}/next`));
            if (r) toast(`Đơn ${r.orderId}: ${r.statusLabel}`);
            loadProcessing();
        };
    });
}

// ---------- Giao nhận ----------
async function loadDeliveries() {
    state.staff = await api('GET', '/api/staff').catch(() => []);
    const couriers = state.staff.filter((e) => e.role === 'COURIER');
    const list = await run(() => api('GET', '/api/deliveries')) || [];
    table($('#deliveries-table'), ['Mã đơn', 'Lấy / trả', 'Nhân viên', 'Trạng thái', ''],
        list.slice().reverse().map((d) => {
            let action = '';
            if (can('RECEPTION', 'ADMIN') && (d.status === 'PENDING' || d.status === 'ASSIGNED')) {
                action = `<select data-assign="${esc(d.orderId)}"><option value="">Phân công...</option>${couriers.map((c) =>
                    `<option value="${esc(c.id)}" ${c.id === d.courierId ? 'selected' : ''}>${esc(c.name)}</option>`).join('')}</select>`;
            }
            if (can('COURIER') && d.courierId === state.user.id && d.status === 'ASSIGNED') action = `<button data-pickup="${esc(d.orderId)}">Đã lấy đồ</button>`;
            if (can('COURIER') && d.courierId === state.user.id && d.status === 'PICKED_UP') action = `<button data-deliver="${esc(d.orderId)}">Đã trả đồ</button>`;
            const map = d.track.length ? ` <button class="link" data-map="${esc(d.orderId)}">Bản đồ</button>` : '';
            return `<tr><td>${esc(d.orderId)}</td><td class="small">${esc(d.pickupAddress)}<br>${esc(d.returnAddress)}</td>
                <td>${esc(d.courierId ? ((state.staff.find((e) => e.id === d.courierId) || {}).name || d.courierId) : '—')}</td><td>${statusBadge(d.status, d.statusLabel)}</td><td>${action}${map}</td></tr>`;
        }));
    document.querySelectorAll('[data-assign]').forEach((s) => {
        s.onchange = async () => {
            if (!s.value) return;
            await run(() => api('PUT', `/api/deliveries/${s.dataset.assign}/assign`, { courierId: s.value }), 'Đã phân công');
            loadDeliveries();
        };
    });
    document.querySelectorAll('[data-pickup]').forEach((b) => {
        b.onclick = async () => { const d = await run(() => api('PUT', `/api/deliveries/${b.dataset.pickup}/pickup`), 'Đã lấy đồ'); if (d) drawRoute(d); loadDeliveries(); };
    });
    document.querySelectorAll('[data-deliver]').forEach((b) => {
        b.onclick = async () => { const d = await run(() => api('PUT', `/api/deliveries/${b.dataset.deliver}/deliver`), 'Đã trả đồ'); if (d) drawRoute(d); loadDeliveries(); };
    });
    document.querySelectorAll('[data-map]').forEach((b) => {
        b.onclick = async () => { const d = await run(() => api('GET', `/api/deliveries/${b.dataset.map}`)); if (d) drawRoute(d); };
    });
}

function drawRoute(d) {
    $('#map-title').textContent = `– đơn ${d.orderId} (${d.track.length} điểm)`;   // textContent: an toàn
    if (typeof L === 'undefined') {
        $('#map').innerHTML = '<p class="muted">Không tải được thư viện bản đồ.</p>' +
            d.track.map((p) => `${p.latitude.toFixed(5)}, ${p.longitude.toFixed(5)}`).join('<br>');
        return;
    }
    if (!state.map) {
        state.map = L.map('map').setView([21.02, 105.83], 12);
        L.tileLayer('https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png', { attribution: '© OpenStreetMap' }).addTo(state.map);
    }
    if (state.mapLayer) state.mapLayer.remove();
    const pts = d.track.map((p) => [p.latitude, p.longitude]);
    state.mapLayer = L.layerGroup([
        L.polyline(pts, { weight: 4 }),
        L.marker(pts[0]).bindPopup('Xuất phát'),
        L.marker(pts[pts.length - 1]).bindPopup('Điểm cuối')
    ]).addTo(state.map);
    state.map.fitBounds(pts, { padding: [30, 30] });
    setTimeout(() => state.map.invalidateSize(), 100);
}

// ---------- Khách hàng ----------
async function loadCustomers() {
    const list = await run(() => api('GET', '/api/customers?keyword=' + encodeURIComponent($('#c-search').value))) || [];
    table($('#customers-table'), ['Mã', 'Họ tên', 'Điện thoại', 'Địa chỉ'],
        list.map((c) => `<tr class="clickable" data-customer="${esc(c.id)}"><td>${esc(c.id)}</td><td>${esc(c.name)}</td><td>${esc(c.phone)}</td><td>${esc(c.address)}</td></tr>`));
    document.querySelectorAll('[data-customer]').forEach((tr) => {
        tr.onclick = async () => {
            const orders = await run(() => api('GET', `/api/customers/${tr.dataset.customer}/orders`)) || [];
            $('#customer-history').innerHTML = `<h3>Lịch sử đơn của ${esc(tr.dataset.customer)}</h3>` + (orders.length
                ? '<table>' + orders.map((o) => `<tr><td>${esc(o.id)}</td><td>${time(o.createdAt)}</td><td class="num">${money(o.total)}</td></tr>`).join('') + '</table>'
                : '<p class="muted">Chưa có đơn nào.</p>');
        };
    });
}

async function submitCustomer(ev) {
    ev.preventDefault();
    const c = await run(() => api('POST', '/api/customers', { name: $('#c-name').value, phone: $('#c-phone').value, address: $('#c-address').value }));
    if (c) {
        toast(`Đã thêm khách hàng ${c.id}`);
        ev.target.reset();
        loadCustomers();
    }
}

// ---------- Dịch vụ & giá ----------
async function loadCatalog() {
    const list = await run(() => api('GET', '/api/catalog/services')) || [];
    state.services = list;
    const admin = can('ADMIN');
    table($('#catalog-table'), ['Mã', 'Tên', 'Loại', { label: 'Đơn giá', num: true }, ''],
        list.map((s) => `<tr><td>${esc(s.id)}</td>
            <td>${esc(s.name)}${s.kind === 'PACKAGE' ? `<div class="small muted">Gồm: ${s.children.map((c) => esc(c.name)).join(', ')} – giảm ${s.discountPercent}%</div>` : ''}</td>
            <td>${s.kind === 'PACKAGE' ? 'Gói' : esc(s.types.join(', '))}</td>
            <td class="num">${money(s.unitPrice)}/${esc(s.unitLabel)}</td>
            <td>${admin ? (s.kind === 'PACKAGE' ? `<button data-copy="${esc(s.id)}">Nhân bản</button>` : `<button data-price="${esc(s.id)}">Đổi giá</button>`) : ''}</td></tr>`));
    $('#p-components').innerHTML = list.filter((s) => s.kind === 'BASIC').map((s) =>
        `<label><input type="checkbox" value="${esc(s.id)}"> ${esc(s.name)} (${esc(s.unitLabel)})</label>`).join('');
    document.querySelectorAll('[data-price]').forEach((b) => {
        b.onclick = async () => {
            const v = prompt('Đơn giá mới (đ), ví dụ 28.000:');
            if (!v) return;
            const price = parseIntVN(v);
            if (Number.isNaN(price)) { toast('Đơn giá phải là số nguyên, ví dụ 28.000', true); return; }
            await run(() => api('PUT', `/api/catalog/services/${b.dataset.price}/price`, { unitPrice: price }), 'Đã đổi giá – đơn cũ vẫn giữ giá cũ (QĐ06)');
            loadCatalog();
        };
    });
    document.querySelectorAll('[data-copy]').forEach((b) => {
        b.onclick = async () => {
            const name = prompt('Tên gói mới:', 'Bản sao gói ' + b.dataset.copy);
            if (!name) return;
            const d = parseIntVN(prompt('Mức giảm giá (%):', '15'));
            if (Number.isNaN(d)) { toast('Mức giảm phải là số nguyên', true); return; }
            await run(() => api('POST', `/api/catalog/packages/${b.dataset.copy}/copy`, { name, discountPercent: d }), 'Đã nhân bản gói (Prototype)');
            loadCatalog();
        };
    });
}

async function submitService(ev) {
    ev.preventDefault();
    const body = { name: $('#s-name').value, type: $('#s-type').value, unit: $('#s-unit').value, unitPrice: Number($('#s-price').value) };
    if (await run(() => api('POST', '/api/catalog/services', body), 'Đã thêm dịch vụ')) { ev.target.reset(); loadCatalog(); }
}

async function submitPackage(ev) {
    ev.preventDefault();
    const ids = [...document.querySelectorAll('#p-components input:checked')].map((i) => i.value);
    const body = { name: $('#p-name').value, discountPercent: Number($('#p-discount').value), componentIds: ids };
    if (await run(() => api('POST', '/api/catalog/packages', body), 'Đã tạo gói (Composite)')) { ev.target.reset(); loadCatalog(); }
}

// ---------- Kho ----------
async function loadInventoryPage() {
    if (!state.branches.length) state.branches = await api('GET', '/api/branches').catch(() => []);
    const sel = $('#inv-branch');
    if (!sel.options.length) {
        sel.innerHTML = state.branches.map((b) => `<option value="${esc(b.id)}">${esc(b.name)}</option>`).join('');
        if (state.user.branchId) sel.value = state.user.branchId;
    }
    const list = await run(() => api('GET', `/api/inventory/${sel.value}`)) || [];
    table($('#inventory-table'), ['Vật tư', { label: 'Tồn', num: true }, { label: 'Ngưỡng', num: true }, 'Cảnh báo', ''],
        list.map((s) => `<tr><td>${esc(s.materialName)}</td><td class="num">${s.quantity} ${esc(s.unit)}</td><td class="num">${s.threshold}</td>
            <td>${s.low ? '<span class="badge err">Sắp hết</span>' : '<span class="badge ok">Đủ</span>'}</td>
            <td><div class="actions"><button data-in="${esc(s.materialId)}">Nhập</button><button data-out="${esc(s.materialId)}">Xuất</button></div></td></tr>`));
    const move = (kind, id) => async () => {
        const raw = prompt(kind === 'receive' ? 'Số lượng nhập (số nguyên):' : 'Số lượng xuất (số nguyên):');
        if (!raw) return;
        const q = parseIntVN(raw);
        if (Number.isNaN(q)) { toast('Số lượng phải là số nguyên dương', true); return; }
        await run(() => api('POST', `/api/inventory/${sel.value}/${kind}`, { materialId: id, quantity: q }), 'Đã cập nhật kho');
        loadInventoryPage();
    };
    document.querySelectorAll('[data-in]').forEach((b) => { b.onclick = move('receive', b.dataset.in); });
    document.querySelectorAll('[data-out]').forEach((b) => { b.onclick = move('issue', b.dataset.out); });
}

// ---------- Thông báo ----------
async function loadNotifications() {
    const list = await run(() => api('GET', '/api/notifications')) || [];
    table($('#notifications-table'), ['Mã', 'Đơn', 'Số điện thoại', 'Nội dung', 'Thời gian', 'Kết quả'],
        list.slice().reverse().map((n) => `<tr><td>${esc(n.id)}</td><td>${esc(n.orderId)}</td><td>${esc(n.phone)}</td><td>${esc(n.content)}</td>
            <td>${time(n.time)}</td><td>${n.sent ? '<span class="badge ok">Đã gửi</span>' : '<span class="badge err">Chưa gửi được</span>'}</td></tr>`));
}

// ---------- Báo cáo ----------
async function loadReports() {
    const report = await run(() => api('GET', '/api/reports/branches')) || [];
    table($('#report-table'), ['Chi nhánh', { label: 'Số đơn', num: true }, { label: 'Doanh thu đã thu', num: true }],
        report.map((r) => `<tr><td>${esc(r.branchName)}</td><td class="num">${r.orderCount}</td><td class="num">${money(r.revenue)}</td></tr>`));
    const usage = await run(() => api('GET', '/api/reports/service-usage')) || {};
    table($('#usage-table'), ['Dịch vụ', { label: 'Số lần dùng', num: true }],
        Object.entries(usage).map(([k, v]) => `<tr><td>${esc(k)}</td><td class="num">${v}</td></tr>`));
}

// ---------- Hệ thống ----------
const SERVICE_CHECKS = [
    ['staff-service', 8081, '/api/staff'], ['branch-service', 8082, '/api/branches'],
    ['catalog-service', 8083, '/api/catalog/services'], ['order-service', 8084, '/api/customers'],
    ['processing-service', 8085, '/api/processing'], ['payment-service', 8086, '/api/payments'],
    ['notification-service', 8087, '/api/notifications']
];

async function loadSystem() {
    const rows = await Promise.all(SERVICE_CHECKS.map(async ([name, port, path]) => {
        let ok = true;
        try { await api('GET', path); } catch (e) { ok = e.status !== undefined && e.status !== 503 && e.status !== 502; }
        return `<tr><td>${name}</td><td>${port}</td><td><code>${path}</code></td>
            <td>${ok ? '<span class="badge ok">Đang chạy</span>' : '<span class="badge err">Không phản hồi</span>'}</td></tr>`;
    }));
    table($('#services-table'), ['Service', 'Cổng', 'API kiểm tra (qua Gateway)', 'Trạng thái'], rows);
}

// ---------- Gắn sự kiện ----------
document.addEventListener('DOMContentLoaded', () => {
    $('#login-form').onsubmit = (e) => { e.preventDefault(); login($('#login-username').value, $('#login-password').value); };
    document.querySelectorAll('.quick-login button').forEach((b) => { b.onclick = () => login(b.dataset.user, '123456'); });
    $('#logout').onclick = logout;
    $('#tabs').onclick = (e) => { if (e.target.dataset.tab) showTab(e.target.dataset.tab); };
    document.querySelectorAll('[data-reload]').forEach((b) => { b.onclick = () => showTab(b.dataset.reload); });

    $('#order-form').onsubmit = submitOrder;
    $('#o-add-line').onclick = addLine;
    $('#o-method').onchange = () => { $('#o-addresses').hidden = $('#o-method').value !== 'HOME_PICKUP'; };
    $('#of-customer').onchange = loadOrders;
    $('#of-status').onchange = loadOrders;
    $('#customer-form').onsubmit = submitCustomer;
    $('#c-search').oninput = () => loadCustomers();
    $('#service-form').onsubmit = submitService;
    $('#package-form').onsubmit = submitPackage;
    $('#inv-branch').onchange = loadInventoryPage;

    $('#sim-pay-fail').onclick = () => run(() => api('POST', '/api/payments/simulate/fail-next'), 'Giao dịch online kế tiếp sẽ bị từ chối');
    $('#sim-sms-on').onclick = () => run(() => api('POST', '/api/notifications/simulate/sms-failing?value=true'), 'Nhà cung cấp SMS đang lỗi');
    $('#sim-sms-off').onclick = () => run(() => api('POST', '/api/notifications/simulate/sms-failing?value=false'), 'SMS hoạt động lại');

    // Hỗ trợ demo/chụp màn hình: ?as=letan&tab=orders&order=DH001 tự đăng nhập và mở đúng trang
    const params = new URLSearchParams(location.search);
    if (params.get('as')) {
        login(params.get('as'), '123456').then(() => {
            if (params.get('tab')) showTab(params.get('tab'));
            if (params.get('order')) setTimeout(() => showOrderDetail(params.get('order')), 300);
            if (params.get('map')) setTimeout(async () => drawRoute(await api('GET', `/api/deliveries/${params.get('map')}`)), 600);
        });
        return;
    }
    try {
        const saved = localStorage.getItem('laundryUser');
        if (saved) { state.user = JSON.parse(saved); startApp(); }
    } catch (e) { /* bỏ qua */ }
});
