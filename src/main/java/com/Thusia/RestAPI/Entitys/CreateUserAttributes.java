package com.Thusia.RestAPI.Entitys;

public class CreateUserAttributes  {
    //Because this class is supposed to be sent to CRM and CRM naming convention is different, we need to comply with PHP naming convention.
    //Therefore instead of firstName and lastName, we use last_name for example.
    private String first_name;
    private String last_name;
    private String full_name;
    private String name;
    private String user_name;  //This is going to be the username of the user.
    private String email1;
    private String is_admin = "0";
    private String title = "User";
    private String user_hash; //The default password hash for the user.
    private String employee_status = "Active";
    private boolean factor_auth = false;
    private String status = "Active";


    public CreateUserAttributes(String firstName, String lastName, String emailAddress, String userHash) {
        //Because this class is supposed to be sent to CRM and CRM naming convention is different, we need to comply with PHP naming convention.
        //Therefore instead of firstName and lastName, we use last_name for example.
        this.first_name = firstName; // The first name is set to the full name of the user
        this.last_name = lastName; // The last name is set to the full name of the user
        this.full_name = firstName + " " + lastName; // The full name is a concatenation of first name and last name
        this.name = firstName + " " + lastName; // The name is a concatenation of first name and last name
        this.email1 = emailAddress;
        this.user_name = emailAddress; // The username and email address are the same// This is a placeholder, the actual password hash will be set later
        this.user_hash = userHash;
    }
}
