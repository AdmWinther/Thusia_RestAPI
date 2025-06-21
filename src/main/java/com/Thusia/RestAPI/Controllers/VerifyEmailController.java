package com.Thusia.RestAPI.Controllers;


import com.Thusia.RestAPI.Entitys.*;
import com.Thusia.RestAPI.Toolbox.Authentication;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.*;
import org.springframework.beans.factory.annotation.Value;
import com.google.gson.Gson;

import com.Thusia.RestAPI.Toolbox.HttpTools.HttpRequest;

import java.util.ArrayList;
import java.util.List;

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


    @GetMapping("")
    public String verifyEmail(@RequestParam String userId, @RequestParam String code) {
        String url = CRM_API_ServerUrl + CRM_API_AllModulesUrl + "/" + CRM_NewAccountModuleName +"/" + userId;
        String token;
        String verificationCodeFromResponse;
        try {
            token = authentication.getAuthenticationToken();
        } catch (Exception e) {
            String message = "Error while fetching token: ";
            String messageAndExcetption = message + e.getMessage();
            System.out.println(messageAndExcetption);
            return messageAndExcetption;
        }

        try {
            String responseJson = HttpRequest.get(url, token);
            Gson gson = new Gson();
            AccountExtendedSingle accountExtendedSingle = gson.fromJson(responseJson, AccountExtendedSingle.class);
            AccountExtended accountExtended = accountExtendedSingle.data;
            verificationCodeFromResponse = accountExtendedSingle.data.attributes.sic_code;
//            System.out.println(verificationCodeFromResponse);
        } catch (Exception e) {
            String message = "Error while fetching the new account info from CRM: ";
            String messageAndException = message + e.getMessage();
            System.out.println(messageAndException);
            return messageAndException;
        }





        try {
            if(code.equalsIgnoreCase(verificationCodeFromResponse)) {
                String updateAccountUrl = CRM_API_ServerUrl + CRM_API_AllModulesUrl;
                UpdateAccountAttrebutes attributes = new UpdateAccountAttrebutes("1");
                UpdateAccountTotal updateBody = new UpdateAccountTotal(CRM_NewAccountModuleName, userId, attributes);

                Gson gson = new Gson();
                String jsonBody = gson.toJson(updateBody);
                String authenticationResponse = HttpRequest.patch(updateAccountUrl, jsonBody, token);

                return "Email verified successfully for account with ID: " + userId;
            } else {
                return "Verification is not possible. Please contact support.";
            }
        } catch (Exception e) {
            System.out.println("Error while authenticating email address: " + e.getMessage());
            return "Error while authenticating email address: " + e.getMessage();
        }
    }

}