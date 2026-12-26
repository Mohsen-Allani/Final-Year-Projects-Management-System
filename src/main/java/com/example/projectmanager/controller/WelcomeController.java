package com.example.projectmanager.controller;

import com.example.projectmanager.App;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;

import java.io.IOException;

/** Welcome screen: opens the main screen. */
public class WelcomeController {

    @FXML
    private void openMainScreen(ActionEvent event) throws IOException {
        Parent root = FXMLLoader.load(App.class.getResource("main.fxml"));
        ((Node) event.getSource()).getScene().setRoot(root);
    }
}
