package io.github.agusgonz.aeroreserve.services;

import io.github.agusgonz.aeroreserve.dto.AeropuertoDTO;
import io.github.agusgonz.aeroreserve.dto.AeropuertoRequest;
import io.github.agusgonz.aeroreserve.entities.Aeropuerto;

import java.util.List;

public interface AeropuertoService extends BaseService<Aeropuerto, Long> {
    List<AeropuertoDTO> findAllDtos();
    AeropuertoDTO findDtoById(Long id);
    AeropuertoDTO create(AeropuertoRequest request);
    AeropuertoDTO updateFromRequest(Long id, AeropuertoRequest request);
}
