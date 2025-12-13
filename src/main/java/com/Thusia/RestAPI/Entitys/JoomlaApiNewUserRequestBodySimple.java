package com.Thusia.RestAPI.Entitys;

import java.util.Arrays;
import java.util.List;

public class JoomlaApiNewUserRequestBodySimple {
    //an array of strings named groups
    List<String> groups = Arrays.asList("2");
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
