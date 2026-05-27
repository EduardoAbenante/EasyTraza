package cat.copernic.backendeasytraza.dto;

import java.time.LocalDate;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;



@Data
@NoArgsConstructor
@AllArgsConstructor
public class TrazaDTO {
    private String nomProducte;
    private int quantitat;
    private String nomClient;
    private Long idAlbara;
    private LocalDate dataProduccio;
}
