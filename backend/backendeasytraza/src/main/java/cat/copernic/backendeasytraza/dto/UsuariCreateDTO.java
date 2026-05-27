package cat.copernic.backendeasytraza.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class UsuariCreateDTO {
    private String nomUsuari;
    private boolean esAdmin;    
    private String email;
    private String password;
}