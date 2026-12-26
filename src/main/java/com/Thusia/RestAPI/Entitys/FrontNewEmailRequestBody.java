package com.Thusia.RestAPI.Entitys;

public class FrontNewEmailRequestBody {
    private String username;
    private String name;
    private String requestedEmail;
    private String password;

    public String getPassword() {
        return password;
    }

    public String getUsername() {
        return username;
    }

    public String getName() {
        return name;
    }

    public String getRequestedEmail() {
        return requestedEmail;
    }

    public void setName(String newName) {
        this.name = newName;
    }
}
