package com.Thusia.RestAPI.Controllers;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/newMailbox")
public class NewMailboxController {

    @PostMapping("")
    public String createNewMailbox() {
        return("You reached the new mailbox endpoint.");
    }
}
