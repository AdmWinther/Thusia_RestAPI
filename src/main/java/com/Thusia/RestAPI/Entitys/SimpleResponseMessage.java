package com.Thusia.RestAPI.Entitys;

public class SimpleResponseMessage {
    private String message;

    public SimpleResponseMessage(String message ) {
        this.message = message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getMessage() {
        return message;
    }
}
