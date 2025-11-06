package me.ben.linework;

import com.almasb.fxgl.entity.action.Action;
import javafx.animation.AnimationTimer;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Point2D;
import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.input.KeyCode;
import javafx.scene.input.MouseButton;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Line;
import javafx.scene.shape.Polygon;
import javafx.stage.Stage;
import me.ben.linework.classes.ActionUtility;
import me.ben.linework.classes.AreaFill;
import me.ben.linework.classes.ConnectionLine;
import me.ben.linework.classes.Dot;

import java.io.IOException;
import java.io.PrintStream;
import java.util.*;
import java.util.stream.Collectors;

public class LineworkApplication extends Application {
    private boolean running = true;
    private Stage stage;
    private static Scene scene;
    private Dot selectedDot;
    private static LineworkApplication instance;
    private static List<ActionUtility> actions = new ArrayList<>();

    private List<Dot> dots = new ArrayList<>();
    private static Group dotGroup = new Group();
    private List<ConnectionLine> lines = new ArrayList<>();
    private int currentActionIndex = 0;
    private double currentScale = 1.0;
    final ObjectProperty<Point2D> lastMouse = new SimpleObjectProperty<>();
    private AreaFill currentAreaFill;
    private List<AreaFill> areaFillList = new ArrayList<>();

