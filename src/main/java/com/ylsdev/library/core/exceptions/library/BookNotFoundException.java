package com.ylsdev.library.core.exceptions.library;

import com.ylsdev.library.core.exceptions.BaseException;

import java.util.Arrays;

public class BookNotFoundException extends BaseException {
    public BookNotFoundException(Object... args) {
        super(
                "errors.com.ylsdev.library.book_not_found",
                format("Sorry, the book you're trying to borrow does not exist.", args),
                404,
                19004
        );
        MessageVars = Arrays.stream(args)
                .map(String::valueOf)
                .toArray(String[]::new);
    }
}