package cat.copernic.backendeasytraza.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class UsuariDTO {
    private Long id;
    private String nomUsuari;
    private boolean esAdmin;
    private String email;
    private byte[] foto;
}