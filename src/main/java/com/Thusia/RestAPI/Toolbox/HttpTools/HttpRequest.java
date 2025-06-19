package com.Thusia.RestAPI.Toolbox.HttpTools;

import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;

public class HttpRequest {
    // This class is a placeholder for HTTP GET requests.
    // It can be used to implement methods for making GET requests to a server.

    // method send will be used to send a GET request to the server. It requires
    // the URL of the server to which the request is sent.
    public static String get(String serverUrl, String token) {
        try {

            URL url = new URL(serverUrl);
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("GET");

            // Set request headers if needed
            connection.setRequestProperty("Accept", "application/json");
            connection.setRequestProperty("Content-Type", "application/json");
            //set the token in the request
            connection.setRequestProperty("Authorization", token);


            // Read response
            BufferedReader reader = new BufferedReader(new InputStreamReader(connection.getInputStream()));
            String line;
            StringBuilder response = new StringBuilder();
            while ((line = reader.readLine()) != null) {
                response.append(line);
            }
            reader.close();

            System.out.println("Response: " + response.toString());
            return response.toString();
        } catch (Exception e) {
            return e.getMessage();
        }
    }

    public static String post(String serverUrl, String jsonBody) {
        try {
            URL url = new URL(serverUrl);
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("POST");

            // Set request headers if needed
            connection.setRequestProperty("Content-Type", "application/json");
            connection.setRequestProperty("Accept", "application/json");
            connection.setRequestProperty("Accept-Encoding", "gzip, deflate, br");

            // Set request body if provided
            connection.setDoOutput(true); // Enable output for request body
            // Define request body

            try (OutputStream os = connection.getOutputStream()) {
                os.write(jsonBody.getBytes());
                os.flush();
            }

            // Read the response properly
            BufferedReader in = new BufferedReader(
                    new InputStreamReader(connection.getInputStream())
            );
            String inputLine;
            StringBuilder responseBody = new StringBuilder();

            while ((inputLine = in.readLine()) != null) {
                responseBody.append(inputLine);
            }
            in.close();

            // Specify the request method
            // Get the response code
            int responseCode = connection.getResponseCode();

            // Read the response
            if (responseCode == HttpURLConnection.HTTP_OK || responseCode == HttpURLConnection.HTTP_NO_CONTENT) { // 200
                                                                                                                    // or
                                                                                                                    // 204

                // Print response code
                System.out.println("Response Code: " + connection.getResponseCode());
                // Read response
                System.out.println("Response Message: " + connection.getResponseMessage());
                //read the response body
                System.out.println("Response Body: " + responseBody.toString());
                return responseBody.toString();
            } else {
                System.out.println("GET request failed");
                return (responseCode + " " + connection.getResponseMessage());
            }

        } catch (Exception e) {
            e.printStackTrace();
            return "Error: " + e.getMessage();
        }
    }

}