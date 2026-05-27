package cat.copernic.backendeasytraza.dto;

import jakarta.persistence.Column;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ClientCreateDTO {

    @NotBlank
    private String nom;

    @NotBlank
    private String cognom;

    private int telefon;

    @Email
    @NotBlank
    private String email;

    @NotBlank
    @Pattern(regexp = "^[0-9]{8}[A-Z]$", message = "NIF inválido")
    @Column(length = 9, nullable = false, unique = true)
    private String nif;

    private String observacions;
}