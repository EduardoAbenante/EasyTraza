package cat.copernic.backendeasytraza.business;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.Random;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import cat.copernic.backendeasytraza.entities.PasswordResetToken;
import cat.copernic.backendeasytraza.entities.Usuari;
import cat.copernic.backendeasytraza.exceptions.usuari.UsuariNoTrobatException;
import cat.copernic.backendeasytraza.exceptions.password.PasswordUpdateException;
import cat.copernic.backendeasytraza.repository.PasswordResetTokenRepository;
import cat.copernic.backendeasytraza.repository.UsuariRepository;

/**
 * Servei encarregat de gestionar el procés de recuperació de contrasenya.
 * Inclou:
 * <ul>
 * <li>Generació de codis de verificació</li>
 * <li>Validació de tokens</li>
 * <li>Actualització segura de contrasenyes</li>
 * </ul>
 */
@Service
public class PasswordService {

    private static final Logger logger = LoggerFactory.getLogger(PasswordService.class);

    private final UsuariRepository usuariRepository;
    private final PasswordResetTokenRepository tokenRepository;
    private final PasswordEncoder passwordEncoder;

    public PasswordService(UsuariRepository usuariRepository,
            PasswordResetTokenRepository tokenRepository,
            PasswordEncoder passwordEncoder) {
        this.usuariRepository = usuariRepository;
        this.tokenRepository = tokenRepository;
        this.passwordEncoder = passwordEncoder;
    }

    /**
     * Cerca un usuari pel seu email.
     *
     * @param email Email de l'usuari
     * @return Optional amb l'usuari si existeix
     */
    public Optional<Usuari> findUserByEmail(String email) {
        logger.info("Cercant usuari amb email {}", email);
        return usuariRepository.findByEmail(email);
    }

    /**
     * Genera un token de recuperació de contrasenya i el desa amb caducitat.
     *
     * @param email Email de l'usuari
     * @return Token generat
     */
    public String createResetToken(String email) {

        logger.info("Generant token de recuperació per {}", email);

        String token = generarTokenAleatori();

        tokenRepository.deleteByEmail(email);

        PasswordResetToken resetToken = new PasswordResetToken(
                email,
                token,
                LocalDateTime.now().plusMinutes(10));

        tokenRepository.save(resetToken);
        return token;
    }

    /**
     * Valida si un token és correcte i no ha caducat.
     *
     * @param email Email associat al token
     * @param token Token introduït per l'usuari
     * @return true si és vàlid, false en cas contrari
     */
    public boolean validateToken(String email, String token) {

        logger.info("Validant token per {}", email);

        return tokenRepository.findByEmail(email)
                .filter(t -> t.getToken().equals(token))
                .filter(t -> t.getExpiration().isAfter(LocalDateTime.now()))
                .isPresent();
    }

    /**
     * Actualitza la contrasenya d'un usuari i elimina el token utilitzat.
     *
     * @param email       Email de l'usuari
     * @param newPassword Nova contrasenya
     */
    public void updatePassword(String email, String newPassword) {

        logger.info("Actualitzant contrasenya per {}", email);

        Usuari user = usuariRepository.findByEmail(email)
                .orElseThrow(() -> new UsuariNoTrobatException("Usuari amb email " + email + " no trobat"));

        try {
            user.setPassword(passwordEncoder.encode(newPassword));
            usuariRepository.save(user);
            tokenRepository.deleteByEmail(email);

        } catch (Exception e) {
            throw new PasswordUpdateException("No s'ha pogut actualitzar la contrasenya", e);
        }
    }

    /**
     * Genera un token numèric de 6 dígits.
     *
     * @return Token aleatori
     */
    private String generarTokenAleatori() {
        return String.format("%06d", new Random().nextInt(999999));
    }
}
