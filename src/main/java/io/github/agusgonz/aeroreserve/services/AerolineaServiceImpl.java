package io.github.agusgonz.aeroreserve.services;

import io.github.agusgonz.aeroreserve.dto.AerolineaDTO;
import io.github.agusgonz.aeroreserve.dto.AerolineaRequest;
import io.github.agusgonz.aeroreserve.entities.Aerolinea;
import io.github.agusgonz.aeroreserve.exception.ResourceNotFoundException;
import io.github.agusgonz.aeroreserve.repositories.AerolineaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AerolineaServiceImpl extends BaseServiceImpl<Aerolinea, Long> implements AerolineaService {

    public AerolineaServiceImpl(AerolineaRepository repository) {
        super(repository);
    }

    @Override
    @Transactional(readOnly = true)
    public List<AerolineaDTO> findAllDtos() {
        return baseRepository.findAll().stream()
                .map(a -> new AerolineaDTO(a.getId(), a.getNombreAerolinea()))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public AerolineaDTO findDtoById(Long id) {
        Aerolinea aerolinea = baseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Aerolinea", id));
        return new AerolineaDTO(aerolinea.getId(), aerolinea.getNombreAerolinea());
    }

    @Override
    @Transactional
    public AerolineaDTO create(AerolineaRequest request) {
        Aerolinea saved = baseRepository.save(new Aerolinea(request.nombreAerolinea().trim()));
        return new AerolineaDTO(saved.getId(), saved.getNombreAerolinea());
    }

    @Override
    @Transactional
    public AerolineaDTO updateFromRequest(Long id, AerolineaRequest request) {
        Aerolinea existing = baseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Aerolinea", id));
        existing.setNombreAerolinea(request.nombreAerolinea().trim());
        Aerolinea saved = baseRepository.save(existing);
        return new AerolineaDTO(saved.getId(), saved.getNombreAerolinea());
    }
}
