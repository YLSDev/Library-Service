package com.ylsdev.library.core.exceptions.common;

import com.ylsdev.library.core.exceptions.BaseException;

public class ServerErrorException extends BaseException {

    public ServerErrorException() {
        super("errors.com.ylsdev.common.server_error", "Sorry the server encountered an error processing your request.", 500, 1000);
    }

    public ServerErrorException(Exception e) {
        super("errors.com.ylsdev.common.server_error", "Sorry the server encountered an error processing your request.", 500, 1000);
        e.printStackTrace();
    }
}
