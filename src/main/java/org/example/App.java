package org.example;

import org.example.management.AdminAuth;
import org.example.management.ClubManager;
import org.example.models.*;
import org.example.utils.FileManager;
import org.example.utils.LoggerUtil;
import org.example.utils.Validator;

import java.time.LocalDate;
import java.util.*;

public class App {

    private static final ClubManager manager = new ClubManager();
    private static final Scanner scanner = new Scanner(System.in);
    private static final String DATA_FILE = "data/club.dat";
    private static final String CSV_FILE = "data/export.csv";
    private static final String JSON_FILE = "data/export.json";
    private static final String BACKUP_DIR = "data/backup";

    public static void main(String[] args) {
        loadData();
        boolean running = true;

        System.out.println("СПОРТКЛУБ v3.0 - Система управления");
        System.out.println();

        while (running) {
            printMainMenu();
            System.out.print("Выберите действие (1-25): ");
            try {
                String choice = scanner.nextLine().trim();
                switch (choice) {
                    case "1":
                        addPlayer();
                        break;
                    case "2":
                        addCoach();
                        break;
                    case "3":
                        addManager();
                        break;
                    case "4":
                        showAllMembers();
                        break;
                    case "5":
                        showMembersByRole();
                        break;
                    case "6":
                        deleteMember();
                        break;
                    case "7":
                        editMember();
                        break;
                    case "8":
                        searchByName();
                        break;
                    case "9":
                        searchByTeam();
                        break;
                    case "10":
                        filterMembers();
                        break;
                    case "11":
                        filterByAgeRange();
                        break;
                    case "12":
                        sortMembers();
                        break;
                    case "13":
                        sortMulti();
                        break;
                    case "14":
                        showStatistics();
                        break;
                    case "15":
                        showAgeDistribution();
                        break;
                    case "16":
                        addTraining();
                        break;
                    case "17":
                        showTrainingStats();
                        break;
                    case "18":
                        processPayment();
                        break;
                    case "19":
                        makeTransfer();
                        break;
                    case "20":
                        showTransferHistory();
                        break;
                    case "21":
                        exportToCSV();
                        break;
                    case "22":
                        exportToJSON();
                        break;
                    case "23":
                        saveData();
                        break;
                    case "24":
                        createBackup();
                        break;
                    case "25":
                        saveData();
                        running = false;
                        System.out.println("\nДо свидания!");
                        break;
                    default:
                        System.out.println("Неверный выбор. Введите 1-25");
                }
            } catch (Exception e) {
                System.out.println("Ошибка: " + e.getMessage());
                LoggerUtil.logError("ОБЩАЯ", e.getMessage());
            }
        }
        scanner.close();
    }

    private static void printMainMenu() {
        System.out.println("\n=== ГЛАВНОЕ МЕНЮ ===");
        System.out.println("\n-- ДОБАВЛЕНИЕ --");
        System.out.println("1.  Добавить игрока");
        System.out.println("2.  Добавить тренера");
        System.out.println("3.  Добавить менеджера");
        System.out.println("\n-- ПРОСМОТР --");
        System.out.println("4.  Показать всех");
        System.out.println("5.  Показать по ролям");
        System.out.println("\n-- УПРАВЛЕНИЕ --");
        System.out.println("6.  Удалить (админ)");
        System.out.println("7.  Редактировать (админ)");
        System.out.println("\n-- ПОИСК --");
        System.out.println("8.  Поиск по имени");
        System.out.println("9.  Поиск по команде");
        System.out.println("\n-- ФИЛЬТРЫ --");
        System.out.println("10. Комбинированный фильтр");
        System.out.println("11. По возрасту (диапазон)");
        System.out.println("\n-- СОРТИРОВКА --");
        System.out.println("12. По одному полю");
        System.out.println("13. По нескольким полям");
        System.out.println("\n-- СТАТИСТИКА --");
        System.out.println("14. Общая статистика");
        System.out.println("15. Распределение по возрасту");
        System.out.println("\n-- ТРЕНИРОВКИ --");
        System.out.println("16. Добавить тренировку");
        System.out.println("17. Статистика тренировок");
        System.out.println("\n-- ВЫПЛАТЫ --");
        System.out.println("18. Обработать выплаты");
        System.out.println("\n-- ТРАНСФЕРЫ --");
        System.out.println("19. Оформить трансфер");
        System.out.println("20. История трансферов");
        System.out.println("\n-- ФАЙЛЫ --");
        System.out.println("21. Экспорт в CSV");
        System.out.println("22. Экспорт в JSON");
        System.out.println("23. Сохранить данные");
        System.out.println("24. Создать бэкап");
        System.out.println("\n-- ВЫХОД --");
        System.out.println("25. Сохранить и выйти");
    }

