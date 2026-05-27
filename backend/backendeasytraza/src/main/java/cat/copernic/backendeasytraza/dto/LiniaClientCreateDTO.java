package cat.copernic.backendeasytraza.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;


@Data
public class LiniaClientCreateDTO {

    @NotNull
    private Long producteId;

    @NotNull
    @Min(1)
    private Integer quantitat;
}