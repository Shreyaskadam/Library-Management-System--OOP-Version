package com.library.model;

/**
 * Abstract base class demonstrating INHERITANCE.
 * Both {@link Member} and {@link Librarian} extend Person and share common fields.
 * Polymorphism: callers can hold a {@code Person} reference and invoke {@link #getRole()}.
 */
public abstract class Person {

    protected final String id;
    protected String name;
    protected String email;

    protected Person(String id, String name, String email) {
        this.id = id;
        this.name = name;
        this.email = email;
    }

    // Each subclass defines its role — classic polymorphic behavior
    public abstract String getRole();

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    @Override
    public String toString() {
        return String.format("%s{id='%s', name='%s', email='%s'}", getRole(), id, name, email);
    }
}
