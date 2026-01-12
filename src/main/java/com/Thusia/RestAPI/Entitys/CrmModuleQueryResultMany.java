package com.Thusia.RestAPI.Entitys;

public class CrmModuleQueryResultMany {
    public CrmModuleQueryResultItem[] data;
    public Meta meta;

    public CrmModuleQueryResultMany(CrmModuleQueryResultItem[] data) {
        this.data = data;
        this.meta = null; // Default meta to null if not provided
    }

    public CrmModuleQueryResultMany(Meta meta) {
        this.data = null;
        this.meta = meta; // Default meta to null if not provided
    }

    public CrmModuleQueryResultMany(CrmModuleQueryResultItem[] data, Meta meta) {
        this.data = data;
        this.meta = meta;
    }
}
