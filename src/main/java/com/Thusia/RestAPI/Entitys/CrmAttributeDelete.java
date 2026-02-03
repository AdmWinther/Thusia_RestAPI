package com.Thusia.RestAPI.Entitys;

public class CrmAttributeDelete implements CrmAttributeInterface {
    private final String deleted;

    public CrmAttributeDelete() {
        deleted = "1";
    }

    public String getDeleted() {
        return deleted;
    }
}
