package com.Thusia.RestAPI.Entitys;

public class CreateAccountAttributes { //implements ICrmModuleAttributes {
    public String name;
    public String email1;

    public CreateAccountAttributes(String fullName, String emailAddress) {
        this.name = fullName;
        this.email1 = emailAddress;
    }
}
