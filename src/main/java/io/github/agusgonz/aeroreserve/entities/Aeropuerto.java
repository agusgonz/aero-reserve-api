package io.github.agusgonz.aeroreserve.entities;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "aeropuerto")
@Getter
@Setter
@NoArgsConstructor
public class Aeropuerto extends Base {

    @Column(name = "nombre_aeropuerto", nullable = false, length = 150)
    private String nombreAeropuerto;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ciudad_id", nullable = false)
    private Ciudad ciudad;

    public Aeropuerto(String nombreAeropuerto, Ciudad ciudad) {
        this.nombreAeropuerto = nombreAeropuerto;
        this.ciudad = ciudad;
    }
}
