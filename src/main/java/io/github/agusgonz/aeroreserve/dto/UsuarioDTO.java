package io.github.agusgonz.aeroreserve.dto;

public record UsuarioDTO(
        Long id,
        int dniPersona,
        String nombrePersona,
        String apellidoPersona,
        String correoElectronicoUsuario
) {}
