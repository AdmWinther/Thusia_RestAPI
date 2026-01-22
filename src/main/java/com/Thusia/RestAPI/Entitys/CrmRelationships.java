package com.Thusia.RestAPI.Entitys;

public class CrmRelationships {
    private final CrmLink emailAddress;
    private final CrmLink securityGroups;
    private final CrmLink users;

    public CrmRelationships() {
        this.emailAddress = new CrmLink();
        this.securityGroups = new CrmLink();
        this.users = new CrmLink();
    }

    public CrmRelationships(CrmLink crmLink) {
        this.emailAddress = crmLink;
        this.securityGroups = new CrmLink();
        this.users = new CrmLink();
    }

    public CrmRelationships(CrmLink crmLink1, CrmLink crmLink2) {
        this.emailAddress = crmLink1;
        this.securityGroups = crmLink2;
        this.users = new CrmLink();
    }

    public CrmRelationships(CrmLink crmLink1, CrmLink crmLink2, CrmLink crmLink3) {
        this.emailAddress = crmLink1;
        this.securityGroups = crmLink2;
        this.users = crmLink3;
    }



    public String toString() {
        return "{Link:" +emailAddress.toString()+ ", Link: " + securityGroups.toString() + ", Link: " + users.toString();
    }
}
