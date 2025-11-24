package com.fleetmanager.services;

import com.fleetmanager.model.Amministratore;
import com.fleetmanager.model.Utente;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;
import java.util.Optional;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final UtenteService utenteService;
    private final AmministratoreService amministratoreService;
    // PasswordEncoder è necessario per il confronto delle password gestito da Spring Security
    private final PasswordEncoder passwordEncoder;

    public CustomUserDetailsService(UtenteService utenteService, AmministratoreService amministratoreService, PasswordEncoder passwordEncoder) {
        this.utenteService = utenteService;
        this.amministratoreService = amministratoreService;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        // 1. Tenta di trovare un Amministratore (ricerca per email)
        Optional<Amministratore> adminOpt = amministratoreService.findByEmail(username);

        if (adminOpt.isPresent()) {
            Amministratore admin = adminOpt.get();
            // Ruolo definito: ROLE_AMMINISTRATORE
            List<GrantedAuthority> authorities = List.of(new SimpleGrantedAuthority("ROLE_AMMINISTRATORE"));
            // L'username di Spring Security sarà l'email dell'amministratore
            return new User(admin.getEmail(), admin.getPassword(), authorities);
        }

        // 2. Tenta di trovare un Utente Standard (ricerca per 'user')
        Optional<Utente> utenteOpt;
        try {
            // Cerchiamo l'utente standard. Il findByUsername del tuo servizio Utente lancia un'eccezione
            // se non trova l'utente. Lo gestiamo per non interrompere il flusso.
            utenteOpt = utenteService.findByUsername(username);
        } catch (IllegalArgumentException e) {
            // Ignoriamo l'eccezione, l'utente semplicemente non è stato trovato in Utente
            utenteOpt = Optional.empty();
        }

        if (utenteOpt.isPresent()) {
            Utente utente = utenteOpt.get();
            // Ruolo dinamico basato su userType: ROLE_PRIVATO o ROLE_AZIENDA
            String userType = utente.getUserType().toUpperCase();
            List<GrantedAuthority> authorities = List.of(new SimpleGrantedAuthority("ROLE_" + userType));

            // L'username di Spring Security sarà il campo 'user' (username/email) dell'utente
            return new User(utente.getUser(), utente.getPassword(), authorities);
        }

        // 3. Nessun utente (Admin o Standard) trovato
        throw new UsernameNotFoundException("Credenziali non valide o utente non trovato: " + username);
    }

    // Il metodo verificaPassword è utile per il debug, ma non partecipa al flusso di autenticazione standard
    // gestito dal DaoAuthenticationProvider
    public boolean verificaPassword(String rawPassword, String hashedPassword) {
        boolean match = passwordEncoder.matches(rawPassword, hashedPassword);
        System.out.println("Risultato confronto password: " + match);
        return match;
    }
}