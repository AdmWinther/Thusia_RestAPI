package com.Thusia.RestAPI.Controllers;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


@RestController()
@RequestMapping("/docker")
public class Docker {

    @Value("${TEST_ENV_VAR}")
    private String TEST_ENV_VAR;

    @GetMapping("")
    public String docker() {
        return("You reached the docker endpoint and by the way the CRM_API_ServerUrl is ." + TEST_ENV_VAR);
    }
}
