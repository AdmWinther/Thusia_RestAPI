package com.Thusia.RestAPI.Entitys;

public class CrmModuleQueryResultItem<T> {
    public String type;
    public String id;
    public T attributes;
    public Relationships relationships;

    public CrmModuleQueryResultItem(String type, T attributes) {
        this.type = type;
        this.attributes = attributes;
    }

    public CrmModuleQueryResultItem(String type, String id, T attributes) {
        this.type = type;
        this.id = id;
        this.attributes = attributes;
    }
}


