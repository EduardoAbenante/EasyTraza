package cat.copernic.backendeasytraza.controller;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import cat.copernic.backendeasytraza.business.AlbaraClientService;
import cat.copernic.backendeasytraza.business.ClientService;
import cat.copernic.backendeasytraza.business.ProducteService;
import cat.copernic.backendeasytraza.dto.AlbaraClientCreateDTO;
import cat.copernic.backendeasytraza.dto.AlbaraClientDTO;
import cat.copernic.backendeasytraza.dto.ClientDTO;
import cat.copernic.backendeasytraza.dto.LiniaClientCreateDTO;
import cat.copernic.backendeasytraza.dto.ProducteDTO;
import tools.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

/**
 * Controlador encarregat de gestionar els albarans de client.
 * Permet:
 * - Llistar albarans
 * - Crear i actualitzar albarans amb múltiples línies
 * - Tancar i eliminar albarans
 */
@Controller
@RequestMapping("/albarans-client")
public class AlbaraClientController {

    private static final Logger logger = LoggerFactory.getLogger(AlbaraClientController.class);

    @Autowired
    private AlbaraClientService albaraService;

    @Autowired
    private ClientService clientService;

    @Autowired
    private ProducteService producteService;

    @Autowired
    private ObjectMapper objectMapper;

    /**
     * Llista tots els albarans de client.
     *
     * @param model Model per passar dades a la vista
     * @return Vista "albarans-client"
     */
    @GetMapping
    public String listarAlbarans(Model model,
                                 @RequestParam(required = false) String id,
                                 @RequestParam(required = false) String client,
                                 @RequestParam(required = false) String dataInici,
                                 @RequestParam(required = false) String dataFi,
                                 @RequestParam(required = false) String estat) {

        java.time.LocalDate di = (dataInici == null || dataInici.isBlank()) ? null : java.time.LocalDate.parse(dataInici);
        java.time.LocalDate df = (dataFi == null || dataFi.isBlank()) ? null : java.time.LocalDate.parse(dataFi);

        cat.copernic.backendeasytraza.enums.EstatAlbaraClient estatEnum = (estat == null || estat.isBlank()) ? null : cat.copernic.backendeasytraza.enums.EstatAlbaraClient.valueOf(estat);

        List<AlbaraClientDTO> albarans = albaraService.getAllAlbarans(id, client, di, df, estatEnum);
        List<ClientDTO> clients = clientService.getAllClients();
        List<ProducteDTO> productes = producteService.getAllProductes();

        model.addAttribute("albarans", albarans);
        model.addAttribute("clients", clients);
        model.addAttribute("productes", productes);
        model.addAttribute("liniesJsonMap", buildLiniesJsonMap(albarans));

        // Preserve filter values in the view
        model.addAttribute("id", id);
        model.addAttribute("clientFilter", client);
        model.addAttribute("dataInici", dataInici);
        model.addAttribute("dataFi", dataFi);
        model.addAttribute("estat", estat);

        return "albarans-client";
    }

    /**
     * Crea un nou albarà de client.
     */
    @PostMapping("/create")
    public String crearAlbara(
            @RequestParam Long clientId,
            @RequestParam(required = false) String dataProduccio,
            @RequestParam List<Long> producteId,
            @RequestParam List<Integer> quantitat,
            Model model) {

        logger.info("Creant albarà per al client {}", clientId);

        try {
            AlbaraClientCreateDTO dto = buildAlbaraDTO(clientId, dataProduccio, producteId, quantitat);

            AlbaraClientDTO saved = albaraService.createAlbara(dto);
            logger.info("Albarà creat correctament amb id={}", saved.getId());

            return "redirect:/albarans-client";

        } catch (Exception e) {
            logger.error("Error creant albarà", e);
            return prepararDatosError(model, e.getMessage());
        }
    }

    /**
     * Actualitza un albarà existent.
     */
    @PostMapping("/update")
    public String updateAlbara(
            @RequestParam Long id,
            @RequestParam Long clientId,
            @RequestParam(required = false) String dataProduccio,
            @RequestParam List<Long> producteId,
            @RequestParam List<Integer> quantitat,
            Model model) {

        logger.info("Actualitzant albarà id={}", id);

        try {
            AlbaraClientCreateDTO dto = buildAlbaraDTO(clientId, dataProduccio, producteId, quantitat);

            albaraService.updateAlbara(id, dto);
            return "redirect:/albarans-client";

        } catch (Exception e) {
            logger.error("Error actualitzant albarà id={}", id, e);
            return prepararDatosError(model, e.getMessage());
        }
    }

    /**
     * Tanca un albarà.
     */
    @PostMapping("/close/{id}")
    public String closeAlbara(@PathVariable Long id, Model model) {

        try {
            albaraService.tancarAlbara(id);
            return "redirect:/albarans-client";

        } catch (Exception e) {
            logger.error("Error tancant albarà id={}", id, e);
            return prepararDatosError(model, e.getMessage());
        }
    }

    /**
     * Elimina un albarà.
     */
    @GetMapping("/delete/{id}")
    public String deleteAlbara(@PathVariable Long id, Model model) {

        logger.info("Eliminant albarà id={}", id);

        try {
            albaraService.deleteAlbara(id);
            return "redirect:/albarans-client";

        } catch (DataIntegrityViolationException e) {
            logger.error("No es pot eliminar el lot {} perquè està en ús", id, e);
            return prepararDatosError(model,
                    "No es pot eliminar el lot perquè està associat a albarans, línies o traçabilitat.");
        } catch (Exception e) {
            logger.error("Error eliminant lot {}", id, e);
            return prepararDatosError(model,
                    "Error inesperat eliminant el lot.");
        }

    }

    /**
     * Construeix un DTO d'albarà amb totes les línies.
     */
    private AlbaraClientCreateDTO buildAlbaraDTO(
            Long clientId,
            String dataProduccio,
            List<Long> producteId,
            List<Integer> quantitat) {

        AlbaraClientCreateDTO dto = new AlbaraClientCreateDTO();

        dto.setClientId(clientId);

        if (dataProduccio == null || dataProduccio.isBlank()) {
            dto.setDataProduccio(LocalDate.now());
        } else {
            dto.setDataProduccio(LocalDate.parse(dataProduccio));
        }


        List<LiniaClientCreateDTO> linies = new ArrayList<>();

        for (int i = 0; i < producteId.size(); i++) {
            LiniaClientCreateDTO l = new LiniaClientCreateDTO();
            l.setProducteId(producteId.get(i));
            l.setQuantitat(quantitat.get(i));
            linies.add(l);
        }

        dto.setLinies(linies);
        return dto;
    }

    /**
     * Carrega dades d'error i reomple el model per reobrir el modal.
     */
    private String prepararDatosError(Model model, String errorMessage) {

        model.addAttribute("errorMessage", errorMessage);
        model.addAttribute("albarans", albaraService.getAllAlbarans());
        model.addAttribute("clients", clientService.getAllClients());
        model.addAttribute("productes", producteService.getAllProductes());
        model.addAttribute("openModal", true);

        return "albarans-client";
    }

    /**
     * Construeix un mapa JSON per a les línies de cada albarà.
     */
    private Map<Long, String> buildLiniesJsonMap(List<AlbaraClientDTO> albarans) {

        Map<Long, String> map = new HashMap<>();

        for (AlbaraClientDTO a : albarans) {
            try {
                map.put(a.getId(), objectMapper.writeValueAsString(a.getLinies()));
            } catch (Exception e) {
                map.put(a.getId(), "[]");
            }
        }

        return map;
    }
}
