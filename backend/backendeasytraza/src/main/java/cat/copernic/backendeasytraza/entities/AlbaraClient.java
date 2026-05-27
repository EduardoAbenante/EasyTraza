package cat.copernic.backendeasytraza.entities;

import java.time.LocalDate;
import java.util.List;

import org.springframework.format.annotation.DateTimeFormat;

import cat.copernic.backendeasytraza.enums.EstatAlbaraClient;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Table(uniqueConstraints = @UniqueConstraint(columnNames = { "client_nif", "data_produccio" }))
public class AlbaraClient {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "client_nif", referencedColumnName = "nif")
    private Client client;

    @Column(name = "data_produccio")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate dataProduccio;

    @Enumerated(EnumType.STRING)
    private EstatAlbaraClient estat;

    @OneToMany(mappedBy = "albara", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<LiniaClient> linies;

}