package io.github.agusgonz.aeroreserve.services;

import io.github.agusgonz.aeroreserve.dto.CiudadDTO;
import io.github.agusgonz.aeroreserve.dto.CiudadRequest;
import io.github.agusgonz.aeroreserve.entities.Ciudad;
import io.github.agusgonz.aeroreserve.exception.ResourceNotFoundException;
import io.github.agusgonz.aeroreserve.repositories.CiudadRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CiudadServiceImpl extends BaseServiceImpl<Ciudad, Long> implements CiudadService {

    public CiudadServiceImpl(CiudadRepository repository) {
        super(repository);
    }

    @Override
    @Transactional(readOnly = true)
    public List<CiudadDTO> findAllDtos() {
        return baseRepository.findAll().stream()
                .map(c -> new CiudadDTO(c.getId(), c.getNombreCiudad()))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public CiudadDTO findDtoById(Long id) {
        Ciudad ciudad = baseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Ciudad", id));
        return new CiudadDTO(ciudad.getId(), ciudad.getNombreCiudad());
    }

    @Override
    @Transactional
    public CiudadDTO create(CiudadRequest request) {
        Ciudad saved = baseRepository.save(new Ciudad(request.nombreCiudad().trim()));
        return new CiudadDTO(saved.getId(), saved.getNombreCiudad());
    }

    @Override
    @Transactional
    public CiudadDTO updateFromRequest(Long id, CiudadRequest request) {
        Ciudad existing = baseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Ciudad", id));
        existing.setNombreCiudad(request.nombreCiudad().trim());
        Ciudad saved = baseRepository.save(existing);
        return new CiudadDTO(saved.getId(), saved.getNombreCiudad());
    }
}
