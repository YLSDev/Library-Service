package com.ylsdev.library.core.apiobjects.payloads;

public class AddMemberPayload {
    private String name;
    private String email;

    public AddMemberPayload() {
    }

    public AddMemberPayload(String title, String author) {
        this.name = title;
        this.email = author;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }
}
