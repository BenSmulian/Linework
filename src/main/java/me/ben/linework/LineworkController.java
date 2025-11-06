package me.ben.linework;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import me.ben.linework.classes.Dot;

import java.util.ArrayList;
import java.util.List;

public class LineworkController {
    @FXML
    private Label welcomeText;

    @FXML
    protected void onHelloButtonClick() {
        welcomeText.setText("Welcome to JavaFX Application!");
    }


}