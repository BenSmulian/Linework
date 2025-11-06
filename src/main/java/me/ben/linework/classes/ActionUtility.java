package me.ben.linework.classes;

import javafx.scene.layout.AnchorPane;
import javafx.scene.shape.Line;
import javafx.scene.shape.Polygon;
import me.ben.linework.App;
import me.ben.linework.LineworkApplication;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class ActionUtility {
    protected String actionType;
    protected List<Dot> dotList;
    protected List<ConnectionLine> lines;
    protected HashMap<Dot, Vector2D> newPositions;
    protected HashMap<Dot, Vector2D> oldPositions;
    protected Polygon polygon;

    public ActionUtility(String actionType, List<Dot> dotList, HashMap<Dot, Vector2D> oldPositions, List<ConnectionLine> lines, Polygon polygon) {
        this.actionType = actionType;
        this.dotList = dotList;
        this.newPositions = new HashMap<>();
        this.oldPositions = oldPositions;
        this.lines = lines;
        this.polygon = polygon;

        if (dotList != null) {
            for (Dot dot : dotList) {
                Vector2D pos = new Vector2D(dot.getAssignedDot().getLayoutX(), dot.getAssignedDot().getLayoutY());

                this.newPositions.put(dot, pos);
            }
        }
    }

    public void ApplyAction() {
        if (actionType.equals("Move")) {
            for (Dot dot : dotList) {
                dot.getAssignedDot().setLayoutX(newPositions.get(dot).getX());
                dot.getAssignedDot().setLayoutY(newPositions.get(dot).getY());
            }
        } else if (actionType.equals("PlaceDot")) {
            for (Dot dot : dotList) {
                LineworkApplication.getInstance().getDots().add(dot);

                AnchorPane root = (AnchorPane) LineworkApplication.getScene().getRoot();

                System.out.println(dot.getAssignedDot());
                LineworkApplication.getDotGroup().getChildren().add(dot.getAssignedDot());

                dot.getAssignedDot().setLayoutX(newPositions.get(dot).getX());
                dot.getAssignedDot().setLayoutY(newPositions.get(dot).getY());
            }
        } else if (actionType.equals("PlaceLine")) {
            for (ConnectionLine line : lines) {
                LineworkApplication.getDotGroup().getChildren().add(line.getLine());
            }
        } else if (actionType.equals("DeleteLine")) {
            for (ConnectionLine line : lines) {
                LineworkApplication.getDotGroup().getChildren().remove(line.getLine());
            }
        } else if (actionType.equals("DeleteDot")) {
            for (Dot dot : dotList) {

                LineworkApplication.getDotGroup().getChildren().remove(dot.getAssignedDot());

                for (ConnectionLine line : lines) {
                    if (line.getStart() == dot || line.getEnd() == dot) {
                        LineworkApplication.getDotGroup().getChildren().remove(line.getLine());
                    }
                }
            }
        } else if (actionType.equals("PlacePolygon")) {
            LineworkApplication.getDotGroup().getChildren().add(polygon);
        }
    }

    public void RevertAction() {
        if (actionType.equals("Move")) {
            for (Dot dot : dotList) {
                dot.getAssignedDot().setLayoutX(oldPositions.get(dot).getX());
                dot.getAssignedDot().setLayoutY(oldPositions.get(dot).getY());
            }
        } else if (actionType.equals("PlaceDot")) {
            for (Dot dot : dotList) {

                AnchorPane root = (AnchorPane) LineworkApplication.getScene().getRoot();

                LineworkApplication.getDotGroup().getChildren().remove(dot.getAssignedDot());
            }
        } else if (actionType.equals("PlaceLine")) {
            for (ConnectionLine line : lines) {
                AnchorPane root = (AnchorPane) LineworkApplication.getScene().getRoot();

                LineworkApplication.getDotGroup().getChildren().remove(line.getLine());
            }
        } else if (actionType.equals("DeleteLine")) {
            for (ConnectionLine line : lines) {
                AnchorPane root = (AnchorPane) LineworkApplication.getScene().getRoot();

                LineworkApplication.getDotGroup().getChildren().add(line.getLine());
            }
        }  else if (actionType.equals("DeleteDot")) {
            for (Dot dot : dotList) {
                LineworkApplication.getInstance().getDots().add(dot);
                App.print("Why didn't it replace");

                AnchorPane root = (AnchorPane) LineworkApplication.getScene().getRoot();

                LineworkApplication.getDotGroup().getChildren().add(dot.getAssignedDot());

                for (ConnectionLine line : lines) {
                    if (line.getStart() == dot || line.getEnd() == dot) {
                        root.getChildren().add(line.getLine());
                    }
                }
            }
        } else if (actionType.equals("PlacePolygon")) {
            LineworkApplication.getDotGroup().getChildren().remove(polygon);
        }
    }
}
