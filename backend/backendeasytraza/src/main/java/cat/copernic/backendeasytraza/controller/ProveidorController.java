package cat.copernic.backendeasytraza.controller;

import cat.copernic.backendeasytraza.business.ProveidorService;
import cat.copernic.backendeasytraza.dto.ProveidorCreateDTO;
import cat.copernic.backendeasytraza.dto.ProveidorDTO;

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
 * proveïdors.
 * Inclou llistat, creació, actualització i eliminació.
 */
@Controller
@RequestMapping("/proveidors")
public class ProveidorController {

    private static final Logger logger = LoggerFactory.getLogger(ProveidorController.class);

    @Autowired
    private ProveidorService proveidorService;

    /**
     * Llista tots els proveïdors disponibles.
     *
     * @param model Model per passar dades a la vista
     * @return Vista "proveidors"
     */
    @GetMapping
    public String llistarProveidors(
            @RequestParam(required = false) String nomProveidor,
            @RequestParam(required = false) String cif,
            @RequestParam(required = false) String adreca,
            Model model) {

        logger.info("Filtrant proveidors -> nomProveidor={}, cif={}, adreca={}", nomProveidor, cif, adreca);

        try {
            List<ProveidorDTO> proveidors = proveidorService.getAllProveidors(nomProveidor, cif, adreca);
            model.addAttribute("proveidors", proveidors);

        } catch (Exception e) {
            logger.error("Error llistant proveidors", e);
            model.addAttribute("errorMessage", "error.proveidor.llistar");
        }

        model.addAttribute("nomProveidor", nomProveidor);
        model.addAttribute("cif", cif);
        model.addAttribute("adreca", adreca);

        return "proveidors";
    }

    /**
     * Crea un nou proveïdor.
     *
     * @param nomProveidor Nom del proveïdor
     * @param cif          CIF del proveïdor
     * @param adreca       Adreça del proveïdor
     * @param anotacions   Anotacions opcionals
     * @param model        Model per passar dades a la vista
     * @return Redirecció o vista amb error
     */
    @PostMapping("/create")
    public String crearProveidor(
            @RequestParam String nomProveidor,
            @RequestParam String cif,
            @RequestParam String adreca,
            @RequestParam(required = false) String anotacions,
            Model model) {

        ProveidorCreateDTO dto = new ProveidorCreateDTO(
                nomProveidor,
                cif,
                adreca,
                anotacions);

        try {
            proveidorService.addProveidor(dto);
            return "redirect:/proveidors";

        } catch (Exception e) {
            logger.error("Error creant proveidor {}", nomProveidor, e);
            prepararDatosFormulario(model, nomProveidor, cif, adreca, anotacions);
            return prepararDatosError(model, e.getMessage());
        }
    }

    /**
     * Actualitza un proveïdor existent.
     *
     * @param id           ID del proveïdor
     * @param nomProveidor Nom del proveïdor
     * @param adreca       Adreça del proveïdor
     * @param anotacions   Anotacions opcionals
     * @param model        Model per passar dades a la vista
     * @return Redirecció o vista amb error
     */
    @PostMapping("/update")
    public String updateProveidor(
            @RequestParam Long id,
            @RequestParam String nomProveidor,
            @RequestParam String adreca,
            @RequestParam String anotacions,
            Model model) {

        ProveidorCreateDTO dto = new ProveidorCreateDTO(
                nomProveidor,
                null,
                adreca,
                anotacions);

        try {
            proveidorService.updateProveidor(id, dto);
            return "redirect:/proveidors";

        } catch (Exception e) {
            logger.error("Error actualitzant proveidor ID {}", id, e);
            prepararDatosFormulario(model, nomProveidor, null, adreca, anotacions);
            return prepararDatosError(model, e.getMessage());
        }
    }

    /**
     * Elimina un proveïdor pel seu ID.
     *
     * @param id    ID del proveïdor
     * @param model Model per passar dades a la vista
     * @return Redirecció o vista amb error
     */
    @GetMapping("/delete/{id}")
    public String deleteProveidor(@PathVariable Long id, Model model) {

        try {
            logger.info("Eliminant proveidor amb ID {}", id);
            proveidorService.deleteProveidor(id);
            return "redirect:/proveidors";

        } catch (DataIntegrityViolationException e) {
            logger.error("No es pot eliminar el proveïdor {} perquè està en ús", id, e);
            return prepararDatosError(model, "error.proveidor.en.us");
        } catch (Exception e) {
            logger.error("Error eliminant proveidor amb ID {}", id, e);
            return prepararDatosError(model, "error.proveidor.eliminar");
        }
    }

    /**
     * Carrega al model les dades del formulari per reobrir el modal.
     */
    private void prepararDatosFormulario(Model model,
            String nomProveidor,
            String cif,
            String adreca,
            String anotacions) {

        model.addAttribute("nomProveidor", nomProveidor);
        model.addAttribute("cif", cif);
        model.addAttribute("adreca", adreca);
        model.addAttribute("anotacions", anotacions);
        model.addAttribute("openModal", true);
    }

    /**
     * Carrega un missatge d'error i el llistat de proveïdors.
     *
     * @param model        Model per passar dades
     * @param errorMessage Missatge d'error
     * @return Vista "proveidors"
     */
    private String prepararDatosError(Model model, String errorMessage) {
        model.addAttribute("errorMessage", errorMessage);
        model.addAttribute("proveidors", proveidorService.getAllProveidors());
        return "proveidors";
    }
}
