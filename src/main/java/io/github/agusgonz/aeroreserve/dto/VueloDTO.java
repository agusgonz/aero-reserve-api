package io.github.agusgonz.aeroreserve.dto;

import java.time.LocalDate;
import java.util.List;

public record VueloDTO(
        Long id,
        AvionDTO avion,
        PilotoDTO piloto,
        LocalDate fecha,
        List<AeropuertoDTO> escalas,
        String aerolinea,
        List<TarifaDTO> tarifas
) {}
