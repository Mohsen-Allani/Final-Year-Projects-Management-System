package com.example.projectmanager.model;

/** The jury of a project. The supervisor comes from the project itself and the guest is optional. */
public record Jury(String projectTitle, Teacher president, Teacher reviewer, Teacher examiner,
                   Teacher supervisor, String guest) {
}
