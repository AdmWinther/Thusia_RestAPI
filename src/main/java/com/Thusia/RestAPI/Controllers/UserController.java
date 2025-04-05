package com.Thusia.RestAPI.Controllers;

import org.springframework.beans.factory.annotation.Value;
import com.Thusia.RestAPI.HttpTools.HttpRequest;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;

@RestController
@RequestMapping("/users")
public class UserController {
    @Value("${JAMES_SERVER_IP}")
    private String JAMES_SERVER_IP;

    @Value("${JAMES_USERS}")
    private String JAMES_USERS;

    @GetMapping("")
    public String getAllUsers() {
        String url = "http://"+JAMES_SERVER_IP+"/"+JAMES_USERS;
        System.out.println("USERS Root is called, URL: " + url);
        return HttpRequest.send(url, "GET", null);
    }

    @GetMapping("/add")
    public String PutNewUsers(@RequestBody String username, String password) {
        String url = "http://"+JAMES_SERVER_IP+"/"+JAMES_USERS+"/"+username;
        System.out.println("URL: " + url);
        String body = "{ \"password\": \"" + password + "\" }";
        return HttpRequest.send(url, "PUT", body);
    }
}