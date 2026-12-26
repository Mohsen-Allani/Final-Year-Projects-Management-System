package com.example.projectmanager.model;

/** A final year project, done by one or two students. The second student is null when there is only one. */
public record Project(String title, Teacher supervisor, Student student1, Student student2) {
}
