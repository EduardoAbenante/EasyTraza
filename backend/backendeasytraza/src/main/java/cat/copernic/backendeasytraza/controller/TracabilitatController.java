package cat.copernic.backendeasytraza.controller;

import cat.copernic.backendeasytraza.business.TracabilitatService;
import cat.copernic.backendeasytraza.dto.TrazaDTO;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

/**
 * Controlador encarregat de gestionar la visualització de la traçabilitat
 * associada a un lot concret. Aquest controlador només proporciona operacions
 * de lectura.
 */
@Controller
@RequestMapping("/tracabilitat")
public class TracabilitatController {

    private static final Logger logger = LoggerFactory.getLogger(TracabilitatController.class);

    @Autowired
    private TracabilitatService tracabilitatService;

    /**
     * Obté la traçabilitat completa d'un lot i retorna el fragment HTML que
     * s'injectarà dins del modal corresponent.
     *
     * @param idLot ID del lot del qual es vol consultar la traçabilitat
     * @param model Model utilitzat per passar dades a la vista
     * @return Fragment Thymeleaf "modalTrazabilitatContent" amb les dades o un
     *         error
     */
    @GetMapping("/lot/{idLot}")
    public String getTrazabilitatPerLot(@PathVariable Long idLot, Model model) {

        try {
            logger.info("Obtenint traçabilitat del lot {}", idLot);

            List<TrazaDTO> traza = tracabilitatService.getTrazabilidadByLot(idLot);

            model.addAttribute("traza", traza);
            model.addAttribute("idLot", idLot);

        } catch (Exception e) {
            logger.error("Error obtenint traçabilitat del lot {}", idLot, e);
            model.addAttribute("errorMessage", "error.tracabilitat.obtenir");
        }

        return "fragments/modal-tracabilitat :: modalTrazabilitatContent";
    }
}
