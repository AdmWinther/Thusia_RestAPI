package com.Thusia.RestAPI.Services;

import com.Thusia.RestAPI.Entitys.Registered;
import com.Thusia.RestAPI.Repositories.RegisteredRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service // Indicates this class is a service
public class RegisteredService {

    private final RegisteredRepository registeredRepository;

    @Autowired
    public RegisteredService(RegisteredRepository registeredRepository) {
        this.registeredRepository = registeredRepository;
    }

    // Method to get all registered entries
    public List<Registered> getAllRegistered() {
        return registeredRepository.findAll();
    }

    // Method to get a registered entry by ID
    public Optional<Registered> getRegisteredById(Integer id) {
        return registeredRepository.findById(id);
    }

    // Method to save a new registered entry
    public Registered saveRegistered(Registered registered) {
        return registeredRepository.save(registered);
    }

    // Method to delete a registered entry by ID
    public void deleteRegistered(Integer id) {
        registeredRepository.deleteById(id);
    }
}