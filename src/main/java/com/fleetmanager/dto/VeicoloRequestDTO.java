package com.fleetmanager.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.FutureOrPresent;
import java.util.Date;

public class VeicoloRequestDTO {

    @NotBlank(message = "La targa è obbligatoria")
    private String targa;

    @NotBlank(message = "Il costruttore è obbligatorio")
    private String costruttore;

    @NotBlank(message = "Il modello è obbligatorio")
    private String modello;

    @NotBlank(message = "La categoria è obbligatoria")
    private String categoria;

    @NotNull(message = "La scadenza assicurazione è obbligatoria")
    @FutureOrPresent(message = "La scadenza assicurazione deve essere odierna o futura")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
    private Date scadenzaAssicurazione;

    @NotNull(message = "La scadenza revisione è obbligatoria")
    @FutureOrPresent(message = "La scadenza revisione deve essere odierna o futura")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
    private Date scadenzaRevisione;

    @NotBlank(message = "Lo stato è obbligatorio")
    private String stato;

    // NUOVO CAMPO: Contiene il percorso URL dell'immagine salvato dal VeicoloService
    private String imageUrl;



    // getter e setter

    public String getTarga() {
        return targa;
    }

    public void setTarga(String targa) {
        this.targa = targa;
    }

    public String getCostruttore() {
        return costruttore;
    }

    public void setCostruttore(String costruttore) {
        this.costruttore = costruttore;
    }

    public String getModello() {
        return modello;
    }

    public void setModello(String modello) {
        this.modello = modello;
    }

    public String getCategoria() {
        return categoria;
    }

    public void setCategoria(String categoria) {
        this.categoria = categoria;
    }

    public Date getScadenzaAssicurazione() {
        return scadenzaAssicurazione;
    }

    public void setScadenzaAssicurazione(Date scadenzaAssicurazione) {
        this.scadenzaAssicurazione = scadenzaAssicurazione;
    }

    public Date getScadenzaRevisione() {
        return scadenzaRevisione;
    }

    public void setScadenzaRevisione(Date scadenzaRevisione) {
        this.scadenzaRevisione = scadenzaRevisione;
    }

    public String getStato() {
        return stato;
    }

    public void setStato(String stato) {
        this.stato = stato;
    }

    // Getter e Setter per imageUrl
    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }
}