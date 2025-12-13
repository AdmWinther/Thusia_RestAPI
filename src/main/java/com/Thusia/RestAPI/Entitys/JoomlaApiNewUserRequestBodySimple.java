package com.Thusia.RestAPI.Entitys;

public class JoomlaApiNewUserRequestBodySimple {
    //an array of strings named groups
    private String[] groups = {"2"};
    private String email;
    private String name;
    private String password;
    private String username;
    public JoomlaApiNewUserRequestBodySimple(String emailAddress, String password, String fullname) {
        this.email = emailAddress;
        this.name = fullname;
        this.password = password;
        this.username = emailAddress;
    }
}
