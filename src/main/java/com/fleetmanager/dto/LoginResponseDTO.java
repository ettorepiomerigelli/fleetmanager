package com.fleetmanager.dto;

public class LoginResponseDTO {
    private String token;
    private String ruolo;

    public LoginResponseDTO(String token, String ruolo) {
        this.token = token;
        this.ruolo = ruolo;
    }

    public String getToken() {
        return token;
    }

    public String getRuolo() {
        return ruolo;
    }
}