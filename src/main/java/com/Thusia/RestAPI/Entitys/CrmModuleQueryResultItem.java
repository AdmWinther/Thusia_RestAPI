package com.Thusia.RestAPI.Entitys;

public class CrmModuleQueryResultItem {
    public String type;
    public String id;
    public ICrmModuleAttributes attributes;
    public Relationships relationships;

    public CrmModuleQueryResultItem() {
    }

    public CrmModuleQueryResultItem(CrmAccountAttributes attributes) {
        this.type = "Account";
        this.attributes = attributes;
    }

    public CrmModuleQueryResultItem(CreateAccountAttributes attributes) {
        this.type = "Account";
        this.attributes = attributes;
    }

    public CrmModuleQueryResultItem(CrmAccountMaskEmailsUpdate attributes) {
        this.type = "Account";
        this.attributes = attributes;
    }


    public CrmModuleQueryResultItem(CrmUserAttributes attributes) {
        this.type = "User";
        this.attributes = attributes;
    }

    public CrmModuleQueryResultItem(String id, CrmAccountAttributes attributes) {
        this.type = "Account";
        this.id = id;
        this.attributes = attributes;
    }

    public CrmModuleQueryResultItem(String id, CreateAccountAttributes attributes) {
        this.type = "Account";
        this.id = id;
        this.attributes = attributes;
    }

    public CrmModuleQueryResultItem(String id, CrmAccountMaskEmailsUpdate attributes) {
        this.type = "Account";
        this.id = id;
        this.attributes = attributes;
    }

    public CrmModuleQueryResultItem(String id, CrmUserAttributes attributes) {
        this.type = "User";
        this.id = id;
        this.attributes = attributes;
    }

    public String toString() {
        return "{type :" + type + ", id: " + id + ", Attreutes: " + attributes.toString() + ", Relationships: " + relationships.toString() + "}";
    }

    public CrmAccountAttributes GetAccountAttributes() {
        if (this.attributes instanceof CrmAccountAttributes) {
            System.out.println("" + this.attributes);
            return (CrmAccountAttributes) this.attributes;
        } else {
            throw new RuntimeException("The item is not an account");
        }

    }
}


