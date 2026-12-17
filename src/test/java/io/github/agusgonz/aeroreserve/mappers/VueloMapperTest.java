package io.github.agusgonz.aeroreserve.mappers;

import io.github.agusgonz.aeroreserve.dto.VueloDTO;
import io.github.agusgonz.aeroreserve.entities.*;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class VueloMapperTest {

    private final VueloMapper mapper = new VueloMapper(new AeropuertoMapper(), new TarifaMapper());

    @Test
    void toDtoMapsNestedRelationsWithoutCycles() {
        Ciudad mendoza = new Ciudad("Mendoza");
        mendoza.setId(1L);
        Aeropuerto mdz = new Aeropuerto("El Plumerillo (MDZ)", mendoza);
        mdz.setId(10L);

        Avion avion = new Avion("Boeing 737 MAX 8");
        avion.setId(2L);

        Piloto piloto = new Piloto(34512890, "Martina", "Soria");
        piloto.setId(3L);

        Fecha fecha = new Fecha(LocalDate.of(2026, 7, 15));
        fecha.setId(4L);

        Vuelo vuelo = new Vuelo(avion, piloto, fecha, "Aerolineas Argentinas");
        vuelo.setId(100L);
        vuelo.setEscalas(List.of(mdz));

        Tarifa tarifa = new Tarifa(new BigDecimal("15000.00"), new BigDecimal("85000.00"), Clase.ECONOMY, vuelo);
        tarifa.setId(50L);
        vuelo.addTarifa(tarifa);

        VueloDTO dto = mapper.toDTO(vuelo);

        assertThat(dto).isNotNull();
        assertThat(dto.id()).isEqualTo(100L);
        assertThat(dto.aerolinea()).isEqualTo("Aerolineas Argentinas");
        assertThat(dto.fecha()).isEqualTo(LocalDate.of(2026, 7, 15));
        assertThat(dto.avion().marcaAvion()).isEqualTo("Boeing 737 MAX 8");
        assertThat(dto.piloto().nombrePersona()).isEqualTo("Martina");
        assertThat(dto.escalas()).hasSize(1);
        assertThat(dto.escalas().get(0).ciudad().nombreCiudad()).isEqualTo("Mendoza");
        assertThat(dto.tarifas()).hasSize(1);
        assertThat(dto.tarifas().get(0).precioTarifa()).isEqualByComparingTo("85000.00");
    }

    @Test
    void toDtoReturnsNullWhenInputIsNull() {
        assertThat(mapper.toDTO(null)).isNull();
    }
}
