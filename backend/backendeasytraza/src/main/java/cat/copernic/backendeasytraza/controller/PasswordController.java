package cat.copernic.backendeasytraza.controller;

import java.util.Optional;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import cat.copernic.backendeasytraza.business.EmailService;
import cat.copernic.backendeasytraza.business.PasswordService;
import cat.copernic.backendeasytraza.entities.Usuari;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Controlador encarregat de gestionar el procés de recuperació de contrasenya.
 * Inclou:
 * - Sol·licitud de correu electrònic
 * - Enviament de codi temporal
 * - Verificació del codi
 * - Establiment d'una nova contrasenya
 */
@Controller
@RequestMapping("/password")
public class PasswordController {

    private static final Logger logger = LoggerFactory.getLogger(PasswordController.class);

    private final PasswordService passwordService;
    private final EmailService emailService;

    public PasswordController(PasswordService passwordService,
            EmailService emailService) {
        this.passwordService = passwordService;
        this.emailService = emailService;
    }

    /**
     * Mostra el formulari inicial on l'usuari introdueix el seu correu
     * per iniciar el procés de recuperació.
     *
     * @return Vista "oblidar-contrasenya"
     */
    @GetMapping("/oblidat-contrasenya")
    public String mostrarFormulariEmail() {
        return "oblidar-contrasenya";
    }

    /**
     * Processa el correu introduït per l'usuari i, si existeix,
     * genera un codi temporal i l'envia per correu electrònic.
     *
     * @param email Correu introduït per l'usuari
     * @param model Model per passar dades a la vista
     * @return Vista de verificació o vista amb error
     */
    @PostMapping("/solicitar-contrasenya")
    public String processarEmail(@RequestParam String email, Model model) {

        Optional<Usuari> user = passwordService.findUserByEmail(email);

        if (user.isEmpty()) {
            model.addAttribute("error", "error.password.email.no.registrat");
            return "oblidar-contrasenya";
        }

        logger.info("Generant codi de recuperació per a {}", email);

        String token = passwordService.createResetToken(email);
        emailService.sendResetCode(email, token);

        model.addAttribute("email", email);
        return "verificar-codi";
    }

    /**
     * Verifica el codi temporal enviat al correu de l'usuari.
     *
     * @param email Correu de l'usuari
     * @param codi  Codi temporal introduït
     * @param model Model per passar dades a la vista
     * @return Vista per establir nova contrasenya o vista amb error
     */
    @PostMapping("/verificar")
    public String verificarCodi(@RequestParam String email,
            @RequestParam String codi,
            Model model) {

        if (!passwordService.validateToken(email, codi)) {
            logger.warn("Codi incorrecte o caducat per a {}", email);
            model.addAttribute("email", email);
            model.addAttribute("error", "error.password.codi.incorrecte");
            return "verificar-codi";
        }

        model.addAttribute("email", email);
        return "nova-contrasenya";
    }

    /**
     * Estableix una nova contrasenya per a l'usuari.
     *
     * @param email    Correu de l'usuari
     * @param password Nova contrasenya
     * @return Redirecció al login amb missatge d'èxit
     */
    @PostMapping("/novaContrasenya")
    public String establirNovaContrasenya(@RequestParam String email,
            @RequestParam String password) {

        logger.info("Actualitzant contrasenya per a {}", email);
        passwordService.updatePassword(email, password);

        return "redirect:/login?resetSuccess";
    }
}
