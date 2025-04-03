package com.Thusia.RestAPI.HttpTools;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;

public class Get {
    // This class is a placeholder for HTTP GET requests.
    // It can be used to implement methods for making GET requests to a server.

    //method send will be used to send a GET request to the server. It requires
    //the URL of the server to which the request is sent.
    public static String send(String url) {
        try {
            // Create a URL object
            URL obj = new URL(url);
            // Open a connection
            HttpURLConnection con = (HttpURLConnection) obj.openConnection();
            con.setRequestMethod("GET");
            // Specify the request method
            // Get the response code
            int responseCode = con.getResponseCode();

            // Read the response
            if (responseCode == HttpURLConnection.HTTP_OK) { // 200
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
                return ("GET request failed");
            }
        } catch (IOException e) {
            e.printStackTrace();
            return ("IOException: " + e.getMessage());
        }
    }
}