    private static void addPlayer() {
        System.out.println("\n=== ДОБАВЛЕНИЕ ИГРОКА ===");
        try {
            int id = manager.getNextId();
            System.out.print("Имя: ");
            String name = scanner.nextLine();
            System.out.print("Возраст: ");
            int age = Validator.parseInt(scanner.nextLine(), "Возраст");
            System.out.print("Стаж (лет): ");
            int exp = Validator.parseInt(scanner.nextLine(), "Стаж");
            System.out.print("Базовая зарплата: ");
            double salary = Validator.parseDouble(scanner.nextLine(), "Зарплата");
            System.out.print("Позиция: ");
            String position = scanner.nextLine();
            System.out.print("Команда: ");
            String team = scanner.nextLine();
            System.out.print("Email (необязательно): ");
            String email = scanner.nextLine();
            System.out.print("Телефон (необязательно): ");
            String phone = scanner.nextLine();

            Player player = new Player(id, name, age, exp, salary, position, team);
            if (!email.isEmpty()) player.setEmail(email);
            if (!phone.isEmpty()) player.setPhone(phone);

            manager.addMember(player);
            System.out.println("\nИгрок добавлен с ID: " + id);
        } catch (IllegalArgumentException e) {
            System.out.println("\nОшибка: " + e.getMessage());
        }
    }

    private static void addCoach() {
        System.out.println("\n=== ДОБАВЛЕНИЕ ТРЕНЕРА ===");
        try {
            int id = manager.getNextId();
            System.out.print("Имя: ");
            String name = scanner.nextLine();
            System.out.print("Возраст: ");
            int age = Validator.parseInt(scanner.nextLine(), "Возраст");
            System.out.print("Стаж (лет): ");
            int exp = Validator.parseInt(scanner.nextLine(), "Стаж");
            System.out.print("Базовая зарплата: ");
            double salary = Validator.parseDouble(scanner.nextLine(), "Зарплата");
            System.out.print("Специализация: ");
            String spec = scanner.nextLine();
            System.out.print("Лицензия (номер): ");
            String license = scanner.nextLine();
            System.out.print("Уровень лицензии (A/B/C): ");
            String level = scanner.nextLine().toUpperCase();

            Coach coach = new Coach(id, name, age, exp, salary, spec, license);
            coach.setLicenseLevel(level);

            manager.addMember(coach);
            System.out.println("\nТренер добавлен с ID: " + id);
        } catch (IllegalArgumentException e) {
            System.out.println("\nОшибка: " + e.getMessage());
        }
    }

    private static void addManager() {
        System.out.println("\n=== ДОБАВЛЕНИЕ МЕНЕДЖЕРА ===");
        try {
            int id = manager.getNextId();
            System.out.print("Имя: ");
            String name = scanner.nextLine();
            System.out.print("Возраст: ");
            int age = Validator.parseInt(scanner.nextLine(), "Возраст");
            System.out.print("Стаж (лет): ");
            int exp = Validator.parseInt(scanner.nextLine(), "Стаж");
            System.out.print("Базовая зарплата: ");
            double salary = Validator.parseDouble(scanner.nextLine(), "Зарплата");
            System.out.print("Отдел: ");
            String dept = scanner.nextLine();
            System.out.print("Должность: ");
            String position = scanner.nextLine();

            Manager mgr = new Manager(id, name, age, exp, salary, dept, position);
            manager.addMember(mgr);
            System.out.println("\nМенеджер добавлен с ID: " + id);
        } catch (IllegalArgumentException e) {
            System.out.println("\nОшибка: " + e.getMessage());
        }
    }

