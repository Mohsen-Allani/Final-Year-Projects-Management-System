package com.example.projectmanager.model;

/** A student and the program they are enrolled in. */
public class Student extends Person {
    private final String program;

    public Student(String id, String lastName, String firstName, String email, String program) {
        super(id, lastName, firstName, email);
        this.program = program;
    }

    public String getProgram() {
        return program;
    }
}
