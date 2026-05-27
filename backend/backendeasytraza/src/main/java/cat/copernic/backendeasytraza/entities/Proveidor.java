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
public class Proveidor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(length = 100, nullable = false, unique = true)
    @NotBlank
    private String nomProveidor;

    @Column(nullable = false, unique = true)
    private String cif;

    @Column(length = 100)
    private String adreca;

    @Column(length = 1000)
    private String anotacions;
    
    
    @OneToMany(mappedBy = "proveidor")
    private List<AlbaraProveidor> albarans;


    public Proveidor(String nomProveidor, String adreca, String anotacions) {
        this.nomProveidor = nomProveidor;
        this.adreca = adreca;
        this.anotacions = anotacions;
    }

    public Proveidor(String nomProveidor, String cif, String adreca, String anotacions) {
        this.nomProveidor = nomProveidor;
        this.cif = cif;
        this.adreca = adreca;
        this.anotacions = anotacions;
    }
}