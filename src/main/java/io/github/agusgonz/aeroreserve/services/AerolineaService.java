package io.github.agusgonz.aeroreserve.services;

import io.github.agusgonz.aeroreserve.dto.AerolineaDTO;
import io.github.agusgonz.aeroreserve.dto.AerolineaRequest;
import io.github.agusgonz.aeroreserve.entities.Aerolinea;

import java.util.List;

public interface AerolineaService extends BaseService<Aerolinea, Long> {
    List<AerolineaDTO> findAllDtos();
    AerolineaDTO findDtoById(Long id);
    AerolineaDTO create(AerolineaRequest request);
    AerolineaDTO updateFromRequest(Long id, AerolineaRequest request);
}
