package com.example.projectmanager.database;

import com.example.projectmanager.model.Person;
import com.example.projectmanager.model.Project;
import com.example.projectmanager.model.Student;
import com.example.projectmanager.model.Teacher;

import java.sql.SQLException;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/** Reads and writes the projects. */
public final class ProjectTable {

    private ProjectTable() {
    }

    /** Projects whose title contains the text. An empty text returns all of them. */
    public static List<Project> search(String text) throws SQLException {
        Map<String, Teacher> teachers = byId(TeacherTable.search(""));
        Map<String, Student> students = byId(StudentTable.search(""));
        return Database.query("SELECT * FROM project WHERE title LIKE ? ORDER BY title",
                row -> new Project(row.getString("title"), teachers.get(row.getString("supervisor_id")),
                        students.get(row.getString("student1_id")), students.get(row.getString("student2_id"))),
                "%" + text + "%");
    }

    public static List<String> titles() throws SQLException {
        return Database.query("SELECT title FROM project ORDER BY title", row -> row.getString("title"));
    }

    public static void add(Project project) throws SQLException {
        Database.update("INSERT INTO project (supervisor_id, student1_id, student2_id, title) VALUES (?, ?, ?, ?)",
                project.supervisor().getId(), project.student1().getId(), secondStudentId(project), project.title());
    }

    public static void update(Project project) throws SQLException {
        Database.update("UPDATE project SET supervisor_id = ?, student1_id = ?, student2_id = ? WHERE title = ?",
                project.supervisor().getId(), project.student1().getId(), secondStudentId(project), project.title());
    }

    /** Also deletes the jury and the defense of the project. */
    public static void delete(String title) throws SQLException {
        Database.update("DELETE FROM project WHERE title = ?", title);
    }

    static <P extends Person> Map<String, P> byId(List<P> people) {
        return people.stream().collect(Collectors.toMap(Person::getId, Function.identity()));
    }

    private static String secondStudentId(Project project) {
        return project.student2() == null ? null : project.student2().getId();
    }
}
