package io.github.agusgonz.aeroreserve.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.util.List;

public record VueloRequest(
        @NotNull(message = "Aircraft id is required")
        @Positive(message = "Aircraft id must be positive")
        Long avionId,

        @NotNull(message = "Pilot id is required")
        @Positive(message = "Pilot id must be positive")
        Long pilotoId,

        @NotNull(message = "Departure date is required")
        LocalDate fecha,

        @NotBlank(message = "Airline name is required")
        @Size(max = 120, message = "Airline name must be at most 120 characters")
        String aerolinea,

        @NotEmpty(message = "At least one airport stopover is required")
        List<@NotNull @Positive Long> escalaIds,

        @Valid
        List<TarifaRequest> tarifas
) {}
