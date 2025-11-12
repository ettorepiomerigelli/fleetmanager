package com.fleetmanager.dto;

import org.antlr.v4.runtime.misc.NotNull;

public class AmministratoreRequest {
    @NotNull
    private Long idAmministratore;
    @NotNull
    private String nome;
    @NotNull
    private String cognome;
    @NotNull
    private String email;
    @NotNull
    private String password;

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

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}
