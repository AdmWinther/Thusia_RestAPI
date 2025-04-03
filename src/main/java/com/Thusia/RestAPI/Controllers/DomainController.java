package com.Thusia.RestAPI.Controllers;

import org.springframework.beans.factory.annotation.Value;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.HttpURLConnection;
import java.net.URL;

import com.Thusia.RestAPI.HttpTools.Get;

@RestController
@RequestMapping("/domain")
public class DomainController {

    @Value("${JAMES_SERVER}")
    private String JAMES_SERVER;

    @Operation(summary = "Get all items")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successful retrieval"),
            @ApiResponse(responseCode = "404", description = "Items not found")
    })
    @GetMapping("")
    public String root() {
        return "This is root /localhost/domain endpoint";
    }

    @GetMapping("/add")
    public String getAllItems() {
        String domain = "localhost";
        String url = "https://official-joke-api.appspot.com/random_joke";
        Get.send(url);
        return JAMES_SERVER;
    }

    @GetMapping("/all")
    public String getDomains() {
        return "This is /localhost/domain/all endpoint";
    }
}