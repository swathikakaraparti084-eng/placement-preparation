package com.placementtracker.ui;

import com.placementtracker.model.Company;
import com.placementtracker.model.MockTest;
import com.placementtracker.model.Task;
import com.placementtracker.storage.DataStore;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Tab;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/** Summary of preparation progress, applications and mock test performance. */
public class DashboardTab extends Tab {
    private final DataStore store;
    private final VBox root = new VBox(20);

    public DashboardTab(DataStore store) {
        super("Dashboard");
        setClosable(false);
        this.store = store;
        root.setPadding(new Insets(20));
        ScrollPane sp = new ScrollPane(root);
        sp.setFitToWidth(true);
        setContent(sp);
        refresh();
    }

    public void refresh() {
        root.getChildren().clear();
        LocalDate today = LocalDate.now();

        List<Task> tasks = store.getTasks();
        long total = tasks.size();
        long completed = tasks.stream().filter(Task::isCompleted).count();
        long overdue = tasks.stream().filter(t -> !t.isCompleted() && t.getDueDate().isBefore(today)).count();

        List<Company> companies = store.getCompanies();
        long applied = companies.stream().filter(c -> !c.getStatus().equals("Interested")).count();
        long offers = companies.stream().filter(c -> c.getStatus().equals("Selected")).count();

        List<MockTest> mocks = store.getMockTests();
        double avg = mocks.stream().mapToDouble(MockTest::getPercentage).average().orElse(0);

        Label heading = new Label("Placement Preparation Dashboard");
        heading.setStyle("-fx-font-size: 22px; -fx-font-weight: bold;");

        HBox cards = new HBox(15,
                card(completed + " / " + total, "Tasks completed"),
                card(String.valueOf(overdue), "Overdue tasks"),
                card(String.valueOf(companies.size()), "Companies tracked"),
                card(String.valueOf(applied), "Applications made"),
                card(String.valueOf(offers), "Offers / Selected"),
                card(mocks.isEmpty() ? "-" : String.format("%.1f%%", avg), "Avg. mock score"));

        double progress = total == 0 ? 0 : (double) completed / total;
        ProgressBar bar = new ProgressBar(progress);
        bar.setPrefWidth(450);
        Label progressLabel = new Label(String.format("Overall preparation progress: %.0f%%", progress * 100));

        Label upcomingHeading = new Label("Upcoming pending tasks");
        upcomingHeading.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");
        VBox upcoming = new VBox(6);
        List<Task> pending = tasks.stream()
                .filter(t -> !t.isCompleted())
                .sorted(Comparator.comparing(Task::getDueDate))
                .limit(5)
                .collect(Collectors.toList());
        if (pending.isEmpty()) {
            upcoming.getChildren().add(new Label("Nothing pending. Great work!"));
        }
        for (Task t : pending) {
            String tag = t.getDueDate().isBefore(today) ? "  (OVERDUE)" : "";
            upcoming.getChildren().add(new Label("• " + t.getDueDate() + "  -  " + t.getTitle()
                    + " [" + t.getCategory() + "]" + tag));
        }

        Label drivesHeading = new Label("Upcoming company drives");
        drivesHeading.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");
        VBox drives = new VBox(6);
        List<Company> upcomingDrives = companies.stream()
                .filter(c -> !c.getDriveDate().isBefore(today))
                .sorted(Comparator.comparing(Company::getDriveDate))
                .limit(5)
                .collect(Collectors.toList());
        if (upcomingDrives.isEmpty()) {
            drives.getChildren().add(new Label("No upcoming drives added."));
        }
        for (Company c : upcomingDrives) {
            drives.getChildren().add(new Label("• " + c.getDriveDate() + "  -  " + c.getName()
                    + " (" + c.getRole() + ") - " + c.getStatus()));
        }

        root.getChildren().addAll(heading, cards, progressLabel, bar,
                upcomingHeading, upcoming, drivesHeading, drives);
    }

    private VBox card(String value, String caption) {
        Label v = new Label(value);
        v.setStyle("-fx-font-size: 24px; -fx-font-weight: bold;");
        Label c = new Label(caption);
        VBox box = new VBox(5, v, c);
        box.setAlignment(Pos.CENTER);
        box.setPadding(new Insets(15));
        box.setPrefWidth(150);
        box.setStyle("-fx-background-color: #eef3fb; -fx-background-radius: 8; "
                + "-fx-border-color: #c5d3ea; -fx-border-radius: 8;");
        return box;
    }
}
