package com.Thusia.RestAPI.Models;

import com.Thusia.RestAPI.Entitys.FrontNewEmailRequestBody;
import org.apache.commons.codec.digest.HmacAlgorithms;
import org.apache.commons.codec.digest.HmacUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class SignatureCheck {

    @Value("${NEW_EMAIL_REQUEST_SECRET_KEY}")
    private String NEW_EMAIL_REQUEST_SECRET_KEY;

    public boolean isRequestFromTrustedSource(String signature, FrontNewEmailRequestBody requestBody) {

        String payload = "{\"username\":\"" + requestBody.getUsername() +  "\",\"name\":\"" + requestBody.getName() + "\",\"requestedEmail\":\"" + requestBody.getRequestedEmail() + "\"}";
        System.out.println("Payload: " + payload);

//        String secretKey = NEW_EMAIL_REQUEST_SECRET_KEY;
//        System.out.println("Secret Key: " + secretKey);
        String calculatedX_signature = new HmacUtils(HmacAlgorithms.HMAC_SHA_256, NEW_EMAIL_REQUEST_SECRET_KEY).hmacHex(payload);

        System.out.println("Calculated Signature: " + calculatedX_signature);


        return calculatedX_signature.equals(signature);
    }
}
