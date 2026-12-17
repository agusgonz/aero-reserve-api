package io.github.agusgonz.aeroreserve.repositories;

import io.github.agusgonz.aeroreserve.entities.Reserva;
import org.springframework.stereotype.Repository;

@Repository
public interface ReservaRepository extends BaseRepository<Reserva, Long> {
}
