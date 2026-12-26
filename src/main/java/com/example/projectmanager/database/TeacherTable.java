package com.example.projectmanager.database;

import com.example.projectmanager.model.Teacher;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

/** Reads and writes the teachers. */
public final class TeacherTable {

    private TeacherTable() {
    }

    /** Teachers whose id or name starts with the text. An empty text returns everyone. */
    public static List<Teacher> search(String text) throws SQLException {
        String start = text + "%";
        return Database.query("SELECT * FROM teacher WHERE id LIKE ? OR last_name LIKE ? OR first_name LIKE ? "
                + "ORDER BY last_name, first_name", TeacherTable::read, start, start, start);
    }

    public static boolean exists(String id) throws SQLException {
        return !Database.query("SELECT * FROM teacher WHERE id = ?", TeacherTable::read, id).isEmpty();
    }

    public static void add(Teacher teacher) throws SQLException {
        Database.update("INSERT INTO teacher (id, last_name, first_name, email, position) VALUES (?, ?, ?, ?, ?)",
                teacher.getId(), teacher.getLastName(), teacher.getFirstName(), teacher.getEmail(), teacher.getPosition());
    }

    public static void update(Teacher teacher) throws SQLException {
        Database.update("UPDATE teacher SET last_name = ?, first_name = ?, email = ?, position = ? WHERE id = ?",
                teacher.getLastName(), teacher.getFirstName(), teacher.getEmail(), teacher.getPosition(), teacher.getId());
    }

    public static void delete(String id) throws SQLException {
        Database.update("DELETE FROM teacher WHERE id = ?", id);
    }

    private static Teacher read(ResultSet row) throws SQLException {
        return new Teacher(row.getString("id"), row.getString("last_name"), row.getString("first_name"),
                row.getString("email"), row.getString("position"));
    }
}
