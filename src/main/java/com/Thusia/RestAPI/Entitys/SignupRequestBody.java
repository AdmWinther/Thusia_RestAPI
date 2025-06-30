package com.Thusia.RestAPI.Entitys;

public class SignupRequestBody {
    private final String emailAddress;
    private final String fullName;

    public SignupRequestBody(String emailAddress, String fullName) {
        this.emailAddress = emailAddress;
        this.fullName = fullName;
    }

    public String getEmailAddress() {
        return emailAddress;
    }

    public String getFullName() {
        return fullName;
    }

}
