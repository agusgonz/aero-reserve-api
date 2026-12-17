package io.github.agusgonz.aeroreserve.services;
import io.github.agusgonz.aeroreserve.entities.Avion;
import io.github.agusgonz.aeroreserve.repositories.AvionRepository;
import org.springframework.stereotype.Service;

@Service
public class AvionServiceImpl extends BaseServiceImpl<Avion, Long> implements AvionService {

    public AvionServiceImpl(AvionRepository repository) {
        super(repository);
    }
}
