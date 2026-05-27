package cat.copernic.backendeasytraza.dto;

import org.springframework.web.multipart.MultipartFile;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UsuariPerfilUpdateDTO {
    private String nomUsuari;
    private String email;
    private String password;
    private MultipartFile foto;
}