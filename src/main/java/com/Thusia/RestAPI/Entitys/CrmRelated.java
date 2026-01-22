package com.Thusia.RestAPI.Entitys;

public class CrmRelated {
    private final String related;

    public CrmRelated() {
        related = "";
    }

    public CrmRelated(String related) {
        this.related = related;
    }

    public String toString() {
        return related;
    }
}
