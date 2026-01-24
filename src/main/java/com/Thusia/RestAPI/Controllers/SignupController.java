package com.Thusia.RestAPI.Controllers;

import com.Thusia.RestAPI.Entitys.*;
import com.Thusia.RestAPI.Toolbox.Authentication;
import com.Thusia.RestAPI.Toolbox.CrmModuleQueryResultItemDeserializer;
import com.Thusia.RestAPI.Toolbox.HttpTools.HttpRequest;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import software.amazon.awssdk.services.ses.SesClient;
import software.amazon.awssdk.services.ses.model.VerifyEmailIdentityRequest;
import software.amazon.awssdk.services.ses.model.VerifyEmailIdentityResponse;

import java.util.Objects;


@RestController
@RequestMapping("/signup")
public class SignupController {

    @Value("${CRM_API_ServerUrl}")
    private String CRM_API_ServerUrl;

    @Value("${CRM_API_AllModulesUrl}")
    private String CRM_API_AllModulesUrl;

    @Value("${CRM_NewAccountModuleName}")
    private String CRM_NewAccountModuleName;

    @Value("${CRM_NewAccountTypeName}")
    private String CRM_NewAccountTypeName;

    @Value("${JOOMLA_DOMAIN}")
    private String joomlaDomain;

    @Autowired
    private Authentication authentication;

    //Solve the CORS issue. I need to add this to allow the frontend to access the backend.
    @CrossOrigin(origins = "${JOOMLA_DOMAIN}")
    @PostMapping("")
    //Receive the email address and full name from the header
    public ResponseEntity<String> checkIfEmailUsedForAnotherAccount(@RequestBody FrontSignupRequestBody frontSignupRequestBody) {

        System.out.println("Signup is called.");
        SimpleResponseMessage response = new SimpleResponseMessage("");

        String emailAddress = frontSignupRequestBody.getEmailAddress();
        System.out.println("Email address: " + emailAddress);

        String firstName = frontSignupRequestBody.getFirstName();
        System.out.println("First name: " + firstName);

        String lastName = frontSignupRequestBody.getLastName();
        System.out.println("First name: " + lastName);

        // The industry field is used to store the password.
        // Password is received in hashed form from Joomla.
        String password= frontSignupRequestBody.getPassword();
        System.out.println("Password Un-hash: " + password);

        String url = CRM_API_ServerUrl + "/" + CRM_API_AllModulesUrl + "/" + CRM_NewAccountModuleName +"/";
        String token;

        //first control if the provided string is a valid email address format
        // is email address not empty

        if (emailAddress.isEmpty()) {
            response.setMessage(response.getMessage()+"Email Address field cannot be empty."+"\n");
        }
        if (firstName.isEmpty()) {
            response.setMessage(response.getMessage()+"First Name field cannot be empty."+"\n");
        }
        if (lastName.isEmpty()) {
            response.setMessage(response.getMessage()+"Last Name field cannot be empty."+"\n");
        }

        if (password.length() < 10) {
            response.setMessage(response.getMessage()+"Password cannot be shorter than 10 characters."+"\n");
        }

        // Is email containing alphanumeric characters, contains '@', dot, and a domain
        if (!emailAddress.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$")) {
            response.setMessage(response.getMessage()+"Please provide a valid Email Address."+"\n");
        }

        // if response message is not empty, return a bad request response
        if(!Objects.equals(response.getMessage(), "")) {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(new Gson().toJson(response));
        }

        System.out.println("Email address, first name and last name and password format is correct.");

        // get the list of email addresses that are already used in the CRM from the CRM API
        // One must control both users and accounts.
        // Fetch the authentication token
        try {
            token = authentication.getAuthenticationToken();
        } catch (Exception e) {
            response.setMessage("Error while fetching token: " + e.getMessage());

            System.out.println(response.getMessage());
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new Gson().toJson(response));
        }

