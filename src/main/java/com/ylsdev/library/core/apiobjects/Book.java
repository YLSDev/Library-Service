package com.ylsdev.library.core.apiobjects;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.ylsdev.library.core.Main;
import com.ylsdev.library.core.apiobjects.payloads.AddBookPayload;
import com.ylsdev.library.core.exceptions.library.BookNotFoundException;

import java.time.Instant;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.UUID;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class Book {

    // This is used as a PoC database for this mini-project. Replace with a MongoDB implementation if you intend to use this in a production system!! :D
    public static HashMap<String, Book> allBooks = new HashMap<>();

    private String bookId;
    private String title;
    private String author;
    private String borrowedBy;
    private String borrowedAt;

    public Book(AddBookPayload bookInfo) {
        this(UUID.randomUUID().toString(), bookInfo.getTitle(), bookInfo.getAuthor(), null, null);
    }

    public Book(String bookId, String title, String author) {
        this(bookId, title, author, null, null);
    }

    public Book(String bookId, String title, String author, String borrowedBy, String borrowedAt) {
        this.bookId = bookId;
        this.title = title;
        this.author = author;
        this.borrowedBy = borrowedBy;
        this.borrowedAt = borrowedAt;
        allBooks.put(bookId, this);
    }


    // Getters and Setters

    public String getAuthor() {
        return author;
    }

    public void setAuthor(String author) {
        this.author = author;
    }

    public String getBookId() {
        return bookId;
    }

    public void setBookId(String bookId) {
        this.bookId = bookId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public Member getBorrowedBy() {
        if (borrowedBy == null) return null;
        return Member.getMemberById(borrowedBy);
    }

    public void setBorrowedBy(Member borrowedBy) {
        this.borrowedBy = borrowedBy.getMemberId();
    }

    public String getBorrowedAt() {
        return borrowedAt;
    }

    public void setBorrowedAt(String borrowedAt) {
        this.borrowedAt = borrowedAt;
    }

    // Helper methods

    @JsonIgnore
    public boolean isBorrowed() {
        return borrowedBy != null;
    }

    public void borrowBook(Member member) {
        borrowedBy = member.getMemberId();
        borrowedAt = Main.FORMATTER.format(Instant.now());
    }

    public void returnBook() {
        borrowedBy = null;
        borrowedAt = null;
    }

    // Data management methods

    public static Book getBookById(String bookId) {
        Book book = allBooks.get(bookId);
        if (book == null) {
            throw new BookNotFoundException();
        }
        return book;
    }

    public static void save(Book bookInfo) {
        allBooks.put(bookInfo.getBookId(), bookInfo);
    }
}
