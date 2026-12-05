package com.training.attendance.task5;

public class Task5_StringBuilderBuffer {

    static final int THREADS = 8;
    static final int APPENDS = 200_000;

    public static void main(String[] args) throws Exception {
        String s = "attendance";
        String upper = s.toUpperCase();
        String joined = s.concat("-report");
        System.out.println("String is immutable");
        System.out.println("  s            : " + s);
        System.out.println("  s.toUpperCase: " + upper);
        System.out.println("  s.concat     : " + joined);
        System.out.println("  s unchanged  : " + s);
        System.out.println();

        var sb = new StringBuilder("attendance");
        var before = sb;
        sb.append("-report");
        System.out.println("StringBuilder is mutable");
        System.out.println("  same object  : " + (before == sb));
        System.out.println("  value        : " + sb);
        System.out.println();

        int expected = THREADS * APPENDS * 2;
        System.out.println("Thread-safety test: " + THREADS + " threads x " + APPENDS
                + " appends of \"ab\", expected length " + expected);

        var builder = new StringBuilder();
        int builderErrors = run(() -> builder.append("ab"));
        System.out.println("  StringBuilder length: " + builder.length()
                + (builder.length() == expected ? "" : "  (lost " + (expected - builder.length()) + ")")
                + ", errors: " + builderErrors);

        var buffer = new StringBuffer();
        int bufferErrors = run(() -> buffer.append("ab"));
        System.out.println("  StringBuffer  length: " + buffer.length()
                + (buffer.length() == expected ? "" : "  (lost " + (expected - buffer.length()) + ")")
                + ", errors: " + bufferErrors);
    }

    static int run(Runnable task) throws InterruptedException {
        int[] errors = new int[1];
        Thread[] threads = new Thread[THREADS];

        for (int t = 0; t < THREADS; t++) {
            threads[t] = new Thread(() -> {
                try {
                    for (int i = 0; i < APPENDS; i++) {
                        task.run();
                    }
                } catch (RuntimeException e) {
                    synchronized (errors) {
                        errors[0]++;
                    }
                }
            });
            threads[t].start();
        }
        for (Thread th : threads) {
            th.join();
        }
        return errors[0];
    }
}
