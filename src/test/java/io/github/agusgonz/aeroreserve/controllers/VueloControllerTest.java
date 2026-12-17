package io.github.agusgonz.aeroreserve.controllers;

import io.github.agusgonz.aeroreserve.dto.*;
import io.github.agusgonz.aeroreserve.entities.Clase;
import io.github.agusgonz.aeroreserve.exception.GlobalExceptionHandler;
import io.github.agusgonz.aeroreserve.exception.ResourceNotFoundException;
import io.github.agusgonz.aeroreserve.services.VueloService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(VueloController.class)
@Import(GlobalExceptionHandler.class)
class VueloControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private VueloService vueloService;

    @Test
    void getAllReturnsFlights() throws Exception {
        VueloDTO dto = new VueloDTO(
                1L,
                new AvionDTO(1L, "Boeing 787-9"),
                new PilotoDTO(1L, 34512890, "Martina", "Soria"),
                LocalDate.of(2026, 6, 15),
                List.of(new AeropuertoDTO(1L, "MDZ", new CiudadDTO(1L, "Mendoza"))),
                "Aerolineas Argentinas",
                List.of(new TarifaDTO(1L, new BigDecimal("18000.00"), new BigDecimal("92000.00"), Clase.ECONOMY))
        );

        when(vueloService.findAllDtos()).thenReturn(List.of(dto));

        mockMvc.perform(get("/api/v1/vuelos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].aerolinea").value("Aerolineas Argentinas"));
    }

    @Test
    void getOneReturnsProblemDetailWhenMissing() throws Exception {
        when(vueloService.findDtoById(999L)).thenThrow(new ResourceNotFoundException("Vuelo", 999L));

        mockMvc.perform(get("/api/v1/vuelos/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value("Resource Not Found"))
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void createValidatesRequestPayload() throws Exception {
        String invalidJson = """
                {
                  "avionId": null,
                  "pilotoId": 1,
                  "fecha": "2026-07-01",
                  "aerolinea": "",
                  "escalaIds": []
                }
                """;

        mockMvc.perform(post("/api/v1/vuelos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidJson))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Validation Error"))
                .andExpect(jsonPath("$.errors.aerolinea").exists());
    }

    @Test
    void createReturns201WhenValid() throws Exception {
        VueloDTO created = new VueloDTO(
                10L,
                new AvionDTO(1L, "Boeing 787-9"),
                new PilotoDTO(1L, 34512890, "Martina", "Soria"),
                LocalDate.of(2026, 7, 1),
                List.of(),
                "Iberia",
                List.of()
        );
        when(vueloService.create(any(VueloRequest.class))).thenReturn(created);

        String validJson = """
                {
                  "avionId": 1,
                  "pilotoId": 1,
                  "fecha": "2026-07-01",
                  "aerolinea": "Iberia",
                  "escalaIds": [1, 2],
                  "tarifas": []
                }
                """;

        mockMvc.perform(post("/api/v1/vuelos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validJson))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(10));
    }

    @Test
    void deleteReturns204NoContent() throws Exception {
        doNothing().when(vueloService).delete(1L);

        mockMvc.perform(delete("/api/v1/vuelos/1"))
                .andExpect(status().isNoContent())
                .andExpect(content().string(""));
    }
}
