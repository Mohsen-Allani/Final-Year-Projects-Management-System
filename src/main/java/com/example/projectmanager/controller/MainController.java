package com.example.projectmanager.controller;

import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Button;

import java.util.LinkedHashMap;
import java.util.Map;

/** Main screen: the side menu and the page it shows. */
public class MainController {
    private static final String SELECTED = "selected";

    @FXML private Button homeButton;
    @FXML private Button studentButton;
    @FXML private Button teacherButton;
    @FXML private Button projectButton;
    @FXML private Button juryButton;
    @FXML private Button defenseButton;

    // Each page is included in main.fxml, which gives both its content and its controller.
    @FXML private Node home;
    @FXML private Node student;
    @FXML private Node teacher;
    @FXML private Node project;
    @FXML private Node jury;
    @FXML private Node defense;
    @FXML private HomeController homeController;
    @FXML private StudentController studentController;
    @FXML private TeacherController teacherController;
    @FXML private ProjectController projectController;
    @FXML private JuryController juryController;
    @FXML private DefenseController defenseController;

    private record Entry(Node content, Page page) {
    }

    private final Map<Button, Entry> menu = new LinkedHashMap<>();

    @FXML
    private void initialize() {
        menu.put(homeButton, new Entry(home, homeController));
        menu.put(studentButton, new Entry(student, studentController));
        menu.put(teacherButton, new Entry(teacher, teacherController));
        menu.put(projectButton, new Entry(project, projectController));
        menu.put(juryButton, new Entry(jury, juryController));
        menu.put(defenseButton, new Entry(defense, defenseController));
        open(homeButton);
    }

    @FXML
    private void switchPage(ActionEvent event) {
        open((Button) event.getSource());
    }

    @FXML
    private void quit() {
        Platform.exit();
    }

    private void open(Button selected) {
        menu.forEach((button, entry) -> {
            entry.content().setVisible(button == selected);
            button.getStyleClass().remove(SELECTED);
        });
        selected.getStyleClass().add(SELECTED);
        menu.get(selected).page().refresh();
    }
}
