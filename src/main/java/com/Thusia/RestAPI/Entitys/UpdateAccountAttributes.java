package com.Thusia.RestAPI.Entitys;

public class UpdateAccountAttributes {
    private String description;
    private String website;
    private String sic_code;
    private String industry;

    public UpdateAccountAttributes() {
        this.description= "Email is verified";
        this.website = "";      // website is used to store the accound_id, it was needed to generate email link.
        this.sic_code = "";     // sic_code is used to store the email verification code.
        this.industry = "";     //industry is used to store the password hash.
    }
}
