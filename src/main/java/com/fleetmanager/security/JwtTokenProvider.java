package com.fleetmanager.security;
import com.fleetmanager.model.Amministratore;
import com.fleetmanager.model.Utente;
import com.fleetmanager.services.AmministratoreService;
import com.fleetmanager.services.UtenteService;
import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Component;

import java.security.Key;
import java.util.Date;
import java.util.Optional;
import java.util.stream.Collectors;

@Component
public class JwtTokenProvider {

    @Value("${app.jwtSecret}")
    private String jwtSecret;

    @Value("${app.jwtExpirationMs}")
    private long jwtExpirationMs;

    private Key key;

    private final UtenteService utenteService;
    private final AmministratoreService amministratoreService;

    public JwtTokenProvider(UtenteService utenteService,
                            AmministratoreService amministratoreService) {
        this.utenteService = utenteService;
        this.amministratoreService = amministratoreService;
    }

    @PostConstruct
    public void init() {
        this.key = Keys.hmacShaKeyFor(jwtSecret.getBytes());
        System.out.println("JWT Key initialized successfully!");
    }

    public String generateToken(Authentication authentication) {
        String username = authentication.getName(); // email admin o user dell'utente
        String roles = authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .collect(Collectors.joining(","));

        Long id = resolveId(username, roles); // id utente o id amministratore

        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + jwtExpirationMs);

        JwtBuilder builder = Jwts.builder()
                .setSubject(username)
                .claim("roles", roles)
                .setIssuedAt(now)
                .setExpiration(expiryDate)
                .signWith(key, SignatureAlgorithm.HS512);

        if (id != null) {
            builder.claim("id", id);
        }

        return builder.compact();
    }

    private Long resolveId(String username, String roles) {
        // Se ha ruolo amministratore, prendi l'id dalla tabella amministratore
        if (roles.contains("ROLE_AMMINISTRATORE")) {
            Optional<Amministratore> adminOpt = amministratoreService.findByEmail(username);
            return adminOpt.map(Amministratore::getIdAmministratore).orElse(null);
        }

        // Altrimenti è un utente standard, prendi l'id dalla tabella utente
        Optional<Utente> userOpt;
        try {
            userOpt = utenteService.findByUsername(username);
        } catch (IllegalArgumentException e) {
            userOpt = Optional.empty();
        }
        return userOpt.map(Utente::getIdUtente).orElse(null);
    }

    public boolean validateToken(String token) {
        try {
            Jwts.parserBuilder().setSigningKey(key).build().parseClaimsJws(token);
            return true;
        } catch (JwtException | IllegalArgumentException e) {
            return false;
        }
    }

    public String getUsernameFromJWT(String token) {
        Claims claims = Jwts.parserBuilder().setSigningKey(key).build()
                .parseClaimsJws(token).getBody();
        return claims.getSubject();
    }

    public String getRolesFromJWT(String token) {
        Claims claims = Jwts.parserBuilder().setSigningKey(key).build()
                .parseClaimsJws(token).getBody();
        return claims.get("roles", String.class);
    }

    public Long getIdFromJWT(String token) {
        Claims claims = Jwts.parserBuilder().setSigningKey(key).build()
                .parseClaimsJws(token).getBody();
        return claims.get("id", Long.class);
    }
}
