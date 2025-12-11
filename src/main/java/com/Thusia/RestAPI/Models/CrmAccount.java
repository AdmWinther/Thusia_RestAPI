package com.Thusia.RestAPI.Models;

import com.Thusia.RestAPI.Entitys.CrmModuleQueryResultMany;
import com.Thusia.RestAPI.Toolbox.Authentication;
import com.Thusia.RestAPI.Toolbox.HttpTools.HttpRequest;
import com.google.gson.Gson;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class CrmAccount {

    @Value("${CRM_API_ServerUrl}")
    private String CRM_API_ServerUrl;

    @Value("${CRM_API_AllModulesUrl}")
    private String CRM_API_AllModulesUrl;

    @Value("${CRM_NewAccountModuleName}")
    private String CRM_NewAccountModuleName;

    @Autowired
    private Authentication authentication;

    public String id;

    public String getAccountId(String username) {
        // Logic to get account ID from CRM using the username
        String getAllAccountsWithThisUsernameURL = CRM_API_ServerUrl + "/" + CRM_API_AllModulesUrl+ "/" +
                CRM_NewAccountModuleName + "?filter[email1][eq]="+ username;
        System.out.println("getAllAccountsURL: " + getAllAccountsWithThisUsernameURL);

        String token = authentication.getAuthenticationToken();
        String accountsWithSameEmailAddress = HttpRequest.get(getAllAccountsWithThisUsernameURL, token);

        CrmModuleQueryResultMany CrmModuleQueryResultMany = new Gson().fromJson(
                accountsWithSameEmailAddress, CrmModuleQueryResultMany.class
        );
        if(CrmModuleQueryResultMany.data.length == 0) {
            throw new RuntimeException("No account found with the provided email address.");
        }

        else {
            System.out.println("Found " + CrmModuleQueryResultMany.data.length +
                    " accounts with the provided email address.");
            String message = "A signup request is already registered for this email address. \n" +
                            "Please check your mailbox to verify your email address.";

            return message;
        }
//        return "mocked-account-id"; // Replace with actual implementation
    }

}
