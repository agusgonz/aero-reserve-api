package io.github.agusgonz.aeroreserve.repositories;

import io.github.agusgonz.aeroreserve.entities.Fecha;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.Optional;

@Repository
public interface FechaRepository extends BaseRepository<Fecha, Long> {
    Optional<Fecha> findByFecha(LocalDate fecha);
}
