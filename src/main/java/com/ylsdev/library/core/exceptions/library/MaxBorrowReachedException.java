package com.ylsdev.library.core.exceptions.library;

import com.ylsdev.library.core.exceptions.BaseException;

import java.util.Arrays;

public class MaxBorrowReachedException extends BaseException {
    public MaxBorrowReachedException(Object... args) {
        super(
                "errors.com.ylsdev.library.max_borrow_reached",
                format("Sorry, this member cannot borrow anymore books.", args),
                403,
                19013
        );
        MessageVars = Arrays.stream(args)
                .map(String::valueOf)
                .toArray(String[]::new);
    }
}