package com.Thusia.RestAPI.Entitys;

public class CrmAttributeAccountUpdate implements CrmAttributeInterface {
    private String description;
    private String sic_code;
    private String industry;

    public CrmAttributeAccountUpdate() {
        this.description= "Email is verified";
        this.sic_code = "";     // sic_code is used to store the email verification code.
        this.industry = "";     //industry is used to store the password.
    }
}
