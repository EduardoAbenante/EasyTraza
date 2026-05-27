package cat.copernic.backendeasytraza.controller;

import cat.copernic.backendeasytraza.business.ProducteService;
import cat.copernic.backendeasytraza.dto.ProducteCreateDTO;
import cat.copernic.backendeasytraza.dto.ProducteDTO;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

/**
 * Controlador encarregat de gestionar les operacions CRUD relacionades amb els
 * productes.
 */
@Controller
@RequestMapping("/productes")
public class ProducteController {

    private static final Logger logger = LoggerFactory.getLogger(ProducteController.class);

    @Autowired
    private ProducteService producteService;

    /**
     * Llista tots els productes disponibles.
     *
     * @param model Model per passar dades a la vista
     * @return Vista "productes"
     */
    @GetMapping
    public String llistarProductes(
            @RequestParam(required = false) String id,
            @RequestParam(required = false) String nomProducte,
            @RequestParam(required = false) String descripcio,
            Model model) {

        logger.info("Filtrant productes -> id={}, nomProducte={}, descripcio={}", id, nomProducte, descripcio);

        try {
            List<ProducteDTO> productes = producteService.getAllProductes(id, nomProducte, descripcio);
            model.addAttribute("productes", productes);

        } catch (Exception e) {
            logger.error("Error llistant productes", e);
            model.addAttribute("errorMessage", "error.producte.llistar");
        }

        model.addAttribute("id", id);
        model.addAttribute("nomProducte", nomProducte);
        model.addAttribute("descripcio", descripcio);

        return "productes";
    }

    /**
     * Crea un nou producte.
     *
     * @param nomProducte Nom del producte
     * @param descripcio  Descripció opcional del producte
     * @param model       Model per passar dades a la vista
     * @return Redirecció o vista amb error
     */
    @PostMapping("/create")
    public String crearProducte(
            @RequestParam String nomProducte,
            @RequestParam(required = false) String descripcio,
            Model model) {

        ProducteCreateDTO dto = new ProducteCreateDTO(nomProducte, descripcio);

        try {
            producteService.addProducte(dto);
            return "redirect:/productes";

        } catch (Exception e) {
            logger.error("Error creant producte {}", nomProducte, e);
            prepararDatosFormulario(model, nomProducte, descripcio);
            return prepararDatosError(model, e.getMessage());
        }
    }

    /**
     * Actualitza un producte existent.
     *
     * @param id          ID del producte
     * @param nomProducte Nom del producte
     * @param descripcio  Descripció opcional
     * @param model       Model per passar dades a la vista
     * @return Redirecció o vista amb error
     */
    @PostMapping("/update")
    public String updateProducte(
            @RequestParam Long id,
            @RequestParam String nomProducte,
            @RequestParam(required = false) String descripcio,
            Model model) {

        ProducteCreateDTO dto = new ProducteCreateDTO(nomProducte, descripcio);

        try {
            producteService.updateProducte(id, dto);
            return "redirect:/productes";

        } catch (Exception e) {
            logger.error("Error actualitzant producte ID {}", id, e);
            prepararDatosFormulario(model, nomProducte, descripcio);
            return prepararDatosError(model, e.getMessage());
        }
    }

    /**
     * Elimina un producte pel seu ID.
     *
     * @param id    ID del producte
     * @param model Model per passar dades a la vista
     * @return Redirecció o vista amb error
     */
    @GetMapping("/delete/{id}")
    public String deleteProducte(@PathVariable Long id, Model model) {

        try {
            logger.info("Eliminant producte amb ID {}", id);
            producteService.deleteProducte(id);
            return "redirect:/productes";

        } catch (DataIntegrityViolationException e) {
            logger.error("No es pot eliminar el producte {} perquè està en ús", id, e);
            return prepararDatosError(model, "error.producte.en.us");
        } catch (Exception e) {
            logger.error("Error eliminant producte amb ID {}", id, e);
            return prepararDatosError(model, "error.producte.eliminar");
        }
    }

    /**
     * Carrega al model les dades del formulari per reobrir el modal.
     *
     * @param model       Model per passar dades
     * @param nomProducte Nom del producte
     * @param descripcio  Descripció del producte
     */
    private void prepararDatosFormulario(Model model,
            String nomProducte,
            String descripcio) {

        model.addAttribute("nomProducte", nomProducte);
        model.addAttribute("descripcio", descripcio);
        model.addAttribute("openModal", true);
    }

    /**
     * Carrega un missatge d'error i el llistat de productes.
     *
     * @param model        Model per passar dades
     * @param errorMessage Missatge d'error
     * @return Vista "productes"
     */
    private String prepararDatosError(Model model, String errorMessage) {
        model.addAttribute("errorMessage", errorMessage);
        model.addAttribute("productes", producteService.getAllProductes());
        return "productes";
    }
}
