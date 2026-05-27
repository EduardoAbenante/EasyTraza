package cat.copernic.backendeasytraza.controller;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import cat.copernic.backendeasytraza.business.*;
import cat.copernic.backendeasytraza.dto.*;
import jakarta.servlet.http.HttpServletRequest;
import tools.jackson.databind.ObjectMapper;

/**
 * Controlador encarregat de gestionar els albarans de proveïdor.
 * Permet:
 * - Llistar albarans
 * - Crear i actualitzar albarans amb múltiples línies
 * - Eliminar albarans
 * - Obrir i tancar lots associats
 */
@Controller
@RequestMapping("/albarans-proveidor")
public class AlbaraProveidorController {

    @Autowired
    private AlbaraProveidorService albaraService;

    @Autowired
    private LotProveidorService lotService;

    @Autowired
    private ProveidorService proveidorService;

    @Autowired
    private MateriaPrimeraService materiaService;

    @Autowired
    private ObjectMapper objectMapper;

    /**
     * Llista tots els albarans de proveïdor.
     *
     * @param model Model per passar dades a la vista
     * @return Vista "albarans-proveidor"
     */
    @GetMapping
    public String list(Model model,
                       @RequestParam(required = false) String id,
                       @RequestParam(required = false) String proveidor,
                       @RequestParam(required = false) String materia,
                       @RequestParam(required = false) String dataInici,
                       @RequestParam(required = false) String dataFi) {

        java.time.LocalDate di = (dataInici == null || dataInici.isBlank()) ? null : java.time.LocalDate.parse(dataInici);
        java.time.LocalDate df = (dataFi == null || dataFi.isBlank()) ? null : java.time.LocalDate.parse(dataFi);

        List<AlbaraProveidorDTO> albarans = albaraService.getAll(id, proveidor, materia, di, df);

        model.addAttribute("albarans", albarans);
        model.addAttribute("liniesJsonMap", buildLiniesJsonMap(albarans));
        model.addAttribute("proveidors", proveidorService.getAllProveidors());
        model.addAttribute("materies", materiaService.getAllMateries());

        // Preserve filter values for the view
        model.addAttribute("id", id);
        model.addAttribute("proveidorFilter", proveidor);
        model.addAttribute("materia", materia);
        model.addAttribute("dataInici", dataInici);
        model.addAttribute("dataFi", dataFi);

        return "albarans-proveidor";
    }

    /**
     * Crea un nou albarà de proveïdor amb múltiples línies.
     */
    @PostMapping("/create")
    public String create(
            @RequestParam Long proveidorId,
            @RequestParam(required = false) String dataRecepcio,
            @RequestParam List<String> idLot,
            @RequestParam List<Long> materiaPrimeraId,
            @RequestParam List<Double> quantitat,
            @RequestParam List<String> unitat,
            @RequestParam(required = false) List<String> dataCaducitat,
            HttpServletRequest request,
            Model model) {

        try {
            AlbaraProveidorCreateDTO dto = buildAlbaraDTO(
                    proveidorId, dataRecepcio, idLot, materiaPrimeraId, quantitat, unitat, dataCaducitat);

            albaraService.createAlbara(dto, request);
            return "redirect:/albarans-proveidor";

        } catch (Exception e) {
            return prepararDatosError(model, e.getMessage());
        }
    }

    /**
     * Actualitza un albarà existent.
     */
    @PostMapping("/update")
    public String update(
            @RequestParam Long id,
            @RequestParam Long proveidorId,
            @RequestParam String dataRecepcio,
            @RequestParam List<String> idLot,
            @RequestParam List<Long> materiaPrimeraId,
            @RequestParam List<Double> quantitat,
            @RequestParam List<String> unitat,
            @RequestParam(required = false) List<String> dataCaducitat,
            HttpServletRequest request,
            Model model) {

        try {
            AlbaraProveidorCreateDTO dto = buildAlbaraDTO(
                    proveidorId, dataRecepcio, idLot, materiaPrimeraId, quantitat, unitat, dataCaducitat);

            albaraService.updateAlbara(id, dto, request);
            return "redirect:/albarans-proveidor";

        } catch (Exception e) {
            return prepararDatosError(model, e.getMessage());
        }
    }

    /**
     * Elimina un albarà.
     */
    @GetMapping("/delete/{id}")
    public String delete(@PathVariable Long id) {
        albaraService.delete(id);
        return "redirect:/albarans-proveidor";
    }

    /**
     * Confirma l'obertura d'un lot associat a un albarà.
     */
    @PostMapping("/lot/open/{id}")
    public String openLot(@PathVariable Long id, HttpServletRequest request) {
        lotService.confirmarObrirLot(id, request);
        return "redirect:/albarans-proveidor";
    }

    /**
     * Confirma el tancament d'un lot associat a un albarà.
     */
    @PostMapping("/lot/close/{id}")
    public String closeLot(@PathVariable Long id, HttpServletRequest request) {
        lotService.tancarLot(id, request);
        return "redirect:/albarans-proveidor";
    }

    /**
     * Construeix un DTO d'albarà amb totes les línies.
     */
    private AlbaraProveidorCreateDTO buildAlbaraDTO(
            Long proveidorId,
            String dataRecepcio,
            List<String> idLot,
            List<Long> materiaPrimeraId,
            List<Double> quantitat,
            List<String> unitat,
            List<String> dataCaducitat) {

        AlbaraProveidorCreateDTO dto = new AlbaraProveidorCreateDTO();

        dto.setProveidorId(proveidorId);
        dto.setDataRecepcio(
                dataRecepcio == null || dataRecepcio.isBlank()
                        ? LocalDate.now()
                        : LocalDate.parse(dataRecepcio));

        List<LiniaProveidorCreateDTO> linies = new ArrayList<>();

        for (int i = 0; i < idLot.size(); i++) {

            LiniaProveidorCreateDTO l = new LiniaProveidorCreateDTO();
            l.setIdLot(idLot.get(i));
            l.setMateriaPrimeraId(materiaPrimeraId.get(i));
            l.setQuantitat(quantitat.get(i));
            l.setUnitat(unitat.get(i));

            if (dataCaducitat != null && dataCaducitat.size() > i && !dataCaducitat.get(i).isBlank()) {
                l.setDataCaducitat(LocalDate.parse(dataCaducitat.get(i)));
            }

            linies.add(l);
        }

        dto.setLinies(linies);
        return dto;
    }

    /**
     * Carrega dades d'error i reomple el model per reobrir el modal.
     */
    private String prepararDatosError(Model model, String errorMessage) {

        List<AlbaraProveidorDTO> albarans = albaraService.getAll();

        model.addAttribute("errorMessage", errorMessage);
        model.addAttribute("albarans", albarans);
        model.addAttribute("liniesJsonMap", buildLiniesJsonMap(albarans));
        model.addAttribute("proveidors", proveidorService.getAllProveidors());
        model.addAttribute("materies", materiaService.getAllMateries());
        model.addAttribute("openModal", true);

        return "albarans-proveidor";
    }

    /**
     * Construeix un mapa JSON per a les línies de cada albarà.
     */
    private Map<Long, String> buildLiniesJsonMap(List<AlbaraProveidorDTO> albarans) {

        Map<Long, String> map = new HashMap<>();

        for (AlbaraProveidorDTO a : albarans) {
            try {
                map.put(a.getId(), objectMapper.writeValueAsString(a.getLinies()));
            } catch (Exception e) {
                map.put(a.getId(), "[]");
            }
        }

        return map;
    }
}
