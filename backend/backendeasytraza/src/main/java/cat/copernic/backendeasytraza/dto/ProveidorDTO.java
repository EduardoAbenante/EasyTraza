package cat.copernic.backendeasytraza.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ProveidorDTO {
    private Long id;
    private String nomProveidor;
    private String cif;
    private String adreca;
    private String anotacions;
}