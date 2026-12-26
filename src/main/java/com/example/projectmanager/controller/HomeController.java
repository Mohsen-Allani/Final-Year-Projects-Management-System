package com.example.projectmanager.controller;

import com.example.projectmanager.database.StudentTable;
import javafx.fxml.FXML;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Label;

/** Home page: how many students have a project, and how many have defended it. */
public class HomeController extends Page {
    @FXML private Label totalStudents;
    @FXML private Label assignedStudents;
    @FXML private Label unassignedStudents;
    @FXML private BarChart<String, Number> defendedChart;
    @FXML private NumberAxis studentAxis;

    @Override
    void refresh() {
        run(() -> {
            int total = StudentTable.search("").size();
            int assigned = StudentTable.countAssigned();
            totalStudents.setText(String.valueOf(total));
            assignedStudents.setText(String.valueOf(assigned));
            unassignedStudents.setText(String.valueOf(total - assigned));

            XYChart.Series<String, Number> defended = new XYChart.Series<>();
            int highest = 0;
            for (String program : StudentController.PROGRAMS) {
                int students = StudentTable.countDefended(program);
                highest = Math.max(highest, students);
                defended.getData().add(new XYChart.Data<>(program, students));
            }
            // Whole numbers only, with about ten lines at most
            studentAxis.setTickUnit(Math.max(1, highest / 10));
            studentAxis.setUpperBound(highest + 1);
            defendedChart.getData().clear();
            defendedChart.getData().add(defended);
        });
    }
}
