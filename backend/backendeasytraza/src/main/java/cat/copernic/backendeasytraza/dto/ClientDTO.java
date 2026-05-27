package cat.copernic.backendeasytraza.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ClientDTO {

    private Long id;

    private String nom;

    private String cognom;

    private String nif;

    private int telefon;

    private String email;

    private String observacions;
}