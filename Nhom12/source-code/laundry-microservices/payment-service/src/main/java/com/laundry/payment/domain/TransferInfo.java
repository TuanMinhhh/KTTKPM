package com.laundry.payment.domain;

/**
 * Thông tin chuyển khoản cho một đơn: hiển thị kèm mã QR để khách quét.
 * Nội dung chuyển khoản gắn với mã đơn, nhờ đó khi đối soát ngân hàng biết tiền thuộc đơn nào.
 * Tài khoản nhận là tài khoản giả lập, mã QR chỉ chứa văn bản không dấu (không theo chuẩn VietQR) nên không chuyển được tiền thật.
 */
public record TransferInfo(String bankName, String accountNo, String accountName, long amount, String content, String qrData) {

    public static final String BANK_NAME = "Ngân hàng giả lập";
    public static final String ACCOUNT_NO = "0000123456789";
    public static final String ACCOUNT_NAME = "CHUỖI GIẶT ỦI DEMO";

    /** Nội dung chuyển khoản của một đơn, ví dụ "GIATUI DH001". */
    public static String contentFor(String orderId) {
        return "GIATUI " + orderId;
    }

    public static TransferInfo of(String orderId, long amount) {
        String content = contentFor(orderId);
        String qr = "DEMO-CHUYEN-KHOAN|NH:NGAN HANG GIA LAP|STK:" + ACCOUNT_NO + "|TEN:CHUOI GIAT UI DEMO"
            + "|SOTIEN:" + amount + "|ND:" + content;
        return new TransferInfo(BANK_NAME, ACCOUNT_NO, ACCOUNT_NAME, amount, content, qr);
    }
}
