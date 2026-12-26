package com.example.projectmanager.database;

import com.example.projectmanager.model.Defense;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

/** Reads and writes the defenses. */
public final class DefenseTable {

    private DefenseTable() {
    }

    /** Defenses of the projects whose title contains the text. An empty text returns all of them. */
    public static List<Defense> search(String text) throws SQLException {
        return Database.query("SELECT * FROM defense WHERE project_title LIKE ? ORDER BY defense_date, defense_time",
                row -> new Defense(row.getString("project_title"), row.getObject("defense_date", LocalDate.class),
                        row.getObject("defense_time", LocalTime.class), row.getString("room"),
                        row.getObject("grade", Float.class)),
                "%" + text + "%");
    }

    public static boolean exists(String projectTitle) throws SQLException {
        return !Database.query("SELECT 1 FROM defense WHERE project_title = ?", row -> 1, projectTitle).isEmpty();
    }

    public static void add(Defense defense) throws SQLException {
        Database.update("INSERT INTO defense (defense_date, defense_time, room, grade, project_title) "
                        + "VALUES (?, ?, ?, ?, ?)",
                defense.date(), defense.time(), defense.room(), defense.grade(), defense.projectTitle());
    }

    public static void update(Defense defense) throws SQLException {
        Database.update("UPDATE defense SET defense_date = ?, defense_time = ?, room = ?, grade = ? "
                        + "WHERE project_title = ?",
                defense.date(), defense.time(), defense.room(), defense.grade(), defense.projectTitle());
    }

    public static void delete(String projectTitle) throws SQLException {
        Database.update("DELETE FROM defense WHERE project_title = ?", projectTitle);
    }
}
