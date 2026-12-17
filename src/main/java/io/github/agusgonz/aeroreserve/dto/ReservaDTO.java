package io.github.agusgonz.aeroreserve.dto;

import io.github.agusgonz.aeroreserve.entities.TipoTarjeta;

import java.math.BigDecimal;

public record ReservaDTO(
        Long id,
        Long vueloId,
        String aerolinea,
        BigDecimal cantidadPago,
        TipoTarjeta tipoTarjeta,
        String ultimosDigitos
) {}
