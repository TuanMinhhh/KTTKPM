/*
 * Giao diện web của hệ thống giặt ủi.
 * Mọi lời gọi đều đi tới API Gateway (cùng địa chỉ trang web, đường dẫn /api/...).
 * Sau khi đăng nhập, mỗi yêu cầu gửi kèm header X-User-Id / X-User-Role / X-User-Branch
 * để từng service tự kiểm tra quyền theo ma trận phân quyền.
 */
'use strict';

const state = { user: null, services: [], customers: [], branches: [], staff: [], stock: [], processing: [], orderById: {}, selectedProcessing: null, map: null, mapLayer: null };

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
const METHOD_LABEL = { CASH: 'Tiền mặt', BANK_TRANSFER: 'Chuyển khoản' };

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
const canViewPayments = () => can('RECEPTION', 'ADMIN');               // M06: ○ hoặc ● theo Bảng 2.5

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
    const cls = { COMPLETED: 'ok', READY: 'ok', DELIVERED: 'ok', DELIVERING: 'warn', PAID: 'ok', FAILED: 'err', PENDING: 'warn', UNPAID: 'warn' }[status] || '';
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
    state.stock = [];
    resetProcessingDetail();
    $('#order-detail').className = 'muted';
    $('#order-detail').innerHTML = 'Chọn một đơn trong danh sách bên dưới.';
    $('#customer-history').innerHTML = '';
    resetInventoryPage();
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
    // Chỉ NV tiếp nhận được tạo đơn (M03 ●); vai trò khác chỉ thấy danh sách và chi tiết đơn
    $('#order-create-card').hidden = !can('RECEPTION');
    $('#orders-top').classList.toggle('single', !can('RECEPTION'));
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
    const [services, customers, branches, staff] = await Promise.all([
        api('GET', '/api/catalog/services').catch(() => []),
        canViewCustomers() ? api('GET', '/api/customers').catch(() => []) : Promise.resolve([]),
        api('GET', '/api/branches').catch(() => []),
        api('GET', '/api/staff').catch(() => [])
    ]);
    state.services = services;
    state.customers = customers;
    state.branches = branches;
    state.staff = staff;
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
        deliveryAddress: $('#o-address').value, note: $('#o-note').value, lines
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
    const showPay = canViewPayments();
    const [orders, paid, procs] = await Promise.all([
        run(() => api('GET', '/api/orders' + (q.toString() ? '?' + q : ''))).then((x) => x || []),
        showPay ? loadPaidPayments() : Promise.resolve(null),
        api('GET', '/api/processing').catch(() => null)   // trạng thái xử lý (processing-service); null nếu service tắt
    ]);
    const procOf = new Map((procs || []).map((p) => [p.orderId, p]));
    const headers = ['Mã đơn', 'Khách hàng', 'Chi nhánh', 'Hình thức', 'Trạng thái đơn', { label: 'Tổng tiền', num: true }];
    if (showPay) headers.push('Thanh toán', 'Hình thức thanh toán');
    headers.push('Tạo lúc');
    table($('#orders-table'), headers,
        orders.slice().reverse().map((o) => `<tr class="clickable" data-order="${esc(o.id)}">
            <td>${esc(o.id)}</td><td>${esc(customerName(o.customerId))}</td><td>${esc(o.branchId)}</td>
            <td>${o.method === 'HOME_DELIVERY' ? 'Giao tận nhà' : 'Khách tự lấy'}</td>
            <td>${procOf.has(o.id) ? statusBadge(procOf.get(o.id).status, procOf.get(o.id).statusLabel) : '<span class="muted">Không rõ</span>'}</td>
            <td class="num">${money(o.total)}</td>
            ${showPay ? paymentCells(paid, o.id) : ''}
            <td>${time(o.createdAt)}</td></tr>`));
    document.querySelectorAll('#orders-table tr[data-order]').forEach((tr) => { tr.onclick = () => showOrderDetail(tr.dataset.order); });
}

// Các giao dịch đã thanh toán thành công, theo mã đơn (payment-service). null nếu payment-service không trả lời.
async function loadPaidPayments() {
    try {
        const list = await api('GET', '/api/payments');
        return new Map(list.filter((p) => p.status === 'PAID').map((p) => [p.orderId, p]));
    } catch (e) {
        return null;
    }
}

