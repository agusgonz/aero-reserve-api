package io.github.agusgonz.aeroreserve.entities;

import jakarta.persistence.AttributeOverride;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "asiento")
@Getter
@Setter
@NoArgsConstructor
@AttributeOverride(name = "id", column = @Column(name = "id_asiento"))
public class Asiento extends Base {

    @Column(name = "fila_asiento", nullable = false)
    private int filaAsiento;

    @Column(name = "letra_asiento", nullable = false, length = 1)
    private char letraAsiento;

    @Enumerated(EnumType.STRING)
    @Column(name = "clase_asiento", nullable = false, length = 20)
    private Clase claseAsiento;

    public Asiento(int filaAsiento, char letraAsiento, Clase claseAsiento) {
        this.filaAsiento = filaAsiento;
        this.letraAsiento = letraAsiento;
        this.claseAsiento = claseAsiento;
    }
}
