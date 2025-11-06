package me.ben.linework.classes;

import javafx.geometry.Point2D;
import javafx.scene.layout.AnchorPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Line;
import me.ben.linework.LineworkApplication;

public class ConnectionLine {
    private Dot start;
    private Dot end;
    private Line line;

    public ConnectionLine(Dot start, Dot end) {
        this.start = start;
        this.end = end;

        line = new Line();
        line.getStyleClass().add("line");

        line.setStyle("-fx-background-color: black;");
        line.toBack();
    }

    public void refreshStyle() {

        // Get positions of dot centers
        double startX = start.getAssignedDot().getLayoutX() + start.getAssignedDot().getPrefWidth() / 2;
        double startY = start.getAssignedDot().getLayoutY() + start.getAssignedDot().getPrefHeight() / 2;
        double endX = end.getAssignedDot().getLayoutX() + end.getAssignedDot().getPrefWidth() / 2;
        double endY = end.getAssignedDot().getLayoutY() + end.getAssignedDot().getPrefHeight() / 2;

        // Set line start and end points
        line.setStartX(startX);
        line.setStartY(startY);
        line.setEndX(endX);
        line.setEndY(endY);


        // Set visual properties
        line.setStrokeWidth(6);  // thickness of the line
        line.setStroke(Color.BLACK); // line color
        line.toBack();
    }


    public Dot getEnd() {
        return end;
    }

    public Dot getStart() {
        return start;
    }

    public Line getLine() {
        return line;
    }
}
