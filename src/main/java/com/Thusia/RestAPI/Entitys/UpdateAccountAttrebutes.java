package com.Thusia.RestAPI.Entitys;

public class UpdateAccountAttrebutes {
    private String assigned_user_id;
    private String website;
    private String sic_code;

    public UpdateAccountAttrebutes(String number) {
        this.assigned_user_id = number;
        this.website = "";
        this.sic_code = "";
    }
}
