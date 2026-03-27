package org.example.models;

import org.example.utils.LoggerUtil;
import org.example.utils.Validator;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class Coach extends Member implements Serializable {
    private static final long serialVersionUID = 1L;

    private String specialization;
    private String license;
    private String licenseLevel;
    private int wins;
    private int losses;
    private int draws;
    private String team;
    private List<String> tacticsFormations;

    public Coach(int id, String name, int age, int experience, double baseSalary,
                 String specialization, String license) {
        super(id, name, age, experience, baseSalary);
        Validator.validateNotEmpty(specialization, "Специализация");
        Validator.validateNotEmpty(license, "Лицензия");

        this.specialization = specialization;
        this.license = license;
        this.licenseLevel = "C";
        this.wins = 0;
        this.losses = 0;
        this.draws = 0;
        this.team = "Основная";
        this.tacticsFormations = new ArrayList<>();
    }

    @Override
    public String getRole() {
        return "Тренер";
    }

    @Override
    public String getSpecialization() {
        return specialization;
    }

    public void addMatchResult(boolean won, boolean draw) {
        if (draw) {
            draws++;
        } else if (won) {
            wins++;
        } else {
            losses++;
        }
        LoggerUtil.log("МАТЧ ТРЕНЕРА", name + ": победа=" + won + ", ничья=" + draw);
    }

    public double getWinRate() {
        int total = wins + losses + draws;
        if (total == 0) return 0;
        return (double) wins / total * 100;
    }

    public double getPointsPerMatch() {
        int total = wins + losses + draws;
        if (total == 0) return 0;
        return (wins * 3.0 + draws * 1.0) / total;
    }

    public void addTacticFormation(String formation) {
        if (formation != null && !formation.trim().isEmpty()) {
            tacticsFormations.add(formation);
        }
    }

    public List<String> getTacticsFormations() {
        return new ArrayList<>(tacticsFormations);
    }

    @Override
    public double calculateSalary() {
        double base = super.calculateSalary();
        double winsBonus = wins * 300;
        double drawsBonus = draws * 50;
        double licenseMultiplier = getLicenseMultiplier();
        return (base + winsBonus + drawsBonus) * licenseMultiplier;
    }

    private double getLicenseMultiplier() {
        switch (licenseLevel) {
            case "A":
                return 1.5;
            case "B":
                return 1.3;
            case "C":
            default:
                return 1.0;
        }
    }

    public void setSpecialization(String specialization) {
        Validator.validateNotEmpty(specialization, "Специализация");
        this.specialization = specialization;
    }

    public String getLicense() {
        return license;
    }

    public void setLicense(String license) {
        Validator.validateNotEmpty(license, "Лицензия");
        this.license = license;
    }

    public String getLicenseLevel() {
        return licenseLevel;
    }

    public void setLicenseLevel(String licenseLevel) {
        if (licenseLevel.matches("^[ABC]$")) {
            this.licenseLevel = licenseLevel;
        } else {
            throw new IllegalArgumentException("Уровень лицензии должен быть A, B или C");
        }
    }

    public int getWins() {
        return wins;
    }

    public int getLosses() {
        return losses;
    }

    public int getDraws() {
        return draws;
    }

    public String getTeam() {
        return team;
    }

    public void setTeam(String team) {
        Validator.validateNotEmpty(team, "Команда");
        this.team = team;
    }

    @Override
    public String toString() {
        return super.toString() + String.format(
                " | Специализация: %s | Лицензия: %s (%s) | Победы: %d | Поражения: %d | Ничьи: %d | WinRate: %.1f%% | Очки/матч: %.2f",
                specialization, license, licenseLevel, wins, losses, draws, getWinRate(), getPointsPerMatch());
    }
}
