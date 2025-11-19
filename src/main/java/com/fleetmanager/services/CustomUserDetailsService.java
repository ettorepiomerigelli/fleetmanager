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

import java.util.List;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final UtenteService utenteService;
    private final AmministratoreService amministratoreService;

    public CustomUserDetailsService(UtenteService utenteService, AmministratoreService amministratoreService) {
        this.utenteService = utenteService;
        this.amministratoreService = amministratoreService;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        // Prima cerca in Utente
        Utente utente = utenteService.findByUsername(username).orElse(null);
        if (utente != null) {
            List<GrantedAuthority> authorities = List.of(new SimpleGrantedAuthority("ROLE_" + utente.getUserType().toUpperCase()));
            return new User(utente.getUser(), utente.getPassword(), authorities);
        }

        // Poi cerca in Amministratore, usa email come username
        Amministratore admin = amministratoreService.findByEmail(username).orElse(null);
        if (admin != null) {
            List<GrantedAuthority> authorities = List.of(new SimpleGrantedAuthority("ROLE_AMMINISTRATORE"));
            return new User(admin.getEmail(), admin.getPassword(), authorities);
        }

        throw new UsernameNotFoundException("Utente non trovato: " + username);
    }
}


