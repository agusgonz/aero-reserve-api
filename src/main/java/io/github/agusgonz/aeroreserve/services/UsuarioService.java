package io.github.agusgonz.aeroreserve.services;

import io.github.agusgonz.aeroreserve.dto.UsuarioDTO;
import io.github.agusgonz.aeroreserve.dto.UsuarioRequest;
import io.github.agusgonz.aeroreserve.entities.Usuario;

import java.util.List;

public interface UsuarioService extends BaseService<Usuario, Long> {
    List<UsuarioDTO> findAllDtos();
    UsuarioDTO findDtoById(Long id);
    UsuarioDTO create(UsuarioRequest request);
    UsuarioDTO updateFromRequest(Long id, UsuarioRequest request);
}
