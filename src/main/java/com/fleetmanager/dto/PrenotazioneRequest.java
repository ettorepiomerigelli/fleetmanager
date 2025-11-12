package com.fleetmanager.dto;

import org.antlr.v4.runtime.misc.NotNull;

import java.util.Date;

public class PrenotazioneRequest {
    @NotNull
    private Long idUtente;
    @NotNull
    private Date  dataInizio;
    @NotNull
    private Date dataFine;
}
