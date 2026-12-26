package com.example.projectmanager.controller;

import com.example.projectmanager.database.ProjectTable;
import com.example.projectmanager.model.Person;
import com.example.projectmanager.model.Project;
import com.example.projectmanager.model.Student;
import com.example.projectmanager.model.Teacher;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

import java.sql.SQLException;
import java.util.List;

/** Projects page: a title, a supervisor and one or two students. */
public class ProjectController extends Page {
    @FXML private TextField titleField;
    @FXML private ComboBox<Teacher> supervisorList;
    @FXML private ComboBox<Student> student1List;
    @FXML private ComboBox<Student> student2List;
    @FXML private TextField searchField;
    @FXML private TableView<Project> table;
    @FXML private TableColumn<Project, String> titleColumn;
    @FXML private TableColumn<Project, Person> supervisorColumn;
    @FXML private TableColumn<Project, Person> student1Column;
    @FXML private TableColumn<Project, Person> student2Column;

    @FXML
    private void initialize() {
        bind(titleColumn, Project::title);
        bind(supervisorColumn, Project::supervisor);
        bind(student1Column, Project::student1);
        bind(student2Column, Project::student2);
        keepPrompt(supervisorList, student1List, student2List);
        table.getSelectionModel().selectedItemProperty().addListener((list, before, selected) -> show(selected));
        searchField.textProperty().addListener((field, before, after) -> refreshTable());
    }

    @Override
    void refresh() {
        run(() -> {
            fillTeachers(List.of(supervisorList));
            fillStudents(List.of(student1List, student2List));
            loadTable();
        });
    }

    private void refreshTable() {
        run(this::loadTable);
    }

    private void loadTable() throws SQLException {
        table.setItems(FXCollections.observableArrayList(ProjectTable.search(text(searchField))));
    }

    @FXML
    private void add() {
        Project project = readForm();
        if (project == null) {
            return;
        }
        run(() -> {
            if (ProjectTable.titles().contains(project.title())) {
                error("This title already exists", null);
                return;
            }
            ProjectTable.add(project);
            finish("Project added");
        });
    }

    @FXML
    private void edit() {
        Project project = readForm();
        if (project == null) {
            return;
        }
        run(() -> {
            if (!ProjectTable.titles().contains(project.title())) {
                error("No project has this title", null);
                return;
            }
            ProjectTable.update(project);
            finish("Project updated");
        });
    }

    @FXML
    private void delete() {
        String title = text(titleField);
        run(() -> {
            if (!ProjectTable.titles().contains(title)) {
                error("No project has this title", "Select a project in the table or enter its title.");
            } else if (confirm("Delete this project?", "Its jury and its defense will be deleted too.")) {
                ProjectTable.delete(title);
                finish("Project deleted");
            }
        });
    }

    /** Returns the project typed in the form, or null after telling the user what is wrong. */
    private Project readForm() {
        Project project = new Project(text(titleField), supervisorList.getValue(), student1List.getValue(),
                student2List.getValue());
        if (project.title().isEmpty() || project.supervisor() == null || project.student1() == null) {
            error("Please fill in all the fields", "Only the second student is optional.");
            return null;
        }
        if (project.student1().equals(project.student2())) {
            error("Choose two different students", null);
            return null;
        }
        return project;
    }

    private void finish(String message) {
        clearForm();
        refreshTable();
        success(message);
    }

    private void show(Project project) {
        if (project != null) {
            titleField.setText(project.title());
            supervisorList.setValue(project.supervisor());
            student1List.setValue(project.student1());
            student2List.setValue(project.student2());
        }
    }

    private void clearForm() {
        titleField.clear();
        supervisorList.setValue(null);
        student1List.setValue(null);
        student2List.setValue(null);
    }
}
