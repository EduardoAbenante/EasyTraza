package cat.copernic.backendeasytraza.controller;

import cat.copernic.backendeasytraza.business.MateriaPrimeraService;
import cat.copernic.backendeasytraza.dto.MateriaPrimeraCreateDTO;
import cat.copernic.backendeasytraza.dto.MateriaPrimeraDTO;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

/**
 * Controlador encarregat de gestionar les operacions CRUD relacionades amb les
 * matèries primeres.
 */
@Controller
@RequestMapping("/materies")
public class MateriaPrimeraController {

    private static final Logger logger = LoggerFactory.getLogger(MateriaPrimeraController.class);

    @Autowired
    private MateriaPrimeraService materiaService;

    /**
     * Llista totes les matèries primeres disponibles.
     *
     * @param model Model per passar dades a la vista
     * @return Vista "materies"
     */
    @GetMapping
    public String llistarMateries(
            @RequestParam(required = false) String id,
            @RequestParam(required = false) String nomMateria,
            Model model) {

        logger.info("Filtrant matèries primeres -> id={}, nomMateria={}", id, nomMateria);

        try {
            List<MateriaPrimeraDTO> materies = materiaService.getAllMateries(id, nomMateria);
            model.addAttribute("materies", materies);

        } catch (Exception e) {
            logger.error("Error llistant matèries primeres", e);
            model.addAttribute("errorMessage", "error.materia.llistar");
        }

        model.addAttribute("id", id);
        model.addAttribute("nomMateria", nomMateria);

        return "materies";
    }

    /**
     * Crea una nova matèria primera.
     *
     * @param nomMateria Nom de la matèria primera
     * @param model      Model per passar dades a la vista
     * @return Redirecció o vista amb error
     */
    @PostMapping("/create")
    public String crearMateria(
            @RequestParam String nomMateria,
            Model model) {

        MateriaPrimeraCreateDTO dto = new MateriaPrimeraCreateDTO(nomMateria.trim());

        try {
            logger.info("Creant matèria primera {}", nomMateria);
            materiaService.addMateria(dto);
            return "redirect:/materies";

        } catch (Exception e) {
            logger.error("Error creant matèria primera {}", nomMateria, e);
            prepararDatosFormulario(model, nomMateria);
            return prepararDatosError(model, e.getMessage());
        }
    }

    /**
     * Actualitza una matèria primera existent.
     *
     * @param id         ID de la matèria primera
     * @param nomMateria Nou nom de la matèria primera
     * @param model      Model per passar dades a la vista
     * @return Redirecció o vista amb error
     */
    @PostMapping("/update")
    public String updateMateria(
            @RequestParam Long id,
            @RequestParam String nomMateria,
            Model model) {

        MateriaPrimeraCreateDTO dto = new MateriaPrimeraCreateDTO(nomMateria.trim());

        try {
            logger.info("Actualitzant matèria primera {}", nomMateria);
            materiaService.updateMateria(id, dto);
            return "redirect:/materies";

        } catch (Exception e) {
            logger.error("Error actualitzant matèria primera ID {}", id, e);
            prepararDatosFormulario(model, nomMateria);
            return prepararDatosError(model, e.getMessage());
        }
    }

    /**
     * Elimina una matèria primera pel seu ID.
     *
     * @param id    ID de la matèria primera
     * @param model Model per passar dades a la vista
     * @return Redirecció o vista amb error
     */
    @GetMapping("/delete/{id}")
    public String deleteMateria(@PathVariable Long id, Model model) {

        try {
            materiaService.deleteMateria(id);
            return "redirect:/materies";

        } catch (DataIntegrityViolationException e) {
            logger.error("No es pot eliminar la matèria primera {} perquè està en ús", id, e);
            return prepararDatosError(model, "error.materia.en.us");
        } catch (Exception e) {
            logger.error("Error eliminant matèria primera {}", id, e);
            return prepararDatosError(model, "error.materia.eliminar");
        }
    }

    /**
     * Carrega al model les dades del formulari per reobrir el modal.
     *
     * @param model      Model per passar dades
     * @param nomMateria Nom de la matèria primera
     */
    private void prepararDatosFormulario(Model model, String nomMateria) {
        model.addAttribute("nomMateria", nomMateria);
        model.addAttribute("openModal", true);
    }

    /**
     * Carrega un missatge d'error i el llistat de matèries primeres.
     *
     * @param model        Model per passar dades
     * @param errorMessage Missatge d'error
     * @return Vista "materies"
     */
    private String prepararDatosError(Model model, String errorMessage) {
        model.addAttribute("errorMessage", errorMessage);
        model.addAttribute("materies", materiaService.getAllMateries());
        return "materies";
    }
}
