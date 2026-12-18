package de.mayano.schichtplaner.model;

import jakarta.persistence.*;

@Entity
@Table(name = "employee")
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "type")
public abstract class Employee {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(name = "max_weekly_hours", nullable = false)
    private int maxWeeklyHours;

    protected Employee() {
    }

    protected Employee(String name, int maxWeeklyHours) {
        this.name = name;
        this.maxWeeklyHours = maxWeeklyHours;
    }

    public abstract double calculatePay(int hoursWorked);

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getMaxWeeklyHours() {
        return maxWeeklyHours;
    }

    public void setMaxWeeklyHours(int maxWeeklyHours) {
        this.maxWeeklyHours = maxWeeklyHours;
    }
}
