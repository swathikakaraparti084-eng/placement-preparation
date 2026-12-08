package com.placementtracker.model;

import java.time.LocalDate;

/** A company the student is tracking for campus placements. */
public class Company {
    private final String name;
    private final String role;
    private final String packageLpa;
    private final LocalDate driveDate;
    private final String status;
    private final String notes;

    public Company(String name, String role, String packageLpa, LocalDate driveDate, String status, String notes) {
        this.name = name;
        this.role = role;
        this.packageLpa = packageLpa;
        this.driveDate = driveDate;
        this.status = status;
        this.notes = notes;
    }

    public String getName() { return name; }
    public String getRole() { return role; }
    public String getPackageLpa() { return packageLpa; }
    public LocalDate getDriveDate() { return driveDate; }
    public String getStatus() { return status; }
    public String getNotes() { return notes; }
}
