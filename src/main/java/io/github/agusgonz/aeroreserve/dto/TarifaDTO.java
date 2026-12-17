package io.github.agusgonz.aeroreserve.dto;

import io.github.agusgonz.aeroreserve.entities.Clase;

import java.math.BigDecimal;

public record TarifaDTO(
        Long numeroTarifa,
        BigDecimal impuestoTarifa,
        BigDecimal precioTarifa,
        Clase claseTarifa
) {}
