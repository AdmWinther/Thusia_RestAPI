package com.Thusia.RestAPI.Controllers;

import org.springframework.beans.factory.annotation.Value;
import com.Thusia.RestAPI.HttpTools.HttpRequest;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/users")
public class UserController {
    @Value("${JAMES_SERVER_IP}")
    private String JAMES_SERVER_IP;

    @Value("${JAMES_USERS}")
    private String JAMES_USERS;

    @GetMapping("")
    public String getAllUsers() {
        String url = "http://" + JAMES_SERVER_IP + "/" + JAMES_USERS;
        System.out.println("USERS Root is called, URL: " + url);
        return HttpRequest.send(url, "GET", null);
    }

    @GetMapping("/add/{username}/{password}")
    public String PutNewUsers(@PathVariable String username, @PathVariable String password) {
        System.out.println("USERS Add is called, URL: " + username + " " + password);
        String url = "http://" + JAMES_SERVER_IP + "/" + JAMES_USERS + "/" + username;
        System.out.println("URL: " + url);
        String body = "{ \"password\": \"" + password + "\" }";
        return HttpRequest.send(url, "PUT", body);
    }
}