package io.github.agusgonz.aeroreserve.config;

import io.github.agusgonz.aeroreserve.entities.*;
import io.github.agusgonz.aeroreserve.repositories.*;
import jakarta.transaction.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Component
@Profile({"dev", "demo"})
public class DataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private final VueloRepository vueloRepository;
    private final AvionRepository avionRepository;
    private final PilotoRepository pilotoRepository;
    private final FechaRepository fechaRepository;
    private final AeropuertoRepository aeropuertoRepository;
    private final CiudadRepository ciudadRepository;

    public DataInitializer(
            VueloRepository vueloRepository,
            AvionRepository avionRepository,
            PilotoRepository pilotoRepository,
            FechaRepository fechaRepository,
            AeropuertoRepository aeropuertoRepository,
            CiudadRepository ciudadRepository
    ) {
        this.vueloRepository = vueloRepository;
        this.avionRepository = avionRepository;
        this.pilotoRepository = pilotoRepository;
        this.fechaRepository = fechaRepository;
        this.aeropuertoRepository = aeropuertoRepository;
        this.ciudadRepository = ciudadRepository;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (vueloRepository.count() > 0) {
            log.info("Database already seeded, skipping initial demo data load.");
            return;
        }

        Ciudad mendoza = crearCiudad("Mendoza");
        Ciudad buenosAires = crearCiudad("Buenos Aires");
        Ciudad santiago = crearCiudad("Santiago");
        Ciudad madrid = crearCiudad("Madrid");
        Ciudad tokio = crearCiudad("Tokyo");
        Ciudad londres = crearCiudad("London");

        Aeropuerto mdz = crearAeropuerto("Governor Francisco Gabrielli International Airport (MDZ)", mendoza);
        Aeropuerto eze = crearAeropuerto("Ministro Pistarini International Airport (EZE)", buenosAires);
        Aeropuerto aep = crearAeropuerto("Aeroparque Jorge Newbery (AEP)", buenosAires);
        Aeropuerto scl = crearAeropuerto("Arturo Merino Benitez International Airport (SCL)", santiago);
        Aeropuerto mad = crearAeropuerto("Adolfo Suarez Madrid-Barajas Airport (MAD)", madrid);
        Aeropuerto hnd = crearAeropuerto("Tokyo Haneda International Airport (HND)", tokio);
        Aeropuerto lhr = crearAeropuerto("London Heathrow Airport (LHR)", londres);

        Avion b787 = new Avion("Boeing 787-9 Dreamliner");
        Avion a350 = new Avion("Airbus A350-900");
        Avion b737 = new Avion("Boeing 737 MAX 8");
        Avion a320 = new Avion("Airbus A320neo");
        avionRepository.saveAll(List.of(b787, a350, b737, a320));

        Piloto p1 = crearPiloto("Martina", "Soria", 34512890);
        Piloto p2 = crearPiloto("Lucas", "Ferreyra", 31904221);
        Piloto p3 = crearPiloto("Camila", "Benitez", 36841009);
        Piloto p4 = crearPiloto("Santiago", "Molina", 29445112);

        Fecha f1 = crearFecha(LocalDate.of(2026, 6, 15));
        Fecha f2 = crearFecha(LocalDate.of(2026, 7, 20));
        Fecha f3 = crearFecha(LocalDate.of(2026, 8, 5));
        Fecha f4 = crearFecha(LocalDate.of(2026, 12, 24));

        List<Vuelo> vuelos = List.of(
                crearVuelo(b737, p1, f1, "Aerolineas Argentinas", List.of(mdz, aep), 18000, 92000, 39000, 185000),
                crearVuelo(a320, p2, f1, "LATAM Airlines", List.of(mdz, scl), 21000, 105000, 44000, 210000),
                crearVuelo(b787, p3, f2, "Iberia", List.of(eze, mad), 95000, 540000, 180000, 1120000),
                crearVuelo(a350, p4, f3, "British Airways", List.of(eze, mad, lhr), 110000, 620000, 210000, 1290000),
                crearVuelo(b787, p1, f4, "All Nippon Airways", List.of(lhr, hnd), 125000, 710000, 240000, 1480000)
        );

        vueloRepository.saveAll(vuelos);
        log.info("Seeded {} flights across {} airports.", vuelos.size(), aeropuertoRepository.count());
    }

    private Ciudad crearCiudad(String nombre) {
        return ciudadRepository.save(new Ciudad(nombre));
    }

    private Aeropuerto crearAeropuerto(String nombre, Ciudad ciudad) {
        return aeropuertoRepository.save(new Aeropuerto(nombre, ciudad));
    }

    private Piloto crearPiloto(String nombre, String apellido, int dni) {
        return pilotoRepository.save(new Piloto(dni, nombre, apellido));
    }

    private Fecha crearFecha(LocalDate localDate) {
        return fechaRepository.save(new Fecha(localDate));
    }

    private Vuelo crearVuelo(
            Avion avion,
            Piloto piloto,
            Fecha fecha,
            String aerolinea,
            List<Aeropuerto> escalas,
            int impEconomy,
            int precioEconomy,
            int impBusiness,
            int precioBusiness
    ) {
        Vuelo vuelo = new Vuelo(avion, piloto, fecha, aerolinea);
        vuelo.setEscalas(new ArrayList<>(escalas));
        vuelo.addTarifa(new Tarifa(BigDecimal.valueOf(impEconomy), BigDecimal.valueOf(precioEconomy), Clase.ECONOMY, vuelo));
        vuelo.addTarifa(new Tarifa(BigDecimal.valueOf(impBusiness), BigDecimal.valueOf(precioBusiness), Clase.BUSINESS, vuelo));
        return vuelo;
    }
}
