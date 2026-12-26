package com.example.projectmanager.controller;

import com.example.projectmanager.database.TeacherTable;
import com.example.projectmanager.model.Teacher;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

import java.util.List;

/** Teachers page: add, edit, delete and search. */
public class TeacherController extends Page {
    private static final List<String> POSITIONS = List.of(
            "Assistant",
            "Assistant Professor",
            "Associate Professor",
            "Full Professor");

    @FXML private TextField idField;
    @FXML private TextField lastNameField;
    @FXML private TextField firstNameField;
    @FXML private TextField emailField;
    @FXML private ComboBox<String> positionList;
    @FXML private TextField searchField;
    @FXML private TableView<Teacher> table;
    @FXML private TableColumn<Teacher, String> idColumn;
    @FXML private TableColumn<Teacher, String> lastNameColumn;
    @FXML private TableColumn<Teacher, String> firstNameColumn;
    @FXML private TableColumn<Teacher, String> emailColumn;
    @FXML private TableColumn<Teacher, String> positionColumn;

    @FXML
    private void initialize() {
        bind(idColumn, Teacher::getId);
        bind(lastNameColumn, Teacher::getLastName);
        bind(firstNameColumn, Teacher::getFirstName);
        bind(emailColumn, Teacher::getEmail);
        bind(positionColumn, Teacher::getPosition);
        fill(positionList, POSITIONS);
        keepPrompt(positionList);
        table.getSelectionModel().selectedItemProperty().addListener((list, before, selected) -> show(selected));
        searchField.textProperty().addListener((field, before, after) -> refresh());
    }

    @Override
    void refresh() {
        run(() -> table.setItems(FXCollections.observableArrayList(TeacherTable.search(text(searchField)))));
    }

    @FXML
    private void add() {
        Teacher teacher = readForm();
        if (teacher == null) {
            return;
        }
        run(() -> {
            if (TeacherTable.exists(teacher.getId())) {
                error("This ID already exists", null);
                return;
            }
            TeacherTable.add(teacher);
            finish("Teacher added");
        });
    }

    @FXML
    private void edit() {
        Teacher teacher = readForm();
        if (teacher == null) {
            return;
        }
        run(() -> {
            if (!TeacherTable.exists(teacher.getId())) {
                error("No teacher has this ID", null);
                return;
            }
            TeacherTable.update(teacher);
            finish("Teacher updated");
        });
    }

    @FXML
    private void delete() {
        String id = text(idField);
        run(() -> {
            if (!TeacherTable.exists(id)) {
                error("No teacher has this ID", "Select a teacher in the table or enter an ID.");
            } else if (confirm("Delete this teacher?", null)) {
                TeacherTable.delete(id);
                finish("Teacher deleted");
            }
        });
    }

    /** Returns the teacher typed in the form, or null after telling the user what is wrong. */
    private Teacher readForm() {
        String id = text(idField);
        String lastName = text(lastNameField);
        String firstName = text(firstNameField);
        String email = text(emailField);
        String position = positionList.getValue();
        if (id.isEmpty() || lastName.isEmpty() || firstName.isEmpty() || email.isEmpty() || position == null) {
            error("Please fill in all the fields", null);
            return null;
        }
        if (!isValidId(id)) {
            error("Invalid ID", "The ID must have exactly 8 digits.");
            return null;
        }
        return new Teacher(id, lastName, firstName, email, position);
    }

    private void finish(String message) {
        clearForm();
        refresh();
        success(message);
    }

    private void show(Teacher teacher) {
        if (teacher != null) {
            idField.setText(teacher.getId());
            lastNameField.setText(teacher.getLastName());
            firstNameField.setText(teacher.getFirstName());
            emailField.setText(teacher.getEmail());
            positionList.setValue(teacher.getPosition());
        }
    }

    private void clearForm() {
        idField.clear();
        lastNameField.clear();
        firstNameField.clear();
        emailField.clear();
        positionList.setValue(null);
    }
}
