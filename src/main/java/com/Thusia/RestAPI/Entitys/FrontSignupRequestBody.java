package com.Thusia.RestAPI.Entitys;

public class FrontSignupRequestBody {
    private final String emailAddress;
    private final String firstName;
    private final String lastName;
    // The industry field is used to store the password (unhashed).
    //later we use the industry field to store the password but for now we can just call it password.
    private final String password;


    // The industry field is used to store the password (unhashed).
    public FrontSignupRequestBody(String emailAddress, String firstName, String lastName, String password) {
        this.emailAddress = emailAddress;
        this.firstName = firstName;
        this.lastName = lastName;
        // The industry field is used to store the password (unhashed).
        this.password = password;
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
    public String getPassword() {
        return password;
    }

}
