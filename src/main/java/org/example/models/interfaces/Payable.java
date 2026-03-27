package org.example.models.interfaces;

public interface Payable {
    double calculateSalary();
    void setBaseSalary(double baseSalary);
    double getBaseSalary();
    void processPayment();
    String getPaymentInfo();
}
