package cat.copernic.backendeasytraza.entities;

import java.time.LocalDate;

import org.springframework.format.annotation.DateTimeFormat;

import cat.copernic.backendeasytraza.enums.EstatLot;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Getter
@Setter
@NoArgsConstructor
public class LotProveidor {

    @Id
    @GeneratedValue
    private Long id;

    @Column(unique = true)
    private String idLot;

    @Column(nullable = false)
    private Double quantitat;

    @Enumerated(EnumType.STRING)
    private EstatLot estat;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "materia_primera_id", nullable = false)
    private MateriaPrimera materiaPrimera;

    @Column(nullable = false)
    private boolean actiu = false;

    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate dataObertura;

    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate dataCaducitat;

    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate dataTancament;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "operari_obertura_id")
    private Usuari operariObertura;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "operari_tancament_id")
    private Usuari operariTancament;

}
