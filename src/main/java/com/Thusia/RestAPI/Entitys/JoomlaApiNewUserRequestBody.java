package com.Thusia.RestAPI.Entitys;


import java.util.List;
import java.util.Map;

public class JoomlaApiNewUserRequestBody {
    private String block;
    private String email;
    private List<String> groups;
    private String id;
    private String lastResetTime;
    private String lastvisitDate;
    private String name;
    private Map<String, String> params;
    private String password;
    private String password2;
    private String registerDate;
    private String requireReset;
    private String resetCount;
    private String sendEmail;
    private String username;

    // Default constructor
    public JoomlaApiNewUserRequestBody(String emailAddress, String password, String fullname) {
        this.block = "0"; // Default value for block, 1 means blocked(inactive), 0 means active
        this.email = emailAddress;
        this.groups = List.of("2");
        this.id = "0"; // Default value for id
        this.lastResetTime = ""; // Default value for lastResetTime
        this.lastvisitDate = ""; // Default value for lastvisitDate
        this.name = fullname;
        this.params = Map.of(
                "language", "",
                "admin_language", "",
                "editor", "tinymce",
                "timezone", "Europe/Copenhagen",
                "helpsite", ""
        ); // Default value for params
        this.password = password;
        this.password2 = password;
        this.registerDate = ""; // Default value for registerDate
        this.requireReset = "0"; // Default value for requireReset
        this.resetCount = "0"; // Default value for resetCount
        this.username = emailAddress;
        this.sendEmail = "1";
    }
    // Getters and Setters

    public String getBlock() {
        return block;
    }

    public void setBlock(String block) {
        this.block = block;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public List<String> getGroups() {
        return groups;
    }

    public void setGroups(List<String> groups) {
        this.groups = groups;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getLastResetTime() {
        return lastResetTime;
    }

    public void setLastResetTime(String lastResetTime) {
        this.lastResetTime = lastResetTime;
    }

    public String getLastvisitDate() {
        return lastvisitDate;
    }

    public void setLastvisitDate(String lastvisitDate) {
        this.lastvisitDate = lastvisitDate;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Map<String, String> getParams() {
        return params;
    }

    public void setParams(Map<String, String> params) {
        this.params = params;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getPassword2() {
        return password2;
    }

    public void setPassword2(String password2) {
        this.password2 = password2;
    }

    public String getRegisterDate() {
        return registerDate;
    }

    public void setRegisterDate(String registerDate) {
        this.registerDate = registerDate;
    }

    public String getRequireReset() {
        return requireReset;
    }

    public void setRequireReset(String requireReset) {
        this.requireReset = requireReset;
    }

    public String getResetCount() {
        return resetCount;
    }

    public void setResetCount(String resetCount) {
        this.resetCount = resetCount;
    }

    public String getSendEmail() {
        return sendEmail;
    }

    public void setSendEmail(String sendEmail) {
        this.sendEmail = sendEmail;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }
}
