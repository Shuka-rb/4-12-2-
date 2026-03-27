package org.example.utils;

public class Validator {

    public static void validatePositive(int value, String fieldName) {
        if (value <= 0) {
            throw new IllegalArgumentException(fieldName + " должен быть положительным");
        }
    }

    public static void validatePositive(double value, String fieldName) {
        if (value <= 0) {
            throw new IllegalArgumentException(fieldName + " должен быть положительным");
        }
    }

    public static void validateNonNegative(int value, String fieldName) {
        if (value < 0) {
            throw new IllegalArgumentException(fieldName + " не может быть отрицательным");
        }
    }

    public static void validateNotEmpty(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(fieldName + " не может быть пустым");
        }
    }

    public static void validateAge(int age) {
        if (age < 14 || age > 100) {
            throw new IllegalArgumentException("Возраст должен быть от 14 до 100 лет");
        }
    }

    public static void validateAgeRange(int minAge, int maxAge) {
        if (minAge < 0 || maxAge < 0) {
            throw new IllegalArgumentException("Возраст не может быть отрицательным");
        }
        if (minAge > maxAge) {
            throw new IllegalArgumentException("Минимальный возраст не может быть больше максимального");
        }
    }

    public static void validateSalaryRange(double minSalary, double maxSalary) {
        if (minSalary < 0 || maxSalary < 0) {
            throw new IllegalArgumentException("Зарплата не может быть отрицательной");
        }
        if (minSalary > maxSalary) {
            throw new IllegalArgumentException("Минимальная зарплата не может быть больше максимальной");
        }
    }

    public static void validateExperienceRange(int minExp, int maxExp) {
        if (minExp < 0 || maxExp < 0) {
            throw new IllegalArgumentException("Стаж не может быть отрицательным");
        }
        if (minExp > maxExp) {
            throw new IllegalArgumentException("Минимальный стаж не может быть больше максимального");
        }
    }

    public static int parseInt(String input, String fieldName) {
        try {
            return Integer.parseInt(input);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(fieldName + " должен быть числом");
        }
    }

    public static int parseIntOrDefault(String input, int defaultValue, String fieldName) {
        try {
            return Integer.parseInt(input);
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }

    public static double parseDouble(String input, String fieldName) {
        try {
            return Double.parseDouble(input);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(fieldName + " должен быть числом");
        }
    }

    public static double parseDoubleOrDefault(String input, double defaultValue, String fieldName) {
        try {
            return Double.parseDouble(input);
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }

    public static boolean isValidEmail(String email) {
        if (email == null || email.isEmpty()) {
            return true;
        }
        return email.matches("^[A-Za-z0-9+_.-]+@(.+)$");
    }

    public static boolean isValidPhone(String phone) {
        if (phone == null || phone.isEmpty()) {
            return true;
        }
        return phone.matches("^[+]?[0-9\\s()-]{10,20}$");
    }

    public static void validatePercentage(double value, String fieldName) {
        if (value < 0 || value > 100) {
            throw new IllegalArgumentException(fieldName + " должен быть от 0 до 100");
        }
    }

    public static void validateStringLength(String value, int minLength, int maxLength, String fieldName) {
        if (value == null) {
            throw new IllegalArgumentException(fieldName + " не может быть null");
        }
        if (value.length() < minLength || value.length() > maxLength) {
            throw new IllegalArgumentException(fieldName + " должен быть от " + minLength + " до " + maxLength + " символов");
        }
    }

    public static void validateNotNull(Object value, String fieldName) {
        if (value == null) {
            throw new IllegalArgumentException(fieldName + " не может быть null");
        }
    }

    public static void validateInRange(int value, int min, int max, String fieldName) {
        if (value < min || value > max) {
            throw new IllegalArgumentException(fieldName + " должен быть от " + min + " до " + max);
        }
    }

    public static void validateInRange(double value, double min, double max, String fieldName) {
        if (value < min || value > max) {
            throw new IllegalArgumentException(fieldName + " должен быть от " + min + " до " + max);
        }
    }
}
