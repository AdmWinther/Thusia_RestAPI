package com.Thusia.RestAPI.Models;

import org.apache.commons.codec.digest.HmacAlgorithms;
import org.apache.commons.codec.digest.HmacUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

@Component
public class SignatureCheck {

    @Value("${NEW_EMAIL_REQUEST_SECRET_KEY}")
    private String NEW_EMAIL_REQUEST_SECRET_KEY;

    // Payloads can carry mailbox passwords: never log the payload or the signature.
    public boolean isRequestFromTrustedSource(String signature, String payload) {
        String calculated = new HmacUtils(HmacAlgorithms.HMAC_SHA_256, NEW_EMAIL_REQUEST_SECRET_KEY).hmacHex(payload);
        return signature != null && MessageDigest.isEqual(
                calculated.getBytes(StandardCharsets.UTF_8),
                signature.getBytes(StandardCharsets.UTF_8));
    }
}
