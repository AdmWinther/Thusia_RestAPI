package com.Thusia.RestAPI.Models;

import com.Thusia.RestAPI.Toolbox.HttpTools.HttpRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;

import java.net.HttpURLConnection;
import java.net.URL;
import java.net.http.HttpResponse;
import java.util.Arrays;

@Component
public class JamesEmailAgent {

    @Value("${EMAIL_API_ServerUrl}")
    private String EMAIL_API_ServerUrl;

    @Value("${EMAIL_API_ServerPort}")
    private String EMAIL_API_ServerPort;

    public ResponseEntity<String> isEmailAddressIsAvailable(String emailAddress) {
        System.out.println("isEmailAddressAvailable START");
        String urlForControlIfEmailAddressIsValid = EMAIL_API_ServerUrl + ":" + EMAIL_API_ServerPort + "/users/" + emailAddress;
        System.out.println("urlForControlIfEmailAddressIsValid: " + urlForControlIfEmailAddressIsValid);
        try {
            URL url = new URL(urlForControlIfEmailAddressIsValid);
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("HEAD");

            // Set request headers if needed
            connection.setRequestProperty("Accept", "application/json");
            connection.setRequestProperty("Content-Type", "application/json");

            int responseCode = connection.getResponseCode();

            // When we ask JAMES for an email address, it sends following responses:
            // curl -XHEAD http://ip:port/users/usernameToBeUsed
            // Resource name “usernameToBeUsed” represents a valid user, hence it should match the criteria at User Repositories documentation
            //
            // Response codes:
            //
            // 200: The user exists
            // 400: The user name is invalid
            // 404: The user does not exist
            // Read the response
            if (responseCode == 200) {
                //There is already a mailbox with this address. It is taken, therefore the request cannot be accepted.
                // We should let the user know that the email address is not available.
                System.out.println("The email address is taken.");
                return ResponseEntity
                        .status(HttpStatus.NOT_ACCEPTABLE)
                        .body("The email address is taken.");
            } else if (responseCode == 400) {
                // The username is invalid, for example, it might have two @ sign.
                System.out.println("Invalid email address.");
                return ResponseEntity
                        .status(HttpStatus.BAD_REQUEST)
                        .body("Invalid email address.");
            } else if (responseCode == 404) {
                System.out.println("Email address is available.");
                return ResponseEntity
                        .status(HttpStatus.OK)
                        .body("Email address is available.");
                //The server is saying the email was not found. So we actually can make the mailbox for this user.
            } else {
                // We get an unexpected response.
                System.out.println("We got a response other than 200, 400, or 404.");
                return ResponseEntity
                        .status(HttpStatus.INTERNAL_SERVER_ERROR)
                        .body("We got a response other than 200, 400, or 404.");
            }
        } catch (Exception e) {
            System.out.println("Error" + e.getMessage());
            throw new RuntimeException("Request failed. JamesEmailAgent line 68. Error Message: " + e.getMessage());
        }

    }

    public ResponseEntity<String> addNewEmail(String emailAddress) {

        try {

            String createNewMailbox = EMAIL_API_ServerUrl + ":" + EMAIL_API_ServerPort + "/users/" + emailAddress;
            System.out.println("createNewMailbox: " + createNewMailbox);
            URL url = new URL(createNewMailbox);
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();

            connection.setRequestMethod("PUT");

            // Set request headers if needed
            connection.setRequestProperty("Accept", "application/json");
            connection.setRequestProperty("Content-Type", "application/json");

            // Enable output to send request body
            connection.setDoOutput(true);

            // Create JSON body
            String jsonBody = "{\"password\":\"Password123!\"}";

            // Write the JSON body to the request
            connection.getOutputStream().write(jsonBody.getBytes("UTF-8"));
            // Create a user
            // curl -XPUT http://ip:port/users/usernameToBeUsed \
            // -d '{"password":"passwordToBeUsed"}' \
            // -H "Content-Type: application/json"
            // Resource name usernameToBeUsed representing valid users, hence it should match the criteria at User Repositories documentation
            //
            // Response codes:
            //
            // 204: The user was successfully created
            // 400: The user name or the payload is invalid
            // 409: The user name already exists
            int responseCode = connection.getResponseCode();
            if(responseCode == 204) {
                return ResponseEntity
                        .status(HttpStatus.OK)
                        .body("Mailbox is made successfully.");
            } else if (responseCode ==400) {
                return ResponseEntity
                        .status(HttpStatus.NOT_ACCEPTABLE)
                        .body("The user name or the payload is invalid.");
            } else if (responseCode ==409) {
                return ResponseEntity
                        .status(HttpStatus.NOT_ACCEPTABLE)
                        .body("The user name already exists.");
            } else {
                return ResponseEntity
                        .status(HttpStatus.INTERNAL_SERVER_ERROR)
                        .body("The response status code is unexpected.");
            }
        } catch (Exception e) {
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Internal Server Error in JamesEmailAgent, :" + e.getMessage());
        }
    }

    public ResponseEntity<String> setForwarding(String destinationEmail, String requestedEmail) {
        try {
            String forwardingUrl = EMAIL_API_ServerUrl + ":" + EMAIL_API_ServerPort + "/address/forwards/" + requestedEmail +
                    "/targets/" + destinationEmail;
            System.out.println(forwardingUrl);
            URL url = new URL(forwardingUrl);

            HttpURLConnection connection = (HttpURLConnection) url.openConnection();

            connection.setRequestMethod("PUT");

            // Set request headers if needed
            connection.setRequestProperty("Accept", "application/json");
            connection.setRequestProperty("Content-Type", "application/json");
            // Create a user
            // curl -XPUT http://ip:port/users/usernameToBeUsed \
            // -d '{"password":"passwordToBeUsed"}' \
            // -H "Content-Type: application/json"
            // Resource name usernameToBeUsed representing valid users, hence it should match the criteria at User Repositories documentation
            //
            // Response codes:
            //
            // 204: The user was successfully created
            // 400: The user name or the payload is invalid
            // 409: The user name already exists
            int responseCode = connection.getResponseCode();
            return ResponseEntity.status(HttpStatus.OK).body("Forwarding rule is made for the new mask." + responseCode);

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Unexpected Error." + e.getMessage());
        }
    }

    public boolean deleteEmail(String emailAddress) {
        System.out.println("***deleteEmail in JAMES: " + emailAddress);

        try {
            String deleteMail = EMAIL_API_ServerUrl + ":" + EMAIL_API_ServerPort + "/users/" + emailAddress;
            System.out.println("deleteMail_URL: " + deleteMail);
            URL url = new URL(deleteMail);
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();


            // Set request headers if needed
            connection.setRequestProperty("Accept", "application/json");
            connection.setRequestProperty("Content-Type", "application/json");


            connection.setRequestMethod("DELETE");
            int responseCode = connection.getResponseCode();
            // Delete a user
            // curl -XDELETE http://ip:port/users/{userToBeDeleted}
            //
            // Response codes:
            //
            // 204: The user was successfully deleted
            System.out.println("JamesEmailAgent.delete response code : "  + responseCode);
            if(responseCode == 204 ) {
                System.out.println("ResponseCode:");
                return true;
            } else {
                return false;
            }
        } catch (Exception e) {
            System.out.println("Error" + e.getMessage());
            return false;
        }
    }
}
