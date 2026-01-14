package com.Thusia.RestAPI.Models;

import com.Thusia.RestAPI.Entitys.*;
import com.Thusia.RestAPI.Toolbox.Authentication;
import com.Thusia.RestAPI.Toolbox.CrmModuleQueryResultItemDeserializer;
import com.Thusia.RestAPI.Toolbox.HttpTools.HttpRequest;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;

import java.lang.reflect.Type;
import java.util.Arrays;
import java.util.Objects;

@Component
public class CrmAccountAgent {

    @Value("${CRM_API_ServerUrl}")
    private String CRM_API_ServerUrl;

    @Value("${CRM_API_AllModulesUrl}")
    private String CRM_API_AllModulesUrl;

    @Value("${CRM_NewAccountModuleName}")
    private String CRM_NewAccountModuleName;

    @Value("${maximumNumberOfEmailsPerUser}")
    private int maximumNumberOfEmailsPerUser;

    @Autowired
    private Authentication authentication;

    public String id;

    public CrmModuleQueryResultItem getAccountIdAndAttributesByUsername(String username) {
        // Logic to get account ID from CRM using the username
        String getAllAccountsWithThisUsernameURL = CRM_API_ServerUrl + "/" + CRM_API_AllModulesUrl+ "/" +
                CRM_NewAccountModuleName + "?filter[email1][eq]="+ username;
        System.out.println("getAllAccountsURL (L40@CrmAccountAgent): " + getAllAccountsWithThisUsernameURL);

        String token = authentication.getAuthenticationToken();
        String accountsWithSameEmailAddress = HttpRequest.get(getAllAccountsWithThisUsernameURL, token);

        System.out.println("String for accounts With Same Email Address: ");
        System.out.println(accountsWithSameEmailAddress);

        // Create Gson with the custom deserializer
        Gson gson = new GsonBuilder()
                .registerTypeAdapter(CrmModuleQueryResultItem.class, new CrmModuleQueryResultItemDeserializer())
                .create();

        // Parse the JSON
        CrmModuleQueryResultMany crmModuleQueryResultMany = gson.fromJson(accountsWithSameEmailAddress, CrmModuleQueryResultMany.class);

        if(crmModuleQueryResultMany.data.length == 0) {
            throw new RuntimeException("No account found with the provided email address.");
        } else if (crmModuleQueryResultMany.data.length == 1) {
            System.out.println("Found " + crmModuleQueryResultMany.data.length +
                    " accounts with the provided username.");
            String message = "Now we should make the mailbox.";
            System.out.println(message);

            CrmModuleQueryResultItem account = crmModuleQueryResultMany.data[0];
            System.out.println("Account (L68@CrmAccountAgent): " + account.toString());
            return account;
        } else {
            String message = "More than one account are found with the specified username.";
            System.out.println(Arrays.toString(crmModuleQueryResultMany.data));
            throw new RuntimeException(message);
        }
//        return "mocked-account-id"; // Replace with actual implementation
    }

    public ResponseEntity<String> addNewEmail2Account(CrmModuleQueryResultItem crmAccount, String requestedEmail) {
        System.out.println("accountIdAndAttributes (L79@CrmAccountAgent): " + crmAccount);

        String crmAccountId = crmAccount.id;

        try {
            CrmAccountAttributes accountAttributes = crmAccount.GetAccountAttributes();

            System.out.println("accountAttributes (L85@CrmAccountAgent): " + accountAttributes);

            String[] currentEmails = accountAttributes.getCurrentEmails();
            System.out.println("currentEmail L88@CrmAccountAgent : " + Arrays.toString(currentEmails));
            //Make sure the user emails is not exceeding the maximum number of emails a user is allowed to make.
            if(currentEmails.length < maximumNumberOfEmailsPerUser) {

                // Add the new email as a new item in the array of emails.
                // Copy list of current emails and add the new email at the end.
                String[] newEmails = Arrays.copyOf(currentEmails, currentEmails.length + 1);
                newEmails[newEmails.length-1] = requestedEmail;

                // The url for the endpoint of updating an account.
                String updateAccountUrl =  CRM_API_ServerUrl + "/" + CRM_API_AllModulesUrl;

                //Make the attribute
                CrmAccountMaskEmailsUpdate updatedEmailListAttribute = new CrmAccountMaskEmailsUpdate(newEmails);
                CrmModuleQueryResultItem updateAccountItem = new CrmModuleQueryResultItem(crmAccountId, updatedEmailListAttribute);
                CrmModuleQueryResultSingle crmUpdateAccount = new CrmModuleQueryResultSingle(updateAccountItem);

                String token = authentication.getAuthenticationToken();
                Gson gson = new Gson();
                String jsonBody = gson.toJson(crmUpdateAccount);

                System.out.println("jsonBody L108@CrmAccountAgent" + jsonBody);
                String addNewMaskEmailResponse = HttpRequest.patch(updateAccountUrl, jsonBody, token);

                return ResponseEntity
                        .status(HttpStatus.OK)
                        .body("Email is added successfully.");
            } else {
                return ResponseEntity
                        .status(HttpStatus.BAD_REQUEST)
                        .body("The user has reached the maximum number of emails per account.");
            }
        }
        catch (Exception e) {
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error, " + e.getMessage());
        }

    }
}
