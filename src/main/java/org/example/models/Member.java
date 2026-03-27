package org.example.models;

import org.example.models.interfaces.Payable;
import org.example.models.interfaces.Trainable;
import org.example.utils.LoggerUtil;
import org.example.utils.Validator;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public abstract class Member implements Serializable, Comparable<Member>, Trainable, Payable {
    private static final long serialVersionUID = 1L;
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd.MM.yyyy");

    protected int id;
    protected String name;
    protected int age;
    protected int experience;
    protected double baseSalary;
    protected LocalDate joinDate;
    protected String email;
    protected String phone;
    protected boolean active;

    protected List<TrainingSession> trainingLog;
    protected List<String> achievements;

    public Member(int id, String name, int age, int experience, double baseSalary) {
        Validator.validatePositive(id, "ID");
        Validator.validateNotEmpty(name, "Имя");
        Validator.validateAge(age);
        Validator.validatePositive(experience, "Стаж");
        Validator.validatePositive(baseSalary, "Базовая зарплата");

        this.id = id;
        this.name = name;
        this.age = age;
        this.experience = experience;
        this.baseSalary = baseSalary;
        this.joinDate = LocalDate.now();
        this.trainingLog = new ArrayList<>();
        this.achievements = new ArrayList<>();
        this.active = true;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        Validator.validateNotEmpty(name, "Имя");
        this.name = name;
    }

    public int getAge() {
        return age;
    }

    public void setAge(int age) {
        Validator.validateAge(age);
        this.age = age;
    }

    public int getExperience() {
        return experience;
    }

    public void setExperience(int experience) {
        Validator.validatePositive(experience, "Стаж");
        this.experience = experience;
    }

    public LocalDate getJoinDate() {
        return joinDate;
    }

    public double getBaseSalary() {
        return baseSalary;
    }

    public void setBaseSalary(double baseSalary) {
        Validator.validatePositive(baseSalary, "Базовая зарплата");
        this.baseSalary = baseSalary;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public void addAchievement(String achievement) {
        if (achievement != null && !achievement.trim().isEmpty()) {
            achievements.add(achievement);
            LoggerUtil.log("ДОСТИЖЕНИЕ", name + ": " + achievement);
        }
    }

    public List<String> getAchievements() {
        return new ArrayList<>(achievements);
    }

    public abstract String getRole();

    public abstract String getSpecialization();

    @Override
    public double calculateSalary() {
        double experienceBonus = experience * 100;
        return baseSalary + experienceBonus;
    }

    @Override
    public void processPayment() {
        double salary = calculateSalary();
        System.out.printf("💰 Выплачена зарплата %s (%s): %.2f руб.%n", name, getRole(), salary);
        LoggerUtil.log("ВЫПЛАТА", name + " получил " + salary + " руб.");
    }

    @Override
    public String getPaymentInfo() {
        return String.format("%s (%s): базовая %.2f, итого %.2f руб.",
                name, getRole(), baseSalary, calculateSalary());
    }

    @Override
    public void addTrainingSession(LocalDate date, int durationMinutes, String type) {
        Validator.validatePositive(durationMinutes, "Длительность тренировки");
        trainingLog.add(new TrainingSession(date, durationMinutes, type));
        LoggerUtil.log("ТРЕНИРОВКА", name + ": " + type + " (" + durationMinutes + " мин)");
    }

    @Override
    public int getTotalTrainingMinutes() {
        return trainingLog.stream()
                .mapToInt(TrainingSession::getDuration)
                .sum();
    }

    @Override
    public double getAverageTrainingDuration() {
        if (trainingLog.isEmpty()) {
            return 0;
        }
        return trainingLog.stream()
                .mapToInt(TrainingSession::getDuration)
                .average()
                .orElse(0);
    }

    public int getTrainingSessionsCount() {
        return trainingLog.size();
    }

    @Override
    public void resetTrainingLog() {
        trainingLog.clear();
        LoggerUtil.log("СБРОС", name + ": журнал тренировок очищен");
    }

    public List<TrainingSession> getTrainingLog() {
        return new ArrayList<>(trainingLog);
    }

    public int getYearsInClub() {
        return LocalDate.now().getYear() - joinDate.getYear();
    }

    @Override
    public int compareTo(Member other) {
        return Integer.compare(this.id, other.id);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Member member = (Member) o;
        return id == member.id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return String.format("[%d] %s | %s | Возраст: %d | Стаж: %d лет | Зарплата: %.2f руб. | В клубе: %d лет",
                id, name, getRole(), age, experience, calculateSalary(), getYearsInClub());
    }

    public static class TrainingSession implements Serializable {
        private static final long serialVersionUID = 1L;
        private LocalDate date;
        private int duration;
        private String type;

        public TrainingSession(LocalDate date, int duration, String type) {
            this.date = date;
            this.duration = duration;
            this.type = type;
        }

        public LocalDate getDate() {
            return date;
        }

        public int getDuration() {
            return duration;
        }

        public String getType() {
            return type;
        }

        @Override
        public String toString() {
            return String.format("%s: %s (%d мин)", date.format(DATE_FORMATTER), type, duration);
        }
    }
}
