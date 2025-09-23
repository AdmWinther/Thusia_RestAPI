package com.Thusia.RestAPI.Controllers;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import software.amazon.awssdk.services.ses.SesClient;
import software.amazon.awssdk.services.ses.model.VerifyEmailIdentityRequest;
import software.amazon.awssdk.services.ses.model.VerifyEmailIdentityResponse;


@RestController()
@RequestMapping("/test")

public class TestController {

    @Value("${TEST_ENV_VAR}")
    private String TEST_ENV_VAR;

    @GetMapping("")
    public String getTest() {
        System.out.println("Controller Test GGGGGGGGGET reached.");
        System.out.println("End of Controller Test GGGGGGGET reached.");
        return "GGGGGGGGGGGGGEEEEEEETTTTTTTTT" + TEST_ENV_VAR;
    }

    @PostMapping("")
    public String postTest() {
        System.out.println("Controller Test PPPPPPPPPPPPPPPPost reached.");

        System.out.println("End of Controller Test PPPPPPPost reached.");
        return "PPPPPPPPPPPPPOOOOOOOOOOOSSSSSSSST";
    }
}
