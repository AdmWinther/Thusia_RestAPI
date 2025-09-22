package com.Thusia.RestAPI.Controllers;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import software.amazon.awssdk.services.ses.SesClient;
import software.amazon.awssdk.services.ses.model.VerifyEmailIdentityRequest;
import software.amazon.awssdk.services.ses.model.VerifyEmailIdentityResponse;


@RestController()
@RequestMapping("/emailIdentity")

public class AwsSesController {

    @Value("${TEST_ENV_VAR}")
    private String TEST_ENV_VAR;

    @GetMapping("")
    public String VerifyEmailIdentity() {
        SesClient sesClient = SesClient.builder().build();

        VerifyEmailIdentityRequest request = VerifyEmailIdentityRequest.builder()
                .emailAddress("sslworks@awin.dk")
                .build();
        VerifyEmailIdentityResponse response = sesClient.verifyEmailIdentity(request);
        System.out.println(response.toString());
        return response.sdkHttpResponse().toString();
    }
}
