package com.fleetmanager.dto;

import jakarta.validation.constraints.NotBlank;

public class UtenteRequestDTO {

    @NotBlank(message = "Il nome utente è obbligatorio")
    private String user;

    @NotBlank(message = "La password è obbligatoria")
    private String password;

    @NotBlank(message = "Il tipo utente è obbligatorio")
    private String userType;

    @NotBlank(message = "Il codice fiscale è obbligatorio")
    private String codiceFiscale;

    @NotBlank(message = "La partita IVA è obbligatoria")
    private String partitaIva;

    // getter e setter

    public String getUser() {
        return user;
    }

    public void setUser(String user) {
        this.user = user;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getUserType() {
        return userType;
    }

    public void setUserType(String userType) {
        this.userType = userType;
    }

    public String getCodiceFiscale() {
        return codiceFiscale;
    }

    public void setCodiceFiscale(String codiceFiscale) {
        this.codiceFiscale = codiceFiscale;
    }

    public String getPartitaIva() {
        return partitaIva;
    }

    public void setPartitaIva(String partitaIva) {
        this.partitaIva = partitaIva;
    }
}

