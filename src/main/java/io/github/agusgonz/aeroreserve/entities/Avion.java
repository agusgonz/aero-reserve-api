package io.github.agusgonz.aeroreserve.entities;

import jakarta.persistence.AttributeOverride;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "avion")
@Getter
@Setter
@NoArgsConstructor
@AttributeOverride(name = "id", column = @Column(name = "numero_avion"))
public class Avion extends Base {

    @Column(name = "marca_avion", nullable = false, length = 120)
    private String marcaAvion;

    @OneToMany
    @JoinColumn(name = "avion_id")
    private List<Asiento> asientos = new ArrayList<>();

    public Avion(String marcaAvion) {
        this.marcaAvion = marcaAvion;
    }
}
