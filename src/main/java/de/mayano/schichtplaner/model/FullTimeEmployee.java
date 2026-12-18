package de.mayano.schichtplaner.model;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

@Entity
@DiscriminatorValue("FULL_TIME")
public class FullTimeEmployee extends Employee {

    @Column(name = "monthly_salary")
    private Double monthlySalary;

    protected FullTimeEmployee() {
    }

    public FullTimeEmployee(String name, int maxWeeklyHours, Double monthlySalary) {
        super(name, maxWeeklyHours);
        this.monthlySalary = monthlySalary;
    }

    @Override
    public double calculatePay(int hoursWorked) {
        return monthlySalary != null ? monthlySalary : 0.0;
    }

    public Double getMonthlySalary() {
        return monthlySalary;
    }

    public void setMonthlySalary(Double monthlySalary) {
        this.monthlySalary = monthlySalary;
    }
}
