package io.github.agusgonz.aeroreserve.controllers;

import io.github.agusgonz.aeroreserve.dto.UsuarioDTO;
import io.github.agusgonz.aeroreserve.dto.UsuarioRequest;
import io.github.agusgonz.aeroreserve.exception.GlobalExceptionHandler;
import io.github.agusgonz.aeroreserve.services.UsuarioService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(UsuarioController.class)
@Import(GlobalExceptionHandler.class)
class UsuarioControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UsuarioService usuarioService;

    @Test
    void createNeverExposesPasswordInResponse() throws Exception {
        UsuarioDTO dto = new UsuarioDTO(1L, 40111222, "Ana", "Lopez", "ana@example.com");
        when(usuarioService.create(any(UsuarioRequest.class))).thenReturn(dto);

        String payload = """
                {
                  "dniPersona": 40111222,
                  "nombrePersona": "Ana",
                  "apellidoPersona": "Lopez",
                  "correoElectronicoUsuario": "ana@example.com",
                  "contrasenaUsuario": "SuperSecret123"
                }
                """;

        mockMvc.perform(post("/api/v1/usuarios")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.correoElectronicoUsuario").value("ana@example.com"))
                .andExpect(jsonPath("$.contrasenaUsuario").doesNotExist());
    }
}
