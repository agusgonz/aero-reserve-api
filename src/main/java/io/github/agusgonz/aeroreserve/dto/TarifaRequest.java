package io.github.agusgonz.aeroreserve.dto;

import io.github.agusgonz.aeroreserve.entities.Clase;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record TarifaRequest(
        @NotNull(message = "Tax amount is required")
        @DecimalMin(value = "0.00", message = "Tax amount must be zero or positive")
        BigDecimal impuestoTarifa,

        @NotNull(message = "Base fare price is required")
        @DecimalMin(value = "0.01", message = "Base fare price must be positive")
        BigDecimal precioTarifa,

        @NotNull(message = "Cabin class is required")
        Clase claseTarifa
) {}
