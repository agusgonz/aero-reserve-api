package io.github.agusgonz.aeroreserve.repositories;

import io.github.agusgonz.aeroreserve.entities.Avion;
import org.springframework.stereotype.Repository;

@Repository
public interface AvionRepository extends BaseRepository<Avion, Long> {
}
