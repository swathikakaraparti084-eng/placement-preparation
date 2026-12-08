package com.placementtracker.model;

import java.time.LocalDate;

/** Result of a mock test / practice assessment. */
public class MockTest {
    private final String name;
    private final String type;
    private final LocalDate date;
    private final double score;
    private final double maxScore;

    public MockTest(String name, String type, LocalDate date, double score, double maxScore) {
        this.name = name;
        this.type = type;
        this.date = date;
        this.score = score;
        this.maxScore = maxScore;
    }

    public String getName() { return name; }
    public String getType() { return type; }
    public LocalDate getDate() { return date; }
    public double getScore() { return score; }
    public double getMaxScore() { return maxScore; }

    public double getPercentage() {
        return maxScore <= 0 ? 0 : (score / maxScore) * 100.0;
    }

    public String getPercentText() {
        return String.format("%.1f%%", getPercentage());
    }
}
