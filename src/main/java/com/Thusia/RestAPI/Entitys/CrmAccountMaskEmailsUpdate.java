package com.Thusia.RestAPI.Entitys;

public class CrmAccountMaskEmailsUpdate implements ICrmModuleAttributes{
    private String ownership;
    private int rating;

    public CrmAccountMaskEmailsUpdate(String[] newEmails) {
        this.ownership = String.join(";", newEmails);
        this.rating = newEmails.length;
    }
}
