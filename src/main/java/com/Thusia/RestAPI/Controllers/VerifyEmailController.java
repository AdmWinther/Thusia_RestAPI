package com.Thusia.RestAPI.Controllers;


import com.Thusia.RestAPI.Entitys.Person;
import com.Thusia.RestAPI.Entitys.PersonExtended;
import com.Thusia.RestAPI.Entitys.PersonExtendedSingle;
import com.Thusia.RestAPI.Toolbox.Authentication;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.*;
import org.springframework.beans.factory.annotation.Value;
import com.google.gson.Gson;

import com.Thusia.RestAPI.Toolbox.HttpTools.HttpRequest;

import com.Thusia.RestAPI.Entitys.AuthenticationResponseBody;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;

@RestController
@RequestMapping("/verifyEmail")
public class VerifyEmailController {

    @Value("${CRM_API_ServerUrl}")
    private String CRM_API_ServerUrl;

    @Value("${CRM_API_AllModulesUrl}")
    private String CRM_API_AllModulesUrl;

    @Value("${CRM_NewAccountModuleName}")
    private String CRM_NewAccountModuleName;

    @Autowired
    private Authentication authentication;


    @GetMapping("/postSimple")
    public String postSimple(@RequestParam String id, @RequestParam String verificationCode) {
        String url = CRM_API_ServerUrl + CRM_API_AllModulesUrl + "/" + CRM_NewAccountModuleName +"/" + id;
        String token = authentication.getAuthenticationToken();

        String responseJson = HttpRequest.get(url, token);
        System.out.println("Response JSON: " + responseJson.toUpperCase());
        Gson gson = new Gson();
//        PersonExtendedSingle personExtendedSingle = new PersonExtendedSingle();
        PersonExtendedSingle personExtendedSingle = gson.fromJson(responseJson, PersonExtendedSingle.class);


        PersonExtended personExtended = personExtendedSingle.data;






        System.out.println("PersonExtendedSingle.type: " + personExtended.type);
        System.out.println("id: " + personExtended.id);

        Person person = personExtended.attributes;
        System.out.println("person: " + person.email1);
        return personExtendedSingle.toString();
    }

}