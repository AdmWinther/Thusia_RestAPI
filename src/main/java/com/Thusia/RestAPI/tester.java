package com.Thusia.RestAPI;
import org.apache.commons.codec.digest.HmacAlgorithms;
import org.apache.commons.codec.digest.HmacUtils;

import java.util.Arrays;

import static org.apache.commons.codec.digest.HmacAlgorithms.HMAC_SHA_256;

public class tester {
    public static void main(String[] args) {

        String secretKey = "supersecretkey_you_store_in_env_or_config";
        String payload = "{\"username\":\"admwinther\",\"requestedEmail\":\"www@awin.dk\"}";
        String hmac = new HmacUtils(HmacAlgorithms.HMAC_SHA_256, secretKey).hmacHex(payload);
        System.out.println(hmac);
    }
}