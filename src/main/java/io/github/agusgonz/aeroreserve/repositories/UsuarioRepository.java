package io.github.agusgonz.aeroreserve.repositories;

import io.github.agusgonz.aeroreserve.entities.Usuario;
import org.springframework.stereotype.Repository;

@Repository
public interface UsuarioRepository extends BaseRepository<Usuario, Long> {
    boolean existsByCorreoElectronicoUsuario(String correoElectronicoUsuario);
}
