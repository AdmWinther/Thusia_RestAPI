package com.Thusia.RestAPI.Models;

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
import org.springframework.stereotype.Component;

import java.util.Arrays;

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

    @Value("${CRM_Mask_Email_Module_Name}")
    private String CRM_Mask_Email_Module_Name;

    @Autowired
    private Authentication authentication;

    public String id;

    public CrmSendReceiveData getAccountIdAndAttributesByUsername(String username) {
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
                .registerTypeAdapter(CrmSendReceiveData.class, new CrmModuleQueryResultItemDeserializer())
                .create();

        // Parse the JSON
        CrmSendReceiveMany crmSendReceiveMany = gson.fromJson(accountsWithSameEmailAddress, CrmSendReceiveMany.class);

        if(crmSendReceiveMany.data.length == 0) {
            throw new RuntimeException("No account found with the provided email address.");
        } else if (crmSendReceiveMany.data.length == 1) {
            System.out.println("Found " + crmSendReceiveMany.data.length +
                    " accounts with the provided username.");
            String message = "Now we should make the mailbox.";
            System.out.println(message);

            CrmSendReceiveData account = crmSendReceiveMany.data[0];
            System.out.println("Account (L68@CrmAccountAgent): " + account.toString());
            return account;
        } else {
            String message = "More than one account are found with the specified username.";
            System.out.println(Arrays.toString(crmSendReceiveMany.data));
            throw new RuntimeException(message);
        }
//        return "mocked-account-id"; // Replace with actual implementation
    }

    public ResponseEntity<String> makeNewMaskEmailRecordInCRM(CrmSendReceiveData crmAccount, String requestedEmail) {
        System.out.println("accountIdAndAttributes (L79@CrmAccountAgent): " + crmAccount);

        String crmAccountId = crmAccount.id;

        try {
            //todo; Check if the user has already reached the maximum number of mask emails.

            //todo: make a new Mask Email record on CRM
            CrmAttributeMaskEmailCreate newMaskEmailAttributes = new CrmAttributeMaskEmailCreate(crmAccountId, requestedEmail);
            CrmSendReceiveData newMaskEmailData = new CrmSendReceiveData(CRM_Mask_Email_Module_Name, newMaskEmailAttributes);
            CrmSendReceiveSingle newMaskEmail = new CrmSendReceiveSingle(newMaskEmailData);

            String url = CRM_API_ServerUrl + "/" + CRM_API_AllModulesUrl;

            String token = authentication.getAuthenticationToken();
            String bodyJson = new Gson().toJson(newMaskEmail);

            return HttpRequest.postReturnResponseEntity(url, bodyJson, token);
        }
        catch (Exception e) {
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error, " + e.getMessage());
        }
    }

    public CrmSendReceiveData[] getAccountsMaskEmails(String account_id) {
        String url = CRM_API_ServerUrl + "/" + CRM_API_AllModulesUrl +"/" + CRM_Mask_Email_Module_Name +
                "?filter[account_id_c][eq]=" + account_id;

        String MaskMailRecordsString = HttpRequest.get(url, authentication.getAuthenticationToken());

        System.out.println("before JSON " + MaskMailRecordsString);

        Gson gson = new GsonBuilder()
                .registerTypeAdapter(CrmSendReceiveData.class, new CrmModuleQueryResultItemDeserializer())
                .create();
        CrmSendReceiveMany crmSendReceiveMany = gson.fromJson(MaskMailRecordsString, CrmSendReceiveMany.class);

        System.out.println("JSON passed successfully.");
        return crmSendReceiveMany.data;

    }

    public int getAccountsNumberOfMaskEmails(String account_id) {
        CrmSendReceiveData[] accounts = this.getAccountsMaskEmails(account_id);
        return accounts.length;
    }

    public boolean isAccountAllowedToMakeNewMaskEmail(String account_id) {
        if(this.getAccountsNumberOfMaskEmails(account_id) < maximumNumberOfEmailsPerUser) {
            System.out.println("account is allowed to make a new mask email.");
        } else {
            System.out.println("not allowed to make a new mask email.");
        }
        return this.getAccountsNumberOfMaskEmails(account_id) <= maximumNumberOfEmailsPerUser;
    }
}
