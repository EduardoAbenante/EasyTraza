package cat.copernic.backendeasytraza.entities;

import java.util.List;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Getter
@Setter
@NoArgsConstructor
public class MateriaPrimera {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(length = 100, nullable = false, unique = true)
    @NotBlank
    private String nomMateria;

    public MateriaPrimera(String nomMateria) {
        this.nomMateria = nomMateria;
    }
    
    @OneToMany(mappedBy = "materiaPrimera")
    private List<LotProveidor> lots;
}