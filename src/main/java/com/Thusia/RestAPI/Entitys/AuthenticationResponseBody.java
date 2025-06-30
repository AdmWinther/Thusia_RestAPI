package com.Thusia.RestAPI.Entitys;

public class AuthenticationResponseBody { //implements ICrmModuleAttributes {
    private String token_type;
    private String access_token;
    private String expires_in;

    private AuthenticationResponseBody() {
    }
    public AuthenticationResponseBody(String token_type, String access_token, String expires_in) {
        this.token_type = token_type;
        this.access_token = access_token;
        this.expires_in = expires_in;
    }

    //create getters for the fields
    public String getTokenType() {
        return token_type;
    }
    public String getAccessToken() {
        return access_token;
    }
    public String getExpiresIn() {
        return expires_in;
    }
}
