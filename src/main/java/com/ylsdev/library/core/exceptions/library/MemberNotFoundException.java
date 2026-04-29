package com.ylsdev.library.core.exceptions.library;

import com.ylsdev.library.core.exceptions.BaseException;

import java.util.Arrays;

public class MemberNotFoundException extends BaseException {
    public MemberNotFoundException(Object... args) {
        super(
                "errors.com.ylsdev.library.member_not_found",
                format("Sorry, this member does not exist.", args),
                404,
                19014
        );
        MessageVars = Arrays.stream(args)
                .map(String::valueOf)
                .toArray(String[]::new);
    }
}