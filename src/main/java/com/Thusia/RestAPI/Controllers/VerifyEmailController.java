package com.Thusia.RestAPI.Controllers;


import com.Thusia.RestAPI.Entitys.*;
import com.Thusia.RestAPI.Toolbox.Authentication;
import com.Thusia.RestAPI.Toolbox.CrmModuleQueryResultItemDeserializer;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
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

    @Value("${JOOMLA_DOMAIN}")
    private String JOOMLA_DOMAIN;

    @Value("${JOOMLA_API_BASE_URL}")
    private String JOOMLA_API_BASE_URL;


    @Value("${JOOMLA_API_USERS}")
    private String JOOMLA_API_USERS;

    @Value("${JOOMLA_API_TOKEN}")
    private String JOOMLA_API_TOKEN;

    @Autowired
    private Authentication authentication;


    @GetMapping("")
    public ResponseEntity<String> verifyEmail(@RequestParam String userId, @RequestParam String code) {
        System.out.println("VerifyEmailController: userId: " + userId + ", code: " + code);
        String url = CRM_API_ServerUrl + "/" + CRM_API_AllModulesUrl + "/" + CRM_NewAccountModuleName +"/" + userId;
        String token;
        CrmModuleQueryResultItem crmModuleQueryResultItem;
        CrmAccountAttributes accountAttributes;
        String verificationCodeFromResponse;


        // Fetch the authentication token
        try {
            token = authentication.getAuthenticationToken();
            System.out.println("Token fetched successfully.");
        } catch (Exception e) {
            System.out.println("Error while fetching token");
            String message = "Error while fetching token: ";
            String messageAndException = message + e.getMessage();
            System.out.println(messageAndException);
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(messageAndException);
        }

        // Fetch the account information from CRM
        try {
            System.out.println("Fetching account info from CRM for Account_ID: " + userId);
            String responseJson = HttpRequest.get(url, token);
            //#########################
//            Gson gson = new Gson();
//            // Deserialize the JSON response into CrmModuleQueryResultSingle
//            //because CrmModuleQueryResultSingle is a generic class, we need to specify the type
//            Type type = new TypeToken<CrmModuleQueryResultSingle<CrmAccountAttributes>>() {}.getType();
//
//            CrmModuleQueryResultSingle<CrmAccountAttributes> crmModuleQueryResultSingle =
//                    gson.fromJson(responseJson, type);
            //######################
            // Create Gson with the custom deserializer
            System.out.println("responseJson L89@VerifyEmailController: " + responseJson);
            Gson gson = new GsonBuilder()
                    .registerTypeAdapter(CrmModuleQueryResultItem.class, new CrmModuleQueryResultItemDeserializer())
                    .create();
            CrmModuleQueryResultMany crmModuleQueryResultMany = gson.fromJson(responseJson, CrmModuleQueryResultMany.class);

            crmModuleQueryResultItem = crmModuleQueryResultMany.data[0];
            accountAttributes = (CrmAccountAttributes) crmModuleQueryResultItem.attributes;
            verificationCodeFromResponse = accountAttributes.sic_code;
            System.out.println("Account info fetched successfully from CRM.");
        } catch (Exception e) {
            String message = "Error while fetching the new account info from CRM: (L89@VerifyEmailController)";
            System.out.println(message);
            String messageAndException = message + e.getMessage();
            System.out.println(messageAndException);
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(messageAndException);
        }

        //Verify the code and
        //UPDATE1: CREATE A USER IN JOOMLA FROM THE ACCOUNT INFORMATION
        //UPDATE2: Change the account type to customer.
        try {
            System.out.println("Verifying the code for Account_ID: " + userId);
            if(code.equalsIgnoreCase(verificationCodeFromResponse)) {
                System.out.println("Account_ID and Code are correct for Account_ID: " + userId);
            } else {
                System.out.println("Either Code or Account_ID is incorrect for Account_ID: " + userId);
                return ResponseEntity
                        .status(HttpStatus.BAD_REQUEST)
                        .body("Either Code or Account_ID is incorrect.");
            }
        } catch (Exception e) {
            System.out.println("Error while authenticating email address: " + e.getMessage());
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body("Error while authenticating email address: " + e.getMessage());
        }

        //Make a new user from the account information in Joomla
        //TODO: Create a user in Joomla from the account information
        try {
            System.out.println("Creating a new user in Joomla from the account information for Account_ID: " + userId);
            String createUserUrl = JOOMLA_DOMAIN + JOOMLA_API_BASE_URL + JOOMLA_API_USERS;
            // Copy the required attributes from the account to the user
            String email1 = accountAttributes.email1;
            String fullName = accountAttributes.name;
            String password = accountAttributes.industry; // The industry field is used to store the password
            //JoomlaApiNewUserRequestBody joomlaUser = new JoomlaApiNewUserRequestBody(email1, password, fullName);
            JoomlaApiNewUserRequestBodySimple joomlaUser = new JoomlaApiNewUserRequestBodySimple(email1, password, fullName);

            Gson gson = new Gson();
            String jsonBody = gson.toJson(joomlaUser);

            System.out.println("Joomla NewUserRequestBody: " + jsonBody);

            String apiResponse = HttpRequest.postJoomla(createUserUrl, jsonBody, JOOMLA_API_TOKEN);
            System.out.println("Joomla createNewUserResponse: " + apiResponse);
            System.out.println("User created successfully.");

            JoomlaApiNewUserResponse joomlaResponse =
                    gson.fromJson(apiResponse, JoomlaApiNewUserResponse.class);

        } catch (Exception e) {
            System.out.println("Error while creating a new user in Joomla: " + e.getMessage());
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body("Error while creating a new user in Joomla: " + e.getMessage());
        }

        // Change the account type to customer
        try {
            String updateAccountUrl = CRM_API_ServerUrl + "/" + CRM_API_AllModulesUrl;
            UpdateAccountAttributes attributes = new UpdateAccountAttributes();
            UpdateAccountTotal updateBody = new UpdateAccountTotal(CRM_NewAccountModuleName, userId, attributes);

            Gson gson = new Gson();
            String jsonBody = gson.toJson(updateBody);
            String authenticationResponse = HttpRequest.patch(updateAccountUrl, jsonBody, token);

        } catch (Exception e) {
            System.out.println("Error while updating the account after email verification: " + e.getMessage());
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body("Error while updating the account after email verification: " + e.getMessage());
        }

        return ResponseEntity
                .status(HttpStatus.OK)
                .body("Verification is Ok. User is created in Joomla.");
    }

}