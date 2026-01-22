package com.Thusia.RestAPI.Entitys;

public class CrmSendReceiveMany {
    public CrmSendReceiveData[] data;
    public CrmMeta crmMeta;

    public CrmSendReceiveMany(CrmSendReceiveData[] data) {
        this.data = data;
        this.crmMeta = null; // Default meta to null if not provided
    }

    public CrmSendReceiveMany(CrmMeta crmMeta) {
        this.data = null;
        this.crmMeta = crmMeta; // Default meta to null if not provided
    }

    public CrmSendReceiveMany(CrmSendReceiveData[] data, CrmMeta crmMeta) {
        this.data = data;
        this.crmMeta = crmMeta;
    }
}
