package io.github.agusgonz.aeroreserve.services;

import io.github.agusgonz.aeroreserve.dto.ReservaDTO;
import io.github.agusgonz.aeroreserve.dto.ReservaRequest;
import io.github.agusgonz.aeroreserve.entities.Reserva;
import io.github.agusgonz.aeroreserve.entities.TipoTarjeta;
import io.github.agusgonz.aeroreserve.entities.Vuelo;
import io.github.agusgonz.aeroreserve.exception.ResourceNotFoundException;
import io.github.agusgonz.aeroreserve.mappers.ReservaMapper;
import io.github.agusgonz.aeroreserve.repositories.ReservaRepository;
import io.github.agusgonz.aeroreserve.repositories.VueloRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ReservaServiceImplTest {

    @Mock
    private ReservaRepository reservaRepository;

    @Mock
    private VueloRepository vueloRepository;

    private ReservaServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new ReservaServiceImpl(reservaRepository, vueloRepository, new ReservaMapper());
    }

    @Test
    void createPersistsReservationWithMaskedCardAndFlight() {
        Vuelo vuelo = new Vuelo();
        vuelo.setId(5L);
        vuelo.setAerolinea("Iberia");

        ReservaRequest request = new ReservaRequest(
                5L,
                new BigDecimal("450000.00"),
                TipoTarjeta.CREDITO,
                "4242"
        );

        when(vueloRepository.findById(5L)).thenReturn(Optional.of(vuelo));
        when(reservaRepository.save(any(Reserva.class))).thenAnswer(inv -> {
            Reserva r = inv.getArgument(0);
            r.setId(12L);
            return r;
        });

        ReservaDTO result = service.create(request);

        assertThat(result.id()).isEqualTo(12L);
        assertThat(result.vueloId()).isEqualTo(5L);
        assertThat(result.aerolinea()).isEqualTo("Iberia");
        assertThat(result.cantidadPago()).isEqualByComparingTo("450000.00");
        assertThat(result.ultimosDigitos()).isEqualTo("4242");
    }

    @Test
    void createThrowsWhenFlightDoesNotExist() {
        ReservaRequest request = new ReservaRequest(99L, new BigDecimal("100.00"), TipoTarjeta.DEBITO, "1111");
        when(vueloRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.create(request))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Vuelo not found with id: 99");
    }

    @Test
    void findDtoByIdThrowsWhenNotFound() {
        when(reservaRepository.findById(77L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.findDtoById(77L))
                .isInstanceOf(ResourceNotFoundException.class);
    }
}
