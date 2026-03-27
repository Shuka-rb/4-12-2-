package org.example.management;

import org.example.models.*;
import org.example.utils.LoggerUtil;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

public class ClubManager implements Serializable {
    private static final long serialVersionUID = 1L;

    private List<Member> members;
    private Map<Integer, Double> salaryHistory;
    private Map<String, List<Member.TrainingSession>> trainingRecords;
    private LinkedList<TransferRecord> transferHistory;
    private Map<String, Long> operationCounts;
    private int nextId;
    private LocalDate lastOperationDate;

    public ClubManager() {
        this.members = new ArrayList<>();
        this.salaryHistory = new HashMap<>();
        this.trainingRecords = new HashMap<>();
        this.transferHistory = new LinkedList<>();
        this.operationCounts = new HashMap<>();
        this.nextId = 1;
        this.lastOperationDate = LocalDate.now();
    }

    public void addMember(Member member) {
        members.add(member);
        nextId = Math.max(nextId, member.getId() + 1);
        incrementOperation("ADD");
        LoggerUtil.log("ДОБАВЛЕНИЕ", "Добавлен: " + member.getName() + " (" + member.getRole() + ", ID: " + member.getId() + ")");
    }

    public boolean removeMember(int id) {
        Member member = findById(id);
        if (member != null) {
            members.remove(member);
            incrementOperation("REMOVE");
            LoggerUtil.log("УДАЛЕНИЕ", "Удалён: " + member.getName() + " (ID: " + id + ")");
            return true;
        }
        return false;
    }

    public Member findById(int id) {
        return members.stream()
                .filter(m -> m.getId() == id)
                .findFirst()
                .orElse(null);
    }

    public List<Member> findByName(String name) {
        return members.stream()
                .filter(m -> m.getName().toLowerCase().contains(name.toLowerCase()))
                .collect(Collectors.toList());
    }

    public List<Player> findByTeam(String team) {
        return members.stream()
                .filter(m -> m instanceof Player)
                .map(m -> (Player) m)
                .filter(p -> p.getTeam().equalsIgnoreCase(team))
                .collect(Collectors.toList());
    }

    public List<Member> filter(String role, Integer minAge, Integer maxAge,
                               Integer minExperience, Integer maxExperience, Double minSalary, Double maxSalary) {
        return members.stream()
                .filter(m -> role == null || m.getRole().equalsIgnoreCase(role))
                .filter(m -> minAge == null || m.getAge() >= minAge)
                .filter(m -> maxAge == null || m.getAge() <= maxAge)
                .filter(m -> minExperience == null || m.getExperience() >= minExperience)
                .filter(m -> maxExperience == null || m.getExperience() <= maxExperience)
                .filter(m -> minSalary == null || m.calculateSalary() >= minSalary)
                .filter(m -> maxSalary == null || m.calculateSalary() <= maxSalary)
                .collect(Collectors.toList());
    }

    public List<Member> filterByRole(String role) {
        return members.stream()
                .filter(m -> m.getRole().equalsIgnoreCase(role))
                .collect(Collectors.toList());
    }

    public List<Member> filterByAgeRange(int minAge, int maxAge) {
        return members.stream()
                .filter(m -> m.getAge() >= minAge && m.getAge() <= maxAge)
                .collect(Collectors.toList());
    }

    public List<Member> filterByExperienceRange(int minExp, int maxExp) {
        return members.stream()
                .filter(m -> m.getExperience() >= minExp && m.getExperience() <= maxExp)
                .collect(Collectors.toList());
    }

    public List<Member> filterActiveMembers() {
        return members.stream()
                .filter(Member::isActive)
                .collect(Collectors.toList());
    }

    public List<Member> sort(String field, boolean ascending) {
        Comparator<Member> comparator;
        switch (field.toLowerCase()) {
            case "name":
                comparator = Comparator.comparing(Member::getName, String.CASE_INSENSITIVE_ORDER);
                break;
            case "age":
                comparator = Comparator.comparingInt(Member::getAge);
                break;
            case "experience":
                comparator = Comparator.comparingInt(Member::getExperience);
                break;
            case "salary":
                comparator = Comparator.comparingDouble(Member::calculateSalary);
                break;
            case "role":
                comparator = Comparator.comparing(Member::getRole);
                break;
            default:
                throw new IllegalArgumentException("Неизвестное поле: " + field);
        }
        if (!ascending) {
            comparator = comparator.reversed();
        }
        return members.stream().sorted(comparator).collect(Collectors.toList());
    }

