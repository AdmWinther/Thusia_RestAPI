package com.Thusia.RestAPI.Toolbox;

import com.Thusia.RestAPI.Entitys.CrmAuthenticationResponseBody;
import com.Thusia.RestAPI.Toolbox.HttpTools.HttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.beans.factory.annotation.Value;
import com.google.gson.Gson;

@Component
public class Authentication {
    @Value("${CRM_API_ServerUrl}")
    private String CRM_API_ServerUrl;

    @Value("${CRM_API_AuthenticationUrl}")
    private String CRM_API_AuthenticationUrl;

    @Value("${CRM_API_AuthenticationClientId}")
    private String CRM_API_AuthenticationClientId;

    @Value("${CRM_API_AuthenticationClientSecret}")
    private String CRM_API_AuthenticationClientSecret;

    public String getAuthenticationToken() {

        String url = CRM_API_ServerUrl + "/" + CRM_API_AuthenticationUrl;
        String jsonBody = "{\"grant_type\":\"client_credentials\", \"client_id\":\""+CRM_API_AuthenticationClientId+"\", \"client_secret\":\""+CRM_API_AuthenticationClientSecret+"\"}";
        String authenticationResponse = HttpRequest.postReturnString(url, jsonBody, "");

        Gson gson = new Gson();
        CrmAuthenticationResponseBody responseBody = gson.fromJson(authenticationResponse, CrmAuthenticationResponseBody.class);
        //System.out.println("Token (Authentication.getAuthenticationToken line 28): " + responseBody.getAccessToken());
        return responseBody.getAccessToken();
    }
}
