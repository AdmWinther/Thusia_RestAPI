package com.Thusia.RestAPI.Entitys;

public class CrmSendReceiveSingle {
    public CrmSendReceiveData data;

    public CrmSendReceiveSingle(){};

    public CrmSendReceiveSingle(CrmSendReceiveData data) {
        this.data = data;
    }

    public CrmSendReceiveSingle(String type, String id, CrmAttributeInterface attributes) {
        this.data = new CrmSendReceiveData(type, id, attributes);
    }

}
