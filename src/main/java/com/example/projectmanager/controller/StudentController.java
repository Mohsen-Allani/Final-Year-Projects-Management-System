package com.example.projectmanager.controller;

import com.example.projectmanager.database.StudentTable;
import com.example.projectmanager.model.Student;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

import java.util.List;

/** Students page: add, edit, delete and search. */
public class StudentController extends Page {
    static final List<String> PROGRAMS = List.of(
            "Bachelor: Computer Science",
            "Professional Master: Software Engineering",
            "Research Master: Software Engineering",
            "Engineering Degree: Software Engineering");

    @FXML private TextField idField;
    @FXML private TextField lastNameField;
    @FXML private TextField firstNameField;
    @FXML private TextField emailField;
    @FXML private ComboBox<String> programList;
    @FXML private TextField searchField;
    @FXML private TableView<Student> table;
    @FXML private TableColumn<Student, String> idColumn;
    @FXML private TableColumn<Student, String> lastNameColumn;
    @FXML private TableColumn<Student, String> firstNameColumn;
    @FXML private TableColumn<Student, String> emailColumn;
    @FXML private TableColumn<Student, String> programColumn;

    @FXML
    private void initialize() {
        bind(idColumn, Student::getId);
        bind(lastNameColumn, Student::getLastName);
        bind(firstNameColumn, Student::getFirstName);
        bind(emailColumn, Student::getEmail);
        bind(programColumn, Student::getProgram);
        fill(programList, PROGRAMS);
        keepPrompt(programList);
        table.getSelectionModel().selectedItemProperty().addListener((list, before, selected) -> show(selected));
        searchField.textProperty().addListener((field, before, after) -> refresh());
    }

    @Override
    void refresh() {
        run(() -> table.setItems(FXCollections.observableArrayList(StudentTable.search(text(searchField)))));
    }

    @FXML
    private void add() {
        Student student = readForm();
        if (student == null) {
            return;
        }
        run(() -> {
            if (StudentTable.exists(student.getId())) {
                error("This ID already exists", null);
                return;
            }
            StudentTable.add(student);
            finish("Student added");
        });
    }

    @FXML
    private void edit() {
        Student student = readForm();
        if (student == null) {
            return;
        }
        run(() -> {
            if (!StudentTable.exists(student.getId())) {
                error("No student has this ID", null);
                return;
            }
            StudentTable.update(student);
            finish("Student updated");
        });
    }

    @FXML
    private void delete() {
        String id = text(idField);
        run(() -> {
            if (!StudentTable.exists(id)) {
                error("No student has this ID", "Select a student in the table or enter an ID.");
            } else if (confirm("Delete this student?", null)) {
                StudentTable.delete(id);
                finish("Student deleted");
            }
        });
    }

    /** Returns the student typed in the form, or null after telling the user what is wrong. */
    private Student readForm() {
        String id = text(idField);
        String lastName = text(lastNameField);
        String firstName = text(firstNameField);
        String email = text(emailField);
        String program = programList.getValue();
        if (id.isEmpty() || lastName.isEmpty() || firstName.isEmpty() || email.isEmpty() || program == null) {
            error("Please fill in all the fields", null);
            return null;
        }
        if (!isValidId(id)) {
            error("Invalid ID", "The ID must have exactly 8 digits.");
            return null;
        }
        return new Student(id, lastName, firstName, email, program);
    }

    private void finish(String message) {
        clearForm();
        refresh();
        success(message);
    }

    private void show(Student student) {
        if (student != null) {
            idField.setText(student.getId());
            lastNameField.setText(student.getLastName());
            firstNameField.setText(student.getFirstName());
            emailField.setText(student.getEmail());
            programList.setValue(student.getProgram());
        }
    }

    private void clearForm() {
        idField.clear();
        lastNameField.clear();
        firstNameField.clear();
        emailField.clear();
        programList.setValue(null);
    }
}
