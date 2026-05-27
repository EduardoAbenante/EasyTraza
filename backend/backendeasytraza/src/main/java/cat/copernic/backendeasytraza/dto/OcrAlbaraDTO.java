package cat.copernic.backendeasytraza.dto;

import java.time.LocalDate;
import java.util.List;

import lombok.Data;

@Data
public class OcrAlbaraDTO {

    private String proveidorNom;

    private LocalDate dataRecepcio;

    private List<OcrLiniaDTO> linies;
}