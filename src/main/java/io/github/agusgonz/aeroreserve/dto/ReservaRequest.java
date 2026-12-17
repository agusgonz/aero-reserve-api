package io.github.agusgonz.aeroreserve.dto;

import io.github.agusgonz.aeroreserve.entities.TipoTarjeta;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record ReservaRequest(
        @NotNull(message = "Flight id is required")
        @Positive(message = "Flight id must be positive")
        Long vueloId,

        @NotNull(message = "Payment amount is required")
        @DecimalMin(value = "0.01", message = "Payment amount must be positive")
        BigDecimal cantidadPago,

        @NotNull(message = "Card type is required")
        TipoTarjeta tipoTarjeta,

        @NotBlank(message = "Last 4 card digits are required")
        @Pattern(regexp = "\\d{4}", message = "Card reference must contain exactly 4 digits")
        String ultimosDigitos
) {}
