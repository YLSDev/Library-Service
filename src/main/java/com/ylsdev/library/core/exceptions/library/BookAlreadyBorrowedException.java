package com.ylsdev.library.core.exceptions.library;

import com.ylsdev.library.core.exceptions.BaseException;

import java.util.Arrays;

public class BookAlreadyBorrowedException extends BaseException {
    public BookAlreadyBorrowedException(Object... args) {
        super(
                "errors.com.ylsdev.library.book_already_borrowed",
                format("Sorry, the book you're trying to borrow is already borrowed.", args),
                403,
                19003
        );
        MessageVars = Arrays.stream(args)
                .map(String::valueOf)
                .toArray(String[]::new);
    }
}