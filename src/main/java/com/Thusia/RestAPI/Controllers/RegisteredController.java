package com.Thusia.RestAPI.Controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.Thusia.RestAPI.Entitys.Registered;
import com.Thusia.RestAPI.Services.RegisteredService;

import java.util.List;

@RestController
@RequestMapping("/registered") // Base URL for the API
public class RegisteredController {

    private final RegisteredService registeredService;

    @Autowired
    public RegisteredController(RegisteredService registeredService) {
        this.registeredService = registeredService;
    }

    @GetMapping
    public List<Registered> getAllRegistered() {
        return registeredService.getAllRegistered();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Registered> getRegisteredById(@PathVariable Integer id) {
        return registeredService.getRegisteredById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public Registered createRegistered(@RequestBody Registered registered) {
        return registeredService.saveRegistered(registered);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteRegistered(@PathVariable Integer id) {
        registeredService.deleteRegistered(id);
        return ResponseEntity.noContent().build();
    }
}