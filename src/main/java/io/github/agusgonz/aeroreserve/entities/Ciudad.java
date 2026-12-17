package io.github.agusgonz.aeroreserve.entities;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "ciudad")
@Getter
@Setter
@NoArgsConstructor
public class Ciudad extends Base {

    @Column(name = "nombre_ciudad", nullable = false, length = 100)
    private String nombreCiudad;

    @OneToMany(mappedBy = "ciudad", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Aeropuerto> aeropuertos = new ArrayList<>();

    public Ciudad(String nombreCiudad) {
        this.nombreCiudad = nombreCiudad;
    }
}
