package com.Thusia.RestAPI.Entitys;

public class CrmModuleQueryResultSingle<T> {
    public CrmModuleQueryResultItem<T> data;

    public CrmModuleQueryResultSingle(CrmModuleQueryResultItem data) {
        this.data = data;
    }

}
