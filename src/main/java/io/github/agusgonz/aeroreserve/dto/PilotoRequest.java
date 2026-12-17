package io.github.agusgonz.aeroreserve.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record PilotoRequest(
        @Positive(message = "DNI must be positive")
        int dniPersona,

        @NotBlank(message = "First name is required")
        @Size(max = 100, message = "First name must be at most 100 characters")
        String nombrePersona,

        @NotBlank(message = "Last name is required")
        @Size(max = 100, message = "Last name must be at most 100 characters")
        String apellidoPersona
) {}
