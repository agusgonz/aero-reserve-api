package io.github.agusgonz.aeroreserve.entities;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "aerolinea")
@Getter
@Setter
@NoArgsConstructor
public class Aerolinea extends Base {

    @Column(name = "nombre_aerolinea", nullable = false, length = 120)
    private String nombreAerolinea;

    public Aerolinea(String nombreAerolinea) {
        this.nombreAerolinea = nombreAerolinea;
    }
}
