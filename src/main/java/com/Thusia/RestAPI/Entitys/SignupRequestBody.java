package com.Thusia.RestAPI.Entitys;

public class SignupRequestBody {
    private final String emailAddress;
    private final String firstName;
    private final String lastName;
    // The industry field is used to store the password (unhashed).
    private final String industry;


    // The industry field is used to store the password (unhashed).
    public SignupRequestBody(String emailAddress, String firstName, String lastName, String industry) {
        this.emailAddress = emailAddress;
        this.firstName = firstName;
        this.lastName = lastName;
        // The industry field is used to store the password (unhashed).
        this.industry = industry;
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

    // The industry field is used to store the password (unhashed).
    public String getIndustry() {
        return industry;
    }

}
