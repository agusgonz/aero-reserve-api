package io.github.agusgonz.aeroreserve.services;

import io.github.agusgonz.aeroreserve.dto.TarifaRequest;
import io.github.agusgonz.aeroreserve.dto.VueloDTO;
import io.github.agusgonz.aeroreserve.dto.VueloRequest;
import io.github.agusgonz.aeroreserve.entities.*;
import io.github.agusgonz.aeroreserve.exception.BusinessValidationException;
import io.github.agusgonz.aeroreserve.exception.ResourceNotFoundException;
import io.github.agusgonz.aeroreserve.mappers.VueloMapper;
import io.github.agusgonz.aeroreserve.repositories.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
public class VueloServiceImpl extends BaseServiceImpl<Vuelo, Long> implements VueloService {

    private final AvionRepository avionRepository;
    private final PilotoRepository pilotoRepository;
    private final FechaRepository fechaRepository;
    private final AeropuertoRepository aeropuertoRepository;
    private final VueloMapper mapper;

    public VueloServiceImpl(
            VueloRepository repository,
            AvionRepository avionRepository,
            PilotoRepository pilotoRepository,
            FechaRepository fechaRepository,
            AeropuertoRepository aeropuertoRepository,
            VueloMapper mapper
    ) {
        super(repository);
        this.avionRepository = avionRepository;
        this.pilotoRepository = pilotoRepository;
        this.fechaRepository = fechaRepository;
        this.aeropuertoRepository = aeropuertoRepository;
        this.mapper = mapper;
    }

    @Override
    @Transactional(readOnly = true)
    public List<VueloDTO> findAllDtos() {
        return baseRepository.findAll().stream().map(mapper::toDTO).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public VueloDTO findDtoById(Long id) {
        Vuelo vuelo = baseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Vuelo", id));
        return mapper.toDTO(vuelo);
    }

    @Override
    @Transactional
    public VueloDTO create(VueloRequest request) {
        Vuelo vuelo = new Vuelo();
        applyRequest(vuelo, request);
        return mapper.toDTO(baseRepository.save(vuelo));
    }

    @Override
    @Transactional
    public VueloDTO updateFromRequest(Long id, VueloRequest request) {
        Vuelo existing = baseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Vuelo", id));
        applyRequest(existing, request);
        return mapper.toDTO(baseRepository.save(existing));
    }

    private void applyRequest(Vuelo vuelo, VueloRequest request) {
        Avion avion = avionRepository.findById(request.avionId())
                .orElseThrow(() -> new ResourceNotFoundException("Avion", request.avionId()));
        Piloto piloto = pilotoRepository.findById(request.pilotoId())
                .orElseThrow(() -> new ResourceNotFoundException("Piloto", request.pilotoId()));
        Fecha fecha = fechaRepository.findByFecha(request.fecha())
                .orElseGet(() -> fechaRepository.save(new Fecha(request.fecha())));

        List<Aeropuerto> escalas = resolveEscalas(request.escalaIds());

        vuelo.setAvion(avion);
        vuelo.setPiloto(piloto);
        vuelo.setFecha(fecha);
        vuelo.setAerolinea(request.aerolinea().trim());
        vuelo.setEscalas(escalas);

        vuelo.getTarifas().clear();
        if (request.tarifas() != null) {
            for (TarifaRequest tarifaReq : request.tarifas()) {
                vuelo.addTarifa(new Tarifa(
                        tarifaReq.impuestoTarifa(),
                        tarifaReq.precioTarifa(),
                        tarifaReq.claseTarifa(),
                        vuelo
                ));
            }
        }
    }

    private List<Aeropuerto> resolveEscalas(List<Long> escalaIds) {
        List<Aeropuerto> found = aeropuertoRepository.findAllById(escalaIds);
        if (found.size() != escalaIds.stream().distinct().count()) {
            throw new BusinessValidationException("One or more airport ids in escalas do not exist");
        }
        return new ArrayList<>(found);
    }
}
