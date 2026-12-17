package io.github.agusgonz.aeroreserve.mappers;

import io.github.agusgonz.aeroreserve.dto.AeropuertoDTO;
import io.github.agusgonz.aeroreserve.dto.CiudadDTO;
import io.github.agusgonz.aeroreserve.entities.Aeropuerto;
import org.springframework.stereotype.Component;

@Component
public class AeropuertoMapper {

    public AeropuertoDTO toDTO(Aeropuerto aeropuerto) {
        if (aeropuerto == null) {
            return null;
        }

        CiudadDTO ciudadDTO = null;
        if (aeropuerto.getCiudad() != null) {
            ciudadDTO = new CiudadDTO(
                    aeropuerto.getCiudad().getId(),
                    aeropuerto.getCiudad().getNombreCiudad()
            );
        }

        return new AeropuertoDTO(
                aeropuerto.getId(),
                aeropuerto.getNombreAeropuerto(),
                ciudadDTO
        );
    }
}
