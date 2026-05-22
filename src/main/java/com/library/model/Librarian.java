package com.library.model;

/**
 * Staff user who processes borrow/return transactions.
 * Extends {@link Person} alongside {@link Member} — sibling subclasses under Person.
 */
public class Librarian extends Person {

    private final String department;

    public Librarian(String id, String name, String email, String department) {
        super(id, name, email);
        this.department = department;
    }

    @Override
    public String getRole() {
        return "Librarian";
    }

    public String getDepartment() {
        return department;
    }

     // Polymorphic display: librarians show department; used when listing all Person records
    public String getStaffSummary() {
        return String.format("Librarian %s (%s dept.)", name, department);
    }

    @Override
    public String toString() {
        return getStaffSummary() + " [id=" + id + "]";
    }
}
