package com.Thusia.RestAPI.Entitys;

public class UpdateAccountData {
    public String type;
    public String id;
    public UpdateAccountAttributes attributes;

    public UpdateAccountData(String type, String id, UpdateAccountAttributes attributes) {
        this.type = type;
        this.id = id;
        this.attributes = attributes;
    }
}
