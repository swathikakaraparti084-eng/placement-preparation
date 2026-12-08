package com.placementtracker.storage;

import com.placementtracker.model.Company;
import com.placementtracker.model.MockTest;
import com.placementtracker.model.Task;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

/** Holds all app data in memory and saves it to files through {@link FileStorage}. */
public class DataStore {
    private final ObservableList<Task> tasks = FXCollections.observableArrayList();
    private final ObservableList<Company> companies = FXCollections.observableArrayList();
    private final ObservableList<MockTest> mockTests = FXCollections.observableArrayList();

    public DataStore() {
        tasks.addAll(FileStorage.loadTasks());
        companies.addAll(FileStorage.loadCompanies());
        mockTests.addAll(FileStorage.loadMockTests());
    }

    public ObservableList<Task> getTasks() { return tasks; }
    public ObservableList<Company> getCompanies() { return companies; }
    public ObservableList<MockTest> getMockTests() { return mockTests; }

    public void save() {
        FileStorage.saveTasks(tasks);
        FileStorage.saveCompanies(companies);
        FileStorage.saveMockTests(mockTests);
    }
}
