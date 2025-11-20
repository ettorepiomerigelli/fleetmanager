package com.fleetmanager.dto;

public record VeicoloListDTO(
        String targa, // Usato come ID in Angular
        String costruttore,
        String modello,
        String categoria, // Usato come 'type' in Angular
        String stato,
        String imageUrl,
        Double prezzoGiornaliero
) { }