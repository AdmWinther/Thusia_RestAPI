package com.Thusia.RestAPI.Entitys;

public class CrmAttributeMaskEmailCreate implements CrmAttributeInterface {
    private String name;
    private String account_id_c;
    private String mask_email;

    public CrmAttributeMaskEmailCreate(String crmAccountId, String requestedEmail) {
        this.account_id_c = crmAccountId;
        this.mask_email = requestedEmail;
    }

    public CrmAttributeMaskEmailCreate(String crmAccountId, String name, String requestedEmail) {
        this.account_id_c = crmAccountId;
        this.mask_email = requestedEmail;
        this.name = name;
    }

    public String getCrmAccountId() {
        return account_id_c;
    }

    public void setCrmAccountId(String crmAccountId) {
        this.account_id_c = crmAccountId;
    }

    public String getRequestedEmail() {
        return mask_email;
    }

    public void setRequestedEmail(String requestedEmail) {
        this.mask_email = requestedEmail;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    }