function paymentCells(paid, orderId) {
    if (!paid) return '<td class="muted">Không rõ</td><td class="muted">–</td>';
    const p = paid.get(orderId);
    return p ? `<td>${statusBadge('PAID', 'Đã thanh toán')}</td><td>${esc(METHOD_LABEL[p.method] || p.method)}</td>`
        : `<td>${statusBadge('UNPAID', 'Chưa thanh toán')}</td><td class="muted">–</td>`;
}

async function showOrderDetail(orderId) {
    const [s, paidMap] = await Promise.all([
        run(() => api('GET', `/api/orders/${orderId}/summary`)),
        canViewPayments() ? loadPaidPayments() : Promise.resolve(null)
    ]);
    if (!s) return;
    const paid = s.paymentCode === 'PAID';
    const payment = paid && paidMap ? paidMap.get(orderId) : null;
    $('#order-detail').classList.remove('muted');
    $('#order-detail').innerHTML = `
        <div class="detail-grid">
            <span class="muted">Mã đơn</span><b>${esc(s.orderId)}</b>
            <span class="muted">Khách hàng</span><span>${esc(s.customerName)} – ${esc(s.customerPhone)}</span>
            <span class="muted">Chi nhánh</span><span>${esc(s.branchName)}</span>
            <span class="muted">Hình thức</span><span>${esc(s.method)}</span>
            <span class="muted">Trạng thái xử lý</span><span>${esc(s.processingStatus)}</span>
            <span class="muted">Thanh toán</span><span>${esc(s.paymentStatus)}${s.paidAmount ? ' (' + money(s.paidAmount) + ')' : ''}</span>
            ${payment ? `<span class="muted">Hình thức thanh toán</span><span>${esc(METHOD_LABEL[payment.method] || payment.method)}${payment.reference ? ' – mã ' + esc(payment.reference) : ''}</span>` : ''}
        </div>
        <table><tr><th>Dịch vụ</th><th class="num">SL</th><th class="num">Đơn giá lúc tạo đơn</th><th class="num">Thành tiền</th></tr>
        ${s.lines.map((l) => `<tr><td>${esc(l.serviceName)}</td><td class="num">${l.quantity} ${l.unit === 'KG' ? 'kg' : 'món'}</td>
            <td class="num">${money(l.unitPrice)}</td><td class="num">${money(l.amount)}</td></tr>`).join('')}
        <tr><th colspan="3">Tổng</th><th class="num">${money(s.total)}</th></tr></table>
        ${can('RECEPTION') && !paid && s.paymentCode !== 'UNKNOWN' ? `<h3>Thu tiền</h3><div class="actions">
            <button data-pay="CASH">Tiền mặt</button>
            <button data-transfer>Chuyển khoản (mã QR)</button></div>
            <div id="transfer-box"></div>` : ''}`;
    const afterPay = (p) => {
        if (!p) return;
        if (p.status === 'PAID') {
            toast(`Thanh toán thành công (${p.reference})`);
            showOrderDetail(orderId);
            loadOrders();
        } else {
            toast(p.message || 'Chưa xác nhận được thanh toán', true);
        }
    };
    const cashBtn = $('#order-detail [data-pay="CASH"]');
    if (cashBtn) cashBtn.onclick = async () => afterPay(await run(() => api('POST', `/api/orders/${orderId}/payments`, { method: 'CASH' })));
    const transferBtn = $('#order-detail [data-transfer]');
    if (transferBtn) transferBtn.onclick = () => showTransferQr(orderId, afterPay);
}

