package com.fleetmanager.controller;

import com.fleetmanager.services.PasswordService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/test")
public class PasswordGenController {

    private final PasswordService passwordService;

    public PasswordGenController(PasswordService passwordService) {
        this.passwordService = passwordService;
    }

    @GetMapping("/hash/{password}")
    public String hashPassword(@PathVariable String password) {
        return passwordService.generaHash(password);
    }
}

