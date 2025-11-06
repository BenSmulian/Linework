package me.ben.linework.classes;

import javafx.scene.paint.Color;
import javafx.scene.shape.Polygon;
import me.ben.linework.LineworkApplication;

import java.util.List;

public class AreaFill {
    private final List<Dot> dots;
    private final Polygon polygon;

    public AreaFill(List<Dot> dots, Color color) {
        this.dots = dots;
        this.polygon = new Polygon();
        polygon.setFill(color);
        polygon.setOpacity(0.25);

        refreshPoints();
        LineworkApplication.getDotGroup().getChildren().add(polygon);
    }

    public Polygon getPolygon() {
        return polygon;
    }

    public void addDot(Dot dot) {
        if (dots.contains(dot)) return;
        dots.add(dot);
        refreshPoints();
    }

    public void setColor(Color color) {
        polygon.setFill(color);
    }

    public void refreshPoints() {
        if (dots.size() < 3) {
            polygon.setVisible(false);
            return;
        }
        polygon.setVisible(true);
        polygon.getPoints().clear();
        for (Dot dot : dots) {
            polygon.getPoints().addAll(
                    dot.getAssignedDot().getLayoutX() + dot.getAssignedDot().getPrefWidth() / 2,
                    dot.getAssignedDot().getLayoutY() + dot.getAssignedDot().getPrefHeight() / 2
            );
            polygon.toBack();
        }
    }

    public List<Dot> getDots() {
        return dots;
    }
}
