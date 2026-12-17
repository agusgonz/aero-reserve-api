package io.github.agusgonz.aeroreserve.entities;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.AttributeOverride;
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
@Table(name = "usuario")
@Getter
@Setter
@NoArgsConstructor
@AttributeOverride(name = "id", column = @Column(name = "numero_usuario"))
public class Usuario extends Persona {

    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    @Column(name = "contrasena_usuario", nullable = false, length = 255)
    private String contrasenaUsuario;

    @Column(name = "correo_electronico_usuario", nullable = false, unique = true, length = 150)
    private String correoElectronicoUsuario;

    @OneToMany(mappedBy = "usuario", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Consulta> consultas = new ArrayList<>();

    public Usuario(
            String contrasenaUsuario,
            String correoElectronicoUsuario,
            int dniPersona,
            String nombrePersona,
            String apellidoPersona
    ) {
        super(dniPersona, nombrePersona, apellidoPersona);
        this.contrasenaUsuario = contrasenaUsuario;
        this.correoElectronicoUsuario = correoElectronicoUsuario;
    }
}
