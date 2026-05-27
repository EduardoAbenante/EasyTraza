package cat.copernic.backendeasytraza.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Controlador encarregat de mostrar la pàgina de login.
 * No gestiona autenticació directament, ja que aquesta és gestionada
 * per Spring Security. Només serveix la vista del formulari.
 */
@Controller
public class LoginController {

    private static final Logger logger = LoggerFactory.getLogger(LoginController.class);

    /**
     * Mostra la pàgina de login.
     *
     * @param model Model utilitzat per passar dades a la vista
     * @return Vista "login"
     */
    @GetMapping("/login")
    public String mostrarLogin(Model model) {

        logger.info("Mostrant pàgina de login");

        return "login";
    }
}
