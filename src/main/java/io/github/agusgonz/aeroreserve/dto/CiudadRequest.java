package io.github.agusgonz.aeroreserve.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CiudadRequest(
        @NotBlank(message = "City name is required")
        @Size(max = 100, message = "City name must be at most 100 characters")
        String nombreCiudad
) {}
