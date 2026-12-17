package io.github.agusgonz.aeroreserve.dto;

public record AeropuertoDTO(
        Long id,
        String nombreAeropuerto,
        CiudadDTO ciudad
) {}
