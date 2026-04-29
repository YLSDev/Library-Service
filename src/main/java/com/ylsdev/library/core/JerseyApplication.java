package com.ylsdev.library.core;

import com.ylsdev.library.core.apiobjects.Book;
import com.ylsdev.library.core.apiobjects.Member;
import jakarta.ws.rs.ApplicationPath;
import org.glassfish.jersey.server.ResourceConfig;

@ApplicationPath("/library")
public class JerseyApplication extends ResourceConfig {
    public JerseyApplication() {
        packages("com.ylsdev");

        Book newBook = new Book("TEST_BOOK", "TEST_TITLE", "TEST_AUTHOR");
        Member newMember = new Member("TEST_MEMBER", "TEST_NAME", "TEST_EMAIL");
    }
}