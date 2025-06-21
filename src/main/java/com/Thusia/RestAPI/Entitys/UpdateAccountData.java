package com.Thusia.RestAPI.Entitys;

public class UpdateAccountData {
    public String type;
    public String id;
    public UpdateAccountAttrebutes attributes;

    public UpdateAccountData(String type, String id, UpdateAccountAttrebutes attributes) {
        this.type = type;
        this.id = id;
        this.attributes = attributes;
    }
}
