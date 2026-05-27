package cat.copernic.backendeasytraza.controller;

import cat.copernic.backendeasytraza.business.GraficService;
import cat.copernic.backendeasytraza.dto.GraficMensualDTO;
import cat.copernic.backendeasytraza.dto.ProducteDTO;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

/**
 * Controlador encarregat de gestionar els informes mensuals de productes.
 * Permet:
 * - Visualitzar un gràfic mensual a la vista Thymeleaf
 * - Obtenir dades mensuals via API REST
 */

@Controller
@RequestMapping("/informes")
public class InformeController {

    private static final Logger logger = LoggerFactory.getLogger(InformeController.class);

    @Autowired
    private GraficService graficService;

    /**
     * Mostra el gràfic mensual de productes a la vista.
     *
     * @param mes        Mes seleccionat (format yyyy-MM). Si és null, s'utilitza el
     *                   mes actual.
     * @param producteId ID del producte seleccionat (opcional)
     * @param model      Model per passar dades a la vista
     * @return Vista "informe"
     */
    @GetMapping
    public String mostrarGraficMensual(
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM") YearMonth mes,
            @RequestParam(required = false) Long producteId,
            Model model) {

        try {
            logger.info("Carregant gràfic mensual -> mes={}, producteId={}", mes, producteId);

            if (mes == null) {
                mes = YearMonth.now();
            }

            GraficMensualDTO dades = graficService.getDadesMensuals(mes, producteId);
            List<ProducteDTO> productes = graficService.getProductesDisponibles();

            List<YearMonth> mesos = new ArrayList<>();
            YearMonth actual = YearMonth.now();
            for (int i = 0; i < 12; i++) {
                mesos.add(actual.minusMonths(i));
            }

            model.addAttribute("mesos", mesos);
            model.addAttribute("mes", mes);
            model.addAttribute("producteId", producteId);
            model.addAttribute("productes", productes);
            model.addAttribute("dadesGrafic", dades);

            return "informe";

        } catch (Exception e) {
            logger.error("Error carregant gràfic mensual", e);
            model.addAttribute("errorMessage", "error.grafic.carrega");
            return "informe";
        }
    }

    /**
     * Endpoint REST per obtenir les dades mensuals d'un producte.
     *
     * @param mes        Mes seleccionat (format yyyy-MM)
     * @param producteId ID del producte (opcional)
     * @return Dades mensuals o error 500
     */
    @GetMapping("/mensual")
    public ResponseEntity<GraficMensualDTO> getGraficMensual(
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM") YearMonth mes,
            @RequestParam(required = false) Long producteId) {

        try {
            logger.info("Sol·licitud de dades mensuals -> mes={}, producteId={}", mes, producteId);
            GraficMensualDTO dades = graficService.getDadesMensuals(mes, producteId);
            return ResponseEntity.ok(dades);

        } catch (Exception e) {
            logger.error("Error obtenint dades mensuals", e);
            return ResponseEntity.internalServerError().build();
        }
    }
}
