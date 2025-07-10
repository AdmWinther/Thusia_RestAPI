package com.Thusia.RestAPI.Entitys;

public class SignupRequestBody {
    private final String emailAddress;
    private final String firstName;
    private final String lastName;
    private final String passwordHash;

    public SignupRequestBody(String emailAddress, String firstName, String lastName, String passwordHash) {
        this.emailAddress = emailAddress;
        this.firstName = firstName;
        this.lastName = lastName;
        this.passwordHash = passwordHash;
    }

    public String getEmailAddress() {
        return emailAddress;
    }

    public String getFirstName() {
        return firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

}