/** Chuyển khoản: hiện mã QR (số tiền + nội dung lấy từ đơn), khách quét và chuyển, nhân viên bấm xác nhận để hỏi ngân hàng. */
async function showTransferQr(orderId, afterPay) {
    const t = await run(() => api('GET', `/api/orders/${orderId}/transfer-qr`));
    if (!t) return;
    const qr = qrcode(0, 'M');
    qr.addData(t.qrData);
    qr.make();
    $('#transfer-box').innerHTML = `
        <div class="qr-box">
            <img alt="Mã QR chuyển khoản" src="${qr.createDataURL(6, 2)}">
            <div>
                <div class="detail-grid">
                    <span class="muted">Ngân hàng</span><span>${esc(t.bankName)}</span>
                    <span class="muted">Số tài khoản</span><b>${esc(t.accountNo)}</b>
                    <span class="muted">Chủ tài khoản</span><span>${esc(t.accountName)}</span>
                    <span class="muted">Số tiền</span><b>${money(t.amount)}</b>
                    <span class="muted">Nội dung</span><b>${esc(t.content)}</b>
                </div>
                <div class="actions">
                    <button data-confirm>Xác nhận đã nhận tiền</button>
                    <button data-sim>Giả lập: khách đã chuyển khoản</button>
                </div>
                <p class="muted small">Mã QR và ngân hàng đều là giả lập để demo, không chuyển được tiền thật.
                    "Xác nhận" sẽ hỏi ngân hàng xem đã nhận đủ tiền với nội dung trên chưa.</p>
            </div>
        </div>`;
    $('#transfer-box [data-sim]').onclick = () => run(() => api('POST', '/api/payments/simulate/bank-transfer',
        { amount: t.amount, content: t.content }), 'Khách đã chuyển khoản (ngân hàng giả lập đã nhận tiền)');
    $('#transfer-box [data-confirm]').onclick = async () =>
        afterPay(await run(() => api('POST', `/api/orders/${orderId}/payments`, { method: 'BANK_TRANSFER' })));
}

// ---------- Xử lý đơn ----------
const UNIT_LABEL = { KG: 'kg', ITEM: 'cái' };
const TYPE_LABEL = { WASH: 'Giặt', DRY: 'Sấy', IRON: 'Ủi', DRY_CLEAN: 'Giặt khô' };
// Các trạng thái xử lý (dùng cho bộ lọc). Các bước của từng đơn và ai được chuyển bước do processing-service (mẫu State) trả về.
const STATUS_LIST = [['RECEIVED', 'Đã tiếp nhận'], ['WASHING', 'Đang giặt'], ['IRONING', 'Đang ủi/hoàn thiện'],
    ['READY', 'Sẵn sàng giao'], ['DELIVERING', 'Đang giao'], ['COMPLETED', 'Hoàn tất']];
/** Người đang đăng nhập có được chuyển đơn sang bước kế tiếp không (bước giao tận nhà: phải đúng NV được phân công). */
const myTurn = (p) => !!p.nextRole && state.user.role === p.nextRole && (p.nextRole !== 'COURIER' || p.courierId === state.user.id);
const PROCESSING_HINT = 'Chọn một đơn trong danh sách để xem thông tin và chuyển trạng thái.';
const qtyText = (q, unit) => `${Number(q).toLocaleString('vi-VN')} ${UNIT_LABEL[unit] || esc(unit)}`;

/** Tổng số lượng các dòng thuộc loại dịch vụ `types`, gộp theo đơn vị: "5 kg", "5 kg + 2 cái" hoặc "–". */
function sumByType(order, types) {
    if (!order) return '<span class="muted">?</span>';
    const byUnit = {};
    order.lines.filter((l) => (l.types || []).some((t) => types.includes(t)))
        .forEach((l) => { byUnit[l.unit] = (byUnit[l.unit] || 0) + l.quantity; });
    const parts = Object.entries(byUnit).map(([u, q]) => qtyText(q, u));
    return parts.length ? parts.join(' + ') : '<span class="muted">–</span>';
}