    public List<Member> sortMulti(List<String> fields, List<Boolean> ascending) {
        Comparator<Member> comparator = null;
        for (int i = 0; i < fields.size(); i++) {
            String field = fields.get(i);
            boolean asc = ascending.get(i);
            Comparator<Member> fieldComparator;
            switch (field.toLowerCase()) {
                case "role":
                    fieldComparator = Comparator.comparing(Member::getRole);
                    break;
                case "name":
                    fieldComparator = Comparator.comparing(Member::getName, String.CASE_INSENSITIVE_ORDER);
                    break;
                case "age":
                    fieldComparator = Comparator.comparingInt(Member::getAge);
                    break;
                case "experience":
                    fieldComparator = Comparator.comparingInt(Member::getExperience);
                    break;
                case "salary":
                    fieldComparator = Comparator.comparingDouble(Member::calculateSalary);
                    break;
                default:
                    continue;
            }
            if (!asc) {
                fieldComparator = fieldComparator.reversed();
            }
            if (comparator == null) {
                comparator = fieldComparator;
            } else {
                comparator = comparator.thenComparing(fieldComparator);
            }
        }
        if (comparator == null) {
            return new ArrayList<>(members);
        }
        return members.stream().sorted(comparator).collect(Collectors.toList());
    }

    public Map<String, Long> getRoleStatistics() {
        return members.stream()
                .collect(Collectors.groupingBy(Member::getRole, Collectors.counting()));
    }

    public Map<String, Double> getAverageSalaryByRole() {
        return members.stream()
                .collect(Collectors.groupingBy(
                        Member::getRole,
                        Collectors.averagingDouble(Member::calculateSalary)
                ));
    }

    public Map<String, Double> getAverageAgeByRole() {
        return members.stream()
                .collect(Collectors.groupingBy(
                        Member::getRole,
                        Collectors.averagingInt(Member::getAge)
                ));
    }

    public double getAverageExperience() {
        return members.stream()
                .mapToInt(Member::getExperience)
                .average()
                .orElse(0);
    }

    public double getAverageAge() {
        return members.stream()
                .mapToInt(Member::getAge)
                .average()
                .orElse(0);
    }

    public double getAverageSalary() {
        return members.stream()
                .mapToDouble(Member::calculateSalary)
                .average()
                .orElse(0);
    }

    public Member getOldest() {
        return members.stream()
                .max(Comparator.comparingInt(Member::getAge))
                .orElse(null);
    }

    public Member getMostExperienced() {
        return members.stream()
                .max(Comparator.comparingInt(Member::getExperience))
                .orElse(null);
    }

    public Member getHighestPaid() {
        return members.stream()
                .max(Comparator.comparingDouble(Member::calculateSalary))
                .orElse(null);
    }

    public List<Member> getTopBySalary(int n) {
        return members.stream()
                .sorted((a, b) -> Double.compare(b.calculateSalary(), a.calculateSalary()))
                .limit(n)
                .collect(Collectors.toList());
    }

    public List<Member> getTopByExperience(int n) {
        return members.stream()
                .sorted((a, b) -> Integer.compare(b.getExperience(), a.getExperience()))
                .limit(n)
                .collect(Collectors.toList());
    }

    public Map<String, Integer> getAgeDistribution() {
        Map<String, Integer> distribution = new TreeMap<>();
        distribution.put("14-20", 0);
        distribution.put("21-25", 0);
        distribution.put("26-30", 0);
        distribution.put("31-35", 0);
        distribution.put("36+", 0);

        for (Member m : members) {
            int age = m.getAge();
            if (age <= 20) distribution.put("14-20", distribution.get("14-20") + 1);
            else if (age <= 25) distribution.put("21-25", distribution.get("21-25") + 1);
            else if (age <= 30) distribution.put("26-30", distribution.get("26-30") + 1);
            else if (age <= 35) distribution.put("31-35", distribution.get("31-35") + 1);
            else distribution.put("36+", distribution.get("36+") + 1);
        }
        return distribution;
    }

