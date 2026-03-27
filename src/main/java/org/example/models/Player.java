package org.example.models;

import org.example.utils.LoggerUtil;
import org.example.utils.Validator;

import java.io.Serializable;
import java.util.HashMap;
import java.util.Map;

public class Player extends Member implements Serializable {
    private static final long serialVersionUID = 1L;

    private String position;
    private String team;
    private int goals;
    private int matches;
    private int assists;
    private int yellowCards;
    private int redCards;
    private double marketValue;
    private String preferredFoot;

    private Map<String, Integer> seasonStats;

    public Player(int id, String name, int age, int experience, double baseSalary,
                  String position, String team) {
        super(id, name, age, experience, baseSalary);
        Validator.validateNotEmpty(position, "Позиция");
        Validator.validateNotEmpty(team, "Команда");

        this.position = position;
        this.team = team;
        this.goals = 0;
        this.matches = 0;
        this.assists = 0;
        this.yellowCards = 0;
        this.redCards = 0;
        this.marketValue = baseSalary * 12;
        this.preferredFoot = "Правая";
        this.seasonStats = new HashMap<>();
    }

    @Override
    public String getRole() {
        return "Игрок";
    }

    @Override
    public String getSpecialization() {
        return position;
    }

    public void addMatch(int goalsScored, int assists, boolean won) {
        matches++;
        goals += goalsScored;
        this.assists += assists;
        seasonStats.merge("matches", 1, Integer::sum);
        seasonStats.merge("goals", goalsScored, Integer::sum);
        seasonStats.merge("assists", assists, Integer::sum);
        if (won) {
            seasonStats.merge("wins", 1, Integer::sum);
        } else {
            seasonStats.merge("losses", 1, Integer::sum);
        }
        LoggerUtil.log("МАТЧ", name + ": голы=" + goalsScored + ", ассисты=" + assists);
    }

    public void addCard(String cardType) {
        if ("жёлтая".equalsIgnoreCase(cardType) || "желтая".equalsIgnoreCase(cardType)) {
            yellowCards++;
        } else if ("красная".equalsIgnoreCase(cardType) || "красная".equalsIgnoreCase(cardType)) {
            redCards++;
        }
    }

    public double getGoalsPerMatch() {
        if (matches == 0) return 0;
        return (double) goals / matches;
    }

    public double getAssistsPerMatch() {
        if (matches == 0) return 0;
        return (double) assists / matches;
    }

    public double getPointsPerMatch() {
        return getGoalsPerMatch() + getAssistsPerMatch();
    }

    @Override
    public double calculateSalary() {
        double base = super.calculateSalary();
        double goalsBonus = goals * 100;
        double assistsBonus = assists * 50;
        double matchBonus = matches * 20;
        return base + goalsBonus + assistsBonus + matchBonus;
    }

    public void setPosition(String position) {
        Validator.validateNotEmpty(position, "Позиция");
        this.position = position;
    }

    public String getPosition() {
        return position;
    }

    public String getTeam() {
        return team;
    }

    public void setTeam(String team) {
        Validator.validateNotEmpty(team, "Команда");
        String oldTeam = this.team;
        this.team = team;
        LoggerUtil.logTransfer(name, oldTeam, team, 0);
    }

    public int getGoals() {
        return goals;
    }

    public int getMatches() {
        return matches;
    }

    public int getAssists() {
        return assists;
    }

    public int getYellowCards() {
        return yellowCards;
    }

    public int getRedCards() {
        return redCards;
    }

    public double getMarketValue() {
        return marketValue;
    }

    public void setMarketValue(double marketValue) {
        Validator.validatePositive(marketValue, "Рыночная стоимость");
        this.marketValue = marketValue;
    }

    public String getPreferredFoot() {
        return preferredFoot;
    }

    public void setPreferredFoot(String preferredFoot) {
        this.preferredFoot = preferredFoot;
    }

    public Map<String, Integer> getSeasonStats() {
        return new HashMap<>(seasonStats);
    }

    public int getSeasonGoals() {
        return seasonStats.getOrDefault("goals", 0);
    }

    public int getSeasonAssists() {
        return seasonStats.getOrDefault("assists", 0);
    }

    public int getSeasonWins() {
        return seasonStats.getOrDefault("wins", 0);
    }

    @Override
    public String toString() {
        return super.toString() + String.format(
                " | Позиция: %s | Команда: %s | Голы: %d | Матчи: %d | Ассисты: %d | Гол/матч: %.2f | Очки/матч: %.2f",
                position, team, goals, matches, assists, getGoalsPerMatch(), getPointsPerMatch());
    }
}
