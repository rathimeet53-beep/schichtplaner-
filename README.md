# Schichtplaner – Shift Scheduling & Payroll System

A full-stack web application built with **Java 21**, **Spring Boot**, and **MySQL** that automatically generates conflict-free weekly shift schedules (21 shifts/week) for hotel teams while enforcing German labor law rules.

## Features

- **Automated 21-Shift Scheduling:** Uses a **backtracking algorithm** (most-constrained-shift-first heuristic) to assign Early (06:00–14:00), Late (14:00–22:00), and Night (22:00–06:00) shifts across all 7 days.
- **Labor Law Compliance:** Strictly enforces the **11-hour minimum rest period** between shifts and respects each employee's **maximum weekly hours**.
- **Descriptive Error Handling:** Reports the exact reason a schedule cannot be generated (e.g., insufficient team capacity, zero availability for a specific shift, or rest-rule conflicts).
- **Employee & Availability Management:** Add/remove full-time and part-time employees and toggle individual shift availability via a REST API and browser UI.
- **Dynamic Payroll Summary:** Calculates weekly hours and pay summaries for both full-time (salaried) and part-time (hourly) staff.
- **Demo Data Seeding:** Automatically loads sample staff and availability on startup when the database is empty (`DataInitializer`).

## Tech Stack

- **Backend:** Java 21, Spring Boot, Spring Data JPA, Hibernate
- **Database:** MySQL
- **Frontend:** Vanilla HTML, CSS, JavaScript (served directly by Spring Boot)
- **Tools:** Maven, Git, IntelliJ IDEA

## Project Structure

```text
src/main/java/de/mayano/schichtplaner/
├── controller/   # REST API endpoints (EmployeeController, PlanController)
├── domain/       # Enums & core domain types (ShiftType)
├── model/        # JPA entities (Employee, FullTimeEmployee, PartTimeEmployee, Availability, ShiftAssignment)
├── repository/   # Spring Data JPA repositories
├── service/      # Scheduling solver (PlanService) & payroll calculation (PayrollService)
└── DataInitializer.java
src/main/resources/static/
└── index.html    # Browser UI
