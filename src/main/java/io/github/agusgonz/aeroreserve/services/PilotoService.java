package io.github.agusgonz.aeroreserve.services;

import io.github.agusgonz.aeroreserve.dto.PilotoDTO;
import io.github.agusgonz.aeroreserve.dto.PilotoRequest;
import io.github.agusgonz.aeroreserve.entities.Piloto;

import java.util.List;

public interface PilotoService extends BaseService<Piloto, Long> {
    List<PilotoDTO> findAllDtos();
    PilotoDTO findDtoById(Long id);
    PilotoDTO create(PilotoRequest request);
    PilotoDTO updateFromRequest(Long id, PilotoRequest request);
}
