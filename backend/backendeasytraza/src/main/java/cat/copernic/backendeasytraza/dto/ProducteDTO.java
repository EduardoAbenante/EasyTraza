package cat.copernic.backendeasytraza.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ProducteDTO {
    private Long id;
    private String nomProducte;
    private String descripcio;
}
