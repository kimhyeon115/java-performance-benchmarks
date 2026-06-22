package com.hyeon.benchmark;

public class StringBenchmark {

    private static final int ITERATIONS = 50000; // 50,000 operations
    private static final String APPEND_STR = "abc";

    public static void main(String[] args) {
        System.out.println("=== Java String Appending Benchmark ===");
        System.out.println("Iterations: " + ITERATIONS);
        System.out.println("----------------------------------------");

        // Warm up JVM (to ensure HotSpot compiler compiles it first)
        warmUp();

        // Test 1: String concatenation (+)
        runStringConcatenationTest();

        // Test 2: StringBuilder
        runStringBuilderTest();
        
        System.out.println("========================================");
    }

    private static void warmUp() {
        // Simple loops to warm up JVM compilation
        String dummy = "";
        for (int i = 0; i < 1000; i++) {
            dummy += APPEND_STR;
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 1000; i++) {
            sb.append(APPEND_STR);
        }
    }

    private static void runStringConcatenationTest() {
        System.gc(); // Request GC
        try { Thread.sleep(100); } catch (InterruptedException e) {} // Wait for GC to stabilize
        
        long memoryBefore = Runtime.getRuntime().totalMemory() - Runtime.getRuntime().freeMemory();
        long startTime = System.nanoTime();

        String result = "";
        for (int i = 0; i < ITERATIONS; i++) {
            result += APPEND_STR;
        }

        long endTime = System.nanoTime();
        long memoryAfter = Runtime.getRuntime().totalMemory() - Runtime.getRuntime().freeMemory();
        
        double durationMs = (endTime - startTime) / 1_000_000.0;
        double memoryUsedMb = (memoryAfter - memoryBefore) / (1024.0 * 1024.0);

        System.out.printf("1. String (+) Appending:%n");
        System.out.printf("   - Execution Time: %.2f ms%n", durationMs);
        System.out.printf("   - Memory Diff (approx): %.2f MB%n", Math.max(0, memoryUsedMb));
        System.out.println();
    }

    private static void runStringBuilderTest() {
        System.gc(); // Request GC
        try { Thread.sleep(100); } catch (InterruptedException e) {}
        
        long memoryBefore = Runtime.getRuntime().totalMemory() - Runtime.getRuntime().freeMemory();
        long startTime = System.nanoTime();

        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < ITERATIONS; i++) {
            sb.append(APPEND_STR);
        }
        String result = sb.toString();

        long endTime = System.nanoTime();
        long memoryAfter = Runtime.getRuntime().totalMemory() - Runtime.getRuntime().freeMemory();
        
        double durationMs = (endTime - startTime) / 1_000_000.0;
        double memoryUsedMb = (memoryAfter - memoryBefore) / (1024.0 * 1024.0);

        System.out.printf("2. StringBuilder.append():%n");
        System.out.printf("   - Execution Time: %.2f ms%n", durationMs);
        System.out.printf("   - Memory Diff (approx): %.2f MB%n", Math.max(0, memoryUsedMb));
        System.out.println();
    }
}
