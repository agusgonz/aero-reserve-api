package io.github.agusgonz.aeroreserve.entities;

import jakarta.persistence.AttributeOverride;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Entity
@Table(name = "tarifa")
@Getter
@Setter
@NoArgsConstructor
@AttributeOverride(name = "id", column = @Column(name = "numero_tarifa"))
public class Tarifa extends Base {

    @Column(name = "impuesto_tarifa", nullable = false, precision = 12, scale = 2)
    private BigDecimal impuestoTarifa;

    @Column(name = "precio_tarifa", nullable = false, precision = 12, scale = 2)
    private BigDecimal precioTarifa;

    @Enumerated(EnumType.STRING)
    @Column(name = "clase_tarifa", nullable = false, length = 20)
    private Clase claseTarifa;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "vuelo_id", nullable = false)
    private Vuelo vuelo;

    public Tarifa(BigDecimal impuestoTarifa, BigDecimal precioTarifa, Clase claseTarifa, Vuelo vuelo) {
        this.impuestoTarifa = impuestoTarifa;
        this.precioTarifa = precioTarifa;
        this.claseTarifa = claseTarifa;
        this.vuelo = vuelo;
    }
}
