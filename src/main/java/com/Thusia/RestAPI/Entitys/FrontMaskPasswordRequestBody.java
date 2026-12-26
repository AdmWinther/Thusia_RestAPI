package com.Thusia.RestAPI.Entitys;

// Change the login password of a mask mailbox.
public class FrontMaskPasswordRequestBody {
    private String username;
    private String maskEmail;
    private String password;

    public String getUsername() {
        return username;
    }

    public String getMaskEmail() {
        return maskEmail;
    }

    public String getPassword() {
        return password;
    }
}
