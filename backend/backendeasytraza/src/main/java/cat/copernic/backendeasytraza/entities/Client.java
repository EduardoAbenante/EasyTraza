package cat.copernic.backendeasytraza.entities;


import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.*;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@ToString
@Entity
@Table(name = "client", uniqueConstraints = {
        @UniqueConstraint(columnNames = { "nom", "cognom" })
})
public class Client {
    @Id
    @GeneratedValue
    private Long id;

    @Column(length = 100, nullable = false)
    @NotBlank
    private String nom;

    @Column(length = 100, nullable = false)
    @NotBlank
    private String cognom;

    @NotBlank
    @Pattern(regexp = "^[0-9]{8}[A-Z]$", message = "NIF inválido")
    @Column(length = 9, nullable = false, unique = true)
    private String nif;

    private int telefon;

    @Email
    @NotBlank
    @Column(unique = true, nullable = false)
    private String email;

    private String observacions;

}