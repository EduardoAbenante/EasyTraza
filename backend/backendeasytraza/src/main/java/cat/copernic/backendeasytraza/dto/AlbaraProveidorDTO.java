package cat.copernic.backendeasytraza.dto;

import lombok.*;

import java.time.LocalDate;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonFormat;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AlbaraProveidorDTO {

    private Long id;

    private String proveidorNom;

    private Long proveidorId;

    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate dataRecepcio;

    private boolean editable;

    private List<LiniaProveidorDTO> linies;
}
