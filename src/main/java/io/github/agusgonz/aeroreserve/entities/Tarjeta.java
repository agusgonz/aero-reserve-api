package io.github.agusgonz.aeroreserve.entities;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Entity
@Table(name = "tarjeta")
@Getter
@Setter
@NoArgsConstructor
public class Tarjeta extends Pago {

    @Column(name = "ultimos_digitos", nullable = false, length = 4)
    private String ultimosDigitos;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_tarjeta", nullable = false, length = 20)
    private TipoTarjeta tipoTarjeta;

    public Tarjeta(String ultimosDigitos, TipoTarjeta tipoTarjeta, BigDecimal cantidadPago) {
        super(cantidadPago);
        this.ultimosDigitos = ultimosDigitos;
        this.tipoTarjeta = tipoTarjeta;
    }
}
