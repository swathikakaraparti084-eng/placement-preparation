# Placement Preparation Tracker

A desktop application built with **Java + JavaFX** that helps students organise their campus placement preparation.
Data is stored using **Java File I/O** (plain text files in the `data/` folder) - no database required.

## Features
- **Dashboard** - progress bar, overdue tasks, applications, offers, average mock score, upcoming tasks and drives
- **Preparation Tasks** - add / edit / delete tasks by category, due date and status; search and filter
- **Companies** - track company, role, package, drive date and application status
- **Mock Tests** - record scores and see percentages

## Requirements
- JDK 17 or later
- Maven 3.8+

## Run
```bash
mvn clean javafx:run
```

## Project structure
```
src/main/java/com/placementtracker/
  Main.java                  - application entry point
  model/                     - Task, Company, MockTest
  storage/                   - FileStorage (File I/O), DataStore (in-memory lists)
  ui/                        - DashboardTab, TasksTab, CompaniesTab, MockTestsTab, UiUtil
```

## Team
Kakaraparti Swathi, Kakarla Swathi, Kanakala Sai Naga Sindhu, Jinka Saranya, Kandi Anjani Sathwika
