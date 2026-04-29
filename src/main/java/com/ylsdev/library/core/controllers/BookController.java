package com.ylsdev.library.core.controllers;

import com.ylsdev.library.core.apiobjects.Book;
import com.ylsdev.library.core.apiobjects.Member;
import com.ylsdev.library.core.apiobjects.payloads.AddBookPayload;
import com.ylsdev.library.core.exceptions.library.BookNotBorrowedException;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;

import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Path("/api/v1")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class BookController {


    DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'").withZone(ZoneId.of("UTC"));

    @Context
    private UriInfo uriInfo;

    /**
     * Adds a book by taking a AddBookPayload object which includes title and author then returns the full book info
     * @param bookInfo takes title and author
     * @return returns the book into including id
     */
    @POST
    @Path("/book")
    public Response addBook(AddBookPayload bookInfo) {
        Book newBook = new Book(bookInfo);
        return Response.ok(newBook).build();
    }

    /**
     * Gets all available books
     * @param includeBorrowedBooks should include borrowed books?
     * @return returns the book into including id
     */
    @GET
    @Path("/book")
    public Response getAllBooks(@QueryParam("includeBorrowedBooks") boolean includeBorrowedBooks) {
        List<Book> books = Book.allBooks.values().stream()
                .filter(book -> includeBorrowedBooks || !book.isBorrowed())
                .toList();
        return Response.ok(books).build();
    }

    /**
     * Lookup a book by it's bookId
     * @param bookId book unique identifier
     * @return returns booko info
     */
    @GET
    @Path("/book/{bookId}")
    public Response getBook(@PathParam("bookId") String bookId) {
        Book book = Book.getBookById(bookId);
        return Response.ok(book).build();
    }

    /**
     * Returns the member who has borrowed the book
     * @param bookId book unique identifier
     * @return returns member info
     */
    @GET
    @Path("/book/{bookId}/borrowed")
    public Response getBookBorrowed(@PathParam("bookId") String bookId) {
        Book book = Book.getBookById(bookId);
        if (!book.isBorrowed()) {
            throw new BookNotBorrowedException();
        }
        return Response.ok(book.getBorrowedBy()).build();
    }

    @DELETE
    @Path("/book/{bookId}/borrow")
    public Response unborrowBook(@PathParam("bookId") String bookId) {
        Book book = Book.getBookById(bookId);
        if (!book.isBorrowed()) {
            throw new BookNotBorrowedException();
        }

        Member member = book.getBorrowedBy();
        member.returnBook(book);
        book.returnBook();
        Member.save(member);
        Book.save(book);
        return Response.noContent().build();
    }
}