package com.example.projectmanager.model;

/** A teacher, who can supervise projects and sit on juries. */
public class Teacher extends Person {
    private final String position;

    public Teacher(String id, String lastName, String firstName, String email, String position) {
        super(id, lastName, firstName, email);
        this.position = position;
    }

    public String getPosition() {
        return position;
    }
}
