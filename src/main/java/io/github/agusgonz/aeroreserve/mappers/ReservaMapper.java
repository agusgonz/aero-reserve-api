package io.github.agusgonz.aeroreserve.mappers;

import io.github.agusgonz.aeroreserve.dto.ReservaDTO;
import io.github.agusgonz.aeroreserve.entities.Reserva;
import org.springframework.stereotype.Component;

@Component
public class ReservaMapper {

    public ReservaDTO toDTO(Reserva reserva) {
        if (reserva == null) {
            return null;
        }

        Long vueloId = reserva.getVueloReservado() != null ? reserva.getVueloReservado().getId() : null;
        String aerolinea = reserva.getVueloReservado() != null ? reserva.getVueloReservado().getAerolinea() : null;

        return new ReservaDTO(
                reserva.getId(),
                vueloId,
                aerolinea,
                reserva.getPago() != null ? reserva.getPago().getCantidadPago() : null,
                reserva.getPago() != null ? reserva.getPago().getTipoTarjeta() : null,
                reserva.getPago() != null ? reserva.getPago().getUltimosDigitos() : null
        );
    }
}
