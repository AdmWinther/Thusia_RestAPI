package com.Thusia.RestAPI.Entitys;

public class JoomlaApiNewUserRequestBody { // 0 means not blocked, 1 means blocked
    private String email;
    //make an array of Strings and initialize it with ["2"]
    private String[] groups = new String[] {"2"}; // 2 is the default group for registered users
    private String name;
    private String password;
    private String username;


    public JoomlaApiNewUserRequestBody(String email, String name, String password) {
        this.email = email;
        this.name = name;
        this.password = password;
        this.username = email;
    }
}
