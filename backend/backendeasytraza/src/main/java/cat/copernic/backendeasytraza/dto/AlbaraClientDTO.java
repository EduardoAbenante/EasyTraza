package cat.copernic.backendeasytraza.dto;

import java.time.LocalDate;
import java.util.List;

import cat.copernic.backendeasytraza.enums.EstatAlbaraClient;
import lombok.Data;


@Data
public class AlbaraClientDTO {

    private Long id;

    private Long clientId;

    private String clientNom;

    private String clientNif;

    private LocalDate dataProduccio;

    private EstatAlbaraClient estat;

    private List<LiniaClientDTO> linies;
}