    @Override
    public void start(Stage stage) throws IOException {

        instance = this;
        this.stage = stage;
        FXMLLoader fxmlLoader = new FXMLLoader(LineworkApplication.class.getResource("linework-view.fxml"));
        Scene scene = new Scene(fxmlLoader.load(), 640, 480);
        this.scene = scene;
        stage.setTitle("Linework!");
        stage.setScene(scene);
        stage.show();

        AnchorPane root = (AnchorPane) scene.getRoot();
        root.getChildren().add(dotGroup);

        scene.setOnMousePressed(event -> {
            Point2D current = new Point2D(event.getSceneX(), event.getSceneY());
            lastMouse.set(current);

            // Detect if control is held and user clicked a dot
            if (event.isControlDown() && event.getButton() == MouseButton.PRIMARY) {
                Node clickedNode = (Node) event.getTarget();
                if (clickedNode instanceof AnchorPane dotNode) {
                    for (Dot d : dots) {
                        if (d.getAssignedDot() == dotNode) {
                            selectedDot = d;
                            break;
                        }
                    }
                } else {
                    selectedDot = null;
                }
            }
        });

        scene.setOnMouseDragged(event -> {
            // ---- SHIFT + DRAG: move whole group ----
            if (event.getButton() == MouseButton.PRIMARY && event.isShiftDown()) {
                Point2D current = new Point2D(event.getSceneX(), event.getSceneY());
                Point2D previous = lastMouse.get();

                if (previous != null) {
                    Point2D delta = current.subtract(previous);
                    dotGroup.setTranslateX(dotGroup.getTranslateX() + delta.getX());
                    dotGroup.setTranslateY(dotGroup.getTranslateY() + delta.getY());
                }

                lastMouse.set(current);
            }

            // ---- CTRL + DRAG: move a specific dot ----
            else if (event.getButton() == MouseButton.PRIMARY && event.isControlDown()) {
                if (selectedDot == null) return;

                Point2D current = new Point2D(event.getSceneX(), event.getSceneY());
                Point2D previous = lastMouse.get();

                if (previous != null) {
                    Point2D delta = current.subtract(previous);
                    AnchorPane dotNode = selectedDot.getAssignedDot();
                    dotNode.setLayoutX(dotNode.getLayoutX() + delta.getX());
                    dotNode.setLayoutY(dotNode.getLayoutY() + delta.getY());
                }

                lastMouse.set(current);
            }
        });

        scene.setOnScroll(event -> {
            if (event.getDeltaY() > 0 && currentScale < 5.0) {
                currentScale *= 1.1;
                scaleView(1.1);
            } else if (event.getDeltaY() < 0 && currentScale > 0.2) {
                currentScale *= 0.9;
                scaleView(0.9);
            }
        });

        scene.setOnMouseClicked(event -> {
            Node clickedNode = (Node) event.getTarget();

            if (event.getButton() == MouseButton.SECONDARY){

                if (clickedNode instanceof AnchorPane dotNode) {
                    for (Dot dot : dots) {
                        if (dot.getAssignedDot() == dotNode) {
                            dots.remove(dot);
                            List<ConnectionLine> linesToRemove = new ArrayList<>();
                            dotGroup.getChildren().remove(dot.getAssignedDot());

                            for (ConnectionLine line : lines) {
                                if (line.getStart() == dot || line.getEnd() == dot) {
                                    linesToRemove.add(line);
                                }
                            }
                            for (ConnectionLine line : linesToRemove) {
                                dotGroup.getChildren().remove(line.getLine());
                            }

                            ActionUtility action = new ActionUtility("DeleteDot", new ArrayList<>(List.of(dot)), null, linesToRemove, null);

                            for (int i = currentActionIndex; i < actions.size(); i++) {
                                actions.remove(i);
                            }

                            for (AreaFill areaFill : areaFillList) {
                                if (areaFill.getDots().contains(dot)) {
                                    areaFill.getDots().remove(dot);
                                    areaFill.refreshPoints();
                                }
                            }

                            actions.add(action);
                            currentActionIndex ++;
                            break;
                        }
                    }
                }

                if (clickedNode instanceof Line lineNode) {
                    for (ConnectionLine line : lines) {
                        if (line.getLine() == lineNode) {
                            dotGroup.getChildren().remove(line.getLine());

                            ActionUtility action = new ActionUtility("DeleteLine", null, null, new ArrayList<>(List.of(line)), null);

                            for (int i = currentActionIndex; i < actions.size(); i++) {
                                actions.remove(i);
                            }

                            actions.add(action);
                            currentActionIndex ++;
                            break;
                        }
                    }
                }

                return;
            }

            if (event.getButton() != MouseButton.PRIMARY) return;

            Point2D mouseScene = new Point2D(event.getSceneX(), event.getSceneY());
            Point2D groupScene = dotGroup.localToScene(0, 0); // top-left of the group
            lastMouse.set(mouseScene.subtract(groupScene));

            if ((clickedNode == scene.getRoot() && clickedNode instanceof AnchorPane && !event.isControlDown() && !event.isShiftDown())
                    || (clickedNode instanceof Polygon && !event.isControlDown())) {
                Dot newDot = CreateDot(event.getX(), event.getY());

                ActionUtility action = new ActionUtility("PlaceDot", new ArrayList<>(List.of(new Dot[] {
                    newDot
                })), null, null, null);

                for (int i = currentActionIndex; i < actions.size(); i++) {
                    actions.remove(i);
                }

                actions.add(action);
                currentActionIndex ++;
                return;
            }

            if (clickedNode instanceof AnchorPane dotNode) {
                Dot dot = null;
                for (Dot d : dots) {
                    if (d.getAssignedDot() == dotNode) {
                        dot = d;
                        break;
                    }
                }

                if (dot == null) return;

                if (currentAreaFill != null && dotGroup.getChildren().contains(dot.getAssignedDot())) {
                    currentAreaFill.addDot(dot);
                    return;
                }

                if (selectedDot == null) {
                    selectedDot = dot;
                    return;
                }

                if (selectedDot != dot && dotGroup.getChildren().contains(selectedDot.getAssignedDot())) {
                    ConnectionLine newLine = CreateLine(dot, selectedDot);
                    ActionUtility action = new ActionUtility("PlaceLine", null, null, new ArrayList<>(List.of(new ConnectionLine[] {
                            newLine
                    })), null);

                    for (int i = currentActionIndex; i < actions.size(); i++) {
                        actions.remove(i);
                    }

                    actions.add(action);
                    currentActionIndex ++;
                }

                selectedDot = dot;
            }
        });

        scene.setOnKeyReleased(event -> {
            if (event.getCode() == KeyCode.F) {
                if (currentAreaFill != null) {
                    areaFillList.add(currentAreaFill);

                    ActionUtility action = new ActionUtility("PlacePolygon", null, null, null, currentAreaFill.getPolygon());

                    for (int i = currentActionIndex; i < actions.size(); i++) {
                        actions.remove(i);
                    }

                    actions.add(action);
                    currentActionIndex ++;

                    currentAreaFill = null;
                }
            }
        });

        scene.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.F) {
                if (currentAreaFill == null)
                    currentAreaFill = new AreaFill(new ArrayList<>(), Color.RED);

            }

