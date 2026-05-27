package cat.copernic.backendeasytraza.dto;

import java.time.LocalDate;
import java.util.List;

import lombok.Data;

@Data
public class AlbaraProveidorCreateDTO {

    private Long proveidorId;

    private LocalDate dataRecepcio;

    private List<LiniaProveidorCreateDTO> linies;
}