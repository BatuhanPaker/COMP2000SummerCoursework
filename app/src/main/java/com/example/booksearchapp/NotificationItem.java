package com.example.booksearchapp;

public class NotificationItem {
    public String message;
    public long when;
    public boolean read;

    public NotificationItem() {}

    public NotificationItem(String message, long when) {
        this.message = message;
        this.when = when;
    }
}
