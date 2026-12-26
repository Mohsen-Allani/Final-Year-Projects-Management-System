package com.example.projectmanager.controller;

import com.example.projectmanager.database.DefenseTable;
import com.example.projectmanager.database.ProjectTable;
import com.example.projectmanager.model.Defense;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.stream.IntStream;

/** Defenses page: date, time, room and, once it has taken place, the grade. */
public class DefenseController extends Page {
    private static final int FIRST_HOUR = 7;
    private static final int LAST_HOUR = 17;
    private static final float MAX_GRADE = 20;

    @FXML private ComboBox<String> projectList;
    @FXML private DatePicker datePicker;
    @FXML private ComboBox<String> hourList;
    @FXML private ComboBox<String> minuteList;
    @FXML private TextField roomField;
    @FXML private TextField gradeField;
    @FXML private TextField searchField;
    @FXML private TableView<Defense> table;
    @FXML private TableColumn<Defense, String> projectColumn;
    @FXML private TableColumn<Defense, LocalDate> dateColumn;
    @FXML private TableColumn<Defense, LocalTime> timeColumn;
    @FXML private TableColumn<Defense, String> roomColumn;
    @FXML private TableColumn<Defense, Float> gradeColumn;
    @FXML private TableColumn<Defense, String> resultColumn;

    @FXML
    private void initialize() {
        bind(projectColumn, Defense::projectTitle);
        bind(dateColumn, Defense::date);
        bind(timeColumn, Defense::time);
        bind(roomColumn, Defense::room);
        bind(gradeColumn, Defense::grade);
        bind(resultColumn, Defense::result);
        fill(hourList, twoDigits(FIRST_HOUR, LAST_HOUR));
        fill(minuteList, twoDigits(0, 59));
        keepPrompt(projectList, hourList, minuteList);
        table.getSelectionModel().selectedItemProperty().addListener((list, before, selected) -> show(selected));
        searchField.textProperty().addListener((field, before, after) -> refreshTable());
    }

    @Override
    void refresh() {
        run(() -> {
            fill(projectList, ProjectTable.titles());
            loadTable();
        });
    }

    private void refreshTable() {
        run(this::loadTable);
    }

    private void loadTable() throws SQLException {
        table.setItems(FXCollections.observableArrayList(DefenseTable.search(text(searchField))));
    }

    @FXML
    private void add() {
        Defense defense = readForm();
        if (defense == null) {
            return;
        }
        run(() -> {
            if (DefenseTable.exists(defense.projectTitle())) {
                error("This project already has a defense", null);
                return;
            }
            DefenseTable.add(defense);
            finish("Defense added");
        });
    }

    @FXML
    private void edit() {
        Defense defense = readForm();
        if (defense == null) {
            return;
        }
        run(() -> {
            if (!DefenseTable.exists(defense.projectTitle())) {
                error("This project has no defense yet", null);
                return;
            }
            DefenseTable.update(defense);
            finish("Defense updated");
        });
    }

    @FXML
    private void delete() {
        String title = projectList.getValue();
        run(() -> {
            if (title == null || !DefenseTable.exists(title)) {
                error("No defense to delete", "Select a defense in the table.");
            } else if (confirm("Delete this defense?", null)) {
                DefenseTable.delete(title);
                finish("Defense deleted");
            }
        });
    }

    /** Returns the defense typed in the form, or null after telling the user what is wrong. */
    private Defense readForm() {
        String title = projectList.getValue();
        LocalDate date = datePicker.getValue();
        if (title == null || date == null || hourList.getValue() == null || minuteList.getValue() == null) {
            error("Please fill in all the fields", "Only the room and the grade are optional.");
            return null;
        }
        Float grade = null;
        if (!text(gradeField).isEmpty()) {
            grade = readGrade();
            if (grade == null) {
                error("Invalid grade", "The grade must be a number from 0 to 20.");
                return null;
            }
            if (date.isAfter(LocalDate.now())) {
                error("The defense has not taken place yet", "The grade can be entered from the day of the defense.");
                return null;
            }
        }
        LocalTime time = LocalTime.parse(hourList.getValue() + ":" + minuteList.getValue());
        return new Defense(title, date, time, text(roomField), grade);
    }

    private Float readGrade() {
        try {
            float grade = Float.parseFloat(text(gradeField).replace(',', '.'));
            return grade >= 0 && grade <= MAX_GRADE ? grade : null;
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private void finish(String message) {
        clearForm();
        refreshTable();
        success(message);
    }

    private void show(Defense defense) {
        if (defense != null) {
            projectList.setValue(defense.projectTitle());
            datePicker.setValue(defense.date());
            hourList.setValue(twoDigits(defense.time().getHour()));
            minuteList.setValue(twoDigits(defense.time().getMinute()));
            roomField.setText(defense.room());
            gradeField.setText(defense.grade() == null ? "" : defense.grade().toString());
        }
    }

    private void clearForm() {
        projectList.setValue(null);
        datePicker.setValue(null);
        hourList.setValue(null);
        minuteList.setValue(null);
        roomField.clear();
        gradeField.clear();
    }

    private static List<String> twoDigits(int first, int last) {
        return IntStream.rangeClosed(first, last).mapToObj(DefenseController::twoDigits).toList();
    }

    private static String twoDigits(int number) {
        return String.format("%02d", number);
    }
}