        // Fetch the account information from CRM to see if the email address is already used for another ACCOUNT
        try {
            String getAllAccountsURL = CRM_API_ServerUrl + "/" + CRM_API_AllModulesUrl+ "/Accounts";
            getAllAccountsURL = getAllAccountsURL + "?filter[email1][eq]="+ emailAddress;
            System.out.println("getAllAccountsURL: " + getAllAccountsURL);
            String accountsWithSameEmailAddress = HttpRequest.get(getAllAccountsURL, token);

            Gson gson = new GsonBuilder()
                    .registerTypeAdapter(CrmSendReceiveData.class, new CrmModuleQueryResultItemDeserializer())
                    .create();

            // Parse the JSON
            CrmSendReceiveMany crmSendReceiveMany = gson.fromJson(accountsWithSameEmailAddress, CrmSendReceiveMany.class);

            if(crmSendReceiveMany.data.length == 0) {
                System.out.println("No account found with the provided email address.");
            } else {
                System.out.println("Found " + crmSendReceiveMany.data.length +
                        " accounts with the provided email address.");
                response.setMessage(
                        "A signup request is already registered for this email address. \n" +
                                "Please check your mailbox to verify your email address."
                );
                return ResponseEntity
                        .status(HttpStatus.BAD_REQUEST)
                        .body(new Gson().toJson(response));
            }
        } catch (Exception e) {
            String message = "Error while fetching the new Account info from CRM: (L128@SingupController)";
            response.setMessage(message + e.getMessage());
            System.out.println(response.getMessage());
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new Gson().toJson(response));
        }

        // Fetch the users information from CRM to see if the email address is already used by a USER (formerly we controlled only Accounts)
        try {
            String getAllAccountsURL = CRM_API_ServerUrl + "/" + CRM_API_AllModulesUrl+ "/Users";
            getAllAccountsURL = getAllAccountsURL + "?filter[email1][eq]="+ emailAddress;
            String usersWithSameEmailAddress = HttpRequest.get(getAllAccountsURL, token);
            CrmSendReceiveMany CrmSendReceiveMany = new Gson().fromJson(
                    usersWithSameEmailAddress, CrmSendReceiveMany.class
            );
            if(CrmSendReceiveMany.data.length == 0) {
                System.out.println("No user found with the provided email address.");
            } else {
                System.out.println("Found " + CrmSendReceiveMany.data.length + " accounts with the provided email address.");
                System.out.println("accountId: " + CrmSendReceiveMany.data[0].id);
                response.setMessage("The email address is already used for another user.");
                return ResponseEntity
                        .status(HttpStatus.BAD_REQUEST)
                        .body(new Gson().toJson(response));
            }
        } catch (Exception e) {
            response.setMessage("Error while fetching the new User info from CRM: " + e.getMessage());

            System.out.println(response.getMessage());
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new Gson().toJson(response));
        }

        // If the email address is not used for another account, register a new account
        try {
            String registerNewAccountURL = CRM_API_ServerUrl + "/" + CRM_API_AllModulesUrl;
            CrmAttributeAccountCreate attributes = new CrmAttributeAccountCreate(firstName, lastName, emailAddress, password);
            CrmSendReceiveData signupBody = new CrmSendReceiveData(CRM_NewAccountTypeName, attributes);
            CrmSendReceiveSingle crmSendReceiveSingle = new CrmSendReceiveSingle(signupBody);

            Gson gson = new Gson();
            String jsonBody = gson.toJson(crmSendReceiveSingle);
            System.out.println("jsonBody: " + jsonBody);
            String signupResponse = HttpRequest.postReturnString(registerNewAccountURL, jsonBody, token);

            try {
                SesClient sesClient = SesClient.builder().build();
                VerifyEmailIdentityRequest request = VerifyEmailIdentityRequest.builder()
                        .emailAddress(emailAddress)
                        .build();
                VerifyEmailIdentityResponse sesResponse = sesClient.verifyEmailIdentity(request);
                if(sesResponse.sdkHttpResponse().isSuccessful()) {
                    System.out.println("A request is sent to AWS SES to verify the email address: " + emailAddress);
                } else {
                    response.setMessage("Error sending request to AWS SES to verify identity. AWS SES response: " + sesResponse.sdkHttpResponse().toString());
                    System.out.println(response.getMessage());
                    return ResponseEntity
                            .status(HttpStatus.INTERNAL_SERVER_ERROR)
                            .body(new Gson().toJson(response));
                }
            } catch (Exception e) {
                response.setMessage("Error sending request to AWS SES to verify identity: " + e.getMessage());
                System.out.println(response.getMessage());
                return ResponseEntity
                        .status(HttpStatus.INTERNAL_SERVER_ERROR)
                        .body(new Gson().toJson(response));
            }
            response.setMessage(
                    "The account is created. Please Check your mailbox to verify your email address. Please note that the email will be sent from amazonses.com domain."
            );
            System.out.println("Account created successfully in CRM.");
            return ResponseEntity
                    .status(HttpStatus.CREATED)
                    .body(new Gson().toJson(response));


        } catch (Exception e) {
            response.setMessage("Error while registering the new account: " + e.getMessage());
            System.out.println(response.getMessage());
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new Gson().toJson(response));
        }
    }

}