async function loadProcessing() {
    await loadReference();
    const [list, orders] = await Promise.all([
        run(() => api('GET', '/api/processing')),
        api('GET', '/api/orders').catch(() => [])
    ]);
    state.processing = (list || []).slice().reverse();
    state.orderById = Object.fromEntries((orders || []).map((o) => [o.id, o]));
    // NV xử lý không được xem danh sách khách hàng (M02) nhưng được xem tóm tắt đơn, trong đó có tên khách
    const names = {};
    if (!canViewCustomers()) {
        await Promise.all(state.processing.map(async (p) => {
            const s = await api('GET', `/api/orders/${encodeURIComponent(p.orderId)}/summary`).catch(() => null);
            if (s) names[p.orderId] = s.customerName;
        }));
    }
    renderProcessingFilter();
    const filter = $('#pf-status').value;
    const shown = state.processing.filter(PROCESSING_FILTERS()[filter] || ((p) => p.status === filter));
    table($('#processing-table'), ['Mã đơn', 'Khách hàng', 'Giặt', 'Ủi', 'Trạng thái', 'Cập nhật'],
        shown.map((p) => {
            const order = state.orderById[p.orderId];
            const last = p.history[p.history.length - 1];
            return `<tr class="clickable${p.orderId === state.selectedProcessing ? ' selected' : ''}" data-proc="${esc(p.orderId)}">
                <td>${esc(p.orderId)}</td><td>${esc(names[p.orderId] || customerName(p.customerId))}</td>
                <td>${sumByType(order, ['WASH', 'DRY_CLEAN'])}</td><td>${sumByType(order, ['IRON'])}</td>
                <td>${statusBadge(p.status, p.statusLabel)}</td><td class="small">${last ? time(last.time) : ''}</td></tr>`;
        }));
    document.querySelectorAll('#processing-table tr[data-proc]').forEach((tr) => { tr.onclick = () => showProcessing(tr.dataset.proc); });
    if (state.processing.some((p) => p.orderId === state.selectedProcessing)) showProcessing(state.selectedProcessing);
    else resetProcessingDetail();
}

/** Bộ lọc trạng thái kèm số đơn của từng lựa chọn; mặc định "Chưa hoàn tất" để đơn xong không chiếm chỗ. */
const PROCESSING_FILTERS = () => ({ OPEN: (p) => p.status !== 'COMPLETED', MINE: myTurn, ALL: () => true });

function renderProcessingFilter() {
    const sel = $('#pf-status');
    const keep = sel.value || 'OPEN';
    const f = PROCESSING_FILTERS();
    const count = (pred) => state.processing.filter(pred).length;
    const options = [['OPEN', 'Chưa hoàn tất', f.OPEN], ['MINE', 'Đến lượt tôi', f.MINE], ['ALL', 'Tất cả', f.ALL],
        ...STATUS_LIST.map(([code, label]) => [code, label, (p) => p.status === code])];
    sel.innerHTML = options.map(([v, label, pred]) => `<option value="${v}">${esc(label)} (${count(pred)})</option>`).join('');
    sel.value = keep;
}

