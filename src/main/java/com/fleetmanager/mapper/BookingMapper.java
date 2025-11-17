package com.fleetmanager.mapper;

import com.fleetmanager.dto.BookingRequestDTO;
import com.fleetmanager.dto.BookingResponseDTO;
import com.fleetmanager.model.Booking;

public class BookingMapper {

    // Da entità a DTO di risposta
    public static BookingResponseDTO toResponseDTO(Booking booking) {
        if (booking == null) {
            return null;
        }
        return new BookingResponseDTO(
                booking.getId(),
                booking.getVeicolo().getTarga(),
                booking.getPrenotazione().getIdPrenotazione(),
                booking.getVeicolo().getStato(),
                booking.getPrenotazione().getDataInizio(),
                booking.getPrenotazione().getDataFine()
        );
    }

    // Da DTO di richiesta a entità
    public static Booking toEntity(BookingRequestDTO request) {
        if (request == null) {
            return null;
        }
        Booking booking = new Booking();
        // i riferimenti a Veicolo e Prenotazione si gestiscono nel service
        return booking;
    }
}
