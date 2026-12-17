package io.github.agusgonz.aeroreserve.mappers;

import io.github.agusgonz.aeroreserve.dto.TarifaDTO;
import io.github.agusgonz.aeroreserve.entities.Tarifa;
import org.springframework.stereotype.Component;

@Component
public class TarifaMapper {

    public TarifaDTO toDTO(Tarifa tarifa) {
        if (tarifa == null) {
            return null;
        }

        return new TarifaDTO(
                tarifa.getId(),
                tarifa.getImpuestoTarifa(),
                tarifa.getPrecioTarifa(),
                tarifa.getClaseTarifa()
        );
    }
}
