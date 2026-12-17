package io.github.agusgonz.aeroreserve.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record AeropuertoRequest(
        @NotBlank(message = "Airport name is required")
        @Size(max = 150, message = "Airport name must be at most 150 characters")
        String nombreAeropuerto,

        @NotNull(message = "City id is required")
        @Positive(message = "City id must be positive")
        Long ciudadId
) {}
