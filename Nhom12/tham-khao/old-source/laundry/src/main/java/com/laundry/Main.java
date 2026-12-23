package com.laundry;

import com.laundry.presentation.ConsoleView;
import com.laundry.presentation.DemoScenario;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

/** Điểm chạy chương trình demo. */
public final class Main {
    public static void main(String[] args) {
        PrintStream utf8 = new PrintStream(System.out, true, StandardCharsets.UTF_8);
        System.setOut(utf8);
        ConsoleView.setOut(utf8);
        Application app = Application.create();
        DemoData data = new DemoData(app);
        new DemoScenario(app, data).run();
    }
}
