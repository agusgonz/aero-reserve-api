package io.github.agusgonz.aeroreserve.services;

import io.github.agusgonz.aeroreserve.dto.ReservaDTO;
import io.github.agusgonz.aeroreserve.dto.ReservaRequest;
import io.github.agusgonz.aeroreserve.entities.Reserva;
import io.github.agusgonz.aeroreserve.entities.Tarjeta;
import io.github.agusgonz.aeroreserve.entities.Vuelo;
import io.github.agusgonz.aeroreserve.exception.ResourceNotFoundException;
import io.github.agusgonz.aeroreserve.mappers.ReservaMapper;
import io.github.agusgonz.aeroreserve.repositories.ReservaRepository;
import io.github.agusgonz.aeroreserve.repositories.VueloRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ReservaServiceImpl extends BaseServiceImpl<Reserva, Long> implements ReservaService {

    private final VueloRepository vueloRepository;
    private final ReservaMapper mapper;

    public ReservaServiceImpl(
            ReservaRepository repository,
            VueloRepository vueloRepository,
            ReservaMapper mapper
    ) {
        super(repository);
        this.vueloRepository = vueloRepository;
        this.mapper = mapper;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ReservaDTO> findAllDtos() {
        return baseRepository.findAll().stream().map(mapper::toDTO).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public ReservaDTO findDtoById(Long id) {
        Reserva reserva = baseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reserva", id));
        return mapper.toDTO(reserva);
    }

    @Override
    @Transactional
    public ReservaDTO create(ReservaRequest request) {
        Vuelo vuelo = vueloRepository.findById(request.vueloId())
                .orElseThrow(() -> new ResourceNotFoundException("Vuelo", request.vueloId()));

        Tarjeta pago = new Tarjeta(
                request.ultimosDigitos(),
                request.tipoTarjeta(),
                request.cantidadPago()
        );
        Reserva saved = baseRepository.save(new Reserva(vuelo, pago));
        return mapper.toDTO(saved);
    }
}
