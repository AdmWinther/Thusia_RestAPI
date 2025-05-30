package com.Thusia.RestAPI.HttpTools;

import java.io.BufferedReader;
import java.io.DataOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.HashMap;
import java.util.Map;

public class HttpRequest {
    // This class is a placeholder for HTTP GET requests.
    // It can be used to implement methods for making GET requests to a server.

    // method send will be used to send a GET request to the server. It requires
    // the URL of the server to which the request is sent.
    public static String send(String url, String method, String body) {
        try {
            // Create a URL object
            URL obj = new URL(url);
            // Open a connection
            HttpURLConnection con = (HttpURLConnection) obj.openConnection();
            con.setRequestMethod(method);
            // set request body
            Map<String, String> parameters = new HashMap<>();
            parameters.put("password", "password");

            if (body != null) {
                con.setDoOutput(true);
                DataOutputStream out = new DataOutputStream(con.getOutputStream());
                out.writeBytes(body);
                out.flush();
                out.close();
            }
            // Specify the request method
            // Get the response code
            int responseCode = con.getResponseCode();

            // Read the response
            if (responseCode == HttpURLConnection.HTTP_OK || responseCode == HttpURLConnection.HTTP_NO_CONTENT) { // 200
                                                                                                                  // and
                                                                                                                  // 204
                BufferedReader in = new BufferedReader(new InputStreamReader(con.getInputStream()));
                String inputLine;
                StringBuilder response = new StringBuilder();

                while ((inputLine = in.readLine()) != null) {
                    response.append(inputLine);
                }
                in.close();

                // Print the response
                System.out.println("Response: " + response.toString());
                return (response.toString());
            } else {
                System.out.println("GET request failed");
                return (responseCode + " " + con.getResponseMessage());
            }
        } catch (IOException e) {
            e.printStackTrace();
            return ("IOException: " + e.getMessage());
        }
    }
}
