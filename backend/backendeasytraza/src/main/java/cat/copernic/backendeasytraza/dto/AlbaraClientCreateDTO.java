package cat.copernic.backendeasytraza.dto;

import java.time.LocalDate;
import java.util.List;

import org.springframework.format.annotation.DateTimeFormat;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.Data;


@Data
public class AlbaraClientCreateDTO {

    @NotNull
    private Long clientId;

    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate dataProduccio;

    @Valid
    private List<LiniaClientCreateDTO> linies;
}