package com.ylsdev.library.core.exceptions.library;

import com.ylsdev.library.core.exceptions.BaseException;

import java.util.Arrays;

public class BookNotBorrowedException extends BaseException {
    public BookNotBorrowedException(Object... args) {
        super(
                "errors.com.ylsdev.library.book_not_borrowed",
                format("Sorry, this book is not currently borrowed.", args),
                400,
                19000
        );
        MessageVars = Arrays.stream(args)
                .map(String::valueOf)
                .toArray(String[]::new);
    }
}