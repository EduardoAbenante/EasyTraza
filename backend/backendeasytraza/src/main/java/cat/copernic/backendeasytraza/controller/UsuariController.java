package cat.copernic.backendeasytraza.controller;

import cat.copernic.backendeasytraza.business.UsuariService;
import cat.copernic.backendeasytraza.dto.UsuariCreateDTO;
import cat.copernic.backendeasytraza.dto.UsuariDTO;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

/**
 * Controlador responsable de gestionar les operacions CRUD relacionades amb els
 * usuaris.
 */
@Controller
@RequestMapping("/usuaris")
public class UsuariController {

    private static final Logger logger = LoggerFactory.getLogger(UsuariController.class);

    @Autowired
    private UsuariService usuariService;

    /**
     * Llista tots els usuaris disponibles.
     *
     * @param model Model per passar dades a la vista
     * @return Vista "usuaris"
     */
    @GetMapping
    public String listarUsuaris(
            @RequestParam(required = false) String idUsuari,
            @RequestParam(required = false) String nomUsuari,
            @RequestParam(required = false) String email,
            @RequestParam(required = false) String tipus,
            Model model) {

        logger.info("Filtrant usuaris -> idUsuari={}, nomUsuari={}, email={}, tipus={}",
                idUsuari, nomUsuari, email, tipus);

        try {
            List<UsuariDTO> usuaris = usuariService.getAllUsuaris(idUsuari, nomUsuari, email, tipus);
            model.addAttribute("usuaris", usuaris);

        } catch (Exception e) {
            logger.error("Error llistant usuaris", e);
            model.addAttribute("errorMessage", "error.usuari.llistar");
        }

        model.addAttribute("idUsuari", idUsuari);
        model.addAttribute("nomUsuari", nomUsuari);
        model.addAttribute("email", email);
        model.addAttribute("tipus", tipus);

        return "usuaris";
    }

    /**
     * Crea un nou usuari.
     *
     * @param nomUsuari Nom de l'usuari
     * @param esAdmin   Indica si l'usuari és administrador
     * @param email     Correu electrònic de l'usuari
     * @param password  Contrasenya de l'usuari
     * @param model     Model per passar dades a la vista
     * @return Redirecció o vista amb error
     */
    @PostMapping("/create")
    public String crearUsuari(
            @RequestParam String nomUsuari,
            @RequestParam(defaultValue = "false") Boolean esAdmin,
            @RequestParam(required = false) String email,
            @RequestParam(required = false) String password,
            Model model) {

        UsuariCreateDTO dto = new UsuariCreateDTO(nomUsuari, esAdmin, email, password);

        try {
            usuariService.addUsuari(dto);
            return "redirect:/usuaris";

        } catch (Exception e) {
            logger.warn("Error creant usuari {}", nomUsuari, e);
            prepararDatos(model, nomUsuari, esAdmin, email, password);
            return prepararDatosError(model, e.getMessage());
        }
    }

    /**
     * Actualitza un usuari existent.
     *
     * @param id        ID de l'usuari
     * @param nomUsuari Nom de l'usuari
     * @param esAdmin   Indica si l'usuari és administrador
     * @param email     Correu electrònic
     * @param password  Contrasenya (opcional)
     * @param model     Model per passar dades a la vista
     * @return Redirecció o vista amb error
     */
    @PostMapping("/update")
    public String updateUsuari(
            @RequestParam Long id,
            @RequestParam String nomUsuari,
            @RequestParam(defaultValue = "false") Boolean esAdmin,
            @RequestParam(required = false) String email,
            @RequestParam(required = false) String password,
            Model model) {

        UsuariCreateDTO dto = new UsuariCreateDTO(nomUsuari, esAdmin, email, password);

        try {
            usuariService.updateUsuari(id, dto);
            return "redirect:/usuaris";

        } catch (Exception e) {
            logger.warn("Error actualitzant usuari ID {}", id, e);
            prepararDatos(model, nomUsuari, esAdmin, email, null);
            return prepararDatosError(model, e.getMessage());
        }
    }

    /**
     * Elimina un usuari pel seu ID.
     *
     * @param id    ID de l'usuari
     * @param model Model per passar dades a la vista
     * @return Redirecció o vista amb error
     */
    @GetMapping("/delete/{id}")
    public String deleteUsuari(@PathVariable Long id, Model model) {
        try {
            logger.info("Eliminant usuari amb ID {}", id);
            usuariService.deleteUsuari(id);
            return "redirect:/usuaris";

        } catch (DataIntegrityViolationException e) {
            logger.error("No es pot eliminar l'usuari {} perquè està en ús", id, e);
            return prepararDatosError(model, "error.usuari.en.us");
        } catch (Exception e) {
            logger.error("Error eliminant usuari {}", id, e);
            return prepararDatosError(model, "error.usuari.eliminar");
        }

    }

    /**
     * Carrega al model les dades del formulari per reobrir el modal.
     *
     * @param model     Model per passar dades
     * @param nomUsuari Nom de l'usuari
     * @param esAdmin   Rol d'administrador
     * @param email     Correu electrònic
     * @param password  Contrasenya
     */
    private void prepararDatos(Model model,
            String nomUsuari, Boolean esAdmin,
            String email, String password) {

        model.addAttribute("nomUsuari", nomUsuari);
        model.addAttribute("esAdmin", esAdmin);
        model.addAttribute("email", email);
        model.addAttribute("password", password);
        model.addAttribute("openModal", true);
    }

    /**
     * Carrega un missatge d'error i el llistat d'usuaris.
     *
     * @param model        Model per passar dades
     * @param errorMessage Missatge d'error
     * @return Vista "usuaris"
     */
    private String prepararDatosError(Model model, String errorMessage) {
        model.addAttribute("errorMessage", errorMessage);
        model.addAttribute("usuaris", usuariService.getAllUsuaris());
        return "usuaris";
    }
}