async function showProcessing(orderId) {
    state.selectedProcessing = orderId;
    document.querySelectorAll('#processing-table tr[data-proc]').forEach((tr) => tr.classList.toggle('selected', tr.dataset.proc === orderId));
    const [p, s] = await Promise.all([
        run(() => api('GET', `/api/processing/${encodeURIComponent(orderId)}`)),
        api('GET', `/api/orders/${encodeURIComponent(orderId)}/summary`).catch(() => null)
    ]);
    if (!p || state.selectedProcessing !== orderId) return;
    const order = state.orderById[orderId];
    const lines = (s && s.lines) || (order && order.lines) || [];

    const current = p.steps.findIndex((st) => st.code === p.status);
    let action;
    if (!p.nextStatus) action = '<p class="muted small">Đơn đã hoàn tất.</p>';
    else if (myTurn(p)) action = `<button class="primary" id="proc-next">Chuyển sang: ${esc(p.nextStatusLabel)}</button>`;
    else {
        let why = `Bước tiếp theo (${esc(p.nextStatusLabel)}) do ${esc(p.nextRoleLabel)} thực hiện`;
        if (p.nextRole === 'COURIER') why += p.courierId ? ` – đã phân công cho ${creator(p.courierId)}` : ' – chưa phân công nhân viên giao (tab Giao nhận)';
        action = `<p class="muted small">${why}.</p>`;
    }

    const box = $('#processing-detail');
    box.classList.remove('muted');
    box.innerHTML = `
        <div class="detail-grid">
            <span class="muted">Mã đơn</span><b>${esc(p.orderId)}</b>
            <span class="muted">Khách hàng</span><span>${s ? `${esc(s.customerName)} – ${esc(s.customerPhone)}` : esc(customerName(p.customerId))}</span>
            <span class="muted">Chi nhánh</span><span>${esc(s ? s.branchName : p.branchId)}</span>
            ${s ? `<span class="muted">Hình thức nhận đồ</span><span>${esc(s.method)}</span>` : ''}
            ${order && order.deliveryAddress ? `<span class="muted">Địa chỉ giao</span><span>${esc(order.deliveryAddress)}</span>` : ''}
            ${p.homeDelivery ? `<span class="muted">NV giao nhận</span><span>${p.courierId ? creator(p.courierId) : '<span class="muted">Chưa phân công</span>'}</span>` : ''}
            ${order ? `<span class="muted">Nhận đơn lúc</span><span>${time(order.createdAt)}</span>` : ''}
            ${order && order.note ? `<span class="muted">Ghi chú</span><span>${esc(order.note)}</span>` : ''}
        </div>
        <h3>Dịch vụ</h3>
        <table id="proc-lines"></table>
        <h3>Trạng thái</h3>
        <ol class="steps">${p.steps.map((st, i) =>
            `<li class="${i < current ? 'done' : i === current ? 'current' : ''}">${esc(st.label)}</li>`).join('')}</ol>
        ${action}
        <h3>Lịch sử xử lý</h3>
        <table id="proc-history"></table>`;
    table($('#proc-lines'), ['Dịch vụ', 'Loại', { label: 'Số lượng', num: true }],
        lines.map((l) => `<tr><td>${esc(l.serviceName)}</td><td>${(l.types || []).map((t) => TYPE_LABEL[t] || esc(t)).join(', ')}</td>
            <td class="num">${qtyText(l.quantity, l.unit)}</td></tr>`));
    table($('#proc-history'), ['Thời gian', 'Trạng thái', 'Người thực hiện'],
        p.history.map((h) => `<tr><td>${time(h.time)}</td><td>${statusBadge(h.to, h.toLabel)}</td><td>${creator(h.by)}</td></tr>`));

    const btn = $('#proc-next');
    if (btn) btn.onclick = async () => {
        btn.disabled = true;
        const r = await run(() => api('PUT', `/api/processing/${encodeURIComponent(orderId)}/next`));
        if (r) toast(`Đơn ${r.orderId}: ${r.statusLabel}`);
        loadProcessing();
    };
}

function resetProcessingDetail() {
    state.selectedProcessing = null;
    $('#processing-detail').className = 'muted';
    $('#processing-detail').innerHTML = PROCESSING_HINT;
}

