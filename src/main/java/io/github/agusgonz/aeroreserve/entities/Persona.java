package io.github.agusgonz.aeroreserve.entities;

import jakarta.persistence.Column;
import jakarta.persistence.MappedSuperclass;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@MappedSuperclass
@Getter
@Setter
@NoArgsConstructor
public abstract class Persona extends Base {

    @Column(name = "dni_persona", nullable = false)
    protected int dniPersona;

    @Column(name = "nombre_persona", nullable = false, length = 100)
    protected String nombrePersona;

    @Column(name = "apellido_persona", nullable = false, length = 100)
    protected String apellidoPersona;

    protected Persona(int dniPersona, String nombrePersona, String apellidoPersona) {
        this.dniPersona = dniPersona;
        this.nombrePersona = nombrePersona;
        this.apellidoPersona = apellidoPersona;
    }
}
