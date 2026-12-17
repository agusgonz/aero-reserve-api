package io.github.agusgonz.aeroreserve.controllers;

import io.github.agusgonz.aeroreserve.dto.ReservaDTO;
import io.github.agusgonz.aeroreserve.dto.ReservaRequest;
import io.github.agusgonz.aeroreserve.entities.TipoTarjeta;
import io.github.agusgonz.aeroreserve.exception.GlobalExceptionHandler;
import io.github.agusgonz.aeroreserve.services.ReservaService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ReservaController.class)
@Import(GlobalExceptionHandler.class)
class ReservaControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ReservaService reservaService;

    @Test
    void createRejectsInvalidLastFourDigits() throws Exception {
        String invalidJson = """
                {
                  "vueloId": 1,
                  "cantidadPago": 120000.00,
                  "tipoTarjeta": "CREDITO",
                  "ultimosDigitos": "42429999"
                }
                """;

        mockMvc.perform(post("/api/v1/reservas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidJson))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.ultimosDigitos").exists());
    }

    @Test
    void createReturns201WithMaskedCardDigits() throws Exception {
        ReservaDTO created = new ReservaDTO(
                3L,
                1L,
                "Aerolineas Argentinas",
                new BigDecimal("120000.00"),
                TipoTarjeta.CREDITO,
                "4242"
        );
        when(reservaService.create(any(ReservaRequest.class))).thenReturn(created);

        String validJson = """
                {
                  "vueloId": 1,
                  "cantidadPago": 120000.00,
                  "tipoTarjeta": "CREDITO",
                  "ultimosDigitos": "4242"
                }
                """;

        mockMvc.perform(post("/api/v1/reservas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validJson))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(3))
                .andExpect(jsonPath("$.ultimosDigitos").value("4242"));
    }
}
