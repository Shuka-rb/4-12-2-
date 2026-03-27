package org.example.management;

import org.example.utils.LoggerUtil;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class AdminAuth {
    private static final String ADMIN_PASSWORD_HASH = "8c6976e5b5410415bde908bd4dee15dfb167a9c873fc4bb8a81f6f2ab448a918";
    private static int failedAttempts = 0;
    private static final int MAX_ATTEMPTS = 3;
    private static LocalDateTime lastAttemptTime = null;
    private static boolean isLocked = false;
    private static final List<AuthLogEntry> authLog = new ArrayList<>();

    public static boolean authenticate(Scanner scanner) {
        if (isLocked) {
            System.out.println("⛔ Доступ заблокирован. Обратитесь к системному администратору.");
            LoggerUtil.logError("АУТЕНТИФИКАЦИЯ", "Попытка входа при заблокированном доступе");
            return false;
        }

        if (failedAttempts >= MAX_ATTEMPTS) {
            isLocked = true;
            System.out.println("⛔ Превышено количество попыток. Доступ заблокирован.");
            LoggerUtil.logError("АУТЕНТИФИКАЦИЯ", "Блокировка после " + MAX_ATTEMPTS + " попыток");
            logAuthAttempt(false, "Блокировка");
            return false;
        }

        System.out.print("Введите пароль администратора: ");
        String password = scanner.nextLine();

        if (failedAttempts > 0) {
            System.out.println("⚠️ Предупреждение: это попытка #" + (failedAttempts + 1));
        }

        String hashedPassword = hashPassword(password);

        if (ADMIN_PASSWORD_HASH.equals(hashedPassword)) {
            failedAttempts = 0;
            isLocked = false;
            System.out.println("✓ Доступ разрешён");
            LoggerUtil.log("АУТЕНТИФИКАЦИЯ", "Успешный вход администратора");
            logAuthAttempt(true, "Успех");
            return true;
        } else {
            failedAttempts++;
            int remaining = MAX_ATTEMPTS - failedAttempts;
            System.out.println("✗ Неверный пароль. Осталось попыток: " + remaining);
            LoggerUtil.logError("АУТЕНТИФИКАЦИЯ", "Неудачная попытка входа (осталось: " + remaining + ")");
            logAuthAttempt(false, "Неверный пароль");

            if (remaining == 0) {
                isLocked = true;
                System.out.println("⛔ ДОСТУП ЗАБЛОКИРОВАН!");
            }
            return false;
        }
    }

    public static void resetLockout() {
        isLocked = false;
        failedAttempts = 0;
        LoggerUtil.log("АУТЕНТИФИКАЦИЯ", "Блокировка сброшена администратором");
    }

    public static boolean isLocked() {
        return isLocked;
    }

    public static int getFailedAttempts() {
        return failedAttempts;
    }

    public static List<AuthLogEntry> getAuthLog() {
        return new ArrayList<>(authLog);
    }

    public static void clearAuthLog() {
        authLog.clear();
    }

    private static void logAuthAttempt(boolean success, String reason) {
        authLog.add(new AuthLogEntry(success, reason, LocalDateTime.now()));
    }

    private static String hashPassword(String password) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(password.getBytes(StandardCharsets.UTF_8));
            StringBuilder hexString = new StringBuilder(2 * hash.length);
            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) hexString.append('0');
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("Ошибка хеширования пароля", e);
        }
    }

    public static class AuthLogEntry {
        private final boolean success;
        private final String reason;
        private final LocalDateTime timestamp;

        public AuthLogEntry(boolean success, String reason, LocalDateTime timestamp) {
            this.success = success;
            this.reason = reason;
            this.timestamp = timestamp;
        }

        public boolean isSuccess() {
            return success;
        }

        public String getReason() {
            return reason;
        }

        public LocalDateTime getTimestamp() {
            return timestamp;
        }

        @Override
        public String toString() {
            String status = success ? "✓" : "✗";
            return String.format("%s %s | %s", timestamp, status, reason);
        }
    }
}
