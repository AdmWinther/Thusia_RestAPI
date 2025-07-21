package com.Thusia.RestAPI.Controllers;

import com.Thusia.RestAPI.Toolbox.Authentication;
import com.Thusia.RestAPI.Entitys.*;


import com.Thusia.RestAPI.Toolbox.HttpTools.HttpRequest;
import com.google.gson.Gson;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/signup")
public class SignupController {

    @Value("${CRM_API_ServerUrl}")
    private String CRM_API_ServerUrl;

    @Value("${CRM_API_AllModulesUrl}")
    private String CRM_API_AllModulesUrl;

    @Value("${FRONT_baseUrl}")
    private String CRM_NewAccountModuleName;

    @Value("${FRONT_baseUrl}")
    private String FRONT_baseUrl;

    @Autowired
    private Authentication authentication;

    //Solve the CORS issue. I need to add this to allow the frontend to access the backend.
    @CrossOrigin(origins = "http://localhost:3000")
    @PostMapping("")
    //Receive the email address and full name from the header
    public ResponseEntity<String> checkIfEmailUsedForAnotherAccount(@RequestBody SignupRequestBody signupRequestBody) {

        System.out.println("Signup is called.");
        String emailAddress = signupRequestBody.getEmailAddress();
        System.out.println("Email address: " + emailAddress);

        String firstName = signupRequestBody.getFirstName();
        System.out.println("First name: " + firstName);

        String lastName = signupRequestBody.getLastName();
        System.out.println("First name: " + lastName);

        // The industry field is used to store the password (unhashed).
        String password= signupRequestBody.getIndustry();
        System.out.println("Password Un-hash: " + password);

        String url = CRM_API_ServerUrl + CRM_API_AllModulesUrl + "/" + CRM_NewAccountModuleName +"/";
        String token;

        //first control if the provided string is a valid email address format
        // is email address not empty
        if (emailAddress.isEmpty()) {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body("Email Address field cannot be empty.");
        }
        if (firstName.isEmpty()) {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body("First Name field cannot be empty.");
        }

        if (lastName.isEmpty()) {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body("Last Name field cannot be empty.");
        }
        // Is email containing alphanumeric characters, contains '@', dot, and a domain
        if (!emailAddress.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$")) {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body("Please provide a valid Email Address.");
        }

        // get the list of email addresses that are already used in the CRM from the CRM API
        // One must control both users and accounts.
        // Fetch the authentication token
        try {
            token = authentication.getAuthenticationToken();
        } catch (Exception e) {
            String message = "Error while fetching token: ";
            String messageAndException = message + e.getMessage();
            System.out.println(messageAndException);
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(messageAndException);
        }

        // Fetch the account information from CRM to see if the email address is already used for another ACCOUNT
        try {
            String getAllAccountsURL = CRM_API_ServerUrl + CRM_API_AllModulesUrl+ "/Accounts";
            getAllAccountsURL = getAllAccountsURL + "?filter[email1][eq]="+ emailAddress;
            System.out.println("getAllAccountsURL: " + getAllAccountsURL);
            String accountsWithSameEmailAddress = HttpRequest.get(getAllAccountsURL, token);
            Gson gson = new Gson();
            CrmModuleQueryResultMany CrmModuleQueryResultMany = gson.fromJson(accountsWithSameEmailAddress, CrmModuleQueryResultMany.class);
            if(CrmModuleQueryResultMany.data.length == 0) {
                System.out.println("No account found with the provided email address.");
            } else {
                System.out.println("Found " + CrmModuleQueryResultMany.data.length + " accounts with the provided email address.");
                return ResponseEntity
                        .status(HttpStatus.BAD_REQUEST)
                        .body("A signup request is already registered for this email address. Please verify your email address.");
            }
        } catch (Exception e) {
            String message = "Error while fetching the new Account info from CRM: ";
            String messageAndException = message + e.getMessage();
            System.out.println(messageAndException);
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(messageAndException);
        }

        // Fetch the users information from CRM to see if the email address is already used by a USER (formerly we controlled only Accounts)
        try {
            String getAllAccountsURL = CRM_API_ServerUrl + CRM_API_AllModulesUrl+ "/Users";
            getAllAccountsURL = getAllAccountsURL + "?filter[email1][eq]="+ emailAddress;
            String usersWithSameEmailAddress = HttpRequest.get(getAllAccountsURL, token);
            Gson gson = new Gson();
            CrmModuleQueryResultMany CrmModuleQueryResultMany = gson.fromJson(usersWithSameEmailAddress, CrmModuleQueryResultMany.class);
            if(CrmModuleQueryResultMany.data.length == 0) {
                System.out.println("No user found with the provided email address.");
            } else {
                System.out.println("Found " + CrmModuleQueryResultMany.data.length + " accounts with the provided email address.");
                System.out.println("accountId: " + CrmModuleQueryResultMany.data[0].id);
                return ResponseEntity
                        .status(HttpStatus.BAD_REQUEST)
                        .body("The email address is already used for another user.");
            }
        } catch (Exception e) {
            String message = "Error while fetching the new User info from CRM: ";
            String messageAndException = message + e.getMessage();
            System.out.println(messageAndException);
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(messageAndException);
        }

        // If the email address is not used for another account, register a new account
        try {
            String registerNewAccountURL = CRM_API_ServerUrl + CRM_API_AllModulesUrl;
            CreateAccountAttributes attributes = new CreateAccountAttributes(firstName, lastName, emailAddress, password);
            CrmModuleQueryResultItem signupBody = new CrmModuleQueryResultItem("Accounts", attributes);
            CrmModuleQueryResultSingle crmModuleQueryResultSingle = new CrmModuleQueryResultSingle(signupBody);

            Gson gson = new Gson();
            String jsonBody = gson.toJson(crmModuleQueryResultSingle);
            System.out.println("jsonBody: " + jsonBody);
            String signupResponse = HttpRequest.post(registerNewAccountURL, jsonBody, token);


            return ResponseEntity
                    .status(HttpStatus.CREATED)
                    .body("The account is created. Please verify your email address.");


        } catch (Exception e) {
            String message = "Error while registering the new account: ";
            String messageAndException = message + e.getMessage();
            System.out.println(messageAndException);
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(messageAndException);
        }
    }

}