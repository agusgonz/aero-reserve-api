package io.github.agusgonz.aeroreserve.mappers;

import io.github.agusgonz.aeroreserve.dto.AvionDTO;
import io.github.agusgonz.aeroreserve.dto.PilotoDTO;
import io.github.agusgonz.aeroreserve.dto.TarifaDTO;
import io.github.agusgonz.aeroreserve.dto.VueloDTO;
import io.github.agusgonz.aeroreserve.entities.Vuelo;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;

@Component
public class VueloMapper {

    private final AeropuertoMapper aeropuertoMapper;
    private final TarifaMapper tarifaMapper;

    public VueloMapper(AeropuertoMapper aeropuertoMapper, TarifaMapper tarifaMapper) {
        this.aeropuertoMapper = aeropuertoMapper;
        this.tarifaMapper = tarifaMapper;
    }

    public VueloDTO toDTO(Vuelo vuelo) {
        if (vuelo == null) {
            return null;
        }

        List<io.github.agusgonz.aeroreserve.dto.AeropuertoDTO> escalasDTO = vuelo.getEscalas() == null
                ? Collections.emptyList()
                : vuelo.getEscalas().stream().map(aeropuertoMapper::toDTO).toList();

        List<TarifaDTO> tarifasDTO = vuelo.getTarifas() == null
                ? Collections.emptyList()
                : vuelo.getTarifas().stream().map(tarifaMapper::toDTO).toList();

        AvionDTO avionDTO = vuelo.getAvion() == null
                ? null
                : new AvionDTO(vuelo.getAvion().getId(), vuelo.getAvion().getMarcaAvion());

        PilotoDTO pilotoDTO = vuelo.getPiloto() == null
                ? null
                : new PilotoDTO(
                        vuelo.getPiloto().getId(),
                        vuelo.getPiloto().getDniPersona(),
                        vuelo.getPiloto().getNombrePersona(),
                        vuelo.getPiloto().getApellidoPersona()
                );

        LocalDate fecha = vuelo.getFecha() == null ? null : vuelo.getFecha().getFecha();

        return new VueloDTO(
                vuelo.getId(),
                avionDTO,
                pilotoDTO,
                fecha,
                escalasDTO,
                vuelo.getAerolinea(),
                tarifasDTO
        );
    }
}
