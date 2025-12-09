package com.fleetmanager.model;


import jakarta.persistence.*;

import java.util.Objects;

@Entity
@Table(
        name = "utente",
        uniqueConstraints = {
                @UniqueConstraint(columnNames = "codiceFiscale"),
                @UniqueConstraint(columnNames = "partitaIva")
        }
)
public class Utente {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idUtente;

    private String user;
    private String password;
    private String userType;
    private String codiceFiscale;
    private String partitaIva;

    public Utente(Long idUtente, String user, String password, String userType, String codiceFiscale, String partitaIva) {
        this.idUtente = idUtente;
        this.user = user;
        this.password = password;
        this.userType = userType;
        this.codiceFiscale = codiceFiscale;
        this.partitaIva = partitaIva;
    }

    public Utente() {

    }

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

    @Override
    public boolean equals(Object o) {
        if (o == this)
            return true;
        if (!(o instanceof Utente)) {
            return false;
        }
        Utente utente = (Utente) o;
        return Objects.equals(idUtente, utente.idUtente);
    }

    @Override
    public int hashCode() {
        return Objects.hash(idUtente);
    }
}
