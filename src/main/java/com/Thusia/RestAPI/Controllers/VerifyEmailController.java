package com.Thusia.RestAPI.Controllers;


import com.Thusia.RestAPI.Entitys.*;
import com.Thusia.RestAPI.Toolbox.Authentication;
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

    @Autowired
    private Authentication authentication;


    @GetMapping("")
    public ResponseEntity<String> verifyEmail(@RequestParam String userId, @RequestParam String code) {
        String url = CRM_API_ServerUrl + CRM_API_AllModulesUrl + "/" + CRM_NewAccountModuleName +"/" + userId;
        String token;
        CrmModuleQueryResultItem crmModuleQueryResultItem;
        CrmAccountAttributes accountAttributes;
        String verificationCodeFromResponse;


        // Fetch the authentication token
        try {
            token = authentication.getAuthenticationToken();
        } catch (Exception e) {
            String message = "Error while fetching token: ";
            String messageAndException = message + e.getMessage();
            System.out.println(messageAndException);
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(messageAndException);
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
            accountAttributes = (CrmAccountAttributes) crmModuleQueryResultItem.attributes;
            verificationCodeFromResponse = accountAttributes.sic_code;
        } catch (Exception e) {
            String message = "Error while fetching the new account info from CRM: ";
            String messageAndException = message + e.getMessage();
            System.out.println(messageAndException);
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(messageAndException);
        }

        //Verify the code and update the account attributes like setting to ADMIN instead of DEMO
        //TODO: There is no need to update the account attributes, just verify the code. The account will be deleted after the user is created.
        try {
            if(code.equalsIgnoreCase(verificationCodeFromResponse)) {
                System.out.println("Email verified successfully for account with ID: " + userId);
            } else {
                return ResponseEntity
                        .status(HttpStatus.BAD_REQUEST)
                        .body("Verification is not possible. Please contact support.");
            }
        } catch (Exception e) {
            System.out.println("Error while authenticating email address: " + e.getMessage());
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body("Error while authenticating email address: " + e.getMessage());
        }

        //Make a new user from the account information
        try {
            String createUserUrl = CRM_API_ServerUrl + CRM_API_AllModulesUrl;
            // Copy the required attributes from the account to the user
            String email1 = accountAttributes.email1;
            String fullName = accountAttributes.name;
            String firsName = fullName.split("%")[0];
            String lastName = fullName.split("%")[1];
            String userHash = accountAttributes.industry; // The industry field is used to store the password hash
            CreateUserAttributes createUserAttributes = new CreateUserAttributes(firsName, lastName, email1, userHash);

            CrmModuleQueryResultItem<CreateUserAttributes> userItem =
                    new CrmModuleQueryResultItem<CreateUserAttributes>("Users", createUserAttributes);

            CrmModuleQueryResultSingle<CrmModuleQueryResultItem<CreateUserAttributes>> createUserBody =
                    new CrmModuleQueryResultSingle<CrmModuleQueryResultItem<CreateUserAttributes>>(userItem);

            Gson gson = new Gson();
            String jsonBody = gson.toJson(createUserBody);

            String createNewUserResponse = HttpRequest.post(createUserUrl, jsonBody, token);
            System.out.println("createNewUserResponse: " + createNewUserResponse);
            System.out.println("User created successfully.");
            // AFTER ############################################################################



            CrmModuleQueryResultSingle createUserResponse =
                    gson.fromJson(createNewUserResponse, CrmModuleQueryResultSingle.class);

        } catch (Exception e) {
            System.out.println("Error while creating a new user: " + e.getMessage());
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body("Error while creating a new user: " + e.getMessage());
        }

        // Delete the account after the user is created
        try {


            String updateAccountUrl = CRM_API_ServerUrl + CRM_API_AllModulesUrl;
            UpdateAccountAttributes attributes = new UpdateAccountAttributes();
            UpdateAccountTotal updateBody = new UpdateAccountTotal(CRM_NewAccountModuleName, userId, attributes);

            Gson gson = new Gson();
            String jsonBody = gson.toJson(updateBody);
            String authenticationResponse = HttpRequest.patch(updateAccountUrl, jsonBody, token);




            String deleteAccountUrl = CRM_API_ServerUrl + CRM_API_AllModulesUrl + "/" + "Accounts" + "/" + userId;
            String deleteResponse = HttpRequest.delete(deleteAccountUrl, token);
            System.out.println("deleteResponse: " + deleteResponse);
            System.out.println("Account deleted successfully.");
        } catch (Exception e) {
            System.out.println("Error while deleting the account: " + e.getMessage());
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body("Error while deleting the account: " + e.getMessage());
        }

        return ResponseEntity
                .status(HttpStatus.OK)
                .body("Verification is Ok. User is created and Account is deleted.");
    }

}