package com.fleetmanager.dto;

public class UtenteResponseDTO {
    private Long idUtente;
    private String user;
    private String userType;
    private String codiceFiscale;
    private String partitaIva;

    public UtenteResponseDTO() {}

    public UtenteResponseDTO(Long idUtente, String user, String userType, String codiceFiscale, String partitaIva) {
        this.idUtente = idUtente;
        this.user = user;
        this.userType = userType;
        this.codiceFiscale = codiceFiscale;
        this.partitaIva = partitaIva;
    }

    // Getter e setter

    public Long getIdUtente() {
        return idUtente;
    }

    public void setIdUtente(Long idUtente) {
        this.idUtente = idUtente;
    }

    public String getUser() {
        return user;
    }

    public void setUser(String user) {
        this.user = user;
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

