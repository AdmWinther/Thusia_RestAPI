package com.Thusia.RestAPI.Entitys;

public class CrmModuleQueryResultMany<T> {
    public CrmModuleQueryResultItem<T>[] data;
    public Meta meta;

    public CrmModuleQueryResultMany(CrmModuleQueryResultItem<T>[] data) {
        this.data = data;
        this.meta = null; // Default meta to null if not provided
    }

    public CrmModuleQueryResultMany(Meta meta) {
        this.data = null;
        this.meta = meta; // Default meta to null if not provided
    }

    public CrmModuleQueryResultMany(CrmModuleQueryResultItem<T>[] data, Meta meta) {
        this.data = data;
        this.meta = meta;
    }
}
