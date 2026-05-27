package cat.copernic.backendeasytraza.dto;

import java.time.LocalDate;

import lombok.Data;


@Data
public class LiniaProveidorCreateDTO {

    private String idLot;

    private Long materiaPrimeraId;

    private Double quantitat;

    private String unitat;

    private LocalDate dataCaducitat;

}