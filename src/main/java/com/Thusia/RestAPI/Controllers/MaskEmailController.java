package com.Thusia.RestAPI.Controllers;

import com.Thusia.RestAPI.Entitys.*;
import com.Thusia.RestAPI.Models.CrmAccountAgent;
import com.Thusia.RestAPI.Models.CrmMaskEmailAgent;
import com.Thusia.RestAPI.Models.JamesEmailAgent;
import com.Thusia.RestAPI.Models.SignatureCheck;
import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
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

    private ResponseEntity<String> notAuthorised() {
        return ResponseEntity
                .status(HttpStatus.UNAUTHORIZED)
                .body(new Gson().toJson(new SimpleResponseMessage("Not authorised.")));
    }

    // The signature is checked over the raw body, exactly as Joomla signed it, so values
    // with quotes, backslashes or non-ASCII characters (e.g. passwords) still verify.
    @PostMapping("")
    public ResponseEntity<String> createNewMailbox(@RequestHeader("X-Signature") String signature, @RequestBody String rawBody) {

        if (!signatureCheck.isRequestFromTrustedSource(signature, rawBody)) {
            return notAuthorised();
        }
        System.out.println("Request is from a trusted source.");
        FrontNewEmailRequestBody requestBody = new Gson().fromJson(rawBody, FrontNewEmailRequestBody.class);

        if (requestBody.getRequestedEmail() == null || requestBody.getRequestedEmail().isEmpty()) {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body("The email address field is empty.");
        }
        if (requestBody.getPassword() == null || requestBody.getPassword().isEmpty()) {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body("The password field is empty.");
        }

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
                ResponseEntity<String> makeNewMailbox = jamesEmailAgent.addNewEmail(requestBody.getRequestedEmail(), requestBody.getPassword());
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
                if (!forwarding.getStatusCode().is2xxSuccessful()) {
                    // Mailbox and CRM record exist; the user can retry with Enable.
                    return ResponseEntity
                            .status(HttpStatus.OK)
                            .body("Mask Email is made, but forwarding could not be enabled. Press Enable to try again.");
                }
                return ResponseEntity
                        .status(HttpStatus.OK)
                        .body("Mask Email is made.");
            } else {
                System.out.println("Account is not allowed to make a new email.");
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Not allowed to make the NewEmail record.");
            }
        } catch (Exception e) {
            throw new RuntimeException("Something went wrong in NewMailboxController.");
        }
        // It will control that each user should have a limit number of email requests, it must be controlled with CRM.
    }

    //Returns the list of mask emails for each user. the request must include request param username.
    //Each item's attributes also carry "forwarding": true/false, read from James.
    @GetMapping("")
    public ResponseEntity<String> maskEmailsList(@RequestHeader("X-Signature") String signature, @RequestParam String username) {
        System.out.println("MaskEmailsList is called.");

        if(username.isEmpty()) {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body("The email address field is empty.");
        }

        try {

            String payload = "{\"username\":\"" + username + "\"}";
            if(!signatureCheck.isRequestFromTrustedSource(signature, payload)) {
                return notAuthorised();
            }
            System.out.println("Request is from a trusted source.");

            CrmSendReceiveData account = crmAccountAgent.getAccountIdAndAttributesByUsername(username);
            String id = account.id;

            CrmSendReceiveMany list = crmMaskEmailAgent.getMaskEmailsListByUserId(id);

            JsonObject tree = new Gson().toJsonTree(list).getAsJsonObject();
            if (tree.has("data") && tree.get("data").isJsonArray()) {
                for (JsonElement item : tree.getAsJsonArray("data")) {
                    JsonObject attributes = item.getAsJsonObject().getAsJsonObject("attributes");
                    if (attributes != null && attributes.has("mask_email")) {
                        String mask = attributes.get("mask_email").getAsString();
                        attributes.addProperty("forwarding", jamesEmailAgent.isForwarding(mask));
                    }
                }
            }

            return ResponseEntity.status(HttpStatus.OK).body(tree.toString());
        }
        catch (Exception e) {
            System.out.println("Something went wrong in MaskEmailController/maskEmailsList.");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Something went wrong in MaskEmailController/maskEmailsList.");
        }

    }

    // Enable or disable forwarding of a mask to the user's real address (the Joomla username).
    // Disabling only removes the forward: the mailbox keeps receiving mail and the user can
    // still log in to it.
    @PutMapping("/forwarding")
    public ResponseEntity<String> setMaskForwarding(@RequestHeader("X-Signature") String signature, @RequestBody String rawBody) {
        if (!signatureCheck.isRequestFromTrustedSource(signature, rawBody)) {
            return notAuthorised();
        }
        FrontMaskForwardingRequestBody requestBody = new Gson().fromJson(rawBody, FrontMaskForwardingRequestBody.class);

        if (!ownsMask(requestBody.getUsername(), requestBody.getMaskEmail())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("This mask does not belong to your account.");
        }

        boolean ok;
        if (requestBody.isEnabled()) {
            ok = jamesEmailAgent.setForwarding(requestBody.getUsername(), requestBody.getMaskEmail())
                    .getStatusCode().is2xxSuccessful();
        } else {
            ok = jamesEmailAgent.removeForwarding(requestBody.getUsername(), requestBody.getMaskEmail());
        }

        if (!ok) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Could not change forwarding.");
        }
        return ResponseEntity.status(HttpStatus.OK)
                .body(requestBody.isEnabled() ? "Forwarding is enabled." : "Forwarding is disabled.");
    }

    // Change the login password of a mask mailbox (active or disabled).
    @PutMapping("/password")
    public ResponseEntity<String> changeMaskPassword(@RequestHeader("X-Signature") String signature, @RequestBody String rawBody) {
        if (!signatureCheck.isRequestFromTrustedSource(signature, rawBody)) {
            return notAuthorised();
        }
        FrontMaskPasswordRequestBody requestBody = new Gson().fromJson(rawBody, FrontMaskPasswordRequestBody.class);

        if (requestBody.getPassword() == null || requestBody.getPassword().isEmpty()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("The password field is empty.");
        }
        if (!ownsMask(requestBody.getUsername(), requestBody.getMaskEmail())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("This mask does not belong to your account.");
        }

        if (!jamesEmailAgent.changePassword(requestBody.getMaskEmail(), requestBody.getPassword())) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Could not change the password.");
        }
        return ResponseEntity.status(HttpStatus.OK).body("Password is changed.");
    }

    // No DELETE endpoint: masks are never deleted, so an address can never pass to another user.

    // True if the mask is in the CRM mask list of the account with this username.
    private boolean ownsMask(String username, String maskEmail) {
        if (username == null || username.isEmpty() || maskEmail == null || maskEmail.isEmpty()) {
            return false;
        }
        try {
            CrmSendReceiveData account = crmAccountAgent.getAccountIdAndAttributesByUsername(username);
            CrmSendReceiveMany list = crmMaskEmailAgent.getMaskEmailsListByUserId(account.id);
            if (list == null || list.data == null) {
                return false;
            }
            for (CrmSendReceiveData item : list.data) {
                if (item.attributes instanceof CrmAttributeMailMaskReceive
                        && maskEmail.equalsIgnoreCase(((CrmAttributeMailMaskReceive) item.attributes).getMaskEmail())) {
                    return true;
                }
            }
            return false;
        } catch (Exception e) {
            System.out.println("Ownership check failed: " + e.getMessage());
            return false;
        }
    }
}
