package io.github.agusgonz.aeroreserve.entities;

import jakarta.persistence.AttributeOverride;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "vuelo")
@Getter
@Setter
@NoArgsConstructor
@AttributeOverride(name = "id", column = @Column(name = "numero_vuelo"))
public class Vuelo extends Base {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "avion_id", nullable = false)
    private Avion avion;

    @Column(name = "aerolinea", nullable = false, length = 120)
    private String aerolinea;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "piloto_id", nullable = false)
    private Piloto piloto;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "fecha_id", nullable = false)
    private Fecha fecha;

    @ManyToMany
    @JoinTable(
            name = "vuelo_escala",
            joinColumns = @JoinColumn(name = "numero_vuelo"),
            inverseJoinColumns = @JoinColumn(name = "id_aeropuerto")
    )
    private List<Aeropuerto> escalas = new ArrayList<>();

    @OneToMany(mappedBy = "vuelo", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Tarifa> tarifas = new ArrayList<>();

    public Vuelo(Avion avion, Piloto piloto, Fecha fecha, String aerolinea) {
        this.avion = avion;
        this.piloto = piloto;
        this.fecha = fecha;
        this.aerolinea = aerolinea;
    }

    public void addTarifa(Tarifa tarifa) {
        this.tarifas.add(tarifa);
        tarifa.setVuelo(this);
    }
}
