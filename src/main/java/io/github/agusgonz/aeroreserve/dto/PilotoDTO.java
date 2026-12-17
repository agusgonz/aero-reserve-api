package io.github.agusgonz.aeroreserve.dto;

public record PilotoDTO(
        Long id,
        int dniPersona,
        String nombrePersona,
        String apellidoPersona
) {}
