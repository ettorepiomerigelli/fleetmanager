package com.fleetmanager.dto;

public class AmministratoreResponseDTO {
    private Long idAmministratore;
    private String nome;
    private String cognome;
    private String email;

    public AmministratoreResponseDTO() {}

    public AmministratoreResponseDTO(Long idAmministratore, String nome, String cognome, String email) {
        this.idAmministratore = idAmministratore;
        this.nome = nome;
        this.cognome = cognome;
        this.email = email;
    }

    public Long getIdAmministratore() {
        return idAmministratore;
    }

    public void setIdAmministratore(Long idAmministratore) {
        this.idAmministratore = idAmministratore;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getCognome() {
        return cognome;
    }

    public void setCognome(String cognome) {
        this.cognome = cognome;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }
}
