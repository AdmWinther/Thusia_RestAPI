package com.Thusia.RestAPI.Controllers;

import com.Thusia.RestAPI.Entitys.*;
import com.Thusia.RestAPI.Models.CrmAccountAgent;
import com.Thusia.RestAPI.Models.CrmMaskEmailAgent;
import com.Thusia.RestAPI.Models.JamesEmailAgent;
import com.Thusia.RestAPI.Models.SignatureCheck;
import com.google.gson.Gson;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/maskemails")
public class MaskEmailController {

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

    @Value("${CRM_Mask_Email_Module_Name}")
    private String CRM_Mask_Email_Module_Name;

    @Autowired
    private SignatureCheck signatureCheck;

    @Autowired
    private CrmAccountAgent crmAccountAgent;

    @Autowired
    private CrmMaskEmailAgent crmMaskEmailAgent;

    @Autowired
    private JamesEmailAgent jamesEmailAgent;

    @PostMapping("")
    public ResponseEntity<String> createNewMailbox(@RequestHeader("X-Signature") String signature, @RequestBody FrontNewEmailRequestBody requestBody) {

        if(requestBody.getRequestedEmail().isEmpty()) {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body("The email address field is empty.");
        }

        // Verify if the request is from a trusted source
        SimpleResponseMessage response = new SimpleResponseMessage("");
        String payload = "{\"username\":\"" + requestBody.getUsername() +  "\",\"name\":\"" + requestBody.getName() + "\",\"requestedEmail\":\"" + requestBody.getRequestedEmail() + "\"}";
        if(!signatureCheck.isRequestFromTrustedSource(signature, payload)) {
            response.setMessage("Not authorised.");
            return ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED)
                    .body(new Gson().toJson(response));
        }
        System.out.println("Request is from a trusted source.");

