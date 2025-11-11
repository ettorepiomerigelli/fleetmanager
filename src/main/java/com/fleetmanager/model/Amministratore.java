package com.fleetmanager.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

import java.util.Objects;

@Entity
public class Amministratore {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idAmministratore;

    private String nome;
    private String cognome;
    private String email;
    private String password;

    public Amministratore() {}

    public Amministratore(Long idAmministratore, String nome, String cognome, String email, String password) {
        this.idAmministratore = idAmministratore;
        this.nome = nome;
        this.cognome = cognome;
        this.email = email;
        this.password = password;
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

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Amministratore amministratore = (Amministratore) o;
        return Objects.equals(this, amministratore);
    }

    @Override
    public int hashCode() {
        return Objects.hash(idAmministratore);
    }
}
