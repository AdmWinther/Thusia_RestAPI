package com.Thusia.RestAPI.Entitys;

public class Relationships {
    private final Link emailAddress;
    private final Link securityGroups;
    private final Link users;

    public Relationships() {
        this.emailAddress = new Link();
        this.securityGroups = new Link();
        this.users = new Link();
    }

    public Relationships(Link link) {
        this.emailAddress = link;
        this.securityGroups = new Link();
        this.users = new Link();
    }

    public Relationships(Link link1, Link link2) {
        this.emailAddress = link1;
        this.securityGroups = link2;
        this.users = new Link();
    }

    public Relationships(Link link1, Link link2, Link link3) {
        this.emailAddress = link1;
        this.securityGroups = link2;
        this.users = link3;
    }



    public String toString() {
        return "{Link:" +emailAddress.toString()+ ", Link: " + securityGroups.toString() + ", Link: " + users.toString();
    }
}