    private static void showAllMembers() {
        System.out.println("\n=== ВСЕ ЧЛЕНЫ КЛУБА ===");
        List<Member> members = manager.getAllMembers();
        if (members.isEmpty()) {
            System.out.println("Список пуст");
        } else {
            for (Member m : members) {
                System.out.println(m);
            }
            System.out.println("\nВсего: " + members.size() + " членов клуба");
            System.out.println("Активных: " + manager.getActiveMembersCount());
        }
    }

    private static void showMembersByRole() {
        System.out.println("\n=== ПОКАЗАТЬ ПО РОЛЯМ ===");
        System.out.println("1. Игроки");
        System.out.println("2. Тренеры");
        System.out.println("3. Менеджеры");
        System.out.print("Выберите: ");
        String choice = scanner.nextLine();

        String role;
        switch (choice) {
            case "1":
                role = "Игрок";
                break;
            case "2":
                role = "Тренер";
                break;
            case "3":
                role = "Менеджер";
                break;
            default:
                System.out.println("Неверный выбор");
                return;
        }

        List<Member> members = manager.filterByRole(role);
        if (members.isEmpty()) {
            System.out.println(role + "и не найдены");
        } else {
            for (Member m : members) {
                System.out.println(m);
            }
            System.out.println("\nНайдено: " + members.size());
        }
    }

    private static void deleteMember() {
        if (!AdminAuth.authenticate(scanner)) return;

        System.out.println("\n=== УДАЛЕНИЕ ЗАПИСИ ===");
        System.out.print("Введите ID для удаления: ");
        try {
            int id = Integer.parseInt(scanner.nextLine());
            Member m = manager.findById(id);
            if (m == null) {
                System.out.println("Запись не найдена");
                return;
            }
            System.out.println("Найдено: " + m);
            System.out.print("Удалить? (да/нет): ");
            if (scanner.nextLine().equalsIgnoreCase("да")) {
                if (manager.removeMember(id)) {
                    System.out.println("Удалено");
                }
            }
        } catch (NumberFormatException e) {
            System.out.println("Некорректный ID");
        }
    }

    private static void editMember() {
        if (!AdminAuth.authenticate(scanner)) return;

        System.out.println("\n=== РЕДАКТИРОВАНИЕ ЗАПИСИ ===");
        System.out.print("Введите ID для редактирования: ");
        try {
            int id = Integer.parseInt(scanner.nextLine());
            Member m = manager.findById(id);
            if (m == null) {
                System.out.println("Запись не найдена");
                return;
            }
            System.out.println("\nТекущие данные: " + m);
            System.out.println("\nЧто редактировать?");
            System.out.println("1. Имя");
            System.out.println("2. Возраст");
            System.out.println("3. Стаж");
            System.out.println("4. Базовая зарплата");
            System.out.println("5. Email");
            System.out.println("6. Телефон");
            System.out.print("Выберите: ");
            String choice = scanner.nextLine();

            try {
                switch (choice) {
                    case "1":
                        System.out.print("Новое имя: ");
                        m.setName(scanner.nextLine());
                        break;
                    case "2":
                        System.out.print("Новый возраст: ");
                        m.setAge(Integer.parseInt(scanner.nextLine()));
                        break;
                    case "3":
                        System.out.print("Новый стаж: ");
                        m.setExperience(Integer.parseInt(scanner.nextLine()));
                        break;
                    case "4":
                        System.out.print("Новая базовая зарплата: ");
                        m.setBaseSalary(Double.parseDouble(scanner.nextLine()));
                        break;
                    case "5":
                        System.out.print("Email: ");
                        m.setEmail(scanner.nextLine());
                        break;
                    case "6":
                        System.out.print("Телефон: ");
                        m.setPhone(scanner.nextLine());
                        break;
                    default:
                        System.out.println("Неверный выбор");
                        return;
                }
                System.out.println("Данные обновлены");
            } catch (IllegalArgumentException e) {
                System.out.println("Ошибка: " + e.getMessage());
            }
        } catch (NumberFormatException e) {
            System.out.println("Некорректный ввод");
        }
    }

    private static void searchByName() {
        System.out.println("\n=== ПОИСК ПО ИМЕНИ ===");
        System.out.print("Введите имя для поиска: ");
        String name = scanner.nextLine();
        List<Member> results = manager.findByName(name);
        if (results.isEmpty()) {
            System.out.println("Ничего не найдено");
        } else {
            System.out.println("\nНайдено " + results.size() + ":");
            for (Member m : results) {
                System.out.println(m);
            }
        }
    }

