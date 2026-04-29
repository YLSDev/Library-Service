package com.ylsdev.library.core.exceptions.common;

import com.ylsdev.library.core.exceptions.BaseException;

public class UnsupportedMediaTypeException extends BaseException {
    public UnsupportedMediaTypeException() {
        super("errors.com.ylsdev.common.unsupported_media_type", "Sorry your request could not be processed as you are supplying a media type we do not support.", 415, 1006);
    }
}
