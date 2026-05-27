package cat.copernic.backendeasytraza.controller;

import cat.copernic.backendeasytraza.business.LotProveidorService;
import cat.copernic.backendeasytraza.dto.LotObrirPreviewDTO;
import cat.copernic.backendeasytraza.dto.LotProveidorDTO;
import jakarta.servlet.http.HttpServletRequest;
import java.time.LocalDate;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Controlador encarregat de gestionar les operacions relacionades amb els lots
 * de proveïdor:
 * - Llistat i filtratge
 * - Previsualització d'obertura
 * - Obertura i tancament de lots
 *
 * Manté un estàndard uniforme amb la resta del projecte:
 * - Logs idiomàtics
 * - Helpers privats quan aporten valor
 * - Maneig d'errors consistent
 */
@Controller
@RequestMapping("/lots")
public class LotProveidorController {

    private static final Logger logger = LoggerFactory.getLogger(LotProveidorController.class);

    @Autowired
    private LotProveidorService lotProveidorService;

    /**
     * Llista i filtra els lots segons els paràmetres proporcionats.
     *
     * @param idLot     Identificador del lot
     * @param estat     Estat del lot
     * @param materia   Nom de la matèria primera
     * @param dataInici Data inicial del filtre
     * @param dataFi    Data final del filtre
     * @param model     Model per passar dades a la vista
     * @return Vista "lots"
     */
    @GetMapping
    public String llistarLots(
            @RequestParam(required = false) String idLot,
            @RequestParam(required = false) String estat,
            @RequestParam(required = false) String materia,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataInici,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataFi,
            Model model) {

        logger.info("Filtrant lots -> idLot={}, estat={}, materia={}, dataInici={}, dataFi={}",
                idLot, estat, materia, dataInici, dataFi);

        List<LotProveidorDTO> lots = lotProveidorService.filtrarLots(idLot, estat, materia, dataInici, dataFi);

        model.addAttribute("lots", lots);
        model.addAttribute("idLot", idLot);
        model.addAttribute("estat", estat);
        model.addAttribute("materia", materia);
        model.addAttribute("dataInici", dataInici);
        model.addAttribute("dataFi", dataFi);

        return "lots";
    }

    /**
     * Retorna una previsualització de l'obertura d'un lot.
     *
     * @param id ID del lot
     * @return Resposta HTTP amb la previsualització o error
     */
    @GetMapping("/preview-obre/{id}")
    public ResponseEntity<LotObrirPreviewDTO> previewObrirLot(@PathVariable Long id) {

        logger.info("Sol·licitud previewObrirLot -> id: {}", id);

        try {
            LotObrirPreviewDTO preview = lotProveidorService.preObrirLot(id);

            logger.info("Preview generada correctament (hiHaLotAnterior={})", preview.isHiHaLotAnterior());

            return ResponseEntity.ok(preview);

        } catch (Exception e) {
            logger.error("Error en previewObrirLot per al lot {}", id, e);
            return ResponseEntity.status(500).build();
        }
    }

    /**
     * Confirma l'obertura d'un lot.
     *
     * @param id       ID del lot
     * @param request  Petició HTTP
     * @param redirect Atributs flash per mostrar missatges
     * @return Redirecció a /lots
     */
    @PostMapping("/obrir/{id}")
    public String obrirLot(
            @PathVariable Long id,
            HttpServletRequest request,
            RedirectAttributes redirect) {

        try {
            lotProveidorService.confirmarObrirLot(id, request);
            redirect.addFlashAttribute("successMessage", "success.lot.obert");

        } catch (Exception e) {
            logger.error("Error obrint lot {}", id, e);
            redirect.addFlashAttribute("errorMessage", e.getMessage());
        }

        return "redirect:/lots";
    }

    /**
     * Tanca un lot.
     *
     * @param id       ID del lot
     * @param request  Petició HTTP
     * @param redirect Atributs flash per mostrar missatges
     * @return Redirecció a /lots
     */
    @PostMapping("/tancar/{id}")
    public String tancarLot(
            @PathVariable Long id,
            HttpServletRequest request,
            RedirectAttributes redirect) {

        try {
            lotProveidorService.tancarLot(id, request);
            redirect.addFlashAttribute("successMessage", "success.lot.tancat");
        } catch (Exception e) {
            logger.error("Error tancant lot {}", id, e);
            redirect.addFlashAttribute("errorMessage", e.getMessage());
        }

        return "redirect:/lots";
    }
}
