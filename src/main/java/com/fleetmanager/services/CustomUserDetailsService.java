package com.fleetmanager.services;

import com.fleetmanager.model.Amministratore;
import com.fleetmanager.model.Utente;
import com.fleetmanager.services.AmministratoreService;
import com.fleetmanager.services.UtenteService;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.security.crypto.password.PasswordEncoder;


import java.util.List;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final UtenteService utenteService;
    private final AmministratoreService amministratoreService;
    private final PasswordEncoder passwordEncoder;

    public CustomUserDetailsService(UtenteService utenteService, AmministratoreService amministratoreService, PasswordEncoder passwordEncoder) {
        this.utenteService = utenteService;
        this.amministratoreService = amministratoreService;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        Amministratore admin = amministratoreService.findByEmail(username).orElse(null);
        if (admin != null) {
            System.out.println("Password hashata salvata: " + admin.getPassword());
            // Esempio di confronto con password fissa (per test)
            verificaPassword("laPasswordCheInserisciTu", admin.getPassword());

            List<GrantedAuthority> authorities = List.of(new SimpleGrantedAuthority("ROLE_AMMINISTRATORE"));
            return new User(admin.getEmail(), admin.getPassword(), authorities);
        }
        throw new UsernameNotFoundException("Utente non trovato: " + username);
    }

    public boolean verificaPassword(String rawPassword, String hashedPassword) {
        boolean match = passwordEncoder.matches(rawPassword, hashedPassword);
        System.out.println("Risultato confronto password: " + match);
        return match;
    }

}