    private static void searchByTeam() {
        System.out.println("\n=== ПОИСК ПО КОМАНДЕ ===");
        System.out.print("Введите название команды: ");
        String team = scanner.nextLine();
        List<Player> results = manager.findByTeam(team);
        if (results.isEmpty()) {
            System.out.println("Игроков в команде не найдено");
        } else {
            System.out.println("\nИгроки команды " + team + ":");
            for (Player p : results) {
                System.out.println(p);
            }
        }
    }

    private static void filterMembers() {
        System.out.println("\n=== КОМБИНИРОВАННЫЙ ФИЛЬТР ===");
        System.out.println("(Оставьте пустым, если не нужно фильтровать)");

        System.out.print("Роль (Игрок/Тренер/Менеджер): ");
        String role = scanner.nextLine();
        if (role.isEmpty()) role = null;

        System.out.print("Мин. возраст: ");
        String minAgeStr = scanner.nextLine();
        Integer minAge = minAgeStr.isEmpty() ? null : Integer.parseInt(minAgeStr);

        System.out.print("Макс. возраст: ");
        String maxAgeStr = scanner.nextLine();
        Integer maxAge = maxAgeStr.isEmpty() ? null : Integer.parseInt(maxAgeStr);

        System.out.print("Мин. стаж: ");
        String minExpStr = scanner.nextLine();
        Integer minExp = minExpStr.isEmpty() ? null : Integer.parseInt(minExpStr);

        System.out.print("Макс. стаж: ");
        String maxExpStr = scanner.nextLine();
        Integer maxExp = maxExpStr.isEmpty() ? null : Integer.parseInt(maxExpStr);

        System.out.print("Мин. зарплата: ");
        String minSalStr = scanner.nextLine();
        Double minSalary = minSalStr.isEmpty() ? null : Double.parseDouble(minSalStr);

        System.out.print("Макс. зарплата: ");
        String maxSalStr = scanner.nextLine();
        Double maxSalary = maxSalStr.isEmpty() ? null : Double.parseDouble(maxSalStr);

        List<Member> results = manager.filter(role, minAge, maxAge, minExp, maxExp, minSalary, maxSalary);
        if (results.isEmpty()) {
            System.out.println("Ничего не найдено");
        } else {
            System.out.println("\nНайдено " + results.size() + ":");
            for (Member m : results) {
                System.out.println(m);
            }
        }
    }

    private static void filterByAgeRange() {
        System.out.println("\n=== ФИЛЬТР ПО ВОЗРАСТУ ===");
        System.out.print("Мин. возраст: ");
        int minAge = Validator.parseInt(scanner.nextLine(), "Мин. возраст");
        System.out.print("Макс. возраст: ");
        int maxAge = Validator.parseInt(scanner.nextLine(), "Макс. возраст");

        try {
            Validator.validateAgeRange(minAge, maxAge);
            List<Member> results = manager.filterByAgeRange(minAge, maxAge);
            if (results.isEmpty()) {
                System.out.println("Ничего не найдено");
            } else {
                System.out.println("\nНайдено " + results.size() + ":");
                for (Member m : results) {
                    System.out.println(m);
                }
            }
        } catch (IllegalArgumentException e) {
            System.out.println("Ошибка: " + e.getMessage());
        }
    }

    private static void sortMembers() {
        System.out.println("\n=== СОРТИРОВКА ===");
        System.out.println("Поля: name, age, experience, salary, role");
        System.out.print("Введите поле: ");
        String field = scanner.nextLine();
        System.out.print("По возрастанию? (да/нет): ");
        boolean asc = scanner.nextLine().equalsIgnoreCase("да");

        try {
            List<Member> sorted = manager.sort(field, asc);
            for (Member m : sorted) {
                System.out.println(m);
            }
        } catch (IllegalArgumentException e) {
            System.out.println("Ошибка: " + e.getMessage());
        }
    }

