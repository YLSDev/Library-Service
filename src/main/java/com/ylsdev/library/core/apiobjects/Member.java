package com.ylsdev.library.core.apiobjects;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.ylsdev.library.core.apiobjects.payloads.AddMemberPayload;
import com.ylsdev.library.core.exceptions.library.MemberNotFoundException;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.UUID;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class Member {

    // Same thing for this too
    public static HashMap<String, Member> allMembers = new HashMap<>();

    private String memberId;
    private String name;
    private String email;
    private ArrayList<String> borrowedBooks = new ArrayList<>();

    public Member() {}

    public Member(AddMemberPayload p) {
        this(UUID.randomUUID().toString(), p.getName(), p.getEmail());
    }

    public Member(String memberId, String name, String email) {
        this(memberId, name, email, new ArrayList<>());
    }

    public Member(String memberId, String name, String email, ArrayList<String> borrowedBooks) {
        this.memberId = memberId;
        this.name = name;
        this.email = email;
        this.borrowedBooks = borrowedBooks;
        allMembers.put(memberId, this);
    }

    // getters and setters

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

    public String getMemberId() {
        return memberId;
    }

    public void setMemberId(String memberId) {
        this.memberId = memberId;
    }

    public ArrayList<String> getBorrowedBooks() {
        return borrowedBooks;
    }

    public void setBorrowedBooks(ArrayList<String> borrowedBooks) {
        this.borrowedBooks = borrowedBooks;
    }

    // Helper methods

    public void borrowBook(Book book) {
        borrowedBooks.add(book.getBookId());
    }

    public void returnBook(Book book) {
        borrowedBooks.remove(book.getBookId());
    }

    // Data management methods

    public static Member getMemberById(String memberId) {
        Member member = allMembers.get(memberId);
        if (member == null) {
            throw new MemberNotFoundException();
        }
        return member;
    }

    public static void save(Member memberInfo) {
        allMembers.put(memberInfo.getMemberId(), memberInfo);
    }
}