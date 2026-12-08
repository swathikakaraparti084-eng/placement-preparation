package com.placementtracker.model;

import java.time.LocalDate;

/** A single preparation task (e.g. "Solve 20 array problems"). */
public class Task {
    private final String category;
    private final String title;
    private final LocalDate dueDate;
    private final String status;
    private final String notes;

    public Task(String category, String title, LocalDate dueDate, String status, String notes) {
        this.category = category;
        this.title = title;
        this.dueDate = dueDate;
        this.status = status;
        this.notes = notes;
    }

    public String getCategory() { return category; }
    public String getTitle() { return title; }
    public LocalDate getDueDate() { return dueDate; }
    public String getStatus() { return status; }
    public String getNotes() { return notes; }

    public boolean isCompleted() { return "Completed".equals(status); }
}
