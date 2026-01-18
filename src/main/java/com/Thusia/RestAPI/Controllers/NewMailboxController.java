package com.Thusia.RestAPI.Controllers;

import com.Thusia.RestAPI.Entitys.CrmAccountAttributes;
import com.Thusia.RestAPI.Entitys.CrmModuleQueryResultItem;
import com.Thusia.RestAPI.Entitys.NewEmailRequestBody;
import com.Thusia.RestAPI.Entitys.SimpleResponseMessage;
import com.Thusia.RestAPI.Models.CrmAccountAgent;
import com.Thusia.RestAPI.Models.JamesEmailAgent;
import com.Thusia.RestAPI.Models.SignatureCheck;
import com.Thusia.RestAPI.Toolbox.Authentication;
import com.Thusia.RestAPI.Toolbox.HttpTools.HttpRequest;
import com.google.gson.Gson;
import org.apache.commons.codec.digest.HmacAlgorithms;
import org.apache.commons.codec.digest.HmacUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.util.Base64;
import java.nio.charset.StandardCharsets;

@RestController
@RequestMapping("/newemailrequest")
public class NewMailboxController {

    @Value("${CRM_API_ServerUrl}")
    private String CRM_API_ServerUrl;

    @Value("${CRM_API_AllModulesUrl}")
    private String CRM_API_AllModulesUrl;

    @Value("${NEW_EMAIL_REQUEST_SECRET_KEY}")
    private String NEW_EMAIL_REQUEST_SECRET_KEY;

    @Value("${EMAIL_API_ServerUrl}")
    private String EMAIL_API_ServerUrl;

    @Value("${EMAIL_API_ServerPort}")
    private String EMAIL_API_ServerPort;

    @Autowired
    private SignatureCheck signatureCheck;

    @Autowired
    private CrmAccountAgent crmAccountAgent;

    @Autowired
    private JamesEmailAgent jamesEmailAgent;

    @PostMapping("")
    public ResponseEntity<String> createNewMailbox(@RequestHeader("X-Signature") String signature, @RequestBody NewEmailRequestBody requestBody) {
        if(requestBody.getRequestedEmail().isEmpty()) {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body("The email address field is empty.");
        }
        SimpleResponseMessage response = new SimpleResponseMessage("");

        // Verify if the request is from a trusted source
        if(!signatureCheck.isRequestFromTrustedSource(signature, requestBody)) {
            response.setMessage("Not authorised.");
            return ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED)
                    .body(new Gson().toJson(response));
        }

        System.out.println("Request is from a trusted source.");
        // Get the user account ID from CRM based on the username
        CrmModuleQueryResultItem crmAccount = crmAccountAgent.getAccountIdAndAttributesByUsername(requestBody.getUsername());
        System.out.println("returned data (L58@NewMailboxController): " + crmAccount);

        // Make sure the email is not registered before, or if the email address is a valid email address:
        ResponseEntity<String> checkEmailAddressAvailability = jamesEmailAgent.isEmailAddressIsAvailable(requestBody.getRequestedEmail());

        if(checkEmailAddressAvailability.getStatusCode() != HttpStatus.OK){
            return checkEmailAddressAvailability;
        }

        // It will control that each user should have a limit number of email requests, it must be controlled with CRM.
        ResponseEntity<String> crmResult = crmAccountAgent.addNewEmail2Account(crmAccount , requestBody.getRequestedEmail());

        if(crmResult.getStatusCode() != HttpStatus.OK){
            return crmResult;
        }

        ResponseEntity<String> makeingNewMailbox = jamesEmailAgent.addNewEmail(requestBody.getRequestedEmail());
        System.out.println(makeingNewMailbox.getStatusCode());
        if(makeingNewMailbox.getStatusCode().toString().equals("200")) {
            return ResponseEntity.status(HttpStatus.NOT_ACCEPTABLE).body("Failed to make the mailbox." + makeingNewMailbox.getBody());
        } else {
            ResponseEntity<String> forwarding = jamesEmailAgent.setForwarding(requestBody.getUsername(), requestBody.getRequestedEmail());
            System.out.println("Result of making forwarding rule: " + forwarding.getStatusCode());
            // Make a record and add the email address to the account.
//        return ResponseEntity
//                .status(HttpStatus.OK)
//                .body("Email account is made.");


            //make the JSON for adding a new
        }


    }
}