    public boolean transferPlayer(int playerId, String newTeam, double transferFee) {
        Member member = findById(playerId);
        if (!(member instanceof Player)) {
            return false;
        }
        Player player = (Player) member;
        String oldTeam = player.getTeam();
        player.setTeam(newTeam);

        TransferRecord record = new TransferRecord(player.getName(), oldTeam, newTeam, transferFee, LocalDate.now());
        transferHistory.addFirst(record);

        LoggerUtil.logTransfer(player.getName(), oldTeam, newTeam, transferFee);
        incrementOperation("TRANSFER");
        return true;
    }

    public List<String> getTransferHistory(String playerName) {
        return transferHistory.stream()
                .filter(r -> r.getPlayerName().equalsIgnoreCase(playerName))
                .map(TransferRecord::toString)
                .collect(Collectors.toList());
    }

    public LinkedList<TransferRecord> getAllTransferHistory() {
        return new LinkedList<>(transferHistory);
    }

    public List<TransferRecord> getTransfersByDateRange(LocalDate start, LocalDate end) {
        return transferHistory.stream()
                .filter(r -> !r.getDate().isBefore(start) && !r.getDate().isAfter(end))
                .collect(Collectors.toList());
    }

    public void addTrainingRecord(String memberName, Member.TrainingSession session) {
        trainingRecords.computeIfAbsent(memberName, k -> new ArrayList<>()).add(session);
    }

    public List<Member.TrainingSession> getTrainingRecords(String memberName) {
        return new ArrayList<>(trainingRecords.getOrDefault(memberName, new ArrayList<>()));
    }

    public Map<String, Integer> getTotalTrainingByMember() {
        Map<String, Integer> result = new HashMap<>();
        for (Member m : members) {
            result.put(m.getName(), m.getTotalTrainingMinutes());
        }
        return result;
    }

    public void recordSalaryPayment(int memberId, double amount) {
        salaryHistory.put(memberId, amount);
        incrementOperation("PAYMENT");
    }

    public Map<Integer, Double> getSalaryHistory() {
        return new HashMap<>(salaryHistory);
    }

    public double getTotalSalaryPayments() {
        return salaryHistory.values().stream()
                .mapToDouble(Double::doubleValue)
                .sum();
    }

    public List<Member> getAllMembers() {
        return new ArrayList<>(members);
    }

    public int getNextId() {
        return nextId++;
    }

    public int getTotalMembers() {
        return members.size();
    }

    public int getActiveMembersCount() {
        return (int) members.stream().filter(Member::isActive).count();
    }

    public Map<String, Long> getOperationCounts() {
        return new HashMap<>(operationCounts);
    }

    private void incrementOperation(String operation) {
        operationCounts.merge(operation, 1L, Long::sum);
    }

    public void clearAllData() {
        members.clear();
        salaryHistory.clear();
        trainingRecords.clear();
        transferHistory.clear();
        operationCounts.clear();
        LoggerUtil.log("ОЧИСТКА", "Все данные очищены");
    }

    public static class TransferRecord implements Serializable {
        private static final long serialVersionUID = 1L;
        private String playerName;
        private String fromTeam;
        private String toTeam;
        private double fee;
        private LocalDate date;

        public TransferRecord(String playerName, String fromTeam, String toTeam, double fee, LocalDate date) {
            this.playerName = playerName;
            this.fromTeam = fromTeam;
            this.toTeam = toTeam;
            this.fee = fee;
            this.date = date;
        }

        public String getPlayerName() {
            return playerName;
        }

        public String getFromTeam() {
            return fromTeam;
        }

        public String getToTeam() {
            return toTeam;
        }

        public double getFee() {
            return fee;
        }

        public LocalDate getDate() {
            return date;
        }

        @Override
        public String toString() {
            return String.format("%s: %s из %s в %s (%.2f руб.)",
                    date, playerName, fromTeam, toTeam, fee);
        }
    }
}
