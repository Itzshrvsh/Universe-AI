package com.example.universeai;

public class MessageModel {
    public String text;
    public boolean isUser;

    public MessageModel(String text, boolean isUser) {
        this.text = text;
        this.isUser = isUser;
    }

    public MessageModel(String text, boolean isUser, boolean b) {
    }
}
