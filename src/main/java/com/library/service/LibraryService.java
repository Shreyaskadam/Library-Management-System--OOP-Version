package com.library.service;

import com.library.annotation.Auditable;
import com.library.exception.BookNotAvailableException;
import com.library.exception.MemberLimitExceededException;
import com.library.exception.MemberNotFoundException;
import com.library.exception.TransactionNotFoundException;
import com.library.model.Book;
import com.library.model.Borrowable;
import com.library.model.Librarian;
import com.library.model.Member;
import com.library.model.Person;
import com.library.model.Searchable;
import com.library.model.Transaction;

import java.lang.reflect.Method;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Predicate;
import java.util.stream.Collectors;

/**
 * Core service: catalog, members, loans, search, and returns.
 * Implements {@link Borrowable} so clients depend on the interface (polymorphism).
 */
public class LibraryService implements Borrowable {

    private final Map<String, Book> booksByIsbn = new LinkedHashMap<>();
    private final Map<String, Member> membersById = new LinkedHashMap<>();
    private final Map<String, Librarian> librariansById = new LinkedHashMap<>();
    private final Map<String, Transaction> activeTransactions = new LinkedHashMap<>();
    private final List<Transaction> transactionHistory = new ArrayList<>();

    // -------------------------------------------------------------------------
    // Registration
    // -------------------------------------------------------------------------

    public void addBook(Book book) {
        booksByIsbn.put(book.getIsbn(), book);
    }

    public void registerMember(Member member) {
        membersById.put(member.getId(), member);
    }

    public void registerLibrarian(Librarian librarian) {
        librariansById.put(librarian.getId(), librarian);
    }

    // Polymorphism demo: accept any Person subtype and print role-specific info
    public void printPersonInfo(Person person) {
        System.out.println("--- " + person.getRole() + " ---");
        System.out.println(person);
        if (person instanceof Librarian) {
            Librarian lib = (Librarian) person;
            System.out.println("  Department: " + lib.getDepartment());
        } else if (person instanceof Member) {
            Member mem = (Member) person;
            System.out.printf("  Loans: %d / %d%n", mem.getActiveLoanCount(), mem.getBorrowLimit());
        }
    }

    // -------------------------------------------------------------------------
    // Borrowable interface (@Auditable + @Override)
    // -------------------------------------------------------------------------

    @Override
    @Auditable(action = "BORROW")
    public Transaction borrowBook(String isbn, String memberId)
            throws BookNotAvailableException, MemberLimitExceededException, MemberNotFoundException {
        logAuditable("borrowBook", "isbn=" + isbn + ", memberId=" + memberId);

        Book book = findBook(isbn)
                .orElseThrow(() -> new BookNotAvailableException("Book not found: " + isbn));

        if (!book.isAvailable()) {
            throw new BookNotAvailableException(
                    "No copies available for '" + book.getTitle() + "' (" + isbn + ")");
        }

        Member member = findMember(memberId)
                .orElseThrow(() -> new MemberNotFoundException("Member not found: " + memberId));

        if (!member.canBorrow()) {
            throw new MemberLimitExceededException(String.format(
                    "Member %s reached borrow limit (%d active loans)",
                    member.getName(), member.getBorrowLimit()));
        }

        book.borrowCopy();
        member.incrementLoans();

        Transaction transaction = new Transaction(book, member, LocalDate.now());
        activeTransactions.put(transaction.getTransactionId(), transaction);
        transactionHistory.add(transaction);

        return transaction;
    }

    @Override
    @Auditable(action = "RETURN")
    public Transaction returnBook(String transactionId, String librarianId)
            throws BookNotAvailableException, TransactionNotFoundException, MemberNotFoundException {
        logAuditable("returnBook", "transactionId=" + transactionId + ", librarianId=" + librarianId);

        if (!librariansById.containsKey(librarianId)) {
            throw new BookNotAvailableException("Invalid librarian ID: " + librarianId);
        }

        Transaction transaction = activeTransactions.get(transactionId);
        if (transaction == null || transaction.isReturned()) {
            throw new TransactionNotFoundException(
                    "Active transaction not found: " + transactionId);
        }

        Book book = findBook(transaction.getIsbn())
                .orElseThrow(() -> new BookNotAvailableException(
                        "Book missing from catalog: " + transaction.getIsbn()));

        Member member = findMember(transaction.getMemberId())
                .orElseThrow(() -> new MemberNotFoundException(
                        "Member missing: " + transaction.getMemberId()));

        try {
            transaction.completeReturn(LocalDate.now(), librarianId);
        } catch (com.library.exception.InvalidFineException e) {
            throw new BookNotAvailableException("Fine validation failed: " + e.getMessage());
        }

        book.returnCopy();
        member.decrementLoans();
        activeTransactions.remove(transactionId);

        return transaction;
    }

    /** Reflective audit logging for methods marked with @Auditable. */
    private void logAuditable(String methodName, String details) {
        try {
            Method method = LibraryService.class.getMethod(methodName, String.class, String.class);
            AuditHelper.log(method, details);
        } catch (NoSuchMethodException e) {
            throw new IllegalStateException("Audit setup failed", e);
        }
    }

    // -------------------------------------------------------------------------
    // Lambda-based advanced search (Predicate<Book>) and sorting (Comparator)
    // -------------------------------------------------------------------------

    /**
     * Filters books using a {@link Predicate} — lambda-friendly advanced search.
     * Example: {@code searchBooks(b -> b.getGenre().equalsIgnoreCase("Fiction"))}
     */
    public List<Book> searchBooks(Predicate<Book> filter) {
        return booksByIsbn.values().stream()
                .filter(filter)
                .collect(Collectors.toList());
    }

    /**
     * Keyword search across all {@link Searchable} items (polymorphic: currently Book).
     */
    public List<Searchable> searchByKeyword(String keyword) {
        return booksByIsbn.values().stream()
                .filter(book -> book.matches(keyword))
                .map(book -> (Searchable) book)
                .collect(Collectors.toList());
    }

    /**
     * Sorts books with a {@link Comparator} — e.g. {@code Comparator.comparing(Book::getTitle)}.
     */
    public List<Book> getAllBooksSorted(Comparator<Book> comparator) {
        return booksByIsbn.values().stream()
                .sorted(comparator)
                .collect(Collectors.toList());
    }

    /** Returns books that are currently borrowable (lambda example). */
    public List<Book> getAvailableBooks() {
        return searchBooks(Book::isAvailable);
    }

    public List<Transaction> getActiveTransactions() {
        return new ArrayList<>(activeTransactions.values());
    }

    public List<Transaction> getTransactionHistory() {
        return new ArrayList<>(transactionHistory);
    }

    public Optional<Book> findBook(String isbn) {
        return Optional.ofNullable(booksByIsbn.get(isbn));
    }

    public Optional<Member> findMember(String memberId) {
        return Optional.ofNullable(membersById.get(memberId));
    }
}