// ---------- Giao nhận ----------
async function loadDeliveries() {
    state.staff = await api('GET', '/api/staff').catch(() => []);
    const couriers = state.staff.filter((e) => e.role === 'COURIER');
    const [list, procs] = await Promise.all([
        run(() => api('GET', '/api/deliveries')),
        api('GET', '/api/processing').catch(() => [])
    ]);
    const procById = Object.fromEntries((procs || []).map((p) => [p.orderId, p]));
    table($('#deliveries-table'), ['Mã đơn', 'Địa chỉ giao', 'Nhân viên', 'Tiến độ đơn', 'Giao hàng', ''],
        (list || []).slice().reverse().map((d) => {
            const p = procById[d.orderId];
            let action = '';
            if (can('RECEPTION', 'ADMIN') && (d.status === 'PENDING' || d.status === 'ASSIGNED')) {
                action = `<select data-assign="${esc(d.orderId)}"><option value="">${d.courierId ? 'Đổi người giao...' : 'Phân công...'}</option>${couriers.map((c) =>
                    `<option value="${esc(c.id)}" ${c.id === d.courierId ? 'selected' : ''}>${esc(c.name)}</option>`).join('')}</select>`;
            }
            // NV giao được phân công: "Bắt đầu giao" (Sẵn sàng giao → Đang giao), "Đã giao xong" (Đang giao → Hoàn tất)
            if (p && myTurn(p) && p.nextRole === 'COURIER') {
                action = `<button class="primary" data-deliver-step="${esc(d.orderId)}">${p.nextStatus === 'DELIVERING' ? 'Bắt đầu giao' : 'Đã giao xong'}</button>`;
            }
            const map = d.track.length ? ` <button class="link" data-map="${esc(d.orderId)}">Bản đồ</button>` : '';
            return `<tr><td>${esc(d.orderId)}</td><td class="small">${esc(d.address)}</td>
                <td>${d.courierId ? creator(d.courierId) : '—'}</td>
                <td>${p ? statusBadge(p.status, p.statusLabel) : ''}</td><td>${statusBadge(d.status, d.statusLabel)}</td><td>${action}${map}</td></tr>`;
        }));
    document.querySelectorAll('[data-assign]').forEach((s) => {
        s.onchange = async () => {
            if (!s.value) return;
            await run(() => api('PUT', `/api/deliveries/${s.dataset.assign}/assign`, { courierId: s.value }), 'Đã phân công');
            loadDeliveries();
        };
    });
    document.querySelectorAll('[data-deliver-step]').forEach((b) => {
        b.onclick = async () => {
            b.disabled = true;
            const id = b.dataset.deliverStep;
            const r = await run(() => api('PUT', `/api/processing/${encodeURIComponent(id)}/next`));
            if (r) {
                toast(`Đơn ${r.orderId}: ${r.statusLabel}`);
                const d = await api('GET', `/api/deliveries/${encodeURIComponent(id)}`).catch(() => null);
                if (d && d.track.length) drawRoute(d);
            }
            loadDeliveries();
        };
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
            await run(() => api('PUT', `/api/catalog/services/${b.dataset.price}/price`, { unitPrice: price }), 'Đã đổi giá – đơn cũ vẫn giữ giá cũ');
            loadCatalog();
        };
    });
    document.querySelectorAll('[data-copy]').forEach((b) => {
        b.onclick = async () => {
            const name = prompt('Tên gói mới:', 'Bản sao gói ' + b.dataset.copy);
            if (!name) return;
            const d = parseIntVN(prompt('Mức giảm giá (%):', '15'));
            if (Number.isNaN(d)) { toast('Mức giảm phải là số nguyên', true); return; }
            await run(() => api('POST', `/api/catalog/packages/${b.dataset.copy}/copy`, { name, discountPercent: d }), 'Đã nhân bản gói');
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
    if (await run(() => api('POST', '/api/catalog/packages', body), 'Đã tạo gói')) { ev.target.reset(); loadCatalog(); }
}

// ---------- Kho: tồn kho + phiếu nhập/xuất kho ----------
const VOUCHER_LABEL = { IN: 'Phiếu nhập', OUT: 'Phiếu xuất' };
const invBranch = () => $('#inv-branch').value;
const stockOf = (materialId) => state.stock.find((s) => s.materialId === materialId);
const materialLabel = (materialId) => { const s = stockOf(materialId); return s ? s.materialName : materialId; };
const voucherBadge = (type) => `<span class="badge ${type === 'IN' ? 'ok' : 'warn'}">${VOUCHER_LABEL[type] || esc(type)}</span>`;
const signed = (v, l) => `${v.type === 'IN' ? '+' : '−'}${l.quantity}`;
const staffName = (id) => (state.staff.find((e) => e.id === id) || (state.user && state.user.id === id ? state.user : {})).name;
const creator = (id) => { if (id === 'SYSTEM') return 'Hệ thống'; const n = staffName(id); return n ? `${esc(n)} (${esc(id)})` : esc(id); };

async function loadInventoryPage() {
    if (!state.branches.length) state.branches = await api('GET', '/api/branches').catch(() => []);
    const sel = $('#inv-branch');
    if (!sel.options.length) {
        sel.innerHTML = state.branches.map((b) => `<option value="${esc(b.id)}">${esc(b.name)}</option>`).join('');
        if (state.user.branchId) sel.value = state.user.branchId;
    }
    state.stock = await run(() => api('GET', `/api/inventory/${invBranch()}`)) || [];
    table($('#inventory-table'), ['Mã', 'Vật tư', { label: 'Số lượng', num: true }, 'Đơn vị', { label: 'Ngưỡng', num: true }, 'Cảnh báo', ''],
        state.stock.map((s) => `<tr><td>${esc(s.materialId)}</td><td>${esc(s.materialName)}</td><td class="num">${s.quantity}</td><td>${esc(s.unit)}</td><td class="num">${s.threshold}</td>
            <td>${s.low ? '<span class="badge err">Sắp hết</span>' : '<span class="badge ok">Đủ</span>'}</td>
            <td><button class="link" data-stock-history="${esc(s.materialId)}">Lịch sử</button></td></tr>`));
    document.querySelectorAll('[data-stock-history]').forEach((b) => {
        b.onclick = () => { $('#vf-material').value = b.dataset.stockHistory; loadVouchers(); $('#voucher-table').scrollIntoView({ behavior: 'smooth' }); };
    });

    const mf = $('#vf-material');
    const keep = mf.value;
    mf.innerHTML = '<option value="">Tất cả</option>' +
        state.stock.map((s) => `<option value="${esc(s.materialId)}">${esc(s.materialName)}</option>`).join('');
    mf.value = state.stock.some((s) => s.materialId === keep) ? keep : '';

    // Dựng lại các dòng của form lập phiếu theo danh mục vật tư mới nhất, giữ nguyên lựa chọn đang có
    const picked = [...document.querySelectorAll('#v-lines .line-row')].map((r) => [r.querySelector('.v-material').value, r.querySelector('.v-qty').value]);
    $('#v-lines').innerHTML = '';
    if (picked.length) picked.forEach(([id, q]) => addVoucherLine(id, q)); else addVoucherLine();
    loadVouchers();
}

function addVoucherLine(materialId, qty) {
    const row = document.createElement('div');
    row.className = 'line-row';
    row.innerHTML = `<select class="v-material">${state.stock.map((s) =>
        `<option value="${esc(s.materialId)}">${esc(s.materialName)}</option>`).join('')}</select>
        <input class="v-qty" type="number" min="1" step="1" value="${esc(qty || 1)}">
        <button type="button" class="l-del" title="Xóa">×</button>`;
    if (materialId && stockOf(materialId)) row.querySelector('.v-material').value = materialId;
    row.querySelector('.l-del').onclick = () => row.remove();
    $('#v-lines').appendChild(row);
}

async function submitVoucher(ev) {
    ev.preventDefault();
    const lines = [...document.querySelectorAll('#v-lines .line-row')].map((r) => ({
        materialId: r.querySelector('.v-material').value, quantity: parseIntVN(r.querySelector('.v-qty').value)
    }));
    if (!lines.length) { toast('Phiếu phải có ít nhất một vật tư', true); return; }
    if (lines.some((l) => !Number.isInteger(l.quantity) || l.quantity <= 0)) { toast('Số lượng phải là số nguyên dương', true); return; }
    const type = $('#v-type').value;
    const v = await run(() => api('POST', `/api/inventory/${invBranch()}/vouchers`, { type, note: $('#v-note').value, lines }));
    if (!v) return;
    toast(`Đã lập ${VOUCHER_LABEL[type].toLowerCase()} ${v.id}`);
    $('#v-note').value = '';
    $('#v-lines').innerHTML = '';
    await loadInventoryPage();
    showVoucher(v.id);
}

async function loadVouchers() {
    const q = new URLSearchParams();
    if ($('#vf-type').value) q.set('type', $('#vf-type').value);
    if ($('#vf-material').value) q.set('materialId', $('#vf-material').value);
    const list = await run(() => api('GET', `/api/inventory/${invBranch()}/vouchers?${q}`)) || [];
    table($('#voucher-table'), ['Mã phiếu', 'Loại', 'Thời gian', 'Người lập', 'Lý do', 'Vật tư', ''],
        list.map((v) => `<tr><td>${esc(v.id)}</td><td>${voucherBadge(v.type)}</td><td>${time(v.createdAt)}</td><td>${creator(v.createdBy)}</td>
            <td>${v.note ? esc(v.note) : '<span class="muted">–</span>'}</td>
            <td>${v.lines.map((l) => `${esc(materialLabel(l.materialId))} ${signed(v, l)}`).join(', ')}</td>
            <td><button data-voucher="${esc(v.id)}">Xem</button></td></tr>`));
    document.querySelectorAll('[data-voucher]').forEach((b) => { b.onclick = () => showVoucher(b.dataset.voucher); });
}

async function showVoucher(id) {
    const v = await run(() => api('GET', `/api/inventory/${invBranch()}/vouchers/${encodeURIComponent(id)}`));
    if (!v) return;
    const box = $('#voucher-detail');
    box.classList.remove('muted');
    box.innerHTML = `<p><strong>${esc(v.id)}</strong> ${voucherBadge(v.type)}</p>
        <p>Thời gian: ${time(v.createdAt)}<br>Người lập: ${creator(v.createdBy)}<br>Lý do: ${v.note ? esc(v.note) : '<span class="muted">–</span>'}</p>
        <table id="voucher-lines"></table>`;
    table($('#voucher-lines'), ['Vật tư', { label: 'Số lượng', num: true }, { label: 'Tồn sau phiếu', num: true }],
        v.lines.map((l) => { const s = stockOf(l.materialId); const unit = s ? ' ' + esc(s.unit) : '';
            return `<tr><td>${esc(materialLabel(l.materialId))}</td><td class="num">${signed(v, l)}${unit}</td><td class="num">${l.balanceAfter}${unit}</td></tr>`; }));
}

function resetInventoryPage() {
    $('#inv-branch').innerHTML = '';
    $('#v-lines').innerHTML = '';
    $('#voucher-table').innerHTML = '';
    $('#voucher-detail').className = 'muted';
    $('#voucher-detail').innerHTML = 'Chọn một phiếu trong lịch sử bên dưới.';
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
    $('#o-method').onchange = () => { $('#o-addresses').hidden = $('#o-method').value !== 'HOME_DELIVERY'; };
    $('#of-customer').onchange = loadOrders;
    $('#of-status').onchange = loadOrders;
    $('#customer-form').onsubmit = submitCustomer;
    $('#c-search').oninput = () => loadCustomers();
    $('#service-form').onsubmit = submitService;
    $('#package-form').onsubmit = submitPackage;
    $('#pf-status').onchange = loadProcessing;
    $('#inv-branch').onchange = () => {
        const branch = invBranch();
        resetInventoryPage();
        $('#inv-branch').innerHTML = state.branches.map((b) => `<option value="${esc(b.id)}">${esc(b.name)}</option>`).join('');
        $('#inv-branch').value = branch;
        loadInventoryPage();
    };
    $('#voucher-form').onsubmit = submitVoucher;
    $('#v-add-line').onclick = () => addVoucherLine();
    $('#vf-type').onchange = loadVouchers;
    $('#vf-material').onchange = loadVouchers;

    $('#sim-sms-on').onclick = () => run(() => api('POST', '/api/notifications/simulate/sms-failing?value=true'), 'Nhà cung cấp SMS đang lỗi');
    $('#sim-sms-off').onclick = () => run(() => api('POST', '/api/notifications/simulate/sms-failing?value=false'), 'SMS hoạt động lại');

    // Hỗ trợ demo/chụp màn hình: ?as=letan&tab=orders&order=DH001 (hoặc ?as=xuly&tab=processing&proc=DH002) tự đăng nhập và mở đúng trang
    const params = new URLSearchParams(location.search);
    if (params.get('as')) {
        login(params.get('as'), '123456').then(() => {
            if (params.get('tab')) showTab(params.get('tab'));
            if (params.get('order')) setTimeout(() => showOrderDetail(params.get('order')), 300);
            if (params.get('proc')) setTimeout(() => showProcessing(params.get('proc')), 300);
            if (params.get('map')) setTimeout(async () => drawRoute(await api('GET', `/api/deliveries/${params.get('map')}`)), 600);
        });
        return;
    }
    try {
        const saved = localStorage.getItem('laundryUser');
        if (saved) { state.user = JSON.parse(saved); startApp(); }
    } catch (e) { /* bỏ qua */ }
});
