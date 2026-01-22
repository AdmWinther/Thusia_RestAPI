package com.Thusia.RestAPI.Entitys;

public class CrmAttributeAccountCreate implements CrmAttributeInterface {
    //Because this class is supposed to be sent to CRM and CRM naming convention is different, we need to comply with PHP naming convention.
    //Therefore instead of firstName and lastName, we use first_name for example.
    public String name;
    public String email1;
    public String industry;
    public String sic_code; // sic_code is used to store the email verification code.
    public String rating;
    public String ownership;

    public CrmAttributeAccountCreate(String firstName, String last_name, String emailAddress, String password) {

        //Account does not accept firstName and lastName as separate fields, it accepts name as a single field.
        //So we need to concatenate firstName and lastName with a separator.
        this.name = firstName + " " + last_name ; //This is a concatenation of first_name and last_name.
        this.email1 = emailAddress;
        //The industry field is used to store the password.
        // Later when Account Email Address is verified, the password will be used to create a user in Joomla Frontend.
        // Password is stored hashed and we received the hashed password from Joomla.
        this.industry = password;
        //generate a random 6 digit code and store it in sic_code
        this.sic_code = String.valueOf((int) (Math.random() * 900000) + 100000);

        rating = "0";
        ownership = "";
    }
}
