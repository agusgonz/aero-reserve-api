package io.github.agusgonz.aeroreserve.services;

import io.github.agusgonz.aeroreserve.dto.VueloDTO;
import io.github.agusgonz.aeroreserve.dto.VueloRequest;
import io.github.agusgonz.aeroreserve.entities.Vuelo;

import java.util.List;

public interface VueloService extends BaseService<Vuelo, Long> {
    List<VueloDTO> findAllDtos();
    VueloDTO findDtoById(Long id);
    VueloDTO create(VueloRequest request);
    VueloDTO updateFromRequest(Long id, VueloRequest request);
}
