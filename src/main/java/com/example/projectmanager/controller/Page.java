package com.example.projectmanager.controller;

import com.example.projectmanager.database.StudentTable;
import com.example.projectmanager.database.TeacherTable;
import com.example.projectmanager.model.Student;
import com.example.projectmanager.model.Teacher;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.collections.FXCollections;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.ListCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TextField;

import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.List;
import java.util.function.Function;

/** Base of the pages of the main screen: messages, error handling and small form helpers. */
abstract class Page {
    /** First characters of the standard SQL codes for connection errors. */
    private static final String CONNECTION_ERROR = "08";

    /** A step that uses the database. */
    interface DatabaseAction {
        void run() throws SQLException;
    }

    /** Reloads what the page shows. Called each time the page is opened. */
    abstract void refresh();

    /** Runs the action and tells the user when the database refuses it. */
    static void run(DatabaseAction action) {
        try {
            action.run();
        } catch (SQLIntegrityConstraintViolationException e) {
            error("This record is used elsewhere", "Delete the project or the jury that uses it first.");
        } catch (SQLException e) {
            if (e.getSQLState() != null && e.getSQLState().startsWith(CONNECTION_ERROR)) {
                error("Cannot reach the database", "Check that MySQL is running, then try again.");
            } else {
                error("The database refused the operation", e.getMessage());
            }
        }
    }

    static void error(String title, String details) {
        show(AlertType.ERROR, "Error", title, details);
    }

    static void success(String title) {
        show(AlertType.INFORMATION, "Done", title, null);
    }

    static boolean confirm(String question, String details) {
        Alert alert = new Alert(AlertType.CONFIRMATION);
        alert.setTitle("Confirmation");
        alert.setHeaderText(question);
        alert.setContentText(details);
        return alert.showAndWait().filter(ButtonType.OK::equals).isPresent();
    }

    private static void show(AlertType type, String window, String title, String details) {
        Alert alert = new Alert(type);
        alert.setTitle(window);
        alert.setHeaderText(title);
        alert.setContentText(details);
        alert.showAndWait();
    }

    static String text(TextField field) {
        return field.getText() == null ? "" : field.getText().trim();
    }

    static boolean isValidId(String id) {
        return id.matches("\\d{8}");
    }

    static <R, V> void bind(TableColumn<R, V> column, Function<R, V> value) {
        column.setCellValueFactory(row -> new ReadOnlyObjectWrapper<>(value.apply(row.getValue())));
    }

    static <T> void fill(ComboBox<T> list, List<T> values) {
        T selected = list.getValue();
        list.setItems(FXCollections.observableArrayList(values));
        list.setValue(selected != null && values.contains(selected) ? selected : null);
    }

    static void fillStudents(List<ComboBox<Student>> lists) throws SQLException {
        List<Student> students = StudentTable.search("");
        lists.forEach(list -> fill(list, students));
    }

    static void fillTeachers(List<ComboBox<Teacher>> lists) throws SQLException {
        List<Teacher> teachers = TeacherTable.search("");
        lists.forEach(list -> fill(list, teachers));
    }

    /** Shows the prompt text again after the list is cleared, which JavaFX does not do by itself. */
    static void keepPrompt(ComboBox<?>... lists) {
        for (ComboBox<?> list : lists) {
            keepPrompt(list);
        }
    }

    private static <T> void keepPrompt(ComboBox<T> list) {
        list.setButtonCell(new ListCell<>() {
            @Override
            protected void updateItem(T item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? list.getPromptText() : item.toString());
            }
        });
    }
}