    private static void sortMulti() {
        System.out.println("\n=== СОРТИРОВКА ПО НЕСКОЛЬКИМ ПОЛЯМ ===");
        System.out.println("Пример: role,name,age");
        System.out.print("Введите поля через запятую: ");
        String[] fields = scanner.nextLine().split(",");
        List<String> fieldList = new ArrayList<>();
        List<Boolean> ascList = new ArrayList<>();

        for (String field : fields) {
            field = field.trim();
            fieldList.add(field);
            System.out.print("По возрастанию для " + field + "? (да/нет): ");
            ascList.add(scanner.nextLine().equalsIgnoreCase("да"));
        }

        List<Member> sorted = manager.sortMulti(fieldList, ascList);
        for (Member m : sorted) {
            System.out.println(m);
        }
    }

    private static void showStatistics() {
        System.out.println("\n=== СТАТИСТИКА КЛУБА ===");

        Map<String, Long> roleStats = manager.getRoleStatistics();
        System.out.println("\nРаспределение по ролям:");
        roleStats.forEach((role, count) -> System.out.println("   " + role + ": " + count));

        Map<String, Double> avgSalaryByRole = manager.getAverageSalaryByRole();
        System.out.println("\nСредняя зарплата по ролям:");
        avgSalaryByRole.forEach((role, salary) ->
                System.out.printf("   %s: %.2f руб.%n", role, salary));

        System.out.printf("%nСредний возраст: %.1f лет%n", manager.getAverageAge());
        System.out.printf("Средний стаж: %.1f лет%n", manager.getAverageExperience());
        System.out.printf("Средняя зарплата: %.2f руб.%n", manager.getAverageSalary());

        Member oldest = manager.getOldest();
        if (oldest != null) {
            System.out.printf("\nСамый возрастной: %s (%d лет)%n", oldest.getName(), oldest.getAge());
        }

        Member mostExp = manager.getMostExperienced();
        if (mostExp != null) {
            System.out.printf("Самый опытный: %s (%d лет стажа)%n", mostExp.getName(), mostExp.getExperience());
        }

        Member highestPaid = manager.getHighestPaid();
        if (highestPaid != null) {
            System.out.printf("Самый высокооплачиваемый: %s (%.2f руб.)%n",
                    highestPaid.getName(), highestPaid.calculateSalary());
        }

        System.out.println("\nТоп-3 по зарплате:");
        manager.getTopBySalary(3).forEach(m ->
                System.out.printf("   %s: %.2f руб.%n", m.getName(), m.calculateSalary()));

        System.out.println("\nОперации:");
        manager.getOperationCounts().forEach((op, count) ->
                System.out.printf("   %s: %d%n", op, count));
    }

    private static void showAgeDistribution() {
        System.out.println("\n=== РАСПРЕДЕЛЕНИЕ ПО ВОЗРАСТУ ===");

        Map<String, Integer> distribution = manager.getAgeDistribution();
        for (Map.Entry<String, Integer> entry : distribution.entrySet()) {
            String range = entry.getKey();
            int count = entry.getValue();
            String bar = "#".repeat(count);
            System.out.printf("   %s: %s (%d)%n", range, bar, count);
        }
    }

    private static void addTraining() {
        System.out.println("\n=== ДОБАВЛЕНИЕ ТРЕНИРОВКИ ===");
        System.out.print("Введите ID члена клуба: ");
        try {
            int id = Integer.parseInt(scanner.nextLine());
            Member m = manager.findById(id);
            if (m == null) {
                System.out.println("Не найден");
                return;
            }
            System.out.print("Длительность тренировки (минут): ");
            int duration = Integer.parseInt(scanner.nextLine());
            System.out.print("Тип тренировки: ");
            String type = scanner.nextLine();

            m.addTrainingSession(LocalDate.now(), duration, type);
            manager.addTrainingRecord(m.getName(), new Member.TrainingSession(LocalDate.now(), duration, type));
            System.out.println("Тренировка добавлена");
        } catch (NumberFormatException e) {
            System.out.println("Некорректный ввод");
        }
    }

    private static void showTrainingStats() {
        System.out.println("\n=== СТАТИСТИКА ТРЕНИРОВОК ===");
        System.out.print("Введите ID члена клуба: ");
        try {
            int id = Integer.parseInt(scanner.nextLine());
            Member m = manager.findById(id);
            if (m == null) {
                System.out.println("Не найден");
                return;
            }
            System.out.println("\nСтатистика тренировок для " + m.getName() + ":");
            System.out.printf("   Всего минут: %d%n", m.getTotalTrainingMinutes());
            System.out.printf("   Средняя длительность: %.1f мин%n", m.getAverageTrainingDuration());
            System.out.printf("   Количество тренировок: %d%n", m.getTrainingSessionsCount());
            System.out.println("   История:");
            m.getTrainingLog().forEach(t -> System.out.println("     " + t));
        } catch (NumberFormatException e) {
            System.out.println("Некорректный ввод");
        }
    }

