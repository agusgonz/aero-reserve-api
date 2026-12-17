package io.github.agusgonz.aeroreserve.services;

import io.github.agusgonz.aeroreserve.dto.CiudadDTO;
import io.github.agusgonz.aeroreserve.dto.CiudadRequest;
import io.github.agusgonz.aeroreserve.entities.Ciudad;

import java.util.List;

public interface CiudadService extends BaseService<Ciudad, Long> {
    List<CiudadDTO> findAllDtos();
    CiudadDTO findDtoById(Long id);
    CiudadDTO create(CiudadRequest request);
    CiudadDTO updateFromRequest(Long id, CiudadRequest request);
}
