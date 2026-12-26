package com.example.projectmanager.database;

import com.example.projectmanager.model.Student;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

/** Reads and writes the students. */
public final class StudentTable {

    private StudentTable() {
    }

    /** Students whose id or name starts with the text. An empty text returns everyone. */
    public static List<Student> search(String text) throws SQLException {
        String start = text + "%";
        return Database.query("SELECT * FROM student WHERE id LIKE ? OR last_name LIKE ? OR first_name LIKE ? "
                + "ORDER BY last_name, first_name", StudentTable::read, start, start, start);
    }

    public static boolean exists(String id) throws SQLException {
        return !Database.query("SELECT * FROM student WHERE id = ?", StudentTable::read, id).isEmpty();
    }

    /** Number of students who have a project. */
    public static int countAssigned() throws SQLException {
        return Database.query("SELECT COUNT(*) FROM student WHERE id IN (SELECT student1_id FROM project) "
                + "OR id IN (SELECT student2_id FROM project)", row -> row.getInt(1)).get(0);
    }

    /** Number of students of a program whose defense has been graded. */
    public static int countDefended(String program) throws SQLException {
        return Database.query("SELECT COUNT(DISTINCT s.id) FROM student s "
                + "JOIN project p ON s.id = p.student1_id OR s.id = p.student2_id "
                + "JOIN defense d ON d.project_title = p.title "
                + "WHERE d.grade IS NOT NULL AND s.program = ?", row -> row.getInt(1), program).get(0);
    }

    public static void add(Student student) throws SQLException {
        Database.update("INSERT INTO student (id, last_name, first_name, email, program) VALUES (?, ?, ?, ?, ?)",
                student.getId(), student.getLastName(), student.getFirstName(), student.getEmail(), student.getProgram());
    }

    public static void update(Student student) throws SQLException {
        Database.update("UPDATE student SET last_name = ?, first_name = ?, email = ?, program = ? WHERE id = ?",
                student.getLastName(), student.getFirstName(), student.getEmail(), student.getProgram(), student.getId());
    }

    public static void delete(String id) throws SQLException {
        Database.update("DELETE FROM student WHERE id = ?", id);
    }

    private static Student read(ResultSet row) throws SQLException {
        return new Student(row.getString("id"), row.getString("last_name"), row.getString("first_name"),
                row.getString("email"), row.getString("program"));
    }
}
