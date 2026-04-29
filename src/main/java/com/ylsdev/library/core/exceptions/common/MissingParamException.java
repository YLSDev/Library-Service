package com.ylsdev.library.core.exceptions.common;

import com.ylsdev.library.core.exceptions.BaseException;

public class MissingParamException extends BaseException {
    public MissingParamException() {
        super("errors.com.ylsdev.common.missing_param", "One or more required parameters is null", 400, -1);
    }
}
