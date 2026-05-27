package cat.copernic.backendeasytraza.dto;

import lombok.*;
import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class LotProveidorDTO {

    private Long id;

    private String idLot;

    private Double quantitat;

    private String estat;

    private Long materiaPrimeraId;

    private String materiaPrimeraNom;

    private Long albaraId;

    private boolean actiu;

    private LocalDate dataObertura;

    private LocalDate dataCaducitat;
    
    private LocalDate dataTancament;
}
