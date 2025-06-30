package com.Thusia.RestAPI.Controllers;


import com.Thusia.RestAPI.Entitys.*;
import com.Thusia.RestAPI.Toolbox.Authentication;
import com.google.gson.reflect.TypeToken;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.*;
import org.springframework.beans.factory.annotation.Value;
import com.google.gson.Gson;

import com.Thusia.RestAPI.Toolbox.HttpTools.HttpRequest;

import java.lang.reflect.Type;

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
        CrmModuleQueryResultItem crmModuleQueryResultItem;
        String verificationCodeFromResponse;


        // Fetch the authentication token
        try {
            token = authentication.getAuthenticationToken();
        } catch (Exception e) {
            String message = "Error while fetching token: ";
            String messageAndException = message + e.getMessage();
            System.out.println(messageAndException);
            return messageAndException;
        }

        // Fetch the account information from CRM
        try {
            String responseJson = HttpRequest.get(url, token);
            Gson gson = new Gson();

            // Deserialize the JSON response into CrmModuleQueryResultSingle
            //because CrmModuleQueryResultSingle is a generic class, we need to specify the type
            Type type = new TypeToken<CrmModuleQueryResultSingle<CrmAccountAttributes>>() {}.getType();

            CrmModuleQueryResultSingle<CrmAccountAttributes> crmModuleQueryResultSingle =
                    gson.fromJson(responseJson, type);
            crmModuleQueryResultItem = crmModuleQueryResultSingle.data;

            System.out.println(crmModuleQueryResultItem.attributes.getClass());
            verificationCodeFromResponse = "1111";
            System.out.println("before");
            verificationCodeFromResponse = ((CrmAccountAttributes) crmModuleQueryResultItem.attributes).sic_code;
            System.out.println("after");
            System.out.println("Verification code from response: " + verificationCodeFromResponse);
        } catch (Exception e) {
            String message = "Error while fetching the new account info from CRM: ";
            String messageAndException = message + e.getMessage();
            System.out.println(messageAndException);
            return messageAndException;
        }




        //Verify the code
        try {
            if(code.equalsIgnoreCase(verificationCodeFromResponse)) {
                String updateAccountUrl = CRM_API_ServerUrl + CRM_API_AllModulesUrl;
                UpdateAccountAttrebutes attributes = new UpdateAccountAttrebutes("1");
                UpdateAccountTotal updateBody = new UpdateAccountTotal(CRM_NewAccountModuleName, userId, attributes);

                Gson gson = new Gson();
                String jsonBody = gson.toJson(updateBody);
                String authenticationResponse = HttpRequest.patch(updateAccountUrl, jsonBody, token);

                System.out.println("Email verified successfully for account with ID: " + userId);
            } else {
                return "Verification is not possible. Please contact support.";
            }
        } catch (Exception e) {
            System.out.println("Error while authenticating email address: " + e.getMessage());
            return "Error while authenticating email address: " + e.getMessage();
        }

        //Make a new user from the account information
        return "Verification is Ok.";
//        try {
//            String createUserUrl = CRM_API_ServerUrl + CRM_API_AllModulesUrl;
//            List<String> roles = new ArrayList<>();
//            roles.add("1");
//            CreateUserAttributes attributes = new CreateUserAttributes(accountExtended.attributes.email, accountExtended.attributes.first_name, accountExtended.attributes.last_name, roles);
//            CreateUserData data = new CreateUserData("Users", attributes);
//            CreateUserRequestBody requestBody = new CreateUserRequestBody(data);

//            Gson gson = new Gson();
//            String jsonBody = gson.toJson(requestBody);
//            String authenticationResponse = HttpRequest.post(createUserUrl, jsonBody, token);
//
//            System.out.println("New user created successfully: " + authenticationResponse);
//            return "New user created successfully: " + authenticationResponse;

//        } catch (exception e) {
//            System.out.println("Error while creating a new user: " + e.getMessage());
//            return "Error while creating a new user: " + e.getMessage();
//        }
    }

}