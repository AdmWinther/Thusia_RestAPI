package com.Thusia.RestAPI.Toolbox.HttpTools;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Arrays;

public class HttpRequest {
    // This class is a placeholder for HTTP GET requests.
    // It can be used to implement methods for making GET requests to a server.

    // method send will be used to send a GET request to the server. It requires
    // the URL of the server to which the request is sent.
    public static String get(String serverUrl, String token) {
        try {
            System.out.println(serverUrl);
            URL url = new URL(serverUrl);
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("GET");

            // Set request headers if needed
            connection.setRequestProperty("Accept", "application/json");
            connection.setRequestProperty("Content-Type", "application/json");
            //set the token in the request
            connection.setRequestProperty("Authorization", token);


            int responseCode = connection.getResponseCode();
            int[] acceptableResponseCodes = new int[]{
                    HttpURLConnection.HTTP_OK, // 200
                    HttpURLConnection.HTTP_CREATED, // 201
                    HttpURLConnection.HTTP_NO_CONTENT // 204
            };
            // Read the response
            if (Arrays.stream(acceptableResponseCodes).anyMatch(code -> code == responseCode)) {   // 200, 201 or 204
                // Read response
                BufferedReader reader = new BufferedReader(new InputStreamReader(connection.getInputStream()));
                String line;
                StringBuilder response = new StringBuilder();
                while ((line = reader.readLine()) != null) {
                    response.append(line);
                }
                reader.close();

//                System.out.println("Response (HttpRequest.get line 40): " + response.toString());
                return response.toString();
//            } if (responseCode == HttpURLConnection.HTTP_UNAUTHORIZED) {
//                return ("{\"Error\": \"GET request failed. HttpRequest.java line 43. ResponseCode: " + responseCode + " " + connection.getResponseMessage() + "\"}");
            } else {
                //Throw an exception if the response code is not OK or NO_CONTENT
                throw new Exception("GET request failed. HttpRequest.java line 54. ResponseCode: " + responseCode + " " + connection.getResponseMessage());
//                System.out.println("{\"Error\": \"GET request failed. HttpRequest.java line 45. ResponseCode: " + responseCode + " " + connection.getResponseMessage() + "\"}");
//                return ("{\"Error\": \"GET request failed. HttpRequest.java line 46. ResponseCode: " + responseCode + " " + connection.getResponseMessage() + "\"}");
            }
        } catch (Exception e) {
            throw new RuntimeException("GET request failed. HttpRequest.java line 59. Error Message: " + e.getMessage());
//            return ("{\"Error\": \"GET request failed HttpRequest.java line 49. Error Message: " + e.getMessage() + "\"}");
        }
    }

    public static String postReturnString(String serverUrl, String jsonBody, String token) {
        try {
            URL url = new URL(serverUrl);
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("POST");

            // Set request headers if needed
            connection.setRequestProperty("Content-Type", "application/json");
            connection.setRequestProperty("Accept", "application/json");
            connection.setRequestProperty("Accept-Encoding", "gzip, deflate, br");
            if (token != null && !token.isEmpty()) connection.setRequestProperty("Authorization", token); //set the token in the request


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

            int[] acceptableResponseCodes = new int[]{
                    HttpURLConnection.HTTP_OK, // 200
                    HttpURLConnection.HTTP_CREATED, // 201
                    HttpURLConnection.HTTP_NO_CONTENT // 204
            };
            // Read the response
            if (Arrays.stream(acceptableResponseCodes).anyMatch(code -> code == responseCode)) {   // 200, 201 or 204



                // Print response code
                System.out.println("Response Code (HttpRequest.post line 98): " + connection.getResponseCode());
                // Read response
//                System.out.println("Response Message (HttpRequest.post line 100): " + connection.getResponseMessage());
                //read the response body
//                System.out.println("Response Body (HttpRequest.post line 102): " + responseBody.toString());
                return responseBody.toString();
            } else {
                //Throw an exception if the response code is not OK or NO_CONTENT
                throw new Exception("POST request failed, HttpRequest.java line 121. ResponseCode: " + responseCode + " " + connection.getResponseMessage());
//                System.out.println("{\"Error\": \"POST request failed, HttpRequest.java line 101. ResponseCode: "+responseCode + " " + connection.getResponseMessage()+"\"}");
//                return ("{\"Error\": \"POST request failed, HttpRequest.java line 101. ResponseCode: "+responseCode + " " + connection.getResponseMessage()+"\"}");
            }

        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("POST request failed. HttpRequest.java line 128. Error Message: " + e.getMessage());
//            return ("{\"Error\": \"POST request failed. HttpRequest.java line 106. Error Message: " + e.getMessage() + "\"}");
        }
    }


