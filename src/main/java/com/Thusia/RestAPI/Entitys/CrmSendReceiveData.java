package com.Thusia.RestAPI.Entitys;

public class CrmSendReceiveData {
    public String type;
    public String id;
    public CrmAttributeInterface attributes;
    public CrmRelationships crmRelationships;

    public CrmSendReceiveData() {
    }

    public CrmSendReceiveData(String type, CrmAttributeInterface attributes) {
        this.type = type;
        this.attributes = attributes;
    }

    public CrmSendReceiveData(String type, String id, CrmAttributeInterface attributes) {
        this.type = type;
        this.id = id;
        this.attributes = attributes;
    }

    public String toString() {
        return "{type :" + type + ", id: " + id + ", Attributes: " + attributes.toString() + ", Relationships: " + crmRelationships.toString() + "}";
    }

    public CrmAttributeInterface GetAttributes() {
        if (this.attributes instanceof CrmAttributeAccountReceive) {
            System.out.println("this is an account attribute: " + this.attributes);
            return (CrmAttributeAccountReceive) this.attributes;
        } if (this.attributes instanceof CrmAttributeMaskEmailCreate) {
            System.out.println("this is a Create Mask Email attribute" + this.attributes);
            return (CrmAttributeMaskEmailCreate) this.attributes;
        }

        else {
            throw new RuntimeException("The item is not an account");
        }

    }
}


