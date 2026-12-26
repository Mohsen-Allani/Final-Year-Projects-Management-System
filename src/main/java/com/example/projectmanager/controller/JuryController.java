package com.example.projectmanager.controller;

import com.example.projectmanager.database.JuryTable;
import com.example.projectmanager.database.ProjectTable;
import com.example.projectmanager.model.Jury;
import com.example.projectmanager.model.Person;
import com.example.projectmanager.model.Teacher;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

import java.sql.SQLException;
import java.util.List;

/** Juries page: a president, a reviewer, an examiner and an optional guest for each project. */
public class JuryController extends Page {
    @FXML private ComboBox<String> projectList;
    @FXML private ComboBox<Teacher> presidentList;
    @FXML private ComboBox<Teacher> reviewerList;
    @FXML private ComboBox<Teacher> examinerList;
    @FXML private TextField guestField;
    @FXML private TextField searchField;
    @FXML private TableView<Jury> table;
    @FXML private TableColumn<Jury, String> projectColumn;
    @FXML private TableColumn<Jury, Person> presidentColumn;
    @FXML private TableColumn<Jury, Person> reviewerColumn;
    @FXML private TableColumn<Jury, Person> examinerColumn;
    @FXML private TableColumn<Jury, Person> supervisorColumn;
    @FXML private TableColumn<Jury, String> guestColumn;

    @FXML
    private void initialize() {
        bind(projectColumn, Jury::projectTitle);
        bind(presidentColumn, Jury::president);
        bind(reviewerColumn, Jury::reviewer);
        bind(examinerColumn, Jury::examiner);
        bind(supervisorColumn, Jury::supervisor);
        bind(guestColumn, Jury::guest);
        keepPrompt(projectList, presidentList, reviewerList, examinerList);
        table.getSelectionModel().selectedItemProperty().addListener((list, before, selected) -> show(selected));
        searchField.textProperty().addListener((field, before, after) -> refreshTable());
    }

    @Override
    void refresh() {
        run(() -> {
            fill(projectList, ProjectTable.titles());
            fillTeachers(List.of(presidentList, reviewerList, examinerList));
            loadTable();
        });
    }

    private void refreshTable() {
        run(this::loadTable);
    }

    private void loadTable() throws SQLException {
        table.setItems(FXCollections.observableArrayList(JuryTable.search(text(searchField))));
    }

    @FXML
    private void add() {
        if (!isFormValid()) {
            return;
        }
        run(() -> {
            if (JuryTable.exists(projectList.getValue())) {
                error("This project already has a jury", null);
                return;
            }
            JuryTable.add(projectList.getValue(), presidentList.getValue(), reviewerList.getValue(),
                    examinerList.getValue(), text(guestField));
            finish("Jury added");
        });
    }

    @FXML
    private void edit() {
        if (!isFormValid()) {
            return;
        }
        run(() -> {
            if (!JuryTable.exists(projectList.getValue())) {
                error("This project has no jury yet", null);
                return;
            }
            JuryTable.update(projectList.getValue(), presidentList.getValue(), reviewerList.getValue(),
                    examinerList.getValue(), text(guestField));
            finish("Jury updated");
        });
    }

    @FXML
    private void delete() {
        String title = projectList.getValue();
        run(() -> {
            if (title == null || !JuryTable.exists(title)) {
                error("No jury to delete", "Select a jury in the table.");
            } else if (confirm("Delete this jury?", null)) {
                JuryTable.delete(title);
                finish("Jury deleted");
            }
        });
    }

    private boolean isFormValid() {
        Teacher president = presidentList.getValue();
        Teacher reviewer = reviewerList.getValue();
        Teacher examiner = examinerList.getValue();
        if (projectList.getValue() == null || president == null || reviewer == null || examiner == null) {
            error("Please fill in all the fields", "Only the guest is optional.");
            return false;
        }
        if (president.equals(reviewer) || president.equals(examiner) || reviewer.equals(examiner)) {
            error("Choose three different teachers", "The president, the reviewer and the examiner cannot be the same person.");
            return false;
        }
        return true;
    }

    private void finish(String message) {
        clearForm();
        refreshTable();
        success(message);
    }

    private void show(Jury jury) {
        if (jury != null) {
            projectList.setValue(jury.projectTitle());
            presidentList.setValue(jury.president());
            reviewerList.setValue(jury.reviewer());
            examinerList.setValue(jury.examiner());
            guestField.setText(jury.guest());
        }
    }

    private void clearForm() {
        projectList.setValue(null);
        presidentList.setValue(null);
        reviewerList.setValue(null);
        examinerList.setValue(null);
        guestField.clear();
    }
}
