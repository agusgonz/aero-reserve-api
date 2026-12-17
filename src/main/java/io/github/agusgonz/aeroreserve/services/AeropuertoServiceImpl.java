package io.github.agusgonz.aeroreserve.services;

import io.github.agusgonz.aeroreserve.dto.AeropuertoDTO;
import io.github.agusgonz.aeroreserve.dto.AeropuertoRequest;
import io.github.agusgonz.aeroreserve.entities.Aeropuerto;
import io.github.agusgonz.aeroreserve.entities.Ciudad;
import io.github.agusgonz.aeroreserve.exception.ResourceNotFoundException;
import io.github.agusgonz.aeroreserve.mappers.AeropuertoMapper;
import io.github.agusgonz.aeroreserve.repositories.AeropuertoRepository;
import io.github.agusgonz.aeroreserve.repositories.CiudadRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AeropuertoServiceImpl extends BaseServiceImpl<Aeropuerto, Long> implements AeropuertoService {

    private final CiudadRepository ciudadRepository;
    private final AeropuertoMapper mapper;

    public AeropuertoServiceImpl(
            AeropuertoRepository repository,
            CiudadRepository ciudadRepository,
            AeropuertoMapper mapper
    ) {
        super(repository);
        this.ciudadRepository = ciudadRepository;
        this.mapper = mapper;
    }

    @Override
    @Transactional(readOnly = true)
    public List<AeropuertoDTO> findAllDtos() {
        return baseRepository.findAll().stream().map(mapper::toDTO).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public AeropuertoDTO findDtoById(Long id) {
        Aeropuerto aeropuerto = baseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Aeropuerto", id));
        return mapper.toDTO(aeropuerto);
    }

    @Override
    @Transactional
    public AeropuertoDTO create(AeropuertoRequest request) {
        Ciudad ciudad = ciudadRepository.findById(request.ciudadId())
                .orElseThrow(() -> new ResourceNotFoundException("Ciudad", request.ciudadId()));
        Aeropuerto saved = baseRepository.save(new Aeropuerto(request.nombreAeropuerto().trim(), ciudad));
        return mapper.toDTO(saved);
    }

    @Override
    @Transactional
    public AeropuertoDTO updateFromRequest(Long id, AeropuertoRequest request) {
        Aeropuerto existing = baseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Aeropuerto", id));
        Ciudad ciudad = ciudadRepository.findById(request.ciudadId())
                .orElseThrow(() -> new ResourceNotFoundException("Ciudad", request.ciudadId()));
        existing.setNombreAeropuerto(request.nombreAeropuerto().trim());
        existing.setCiudad(ciudad);
        return mapper.toDTO(baseRepository.save(existing));
    }
}
