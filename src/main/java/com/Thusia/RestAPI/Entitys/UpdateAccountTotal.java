package com.Thusia.RestAPI.Entitys;

public class UpdateAccountTotal {
    public UpdateAccountData data;


    public UpdateAccountTotal(String type, String id, UpdateAccountAttrebutes attributes) {
        this.data = new UpdateAccountData(type, id, attributes);
    }
}
