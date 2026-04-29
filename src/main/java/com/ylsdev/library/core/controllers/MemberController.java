package com.ylsdev.library.core.controllers;

import com.ylsdev.library.core.apiobjects.Book;
import com.ylsdev.library.core.apiobjects.Member;
import com.ylsdev.library.core.apiobjects.payloads.AddBookPayload;
import com.ylsdev.library.core.apiobjects.payloads.AddMemberPayload;
import com.ylsdev.library.core.exceptions.library.BookAlreadyBorrowedException;
import com.ylsdev.library.core.exceptions.library.BookNotFoundException;
import com.ylsdev.library.core.exceptions.library.MaxBorrowReachedException;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;

import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

@Path("/api/v1")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class MemberController {


    DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'").withZone(ZoneId.of("UTC"));

    @Context
    private UriInfo uriInfo;

    /**
     * Adds a member by taking a AddMemberPayload object which includes name and email then returns the full member info
     * @param memberPayload takes name and email
     * @return returns the member into including id
     */
    @POST
    @Path("/member")
    public Response addMember(AddMemberPayload memberPayload) {
        Member newMember = new Member(memberPayload);
        return Response.ok(newMember).build();
    }

    /**
     * Lookup a member by it's memberId
     * @param memberId member unique identifier
     * @return returns member info
     */
    @GET
    @Path("/member/{memberId}")
    public Response getMember(@PathParam("memberId") String memberId) {
        Member member = Member.getMemberById(memberId);
        return Response.ok(member).build();
    }

    /**
     * Returns all books borrowed by member
     * @param memberId member unique identifier
     * @return returns array of bookInfo
     */
    @GET
    @Path("/member/{memberId}/borrowed")
    public Response getMemberBorrowed(@PathParam("memberId") String memberId) {
        Member member = Member.getMemberById(memberId);

        // Using a for loop here is fine as a member can only borrow 3 books at most so it wouldn't cause any performance issues.
        ArrayList<Book> borrowedBooks = new ArrayList<>();
        for (String bookId : member.getBorrowedBooks()) {
            borrowedBooks.add(Book.getBookById(bookId));
        }
        return Response.ok(borrowedBooks).build();
    }


    /**
     * Borrows a book for a member by taking the memberId and bookId
     * @param memberId the unique identifier of the member
     * @param bookId the unique identifier of the book
     * @return returns the updated member info with the borrowed book
     */
    @POST
    @Path("/member/{memberId}/borrow/{bookId}")
    public Response borrowBook(@PathParam("memberId") String memberId, @PathParam("bookId") String bookId) {
        Member member = Member.getMemberById(memberId);
        Book book = Book.getBookById(bookId);

        // We validate if the book can be borrowed.
        if (book.isBorrowed()) {
            throw new BookAlreadyBorrowedException();
        }

        // Can the member borrow the book?
        if (member.getBorrowedBooks().toArray().length >= 3) {
            throw new MaxBorrowReachedException();
        }

        book.borrowBook(member);
        member.borrowBook(book);

        Book.save(book);
        Member.save(member);

        return Response.ok(member).build();
    }
}