            if (event.isAltDown()) {
                selectedDot = null;
            }
            if (event.isControlDown()) {
                if (event.getCode() == KeyCode.Z) {
                    if (currentActionIndex <= 0) return;
                    ActionUtility lastAction = actions.get(currentActionIndex - 1);

                    if (lastAction == null) return;

                    lastAction.RevertAction();
                    currentActionIndex --;
                } else if (event.getCode() == KeyCode.Y) {
                    if (currentActionIndex > actions.size() - 1) return;
                    ActionUtility lastAction = actions.get(currentActionIndex);

                    if (lastAction == null) return;

                    lastAction.ApplyAction();
                    currentActionIndex ++;

                }
            }
        });

        AnimationTimer timer = new AnimationTimer() {
            @Override
            public void handle(long now) {
                for (ConnectionLine line : lines) {
                    line.refreshStyle();
                }

                for (AreaFill areaFill : areaFillList) {
                    areaFill.refreshPoints();
                }

                /*Collection<AnchorPane> newCollection = dots.stream()
                        .map(Dot::getAssignedDot)
                        .toList();

                dotGroup.getChildren().setAll(newCollection); // safer than addAll for repeated updates*/
            }
        };
        timer.start();
    }

    @Override
    public void stop() {
        running = false;
    }

    public static void main(String[] args) {
        launch();
    }

    public Dot CreateDot(double x, double y) {
        Dot newDot = new Dot(x, y);
        AnchorPane root = (AnchorPane) scene.getRoot();

        dots.add(newDot);
        dotGroup.getChildren().add(newDot.getAssignedDot());

        Point2D local = dotGroup.sceneToLocal(x, y);
        newDot.getAssignedDot().setLayoutX(local.getX());
        newDot.getAssignedDot().setLayoutY(local.getY());
        return newDot;
    }

    public ConnectionLine CreateLine(Dot dot1, Dot dot2) {
        ConnectionLine newLine = new ConnectionLine(dot1, dot2);

        AnchorPane root = (AnchorPane) scene.getRoot();
        dotGroup.getChildren().add(newLine.getLine());

        lines.add(newLine);
        return newLine;
    }

    public List<Dot> getDots() {
        return dots;
    }

    public static LineworkApplication getInstance() {
        return instance;
    }

    public static Scene getScene() {
        return scene;
    }

    private Point2D findCenterOfDots(List<Dot> providedDots) {
        double sumX = 0;
        double sumY = 0;

        for (Dot dot : providedDots) {
            sumX += dot.getAssignedDot().getLayoutX();
            sumY += dot.getAssignedDot().getLayoutY();
        }

        double avgX = sumX / providedDots.size();
        double avgY = sumY / providedDots.size();

        return new Point2D(avgX, avgY);
    }

    private void scaleView(double factor) {
        Point2D center = findCenterOfDots(dots);

        for (Dot dot : dots) {
            Point2D scaledCenter = scaleAround(new Point2D(dot.getAssignedDot().getLayoutX(), dot.getAssignedDot().getLayoutY()), center, factor);

            dot.getAssignedDot().setLayoutX(scaledCenter.getX());
            dot.getAssignedDot().setLayoutY(scaledCenter.getY());
        }
    }

    public static Group getDotGroup() {
        return dotGroup;
    }

    private Point2D scaleAround(Point2D point, Point2D center, double factor) {
        return center.add(point.subtract(center).multiply(factor));
    }
}