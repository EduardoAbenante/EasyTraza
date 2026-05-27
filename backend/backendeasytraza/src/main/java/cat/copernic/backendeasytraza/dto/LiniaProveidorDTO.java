package cat.copernic.backendeasytraza.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class LiniaProveidorDTO {

    private Long id;

    private String idLot;

    private Long materiaPrimeraId;

    private String materiaPrimeraNom;

    private Double quantitat;

    private String unitat;

    private String dataCaducitat;


}