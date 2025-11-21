package com.example.studdybuddy.Models;

import java.util.Date;

public class Message {
    private String message;
    private String senderId;
    private String senderName;
    private Date timestamp;

    // empty constructor needed for Firebase
    public Message() {}

    public Message(String message, String senderId, String senderName, Date timestamp) {
        this.message = message;
        this.senderId = senderId;
        this.senderName = senderName;
        this.timestamp = timestamp;
    }

    public String getMessage() {
        return message;
    }

    public String getSenderId() {
        return senderId;
    }

    public Date getTimestamp() {
        return timestamp;
    }

    public String getSenderName() {
        return senderName;
    }
}
