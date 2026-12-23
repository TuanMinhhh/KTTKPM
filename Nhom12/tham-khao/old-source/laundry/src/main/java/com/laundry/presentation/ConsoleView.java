package com.laundry.presentation;

import java.io.PrintStream;

/** Hiển thị kết quả ra màn hình console (thay cho giao diện web ở bản demo). */
public final class ConsoleView {
    private static PrintStream out = System.out;

    private ConsoleView() {}

    public static void setOut(PrintStream stream) { out = stream; }

    public static void title(String text) {
        out.println();
        out.println("=".repeat(78));
        out.println(text);
        out.println("=".repeat(78));
    }

    public static void step(String text) { out.println(); out.println(">> " + text); }
    public static void line(String text) { out.println("   " + text); }
    public static void ok(String text) { out.println("   [OK] " + text); }
    public static void denied(String text) { out.println("   [TỪ CHỐI] " + text); }
}
