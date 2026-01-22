package com.Thusia.RestAPI.Entitys;

public class CrmLink {
    private final CrmRelated links;

    public CrmLink() {
        links = new CrmRelated();
    }

    public CrmLink(CrmRelated links) {
        this.links = links;
    }

    public String toString(){
        return "Related : " + links.toString();
    }
}
