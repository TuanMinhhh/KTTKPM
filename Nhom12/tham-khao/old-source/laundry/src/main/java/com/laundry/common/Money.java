package com.laundry.common;

/** Định dạng tiền Việt Nam đồng: 161000 -> "161.000 đ". */
public final class Money {
    private Money() {}

    public static String format(long vnd) {
        return String.format("%,d", vnd).replace(',', '.') + " đ";
    }
}
