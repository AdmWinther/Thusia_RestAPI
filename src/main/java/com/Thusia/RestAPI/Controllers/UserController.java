package com.Thusia.RestAPI.Controllers;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/user")
public class UserController {

    @Operation(summary = "Get all items")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successful retrieval"),
            @ApiResponse(responseCode = "404", description = "Items not found")
    })
    @GetMapping("/")
    public String getAllItems() {
        // Your logic to get all items
        return "This is /localhost/user/ endpoint"; // Placeholder return
    }

    @GetMapping("/all")
    public String getDomains() {
        // Your logic to get all items
        return "This is /localhost/user/all endpoint"; // Placeholder return
    }
}