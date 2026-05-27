package cat.copernic.backendeasytraza.dto;

import lombok.*;
import java.time.LocalDate;

import cat.copernic.backendeasytraza.enums.EstatLot;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class LotProveidorCreateDTO {

    private String idLot;

    private Double quantitat;

    private EstatLot estat;

    private Long materiaPrimeraId;

    private Long albaraId;

    private boolean actiu;

    private LocalDate dataObertura;

    private LocalDate dataCaducitat;
    
    private LocalDate dataTancament;
}
