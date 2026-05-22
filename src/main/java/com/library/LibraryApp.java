package com.library;

import com.library.exception.BookNotAvailableException;
import com.library.exception.MemberLimitExceededException;
import com.library.model.Book;
import com.library.model.Borrowable;
import com.library.model.Librarian;
import com.library.model.Member;
import com.library.model.Person;
import com.library.model.Searchable;
import com.library.model.Transaction;
import com.library.service.LibraryService;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;

// Entry point demonstrating the Library Management System (OOP version)
public class LibraryApp {

    public static void main(String[] args) {
        LibraryService library = new LibraryService();

        seedData(library);
        demonstratePolymorphism(library);
        demonstrateSearchAndLambdas(library);
        demonstrateBorrowAndReturn(library);
        demonstrateFineCalculation();
        demonstrateMemberLimit(library);
    }

    private static void seedData(LibraryService library) {
        library.addBook(new Book("978-0134685991", "Effective Java", "Joshua Bloch", "Programming", 2));
        library.addBook(new Book("978-0596009205", "Head First Java", "Kathy Sierra", "Programming", 3));
        library.addBook(new Book("978-0141439518", "Pride and Prejudice", "Jane Austen", "Fiction", 1));
        library.addBook(new Book("978-0439139601", "Harry Potter", "J.K. Rowling", "Fiction", 2));

        library.registerMember(new Member("M001", "Kalyani Bhagat", "kalyani@email.com"));
        library.registerMember(new Member("M002", "Shreyas Kadam", "shreyas@email.com", 2));

        library.registerLibrarian(new Librarian("L001", "Carol Davis", "carol@library.gov", "Circulation"));
    }
    
    // Polymorphism: store different Person subtypes and call shared/overridden behavior
    private static void demonstratePolymorphism(LibraryService library) {
        System.out.println("\n========== POLYMORPHISM (Person hierarchy) ==========");
        Person[] people = {
                new Member("M-DEMO", "Demo Member", "demo@m.com"),
                new Librarian("L-DEMO", "Demo Librarian", "lib@library.gov", "Reference")
        };
        for (Person person : people) {
            library.printPersonInfo(person);
        }
    }
    
    // Lambda + Predicate for filtering; Comparator for sorting; Searchable interface
    private static void demonstrateSearchAndLambdas(LibraryService library) {
        System.out.println("\n========== LAMBDA SEARCH & SORT ==========");

        // Predicate lambda: only Fiction genre
        List<Book> fiction = library.searchBooks(b -> "Fiction".equalsIgnoreCase(b.getGenre()));
        System.out.println("Fiction books (Predicate lambda):");
        fiction.forEach(System.out::println);

        // Predicate lambda: available copies only
        System.out.println("\nAvailable books (method reference Book::isAvailable):");
        library.getAvailableBooks().forEach(System.out::println);

        // Keyword search via Searchable polymorphism
        System.out.println("\nKeyword 'java' (Searchable interface):");
        for (Searchable item : library.searchByKeyword("java")) {
            System.out.println("  " + item.getDisplayLabel());
        }

        // Comparator lambda: sort by title
        System.out.println("\nAll books sorted by title (Comparator.comparing):");
        library.getAllBooksSorted(Comparator.comparing(Book::getTitle))
                .forEach(b -> System.out.println("  " + b.getTitle()));
    }

    // Interface polymorphism: use Borrowable reference instead of concrete service
    private static void demonstrateBorrowAndReturn(LibraryService library) {
        System.out.println("\n========== BORROW / RETURN (Borrowable + @Auditable) ==========");
        Borrowable operations = library; // interface reference — polymorphism

        try {
            Transaction t1 = operations.borrowBook("978-0134685991", "M001");
            System.out.println("Borrowed: " + t1);

            Transaction t2 = operations.borrowBook("978-0141439518", "M002");
            System.out.println("Borrowed: " + t2);

            // Simulate return processed by librarian
            Transaction returned = operations.returnBook(t1.getTransactionId(), "L001");
            System.out.println("Returned: " + returned);
            if (returned.getFineAmount() > 0) {
                System.out.printf("  Fine due: %.2f%n", returned.getFineAmount());
            }
        } catch (BookNotAvailableException | MemberLimitExceededException
                 | com.library.exception.MemberNotFoundException
                 | com.library.exception.TransactionNotFoundException e) {
            System.err.println("Library error: " + e.getMessage());
        }
    }

    // Inner class FineCalculator: overdue fine with validation (0 if on time)
    private static void demonstrateFineCalculation() {
        System.out.println("\n========== FINE CALCULATION (inner class) ==========");
        Book sample = new Book("978-DEMO", "Demo Book", "Author", "Demo", 1);
        Member member = new Member("M-FINE", "Fine Tester", "fine@test.com");
        Transaction tx = new Transaction(sample, member, LocalDate.now().minusDays(20));
        Transaction.FineCalculator calculator =
                tx.new FineCalculator(tx.getDueDate(), Transaction.FINE_PER_DAY);

        try {
            LocalDate onTime = tx.getDueDate();
            LocalDate late = tx.getDueDate().plusDays(5);
            System.out.printf("On-time return: fine = %.2f%n", calculator.calculate(onTime));
            System.out.printf("5 days late:   fine = %.2f (%s)%n",
                    calculator.calculate(late), calculator.getSummary(late));
        } catch (com.library.exception.InvalidFineException e) {
            System.err.println("Invalid fine: " + e.getMessage());
        }
    }
    
    // Custom exception when member exceeds borrow limit
    private static void demonstrateMemberLimit(LibraryService library) {
        System.out.println("\n========== MEMBER LIMIT (custom exception) ==========");
        try {
            operationsBorrowUpToLimit(library);
        } catch (MemberLimitExceededException e) {
            System.out.println("Expected: " + e.getMessage());
        } catch (BookNotAvailableException | com.library.exception.MemberNotFoundException e) {
            System.err.println(e.getMessage());
        }
    }

    private static void operationsBorrowUpToLimit(LibraryService library)
            throws BookNotAvailableException, MemberLimitExceededException,
            com.library.exception.MemberNotFoundException {
        // Member M002 has limit 2 — borrow two, third should fail
        library.borrowBook("978-0596009205", "M002");
        library.borrowBook("978-0439139601", "M002");
        library.borrowBook("978-0134685991", "M002"); // throws MemberLimitExceededException
    }
}
