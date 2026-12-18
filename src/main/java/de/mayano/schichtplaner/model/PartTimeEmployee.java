package de.mayano.schichtplaner.model;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

@Entity
@DiscriminatorValue("PART_TIME")
public class PartTimeEmployee extends Employee {

    @Column(name = "hourly_rate")
    private Double hourlyRate;

    protected PartTimeEmployee() {
    }

    public PartTimeEmployee(String name, int maxWeeklyHours, Double hourlyRate) {
        super(name, maxWeeklyHours);
        this.hourlyRate = hourlyRate;
    }

    @Override
    public double calculatePay(int hoursWorked) {
        return hourlyRate != null ? hourlyRate * hoursWorked : 0.0;
    }

    public Double getHourlyRate() {
        return hourlyRate;
    }

    public void setHourlyRate(Double hourlyRate) {
        this.hourlyRate = hourlyRate;
    }
}
