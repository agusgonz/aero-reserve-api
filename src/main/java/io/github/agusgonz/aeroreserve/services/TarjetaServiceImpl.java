package io.github.agusgonz.aeroreserve.services;

import io.github.agusgonz.aeroreserve.entities.Tarjeta;
import io.github.agusgonz.aeroreserve.repositories.TarjetaRepository;
import org.springframework.stereotype.Service;

@Service
public class TarjetaServiceImpl extends BaseServiceImpl<Tarjeta, Long> implements TarjetaService {

    public TarjetaServiceImpl(TarjetaRepository repository) {
        super(repository);
    }
}
