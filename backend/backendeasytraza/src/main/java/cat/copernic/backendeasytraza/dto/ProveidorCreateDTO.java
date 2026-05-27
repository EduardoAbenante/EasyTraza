package cat.copernic.backendeasytraza.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ProveidorCreateDTO {
    private String nomProveidor;
    private String cif;
    private String adreca;
    private String anotacions;
}