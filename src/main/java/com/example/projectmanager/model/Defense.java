package com.example.projectmanager.model;

import java.time.LocalDate;
import java.time.LocalTime;

/** The defense of a project. The grade is null until the defense has taken place. */
public record Defense(String projectTitle, LocalDate date, LocalTime time, String room, Float grade) {

    /** A project is validated when its grade is above this value. */
    private static final float PASS_MARK = 10;

    public String result() {
        if (grade == null) {
            return "";
        }
        return grade > PASS_MARK ? "Validated" : "Not validated";
    }
}
