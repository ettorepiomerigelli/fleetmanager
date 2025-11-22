package com.fleetmanager.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.Date;

public class ManutenzioneRequestDTO {

    @NotBlank(message = "La targa è obbligatoria")
    private String targa;

    @NotNull(message = "La data della manutenzione è obbligatoria")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
    private Date dataManutenzione;

    @NotBlank(message = "La descrizione è obbligatoria")
    private String descrizione;

    @Min(value = 1, message = "Il costo deve essere almeno 1")
    private int costo;

    // getter e setter

    public String getTarga() {
        return targa;
    }

    public void setTarga(String targa) {
        this.targa = targa;
    }

    public Date getDataManutenzione() {
        return dataManutenzione;
    }

    public void setDataManutenzione(Date dataManutenzione) {
        this.dataManutenzione = dataManutenzione;
    }

    public String getDescrizione() {
        return descrizione;
    }

    public void setDescrizione(String descrizione) {
        this.descrizione = descrizione;
    }

    public int getCosto() {
        return costo;
    }

    public void setCosto(int costo) {
        this.costo = costo;
    }
}
