package org.example.utils;

import org.example.models.Member;
import org.example.models.Player;
import org.example.models.Coach;
import org.example.models.Manager;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

public class FileManager {

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    public static void saveToFile(List<Member> members, String filename) {
        try {
            File file = new File(filename);
            File parentDir = file.getParentFile();
            if (parentDir != null && !parentDir.exists()) {
                parentDir.mkdirs();
            }

            try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(filename))) {
                oos.writeObject(members);
                LoggerUtil.log("СОХРАНЕНИЕ", "Сохранено " + members.size() + " записей в " + filename);
            }
        } catch (IOException e) {
            LoggerUtil.logError("СОХРАНЕНИЕ", e.getMessage());
            throw new RuntimeException("Ошибка сохранения: " + e.getMessage());
        }
    }

    @SuppressWarnings("unchecked")
    public static List<Member> loadFromFile(String filename) {
        File file = new File(filename);
        if (!file.exists()) {
            LoggerUtil.log("ЗАГРУЗКА", "Файл не найден: " + filename);
            return null;
        }

        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(filename))) {
            List<Member> members = (List<Member>) ois.readObject();
            LoggerUtil.log("ЗАГРУЗКА", "Загружено " + members.size() + " записей из " + filename);
            return members;
        } catch (IOException | ClassNotFoundException e) {
            LoggerUtil.logError("ЗАГРУЗКА", e.getMessage());
            throw new RuntimeException("Ошибка загрузки: " + e.getMessage());
        }
    }

    public static void exportToCSV(List<Member> members, String filename) {
        try {
            File file = new File(filename);
            File parentDir = file.getParentFile();
            if (parentDir != null && !parentDir.exists()) {
                parentDir.mkdirs();
            }

            try (PrintWriter writer = new PrintWriter(new OutputStreamWriter(
                    new FileOutputStream(filename), StandardCharsets.UTF_8))) {

                writer.println("ID;Имя;Роль;Возраст;Стаж;Зарплата;Специализация;Email;Телефон;Активен");
                for (Member m : members) {
                    writer.printf("%d;%s;%s;%d;%d;%.2f;%s;%s;%s;%b%n",
                            m.getId(),
                            escapeCsv(m.getName()),
                            escapeCsv(m.getRole()),
                            m.getAge(),
                            m.getExperience(),
                            m.calculateSalary(),
                            escapeCsv(m.getSpecialization()),
                            escapeCsv(m.getEmail() != null ? m.getEmail() : ""),
                            escapeCsv(m.getPhone() != null ? m.getPhone() : ""),
                            m.isActive());
                }

                LoggerUtil.log("ЭКСПОРТ CSV", "Экспортировано " + members.size() + " записей");
            }
        } catch (IOException e) {
            LoggerUtil.logError("ЭКСПОРТ CSV", e.getMessage());
            throw new RuntimeException("Ошибка экспорта: " + e.getMessage());
        }
    }

    public static void exportToJSON(List<Member> members, String filename) {
        try {
            File file = new File(filename);
            File parentDir = file.getParentFile();
            if (parentDir != null && !parentDir.exists()) {
                parentDir.mkdirs();
            }

            try (PrintWriter writer = new PrintWriter(new OutputStreamWriter(
                    new FileOutputStream(filename), StandardCharsets.UTF_8))) {

                writer.println("{");
                writer.println("  \"members\": [");

                for (int i = 0; i < members.size(); i++) {
                    Member m = members.get(i);
                    writer.println("    {");
                    writer.printf("      \"id\": %d,%n", m.getId());
                    writer.printf("      \"name\": \"%s\",%n", escapeJson(m.getName()));
                    writer.printf("      \"role\": \"%s\",%n", escapeJson(m.getRole()));
                    writer.printf("      \"age\": %d,%n", m.getAge());
                    writer.printf("      \"experience\": %d,%n", m.getExperience());
                    writer.printf("      \"baseSalary\": %.2f,%n", m.getBaseSalary());
                    writer.printf("      \"calculatedSalary\": %.2f,%n", m.calculateSalary());
                    writer.printf("      \"specialization\": \"%s\",%n", escapeJson(m.getSpecialization()));
                    writer.printf("      \"joinDate\": \"%s\",%n", m.getJoinDate().format(DATE_FORMATTER));
                    writer.printf("      \"active\": %b%n", m.isActive());
                    writer.print("    }");
                    if (i < members.size() - 1) {
                        writer.println(",");
                    } else {
                        writer.println();
                    }
                }

                writer.println("  ],");
                writer.printf("  \"totalCount\": %d,%n", members.size());
                writer.printf("  \"exportDate\": \"%s\"%n", LocalDate.now().format(DATE_FORMATTER));
                writer.println("}");

                LoggerUtil.log("ЭКСПОРТ JSON", "Экспортировано " + members.size() + " записей");
            }
        } catch (IOException e) {
            LoggerUtil.logError("ЭКСПОРТ JSON", e.getMessage());
            throw new RuntimeException("Ошибка экспорта: " + e.getMessage());
        }
    }

    public static List<Member> importFromCSV(String filename) {
        try {
            List<String> lines = Files.readAllLines(Paths.get(filename), StandardCharsets.UTF_8);
            if (lines.size() < 2) {
                return null;
            }

            List<Member> members = lines.stream()
                    .skip(1)
                    .map(FileManager::parseCSVLine)
                    .filter(m -> m != null)
                    .collect(Collectors.toList());

            LoggerUtil.log("ИМПОРТ CSV", "Импортировано " + members.size() + " записей");
            return members;
        } catch (IOException e) {
            LoggerUtil.logError("ИМПОРТ CSV", e.getMessage());
            throw new RuntimeException("Ошибка импорта: " + e.getMessage());
        }
    }

    private static Member parseCSVLine(String line) {
        try {
            String[] parts = line.split(";", -1);
            if (parts.length < 6) {
                return null;
            }

            int id = Integer.parseInt(parts[0].trim());
            String name = unescapeCsv(parts[1].trim());
            String role = unescapeCsv(parts[2].trim());
            int age = Integer.parseInt(parts[3].trim());
            int experience = Integer.parseInt(parts[4].trim());
            double baseSalary = Double.parseDouble(parts[5].trim());

            switch (role) {
                case "Игрок":
                    Player player = new Player(id, name, age, experience, baseSalary,
                            parts.length > 6 ? unescapeCsv(parts[6]) : "Нападающий",
                            "Основная команда");
                    return player;
                case "Тренер":
                    Coach coach = new Coach(id, name, age, experience, baseSalary,
                            parts.length > 6 ? unescapeCsv(parts[6]) : "Общая подготовка",
                            "C");
                    return coach;
                case "Менеджер":
                    Manager manager = new Manager(id, name, age, experience, baseSalary,
                            parts.length > 6 ? unescapeCsv(parts[6]) : "Административный",
                            "Менеджер");
                    return manager;
                default:
                    return null;
            }
        } catch (Exception e) {
            LoggerUtil.logError("ПАРСИНГ CSV", "Ошибка строки: " + line);
            return null;
        }
    }

    private static String escapeCsv(String value) {
        if (value == null) return "";
        return value.replace(";", " ")
                .replace("\"", "\"\"")
                .replace("\n", " ")
                .replace("\r", " ");
    }

    private static String unescapeCsv(String value) {
        if (value == null) return "";
        return value.replace("\"\"", "\"");
    }

    private static String escapeJson(String value) {
        if (value == null) return "";
        return value.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r")
                .replace("\t", "\\t");
    }

    public static void createBackup(String sourceFile, String backupDir) {
        try {
            File source = new File(sourceFile);
            if (!source.exists()) {
                LoggerUtil.logError("БЭКАП", "Файл не найден: " + sourceFile);
                return;
            }

            File backupDirectory = new File(backupDir);
            if (!backupDirectory.exists()) {
                backupDirectory.mkdirs();
            }

            String timestamp = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
            String backupFileName = backupDir + File.separator + "backup_" + timestamp + "_" + source.getName();

            Files.copy(Paths.get(sourceFile), Paths.get(backupFileName));

            LoggerUtil.log("БЭКАП", "Создана резервная копия: " + backupFileName);
        } catch (IOException e) {
            LoggerUtil.logError("БЭКАП", e.getMessage());
            throw new RuntimeException("Ошибка создания бэкапа: " + e.getMessage());
        }
    }
}
