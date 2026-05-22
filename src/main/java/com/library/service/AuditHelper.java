package com.library.service;

import com.library.annotation.Auditable;

import java.lang.reflect.Method;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Simple audit logger that reads the custom {@link Auditable} annotation at runtime.
 * In production you might persist logs to a database; here we print to console.
 */
public final class AuditHelper {

    private static final DateTimeFormatter FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private AuditHelper() {
    }

    /**
     * Logs an auditable action using reflection to read {@link Auditable#action()}.
     */
    public static void log(Method method, String details) {
        Auditable auditable = method.getAnnotation(Auditable.class);
        String action = auditable != null ? auditable.action() : "UNKNOWN";
        System.out.printf("[AUDIT %s] %s | %s%n",
                FORMATTER.format(LocalDateTime.now()), action, details);
    }
}