    public static String postJoomla(String serverUrl, String jsonBody, String token) {
        try {
            System.out.println("Joomla POST Request");
            System.out.println("Server URL: " + serverUrl);
            System.out.println("JSON Body: " + jsonBody);

            URL url = new URL(serverUrl);
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("POST");

            // Set request headers if needed
            connection.setRequestProperty("Content-Type", "application/json");
            connection.setRequestProperty("Accept", "*/*");
            connection.setRequestProperty("Accept-Encoding", "gzip, deflate, br");
            //send the token in Bearer format
            System.out.println("Token" + token);
            if (token != null && !token.isEmpty()) connection.setRequestProperty("Authorization", "Bearer " + token); //set the token in the request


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

            int[] acceptableResponseCodes = new int[]{
                    HttpURLConnection.HTTP_OK, // 200
                    HttpURLConnection.HTTP_CREATED, // 201
                    HttpURLConnection.HTTP_NO_CONTENT // 204
            };
            // Read the response
            if (Arrays.stream(acceptableResponseCodes).anyMatch(code -> code == responseCode)) {   // 200, 201 or 204



                // Print response code
                System.out.println("Response Code (HttpRequest.post line 183): " + connection.getResponseCode());
                // Read response
//                System.out.println("Response Message (HttpRequest.post line 100): " + connection.getResponseMessage());
                //read the response body
//                System.out.println("Response Body (HttpRequest.post line 102): " + responseBody.toString());
                return responseBody.toString();
            } else {
                //Throw an exception if the response code is not OK or NO_CONTENT
                throw new Exception("POST request failed, HttpRequest.java line 196. ResponseCode: " + responseCode + " " + connection.getResponseMessage());
//                System.out.println("{\"Error\": \"POST request failed, HttpRequest.java line 101. ResponseCode: "+responseCode + " " + connection.getResponseMessage()+"\"}");
//                return ("{\"Error\": \"POST request failed, HttpRequest.java line 101. ResponseCode: "+responseCode + " " + connection.getResponseMessage()+"\"}");
            }

        } catch (Exception e) {
            System.out.println(e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("POST request failed. HttpRequest.java line 204. Error Message: " + e.getMessage());
//            return ("{\"Error\": \"POST request failed. HttpRequest.java line 106. Error Message: " + e.getMessage() + "\"}");
        }
    }

    public static String patch(String serverUrl, String jsonBody, String token) {
        try {
            URL url = new URL(serverUrl);
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("POST");

            // Set request headers if needed
            connection.setRequestProperty("Content-Type", "application/json");
            connection.setRequestProperty("Accept", "application/json");
            connection.setRequestProperty("Accept-Encoding", "gzip, deflate, br");
            connection.setRequestProperty("X-HTTP-Method-Override", "PATCH"); // Override to PATCH method
            connection.setRequestProperty("Authorization", token);

            // Set request body if provided
            connection.setDoOutput(true); // Enable output for request body
            // Define request body

            try (OutputStream os = connection.getOutputStream()) {
                os.write(jsonBody.getBytes());
                os.flush();
            } catch (Exception e) {
                System.out.println("getting OutputStream failed.");
                throw new RuntimeException("getting OutputStream failed.");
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
            int[] acceptableResponseCodes = new int[]{
                    HttpURLConnection.HTTP_OK, // 200
                    HttpURLConnection.HTTP_CREATED, // 201
                    HttpURLConnection.HTTP_NO_CONTENT // 204
            };
            // Read the response
            if (Arrays.stream(acceptableResponseCodes).anyMatch(code -> code == responseCode)) {   // 200, 201 or 204


                // Print response code
                System.out.println("PATCH Response Code (HttpRequest.PATCH line 264): " + connection.getResponseCode());
                // Read response
//                System.out.println("Response Message (HttpRequest.post line 100): " + connection.getResponseMessage());
                //read the response body
//                System.out.println("Response Body (HttpRequest.post line 102): " + responseBody.toString());
                return responseBody.toString();
            } else {
                //Throw an exception if the response code is not OK or NO_CONTENT
                throw new Exception("PATCH request failed, HttpRequest.java line 274. ResponseCode: " + responseCode + " " + connection.getResponseMessage());
//                System.out.println("{\"Error\": \"POST request failed, HttpRequest.java line 101. ResponseCode: "+responseCode + " " + connection.getResponseMessage()+"\"}");
//                return ("{\"Error\": \"POST request failed, HttpRequest.java line 101. ResponseCode: "+responseCode + " " + connection.getResponseMessage()+"\"}");
            }

        } catch (Exception e) {

            e.printStackTrace();
            throw new RuntimeException("POST request failed. HttpRequest.java line 196. Error Message: " + e.getMessage());
//            return ("{\"Error\": \"POST request failed. HttpRequest.java line 106. Error Message: " + e.getMessage() + "\"}");
        }
    }

    public static String patchNoContentResponseReturnsStatusCode(String serverUrl, String jsonBody, String token) {
        try {

            URL url = new URL(serverUrl);
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();

            connection.setRequestMethod("POST");


            // Set request headers if needed
            connection.setRequestProperty("Content-Type", "application/json");
            connection.setRequestProperty("Accept", "application/json");
            connection.setRequestProperty("Accept-Encoding", "gzip, deflate, br");
            connection.setRequestProperty("X-HTTP-Method-Override", "PATCH"); // Override to PATCH method
            connection.setRequestProperty("Authorization", token);


            // Set request body if provided
            connection.setDoOutput(true); // Enable output for request body
            // Define request body


            try (OutputStream os = connection.getOutputStream()) {
                os.write(jsonBody.getBytes());
                os.flush();
            } catch (Exception e) {
                System.out.println("Sending OutputStream failed.");
                throw new RuntimeException("Sending OutputStream failed.");
            }


            // Specify the request method
            // Get the response code
            int responseCode = connection.getResponseCode();

            // Read the response
            int[] acceptableResponseCodes = new int[]{
                    HttpURLConnection.HTTP_OK, // 200
                    HttpURLConnection.HTTP_CREATED, // 201
                    HttpURLConnection.HTTP_NO_CONTENT // 204
            };
            // Read the response
            if (Arrays.stream(acceptableResponseCodes).anyMatch(code -> code == responseCode)) {   // 200, 201 or 204


                // Print response code
                System.out.println("patchNoContentResponse Response Code (HttpRequest.PATCH line 264): " + connection.getResponseCode());
                // Read response
//                System.out.println("Response Message (HttpRequest.post line 100): " + connection.getResponseMessage());
                //read the response body
//                System.out.println("Response Body (HttpRequest.post line 102): " + responseBody.toString());
                return String.valueOf(responseCode);
            } else {
                //Throw an exception if the response code is not OK or NO_CONTENT
                throw new Exception("PATCH request failed, HttpRequest.java line 274. ResponseCode: " + responseCode + " " + connection.getResponseMessage());
//                System.out.println("{\"Error\": \"POST request failed, HttpRequest.java line 101. ResponseCode: "+responseCode + " " + connection.getResponseMessage()+"\"}");
//                return ("{\"Error\": \"POST request failed, HttpRequest.java line 101. ResponseCode: "+responseCode + " " + connection.getResponseMessage()+"\"}");
            }

        } catch (Exception e) {

            e.printStackTrace();
            throw new RuntimeException("POST request failed. HttpRequest.java line 196. Error Message: " + e.getMessage());
//            return ("{\"Error\": \"POST request failed. HttpRequest.java line 106. Error Message: " + e.getMessage() + "\"}");
        }
    }

    public static String deleteRepliesString(String deleteAccountUrl, String token) {
        try {
            URL url = new URL(deleteAccountUrl);
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("DELETE");

            // Set request headers if needed
            connection.setRequestProperty("Content-Type", "application/json");
            connection.setRequestProperty("Accept", "application/json");
            connection.setRequestProperty("Accept-Encoding", "gzip, deflate, br");
            connection.setRequestProperty("Authorization", token);

            // Set request body if provided
            //connection.setDoOutput(true); // Enable output for request body
            // Define request body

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
            int[] acceptableResponseCodes = new int[]{
                    HttpURLConnection.HTTP_OK, // 200
                    HttpURLConnection.HTTP_CREATED, // 201
                    HttpURLConnection.HTTP_NO_CONTENT // 204
            };
            // Read the response
            if (Arrays.stream(acceptableResponseCodes).anyMatch(code -> code == responseCode)) {   // 200, 201 or 204

                // Print response code
                System.out.println("Response Code (HttpRequest.post line 241): " + connection.getResponseCode());
                return responseBody.toString();
            } else {
                //Throw an exception if the response code is not OK or NO_CONTENT
                throw new Exception("DELETE request failed, HttpRequest.java line 249. ResponseCode: " + responseCode + " " + connection.getResponseMessage());
            }

        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("DELETE request failed. HttpRequest.java line 256. Error Message: " + e.getMessage());
//            return ("{\"Error\": \"POST request failed. HttpRequest.java line 106. Error Message: " + e.getMessage() + "\"}");
        }
    }

    public static ResponseEntity<String> headReturnResponseEntity(String serverUrl) {
        try {
            System.out.println("HttpReques.Head begins, URL : " + serverUrl);
            URL url = new URL(serverUrl);
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("HEAD");

            // Set request headers if needed
            connection.setRequestProperty("Accept", "application/json");
            connection.setRequestProperty("Content-Type", "application/json");
            //set the token in the request


            int responseCode = connection.getResponseCode();
            int[] acceptableResponseCodes = new int[]{
                    HttpURLConnection.HTTP_OK, // 200
                    HttpURLConnection.HTTP_CREATED, // 201
                    HttpURLConnection.HTTP_NO_CONTENT // 204
            };
            // Read the response
            if (Arrays.stream(acceptableResponseCodes).anyMatch(code -> code == responseCode)) {
                // This email address is taken, so it is not possible to make an email address for this user
                // Therefore we send HttpURLConnection.HTTP_UNAVAILABLE
                return ResponseEntity
                        .status(HttpStatus.OK)
                        .body("OK.");
            } else if(responseCode == 404)
            {
                return ResponseEntity
                        .status(HttpStatus.OK)
                        .body("The email address is available.");
            } else if (responseCode == 400) {
                return ResponseEntity
                        .status(HttpStatus.BAD_REQUEST)
                        .body("Invalid email address..");
            } else {
                return ResponseEntity
                        .status(HttpStatus.INTERNAL_SERVER_ERROR)
                        .body("The server returned an unexpected response code.");
            }
        } catch (Exception e){
            throw new RuntimeException("Error" + e.getMessage());
        }
    }

    public static ResponseEntity<String> postReturnResponseEntity(String serverUrl, String jsonBody, String token) {
        try {
            URL url = new URL(serverUrl);
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("POST");

            // Set request headers if needed
            connection.setRequestProperty("Content-Type", "application/json");
            connection.setRequestProperty("Accept", "application/json");
            connection.setRequestProperty("Accept-Encoding", "gzip, deflate, br");
            if (token != null && !token.isEmpty()) connection.setRequestProperty("Authorization", token); //set the token in the request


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

            int responseCode = connection.getResponseCode();

            int[] acceptableResponseCodes = new int[]{
                    HttpURLConnection.HTTP_OK, // 200
                    HttpURLConnection.HTTP_CREATED, // 201
                    HttpURLConnection.HTTP_NO_CONTENT // 204
            };
            // Read the response
            if (Arrays.stream(acceptableResponseCodes).anyMatch(code -> code == responseCode)) {   // 200, 201 or 204
                System.out.println("Response Code (HttpRequest.post line 430): " + connection.getResponseCode());
                return ResponseEntity.status(HttpStatus.OK).body(responseBody.toString());
            } else {
                throw new Exception("POST request failed, HttpRequest.java line 438. ResponseCode: " + responseCode + " " + connection.getResponseMessage());

            }

        } catch (Exception e) {
            throw new RuntimeException("Error in PostReturnEntityResponse. line 444. Error Message: " + e.getMessage());
//            return ("{\"Error\": \"POST request failed. HttpRequest.java line 106. Error Message: " + e.getMessage() + "\"}");
        }
    }
}