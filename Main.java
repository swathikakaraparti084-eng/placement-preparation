package com.placementtracker;

import com.placementtracker.storage.DataStore;
import com.placementtracker.ui.CompaniesTab;
import com.placementtracker.ui.DashboardTab;
import com.placementtracker.ui.MockTestsTab;
import com.placementtracker.ui.TasksTab;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.TabPane;
import javafx.stage.Stage;

/** Entry point of the Placement Preparation Tracker (JavaFX). */
public class Main extends Application {

    @Override
    public void start(Stage stage) {
        DataStore store = new DataStore();

        DashboardTab dashboard = new DashboardTab(store);
        Runnable onChange = dashboard::refresh;

        TabPane tabs = new TabPane(
                dashboard,
                new TasksTab(store, onChange),
                new CompaniesTab(store, onChange),
                new MockTestsTab(store, onChange));

        stage.setTitle("Placement Preparation Tracker");
        stage.setScene(new Scene(tabs, 960, 620));
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
