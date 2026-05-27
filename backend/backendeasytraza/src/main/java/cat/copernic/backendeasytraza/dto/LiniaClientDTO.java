package cat.copernic.backendeasytraza.dto;

import lombok.Data;


@Data
public class LiniaClientDTO {

    private Long id;

    private Long producteId;

    private String nomProducte;

    private Integer quantitat;
}