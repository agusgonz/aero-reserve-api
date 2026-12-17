package io.github.agusgonz.aeroreserve.entities;

import jakarta.persistence.AttributeOverride;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "reserva")
@Getter
@Setter
@NoArgsConstructor
@AttributeOverride(name = "id", column = @Column(name = "numero_reserva"))
public class Reserva extends Base {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "vuelo_reservado_id", nullable = false)
    private Vuelo vueloReservado;

    @OneToOne(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @JoinColumn(name = "pago_id", nullable = false)
    private Tarjeta pago;

    public Reserva(Vuelo vueloReservado, Tarjeta pago) {
        this.vueloReservado = vueloReservado;
        this.pago = pago;
    }
}
