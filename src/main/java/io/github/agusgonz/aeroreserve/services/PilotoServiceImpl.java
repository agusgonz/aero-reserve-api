package io.github.agusgonz.aeroreserve.services;

import io.github.agusgonz.aeroreserve.dto.PilotoDTO;
import io.github.agusgonz.aeroreserve.dto.PilotoRequest;
import io.github.agusgonz.aeroreserve.entities.Piloto;
import io.github.agusgonz.aeroreserve.exception.ResourceNotFoundException;
import io.github.agusgonz.aeroreserve.repositories.PilotoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class PilotoServiceImpl extends BaseServiceImpl<Piloto, Long> implements PilotoService {

    public PilotoServiceImpl(PilotoRepository repository) {
        super(repository);
    }

    @Override
    @Transactional(readOnly = true)
    public List<PilotoDTO> findAllDtos() {
        return baseRepository.findAll().stream().map(this::toDTO).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public PilotoDTO findDtoById(Long id) {
        Piloto piloto = baseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Piloto", id));
        return toDTO(piloto);
    }

    @Override
    @Transactional
    public PilotoDTO create(PilotoRequest request) {
        Piloto saved = baseRepository.save(new Piloto(
                request.dniPersona(),
                request.nombrePersona().trim(),
                request.apellidoPersona().trim()
        ));
        return toDTO(saved);
    }

    @Override
    @Transactional
    public PilotoDTO updateFromRequest(Long id, PilotoRequest request) {
        Piloto existing = baseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Piloto", id));
        existing.setDniPersona(request.dniPersona());
        existing.setNombrePersona(request.nombrePersona().trim());
        existing.setApellidoPersona(request.apellidoPersona().trim());
        return toDTO(baseRepository.save(existing));
    }

    private PilotoDTO toDTO(Piloto piloto) {
        return new PilotoDTO(
                piloto.getId(),
                piloto.getDniPersona(),
                piloto.getNombrePersona(),
                piloto.getApellidoPersona()
        );
    }
}
