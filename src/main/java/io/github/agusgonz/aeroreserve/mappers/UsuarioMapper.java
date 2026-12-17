package io.github.agusgonz.aeroreserve.mappers;

import io.github.agusgonz.aeroreserve.dto.UsuarioDTO;
import io.github.agusgonz.aeroreserve.entities.Usuario;
import org.springframework.stereotype.Component;

@Component
public class UsuarioMapper {

    public UsuarioDTO toDTO(Usuario usuario) {
        if (usuario == null) {
            return null;
        }

        return new UsuarioDTO(
                usuario.getId(),
                usuario.getDniPersona(),
                usuario.getNombrePersona(),
                usuario.getApellidoPersona(),
                usuario.getCorreoElectronicoUsuario()
        );
    }
}
