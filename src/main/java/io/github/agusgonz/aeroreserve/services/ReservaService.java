package io.github.agusgonz.aeroreserve.services;

import io.github.agusgonz.aeroreserve.dto.ReservaDTO;
import io.github.agusgonz.aeroreserve.dto.ReservaRequest;
import io.github.agusgonz.aeroreserve.entities.Reserva;

import java.util.List;

public interface ReservaService extends BaseService<Reserva, Long> {
    List<ReservaDTO> findAllDtos();
    ReservaDTO findDtoById(Long id);
    ReservaDTO create(ReservaRequest request);
}
