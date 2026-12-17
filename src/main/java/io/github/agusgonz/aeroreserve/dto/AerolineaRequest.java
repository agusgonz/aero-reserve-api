package io.github.agusgonz.aeroreserve.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record AerolineaRequest(
        @NotBlank(message = "Airline name is required")
        @Size(max = 120, message = "Airline name must be at most 120 characters")
        String nombreAerolinea
) {}
