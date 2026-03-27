package org.example.utils;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class LoggerUtil {
    private static final Logger logger = LogManager.getLogger("ClubOperations");
    private static final DateTimeFormatter FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public static void log(String action, String details) {
        String message = String.format("[%s] %s | %s",
                LocalDateTime.now().format(FORMATTER), action, details);
        logger.info(message);
        System.out.println("[LOG] " + message);
    }

    public static void logTransfer(String playerName, String fromTeam, String toTeam, double amount) {
        String message = String.format("ТРАНСФЕР | %s из %s в %s | Сумма: %.2f руб.",
                playerName, fromTeam, toTeam, amount);
        logger.info(message);
        System.out.println("[ТРАНСФЕР] " + message);
    }

    public static void logError(String action, String error) {
        String message = String.format("[%s] ОШИБКА | %s | %s",
                LocalDateTime.now().format(FORMATTER), action, error);
        logger.error(message);
        System.out.println("[ОШИБКА] " + message);
    }

    public static void logWarning(String action, String warning) {
        String message = String.format("[%s] ПРЕДУПРЕЖДЕНИЕ | %s | %s",
                LocalDateTime.now().format(FORMATTER), action, warning);
        logger.warn(message);
        System.out.println("[ПРЕДУПРЕЖДЕНИЕ] " + message);
    }

    public static void logDebug(String action, String details) {
        String message = String.format("[%s] ОТЛАДКА | %s | %s",
                LocalDateTime.now().format(FORMATTER), action, details);
        logger.debug(message);
    }

    public static void logPayment(String memberName, double amount) {
        String message = String.format("ВЫПЛАТА | %s получил %.2f руб.", memberName, amount);
        logger.info(message);
    }

    public static void logTraining(String memberName, String type, int duration) {
        String message = String.format("ТРЕНИРОВКА | %s | %s (%d мин)", memberName, type, duration);
        logger.info(message);
    }

    public static void logStatistics(String report) {
        logger.info("СТАТИСТИКА:\n" + report);
    }
}
