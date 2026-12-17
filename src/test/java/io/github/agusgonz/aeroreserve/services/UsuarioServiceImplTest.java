package io.github.agusgonz.aeroreserve.services;

import io.github.agusgonz.aeroreserve.dto.UsuarioDTO;
import io.github.agusgonz.aeroreserve.dto.UsuarioRequest;
import io.github.agusgonz.aeroreserve.entities.Usuario;
import io.github.agusgonz.aeroreserve.exception.BusinessValidationException;
import io.github.agusgonz.aeroreserve.mappers.UsuarioMapper;
import io.github.agusgonz.aeroreserve.repositories.UsuarioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UsuarioServiceImplTest {

    @Mock
    private UsuarioRepository usuarioRepository;

    private UsuarioServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new UsuarioServiceImpl(usuarioRepository, new UsuarioMapper());
    }

    @Test
    void createHashesPasswordAndNormalizesEmail() {
        UsuarioRequest request = new UsuarioRequest(
                40111222,
                "Ana",
                "Lopez",
                "ANA.LOPEZ@EXAMPLE.COM",
                "StrongPass123"
        );

        when(usuarioRepository.existsByCorreoElectronicoUsuario("ana.lopez@example.com")).thenReturn(false);
        when(usuarioRepository.save(any(Usuario.class))).thenAnswer(inv -> {
            Usuario u = inv.getArgument(0);
            u.setId(1L);
            return u;
        });

        UsuarioDTO result = service.create(request);

        ArgumentCaptor<Usuario> captor = ArgumentCaptor.forClass(Usuario.class);
        verify(usuarioRepository).save(captor.capture());

        assertThat(captor.getValue().getContrasenaUsuario()).isNotEqualTo("StrongPass123");
        assertThat(captor.getValue().getContrasenaUsuario()).contains(":");
        assertThat(result.correoElectronicoUsuario()).isEqualTo("ana.lopez@example.com");
    }

    @Test
    void createRejectsDuplicateEmail() {
        UsuarioRequest request = new UsuarioRequest(
                40111222,
                "Ana",
                "Lopez",
                "ana@example.com",
                "StrongPass123"
        );
        when(usuarioRepository.existsByCorreoElectronicoUsuario("ana@example.com")).thenReturn(true);

        assertThatThrownBy(() -> service.create(request))
                .isInstanceOf(BusinessValidationException.class)
                .hasMessageContaining("Email is already registered");
    }
}
