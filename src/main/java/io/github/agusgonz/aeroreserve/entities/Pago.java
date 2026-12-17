package io.github.agusgonz.aeroreserve.entities;

import jakarta.persistence.AttributeOverride;
import jakarta.persistence.Column;
import jakarta.persistence.MappedSuperclass;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@MappedSuperclass
@Getter
@Setter
@NoArgsConstructor
@AttributeOverride(name = "id", column = @Column(name = "numero_pago"))
public abstract class Pago extends Base {

    @Column(name = "cantidad_pago", nullable = false, precision = 12, scale = 2)
    protected BigDecimal cantidadPago;

    protected Pago(BigDecimal cantidadPago) {
        this.cantidadPago = cantidadPago;
    }
}
