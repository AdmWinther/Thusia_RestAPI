package com.Thusia.RestAPI.Entitys;

public class Link {
    private final Related links;

    public Link() {
        links = new Related();
    }

    public Link(Related links) {
        this.links = links;
    }

    public String toString(){
        return "Related : " + links.toString();
    }
}
