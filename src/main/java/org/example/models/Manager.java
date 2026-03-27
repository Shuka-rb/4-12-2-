package org.example.models;

import org.example.utils.LoggerUtil;
import org.example.utils.Validator;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class Manager extends Member implements Serializable {
    private static final long serialVersionUID = 1L;

    private String department;
    private String position;
    private int successfulTransfers;
    private int totalTransfers;
    private double budget;
    private double spentBudget;
    private List<String> completedProjects;

    public Manager(int id, String name, int age, int experience, double baseSalary,
                   String department, String position) {
        super(id, name, age, experience, baseSalary);
        Validator.validateNotEmpty(department, "Отдел");
        Validator.validateNotEmpty(position, "Должность");

        this.department = department;
        this.position = position;
        this.successfulTransfers = 0;
        this.totalTransfers = 0;
        this.budget = 5000000;
        this.spentBudget = 0;
        this.completedProjects = new ArrayList<>();
    }

    @Override
    public String getRole() {
        return "Менеджер";
    }

    @Override
    public String getSpecialization() {
        return department;
    }

    public boolean makeTransfer(double amount, boolean successful) {
        if (amount > budget) {
            LoggerUtil.logError("ТРАНСФЕР", name + ": недостаточно бюджета");
            return false;
        }
        budget -= amount;
        spentBudget += amount;
        totalTransfers++;
        if (successful) {
            successfulTransfers++;
            LoggerUtil.log("ТРАНСФЕР", name + ": успешный трансфер на сумму " + amount);
        } else {
            LoggerUtil.log("ТРАНСФЕР", name + ": неудачный трансфер на сумму " + amount);
        }
        return true;
    }

    public void addProject(String projectName) {
        if (projectName != null && !projectName.trim().isEmpty()) {
            completedProjects.add(projectName);
            LoggerUtil.log("ПРОЕКТ", name + ": завершён проект \"" + projectName + "\"");
        }
    }

    public List<String> getCompletedProjects() {
        return new ArrayList<>(completedProjects);
    }

    public double getTransferSuccessRate() {
        if (totalTransfers == 0) return 0;
        return (double) successfulTransfers / totalTransfers * 100;
    }

    @Override
    public double calculateSalary() {
        double base = super.calculateSalary();
        double transferBonus = successfulTransfers * 1000;
        double projectBonus = completedProjects.size() * 500;
        double budgetEfficiencyBonus = (budget / 5000000) * 1000;
        return base + transferBonus + projectBonus + budgetEfficiencyBonus;
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        Validator.validateNotEmpty(department, "Отдел");
        this.department = department;
    }

    public String getPosition() {
        return position;
    }

    public void setPosition(String position) {
        Validator.validateNotEmpty(position, "Должность");
        this.position = position;
    }

    public int getSuccessfulTransfers() {
        return successfulTransfers;
    }

    public int getTotalTransfers() {
        return totalTransfers;
    }

    public double getBudget() {
        return budget;
    }

    public void setBudget(double budget) {
        Validator.validatePositive(budget, "Бюджет");
        this.budget = budget;
    }

    public double getSpentBudget() {
        return spentBudget;
    }

    public double getBudgetUtilization() {
        double totalBudget = budget + spentBudget;
        if (totalBudget == 0) return 0;
        return (spentBudget / totalBudget) * 100;
    }

    @Override
    public String toString() {
        return super.toString() + String.format(
                " | Отдел: %s | Должность: %s | Трансферы: %d/%d | Бюджет: %.2f | Проекты: %d | Успех трансферов: %.1f%%",
                department, position, successfulTransfers, totalTransfers, budget,
                completedProjects.size(), getTransferSuccessRate());
    }
}