    private static void processPayment() {
        System.out.println("\n=== ОБРАБОТКА ВЫПЛАТ ===");
        double total = 0;
        for (Member m : manager.getAllMembers()) {
            double salary = m.calculateSalary();
            m.processPayment();
            manager.recordSalaryPayment(m.getId(), salary);
            total += salary;
        }
        System.out.printf("\nВсего выплачено: %.2f руб.%n", total);
    }

    private static void makeTransfer() {
        if (!AdminAuth.authenticate(scanner)) return;

        System.out.println("\n=== ОФОРМЛЕНИЕ ТРАНСФЕРА ===");
        System.out.print("ID игрока: ");
        try {
            int playerId = Integer.parseInt(scanner.nextLine());
            System.out.print("Новая команда: ");
            String newTeam = scanner.nextLine();
            System.out.print("Сумма трансфера: ");
            double amount = Double.parseDouble(scanner.nextLine());

            if (manager.transferPlayer(playerId, newTeam, amount)) {
                System.out.println("Трансфер оформлен");
            } else {
                System.out.println("Игрок не найден");
            }
        } catch (NumberFormatException e) {
            System.out.println("Некорректный ввод");
        }
    }

    private static void showTransferHistory() {
        System.out.println("\n=== ИСТОРИЯ ТРАНСФЕРОВ ===");
        System.out.print("Введите имя игрока (или Enter для всех): ");
        String name = scanner.nextLine();

        if (name.isEmpty()) {
            List<ClubManager.TransferRecord> allTransfers = manager.getAllTransferHistory();
            if (allTransfers.isEmpty()) {
                System.out.println("История трансферов отсутствует");
            } else {
                System.out.println("\nВсе трансферы:");
                for (ClubManager.TransferRecord record : allTransfers) {
                    System.out.println("   " + record);
                }
            }
        } else {
            List<String> history = manager.getTransferHistory(name);
            if (history.isEmpty()) {
                System.out.println("История трансферов отсутствует");
            } else {
                System.out.println("\nИстория трансферов для " + name + ":");
                for (String h : history) {
                    System.out.println("   " + h);
                }
            }
        }
    }

    private static void exportToCSV() {
        try {
            FileManager.exportToCSV(manager.getAllMembers(), CSV_FILE);
            System.out.println("Данные экспортированы в " + CSV_FILE);
        } catch (Exception e) {
            System.out.println("Ошибка экспорта: " + e.getMessage());
        }
    }

    private static void exportToJSON() {
        try {
            FileManager.exportToJSON(manager.getAllMembers(), JSON_FILE);
            System.out.println("Данные экспортированы в " + JSON_FILE);
        } catch (Exception e) {
            System.out.println("Ошибка экспорта: " + e.getMessage());
        }
    }

    private static void saveData() {
        try {
            FileManager.saveToFile(manager.getAllMembers(), DATA_FILE);
            System.out.println("Данные сохранены в " + DATA_FILE);
        } catch (Exception e) {
            System.out.println("Ошибка сохранения: " + e.getMessage());
        }
    }

    private static void createBackup() {
        try {
            FileManager.createBackup(DATA_FILE, BACKUP_DIR);
            System.out.println("Бэкап создан в " + BACKUP_DIR);
        } catch (Exception e) {
            System.out.println("Ошибка бэкапа: " + e.getMessage());
        }
    }

    private static void loadData() {
        try {
            List<Member> loaded = FileManager.loadFromFile(DATA_FILE);
            if (loaded != null) {
                for (Member m : loaded) {
                    manager.addMember(m);
                }
                System.out.println("Загружено " + loaded.size() + " записей");
            } else {
                System.out.println("Новый файл будет создан при сохранении");
            }
        } catch (Exception e) {
            System.out.println("Новый файл будет создан при сохранении");
        }
    }
}
