package com.fleetmanager.services;

import com.fleetmanager.model.Amministratore;
import com.fleetmanager.repository.AmministratoreRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class AmministratoreService {
    private final AmministratoreRepository amministratoreRepository;

    @Autowired
    public AmministratoreService(AmministratoreRepository amministratoreRepository) {
        this.amministratoreRepository = amministratoreRepository;
    }

    public Optional<Amministratore> findByEmail(String email) {
        if (email == null || email.isEmpty()) {
            throw new IllegalArgumentException("Email non può essere nulla o vuota");
        }
        return amministratoreRepository.findByEmail(email);
    }

}
