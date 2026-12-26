package com.Thusia.RestAPI.Entitys;

public class CrmAttributeMailMaskReceive implements CrmAttributeInterface {
    private String name;
    private String date_entered;
    private String date_modified;
    private String modified_user_id;
    private String modified_by_name;
    private String created_by;
    private String created_by_name;
    private String description;
    private String deleted;
    private String created_by_link;
    private String modified_user_link;
    private String assigned_user_id;
    private String assigned_user_name;
    private String assigned_user_link;
    private String SecurityGroups;
    private String mask_email;
    private String account_id_c;
    private String assignedtoaccount;

    public String getMaskEmail() {
        return mask_email;
    }
}
