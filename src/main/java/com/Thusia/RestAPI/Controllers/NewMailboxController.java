//package com.Thusia.RestAPI.Controllers;
//
//import com.Thusia.RestAPI.Entitys.NewEmailRequestBody;
//import com.Thusia.RestAPI.Entitys.SimpleResponseMessage;
//import com.Thusia.RestAPI.Models.CrmAccount;
//import com.Thusia.RestAPI.Models.SignatureCheck;
//import com.Thusia.RestAPI.Toolbox.Authentication;
//import com.google.gson.Gson;
//import org.apache.commons.codec.digest.HmacAlgorithms;
//import org.apache.commons.codec.digest.HmacUtils;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.beans.factory.annotation.Value;
//import org.springframework.http.HttpStatus;
//import org.springframework.http.ResponseEntity;
//import org.springframework.web.bind.annotation.*;
//
//import javax.crypto.Mac;
//import javax.crypto.spec.SecretKeySpec;
//import java.util.Base64;
//import java.nio.charset.StandardCharsets;
//
//@RestController
//@RequestMapping("/newemailrequest")
//public class NewMailboxController {
//
//    @Value("${CRM_API_ServerUrl}")
//    private String CRM_API_ServerUrl;
//
//    @Value("${CRM_API_AllModulesUrl}")
//    private String CRM_API_AllModulesUrl;
//
//    @Value("${NEW_EMAIL_REQUEST_SECRET_KEY}")
//    private String NEW_EMAIL_REQUEST_SECRET_KEY;
//
//    @Autowired
//    private SignatureCheck signatureCheck;
//
//    @Autowired
//    private CrmAccount crmAccount;
//
//    @PostMapping("")
//        public ResponseEntity<String> createNewMailbox(@RequestHeader("X-Signature") String signature, @RequestBody NewEmailRequestBody requestBody) {
//        SimpleResponseMessage response = new SimpleResponseMessage("");
//
//        // Verify if the request is from a trusted source
//        if(!signatureCheck.isRequestFromTrustedSource(signature, requestBody)) {
//            response.setMessage("Not authorised.");
//            return ResponseEntity
//                    .status(HttpStatus.UNAUTHORIZED)
//                    .body(new Gson().toJson(response));
//        }
//
//        System.out.println("Request is from a trusted source.");
//        // Get the user account ID from CRM based on the username
//        String crmAccountId = crmAccount.getAccountId(requestBody.getUsername());
//        System.out.println("CRM Account ID: " + crmAccountId);
//        return ResponseEntity
//                .status(HttpStatus.OK)
//                .body(new Gson().toJson(response));
//
//        //#################################The request is comming from a trusted source#################################
//        //todo: each user should have a limit number of email requests, it must be controlled with CRM.
//
//
//        //make the JSON for adding a new
//
//    }
//}
