package com.example.projectmanager.database;

import com.example.projectmanager.model.Jury;
import com.example.projectmanager.model.Teacher;

import java.sql.SQLException;
import java.util.List;
import java.util.Map;

/** Reads and writes the juries. */
public final class JuryTable {

    private JuryTable() {
    }

    /** Juries of the projects whose title contains the text. An empty text returns all of them. */
    public static List<Jury> search(String text) throws SQLException {
        Map<String, Teacher> teachers = ProjectTable.byId(TeacherTable.search(""));
        return Database.query("SELECT j.*, p.supervisor_id FROM jury j JOIN project p ON p.title = j.project_title "
                        + "WHERE j.project_title LIKE ? ORDER BY j.project_title",
                row -> new Jury(row.getString("project_title"), teachers.get(row.getString("president_id")),
                        teachers.get(row.getString("reviewer_id")), teachers.get(row.getString("examiner_id")),
                        teachers.get(row.getString("supervisor_id")), row.getString("guest")),
                "%" + text + "%");
    }

    public static boolean exists(String projectTitle) throws SQLException {
        return !Database.query("SELECT 1 FROM jury WHERE project_title = ?", row -> 1, projectTitle).isEmpty();
    }

    public static void add(String projectTitle, Teacher president, Teacher reviewer, Teacher examiner, String guest)
            throws SQLException {
        Database.update("INSERT INTO jury (president_id, reviewer_id, examiner_id, guest, project_title) "
                + "VALUES (?, ?, ?, ?, ?)", president.getId(), reviewer.getId(), examiner.getId(), guest, projectTitle);
    }

    public static void update(String projectTitle, Teacher president, Teacher reviewer, Teacher examiner, String guest)
            throws SQLException {
        Database.update("UPDATE jury SET president_id = ?, reviewer_id = ?, examiner_id = ?, guest = ? "
                + "WHERE project_title = ?", president.getId(), reviewer.getId(), examiner.getId(), guest, projectTitle);
    }

    public static void delete(String projectTitle) throws SQLException {
        Database.update("DELETE FROM jury WHERE project_title = ?", projectTitle);
    }
}
