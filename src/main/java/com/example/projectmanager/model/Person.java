package com.example.projectmanager.model;

/** What students and teachers have in common. The id is the 8-digit national ID number. */
public abstract class Person {
    private final String id;
    private final String lastName;
    private final String firstName;
    private final String email;

    protected Person(String id, String lastName, String firstName, String email) {
        this.id = id;
        this.lastName = lastName;
        this.firstName = firstName;
        this.email = email;
    }

    public String getId() {
        return id;
    }

    public String getLastName() {
        return lastName;
    }

    public String getFirstName() {
        return firstName;
    }

    public String getEmail() {
        return email;
    }

    /** Text shown in the drop-down lists. */
    @Override
    public String toString() {
        return firstName + " " + lastName + " (" + id + ")";
    }

    @Override
    public boolean equals(Object other) {
        return other != null && getClass() == other.getClass() && id.equals(((Person) other).id);
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }
}
