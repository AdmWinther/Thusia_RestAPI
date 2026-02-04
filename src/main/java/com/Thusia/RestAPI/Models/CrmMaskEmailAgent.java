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

@Component
public class CrmMaskEmailAgent {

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

    public ResponseEntity<String> makeNewMaskEmailRecordInCRM(CrmSendReceiveData crmAccount, String requestedEmail, String name) {
        System.out.println("accountIdAndAttributes (L79@CrmAccountAgent): " + crmAccount);

        String crmAccountId = crmAccount.id;

        try {
            //todo; Check if the user has already reached the maximum number of mask emails.

            //todo: make a new Mask Email record on CRM
            CrmAttributeMaskEmailCreate newMaskEmailAttributes = new CrmAttributeMaskEmailCreate(crmAccountId, name, requestedEmail);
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

    public CrmSendReceiveMany getMaskEmailsListByUserId(String crmAccountId) {
        String crmUrl = CRM_API_ServerUrl + "/" + CRM_API_AllModulesUrl + "/" +
                CRM_Mask_Email_Module_Name + "?filter[account_id_c][eq]=" + crmAccountId;
        String listJson = HttpRequest.get(crmUrl, authentication.getAuthenticationToken());
        System.out.println("listJson: " + listJson);

        // Create Gson with the custom deserializer
        Gson gson = new GsonBuilder()
                .registerTypeAdapter(CrmSendReceiveData.class, new CrmModuleQueryResultItemDeserializer())
                .create();

        // Parse the JSON
        return gson.fromJson(listJson, CrmSendReceiveMany.class);
    }

    public ResponseEntity<String> delete(String maskEmailId) {
        System.out.println("DELETE method of CrmMaskEmailAgent is called.");
        String crmUrl = CRM_API_ServerUrl + "/" + CRM_API_AllModulesUrl;
        System.out.println("crmUrl: " + crmUrl);
        try {
            CrmSendReceiveSingle body = new CrmSendReceiveSingle(new CrmSendReceiveData());
            body.data.type = CRM_Mask_Email_Module_Name;
            body.data.id = maskEmailId;
            body.data.attributes = new CrmAttributeDelete();

            String bodyJson = new Gson().toJson(body);
            System.out.println("CrmMaskEmailAgent.delete request body JSON : " + bodyJson);

            String token = authentication.getAuthenticationToken();
            System.out.println("Sending request to the CRM API");
            String CrmResponseToDeletestatusCode = HttpRequest.patchNoContentResponseReturnsStatusCode(crmUrl, bodyJson, token);
            System.out.println("CRM response to delete with Status Code: " + CrmResponseToDeletestatusCode);
            return ResponseEntity.status(HttpStatus.CREATED).body(CrmResponseToDeletestatusCode);
        } catch (Exception e) {
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error, " + e.getMessage());
        }

    }
}
