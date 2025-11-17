package com.fleetmanager.mapper;

import com.fleetmanager.dto.AmministratoreRequestDTO;
import com.fleetmanager.dto.AmministratoreResponseDTO;
import com.fleetmanager.model.Amministratore;

public class AmministratoreMapper {
    public static AmministratoreResponseDTO toResponseDTO(Amministratore amministratore) {
        return new AmministratoreResponseDTO(
                amministratore.getIdAmministratore(),
                amministratore.getNome(),
                amministratore.getCognome(),
                amministratore.getEmail());
    }

    public static Amministratore toEntity(AmministratoreRequestDTO dto) {
        Amministratore amministratore = new Amministratore();
        amministratore.setNome(dto.getNome());
        amministratore.setCognome(dto.getCognome());
        amministratore.setEmail(dto.getEmail());
        amministratore.setPassword(dto.getPassword());
        return amministratore;
    }
}