        try {
            // Get the user account ID from CRM based on the username
            CrmSendReceiveData crmAccount = crmAccountAgent.getAccountIdAndAttributesByUsername(requestBody.getUsername());
            System.out.println("returned data (L58@NewMailboxController): " + crmAccount);

            // Make sure the email is not registered before, or if the email address is a valid email address:
            ResponseEntity<String> checkEmailAddressAvailability = jamesEmailAgent.isEmailAddressIsAvailable(requestBody.getRequestedEmail());

            if(checkEmailAddressAvailability.getStatusCode() != HttpStatus.OK){
                System.out.println("Apache James believes it is not possible to make a new mailbox with this ID.");
                return checkEmailAddressAvailability;
            }
            System.out.println("It seems like Apache James does not have any issue with making a new MaskMail with this ID.");
            //Control if the account is allowed to make new mail mask. For example, there is a maximum for mail mask per account.
            if (crmAccountAgent.isAccountAllowedToMakeNewMaskEmail(crmAccount.id)) {
                System.out.println("It seems that the account is allowed to make a new email.");

                // Mailbox first, CRM record second: if CRM fails, the mailbox is rolled back,
                // so neither system is left with a mask the other doesn't know about.
                ResponseEntity<String> makeNewMailbox = jamesEmailAgent.addNewEmail(requestBody.getRequestedEmail());
                System.out.println("James addNewEmail status: " + makeNewMailbox.getStatusCode());
                if (!makeNewMailbox.getStatusCode().is2xxSuccessful()) {
                    return ResponseEntity.status(HttpStatus.NOT_ACCEPTABLE).body("James did not want to make the mailbox. " + makeNewMailbox.getBody());
                }

                ResponseEntity<String> crmResult = crmMaskEmailAgent.makeNewMaskEmailRecordInCRM(crmAccount, requestBody.getRequestedEmail(), requestBody.getName());
                System.out.println("CRM makeNewMaskEmailRecord status: " + crmResult.getStatusCode());
                if (!crmResult.getStatusCode().is2xxSuccessful()) {
                    boolean rolledBack = jamesEmailAgent.deleteEmail(requestBody.getRequestedEmail());
                    System.out.println("CRM record failed; James mailbox rolled back: " + rolledBack);
                    return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Could not register the mask email in CRM.");
                }

                ResponseEntity<String> forwarding = jamesEmailAgent.setForwarding(requestBody.getUsername(), requestBody.getRequestedEmail());
                System.out.println("Result of making forwarding rule: " + forwarding.getStatusCode());
                return ResponseEntity
                        .status(HttpStatus.OK)
                        .body("Email account is made.");
            } else {
                System.out.println("Account is not allowed to make a new email.");
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Not allowed to make the NewEmail record.");
            }
        } catch (Exception e) {
            throw new RuntimeException("Something went wrong in NewMailboxController.");
        }
        // It will control that each user should have a limit number of email requests, it must be controlled with CRM.
    }

    //Returns the list of mask emails for each user. the request must include request param username
    @GetMapping("")
    public ResponseEntity<String> maskEmailsList(@RequestHeader("X-Signature") String signature, @RequestParam String username) {
        System.out.println("MaskEmailsList is called.");

        if(username.isEmpty()) {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body("The email address field is empty.");
        }

        SimpleResponseMessage response = new SimpleResponseMessage("");

        try {

            String payload = "{\"username\":\"" + username + "\"}";
            if(!signatureCheck.isRequestFromTrustedSource(signature, payload)) {
                response.setMessage("Not authorised.");
                return ResponseEntity
                        .status(HttpStatus.UNAUTHORIZED)
                        .body(new Gson().toJson(response));
            }
            System.out.println("Request is from a trusted source.");

            CrmSendReceiveData account = crmAccountAgent.getAccountIdAndAttributesByUsername(username);
            String id = account.id;

            CrmSendReceiveMany list = crmMaskEmailAgent.getMaskEmailsListByUserId(id);
            //todo: list have the attribute for the mask emails of the user.
            // Make a clean list of mask emails before sending that to Joomla.

            return ResponseEntity.status(HttpStatus.OK).body(new Gson().toJson(list));
        }
        catch (Exception e) {
            System.out.println("Something went wrong in MaskEmailController/maskEmailsList.");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Something went wrong in MaskEmailController/maskEmailsList.");
        }

    }

    @DeleteMapping("")
    public ResponseEntity<String> deleteEmail(@RequestHeader("X-Signature") String signature, @RequestParam String account_id, @RequestParam String maskEmailId, @RequestParam String maskEmailAddress) {
        System.out.println("DELETE MaskEmailsList is called.");

        if(account_id.isEmpty()) {
            System.out.println("Account ID is empty.");
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body("The account_id param is not supplied.");
        }

        if(maskEmailId.isEmpty()) {
            System.out.println("Email ID is empty.");
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body("The maskEmailId param is not supplied.");
        }

        if(maskEmailAddress.isEmpty()) {
            System.out.println("maskEmailAddress Address is empty.");
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body("The maskEmailAddress param is not supplied.");
        }

        SimpleResponseMessage response = new SimpleResponseMessage("");

        try {
            // Control if the request is comming from a trusted source, Joomla.
            String payload = "{\"account_id\":\"" + account_id + "\",\"maskEmailId\":\""+maskEmailId+ "\",\"maskEmailAddress\":\""+maskEmailAddress+"\"}";
            if(!signatureCheck.isRequestFromTrustedSource(signature, payload)) {
                System.out.println("Signature check failed.");
                response.setMessage("Not authorised.");
                return ResponseEntity
                        .status(HttpStatus.UNAUTHORIZED)
                        .body(new Gson().toJson(response));
            }
            System.out.println("Request is from a trusted source.");

            //Try removing the Mask Email Record in CRM
            ResponseEntity<String> crmResponse = crmMaskEmailAgent.delete(maskEmailId);

            System.out.println("In controller, we see the status code as: " + crmResponse.getStatusCode());
            // If operation was successful in CRM, try to remove the email from Apache James too
            if(crmResponse.getStatusCode().toString().equals("201 CREATED")) {
                System.out.println("CRM removed successfully.");
                //Try to delete the email from James too:
                boolean jamesResult = jamesEmailAgent.deleteEmail(maskEmailAddress);
                System.out.println("jamesResult is: " + jamesResult);
                if(jamesResult) {
                    System.out.println("Email deleted successfully in both CRM and James.");
                    return ResponseEntity.status(HttpStatus.OK).body("Email is deleted successfully.");
                } else  {
                    System.out.println("!!!!! - WARNING - CRM record is deleted but email could not be deleted.");
                    return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Server internal error.");
                }
            } else {
                System.out.println("Failed to delete email in CRM. James is not affected.");
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("CRM Server internal error.");
            }
        }
        catch (Exception e) {
            System.out.println("Something went wrong in MaskEmailController/maskEmailsList.");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Something went wrong in MaskEmailController/maskEmailsList.");
        }
    }
}
