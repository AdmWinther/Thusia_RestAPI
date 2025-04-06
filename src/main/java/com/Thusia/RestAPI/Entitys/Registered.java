package com.Thusia.RestAPI.Entitys;

import java.security.Timestamp;
import java.time.LocalDateTime;

import org.hibernate.grammars.hql.HqlParser.DateTimeContext;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "registered") // The name of the table in the database
public class Registered {

    @Id // Marks this field as the primary key
    @GeneratedValue(strategy = GenerationType.IDENTITY) // Specifies the strategy for auto-increment
    private Integer id;

    @Column(nullable = false, length = 255) // Specifies the username column
    private String username;

    @Column(nullable = false, length = 255) // Specifies the status column
    private String status;

    @Column(name = "last_update", nullable = false) // Specifies the lastUpdate column, which is not updatable
    private LocalDateTime lastUpdate;

    // Default constructor (required by JPA)
    public Registered() {
    }

    // Getters and Setters
    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Timestamp getLastUpdate() {
        return lastUpdate;
    }

    public void setLastUpdate(Timestamp lastUpdate) {
        this.lastUpdate = lastUpdate;
    }
}