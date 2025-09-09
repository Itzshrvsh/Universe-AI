package com.example.universeai;

public class Message {
    private String message;  // must match Express key

    public Message(String message) {
        this.message = message;
    }

    public String getMessage() {
        return message;
    }
}
