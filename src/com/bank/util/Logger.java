package com.bank.util;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Custom console logger with support for ANSI color codes.
 * Enhances the readability and UI/UX of a CLI backend application.
 */
public class Logger {
    private static final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    // ANSI Escape Codes for CLI Colors
    private static final String RESET = "\u001B[0m";
    private static final String GREEN = "\u001B[32m";
    private static final String YELLOW = "\u001B[33m";
    private static final String RED = "\u001B[31m";
    private static final String CYAN = "\u001B[36m";

    public static void info(String message) {
        log(GREEN, "INFO", message);
    }

    public static void warn(String message) {
        log(YELLOW, "WARN", message);
    }

    public static void error(String message) {
        log(RED, "ERROR", message);
    }

    public static void debug(String message) {
        log(CYAN, "DEBUG", message);
    }

    private static void log(String color, String level, String message) {
        String timestamp = LocalDateTime.now().format(formatter);
        System.out.printf("%s[%s] [%s] %s%s%n", color, timestamp, level, message, RESET);
    }
}
