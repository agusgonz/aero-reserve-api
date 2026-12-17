package io.github.agusgonz.aeroreserve.services;

import io.github.agusgonz.aeroreserve.entities.Fecha;
import io.github.agusgonz.aeroreserve.repositories.FechaRepository;
import org.springframework.stereotype.Service;

@Service
public class FechaServiceImpl extends BaseServiceImpl<Fecha, Long> implements FechaService {

    public FechaServiceImpl(FechaRepository repository) {
        super(repository);
    }
}
