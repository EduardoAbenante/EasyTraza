package cat.copernic.backendeasytraza.entities;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Table(uniqueConstraints = {
        @UniqueConstraint(columnNames = { "albara_id", "lot_id" })
})
public class LiniaProveidor {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "albara_id", nullable = false)
    private AlbaraProveidor albara;

    @ManyToOne
    @JoinColumn(name = "lot_id", nullable = false)
    private LotProveidor lot;

    @Column(nullable = false)
    private Double quantitat;

    @Column(nullable = false, length = 20)
    private String unitat;

}