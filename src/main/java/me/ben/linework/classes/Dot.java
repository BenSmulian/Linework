package me.ben.linework.classes;

import javafx.scene.layout.AnchorPane;

public class Dot {
    protected double x;
    protected double y;
    protected AnchorPane assignedDot;

    private void updateRadius() {
        double radius = Math.min(assignedDot.getWidth(), assignedDot.getHeight()) / 2;
        assignedDot.setStyle(String.format("""
            -fx-background-color: black;
            -fx-background-radius: %.1f;
        """, radius));
    }

    public Dot(double x, double y) {
        this.x = x;
        this.y = y;

        assignedDot = new AnchorPane();
        assignedDot.setStyle("-fx-background-color: black;");
        assignedDot.setPrefHeight(20);
        assignedDot.setPrefWidth(20);

        assignedDot.setLayoutX(x);
        assignedDot.setLayoutY(y);

        assignedDot.widthProperty().addListener((obs, oldVal, newVal) -> updateRadius());
        assignedDot.heightProperty().addListener((obs, oldVal, newVal) -> updateRadius());

        assignedDot.hoverProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal) {
                double radius = Math.min(assignedDot.getWidth(), assignedDot.getHeight()) / 2;
                assignedDot.setStyle(String.format("""
            -fx-background-color: gray;
            -fx-background-radius: %.1f;
        """, radius));
            } else {
                double radius = Math.min(assignedDot.getWidth(), assignedDot.getHeight()) / 2;
                assignedDot.setStyle(String.format("""
            -fx-background-color: black;
            -fx-background-radius: %.1f;
        """, radius));
            }
        });

        assignedDot.getStyleClass().add("dot");
    }

    public double getX() { return x; }
    public double getY() { return y; }

    public void setX(double x) { this.x = x; }
    public void setY(double y) { this.y = y; }

    public void set(double x, double y) {
        this.x = x;
        this.y = y;
    }

    public AnchorPane getAssignedDot() {
        return assignedDot;
    }
}
