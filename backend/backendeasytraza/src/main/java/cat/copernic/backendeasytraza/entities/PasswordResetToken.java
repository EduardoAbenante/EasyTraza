package cat.copernic.backendeasytraza.entities;

import java.time.LocalDateTime;


import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
@Table(name = "password_reset_tokens")
public class PasswordResetToken {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String email;

    private String token;

    private LocalDateTime expiration;

    // Constructors
    public PasswordResetToken() {}

    public PasswordResetToken(String email, String token, LocalDateTime expiration) {
        this.email = email;
        this.token = token;
        this.expiration = expiration;
    }

}
