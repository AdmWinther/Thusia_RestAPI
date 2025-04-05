package com.Thusia.RestAPI.Controllers;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;

import java.net.HttpURLConnection;
import java.net.URL;

import com.Thusia.RestAPI.HttpTools.HttpRequest;

@RestController
@RequestMapping("/domains")
public class DomainController {

    @Value("${JAMES_SERVER_IP}")
    private String JAMES_SERVER_IP;

    @Value("${JAMES_DOMAINS}")
    private String JAMES_DOMAINS;


    @GetMapping("")
    public String getAllDomains() {
        String url = "http://"+JAMES_SERVER_IP+"/"+JAMES_DOMAINS;
        return HttpRequest.send(url, "GET", null);
    }

    @GetMapping("/add/{newDomain}")
    public String PutNewDomain(@PathVariable String newDomain) {
        String url = "http://"+JAMES_SERVER_IP+"/"+JAMES_DOMAINS+"/"+newDomain;
        return HttpRequest.send(url, "PUT", null);
    }
}