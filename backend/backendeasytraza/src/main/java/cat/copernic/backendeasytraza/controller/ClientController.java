package cat.copernic.backendeasytraza.controller;

import cat.copernic.backendeasytraza.business.ClientService;
import cat.copernic.backendeasytraza.dto.ClientCreateDTO;
import cat.copernic.backendeasytraza.dto.ClientDTO;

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
 * clients.
 */
@Controller
@RequestMapping("/clients")
public class ClientController {

    private static final Logger logger = LoggerFactory.getLogger(ClientController.class);

    @Autowired
    private ClientService clientService;

    /**
     * Llista tots els clients disponibles.
     *
     * @param model Model per passar dades a la vista
     * @return Vista "clients"
     */
    @GetMapping
    public String listarClients(
            @RequestParam(required = false) String id,
            @RequestParam(required = false) String nom,
            @RequestParam(required = false) String cognom,
            @RequestParam(required = false) String email,
            @RequestParam(required = false) String nif,
            Model model) {

        logger.info("Filtrant clients -> id={}, nom={}, cognom={}, email={}, nif={}",
                id, nom, cognom, email, nif);

        try {
            List<ClientDTO> clients = clientService.getAllClients(id, nom, cognom, email, nif);
            model.addAttribute("clients", clients);

        } catch (Exception e) {
            logger.error("Error llistant clients", e);
            model.addAttribute("errorMessage", "error.client.llistar");
        }

        model.addAttribute("id", id);
        model.addAttribute("nom", nom);
        model.addAttribute("cognom", cognom);
        model.addAttribute("email", email);
        model.addAttribute("nif", nif);

        return "clients";
    }

    /**
     * Crea un nou client.
     *
     * @param nom          Nom del client
     * @param cognom       Cognom del client
     * @param telefon      Telèfon (opcional)
     * @param email        Correu electrònic
     * @param nif          NIF del client
     * @param observacions Observacions opcionals
     * @param model        Model per passar dades a la vista
     * @return Redirecció o vista amb error
     */
    @PostMapping("/create")
    public String crearClient(
            @RequestParam String nom,
            @RequestParam String cognom,
            @RequestParam(required = false) int telefon,
            @RequestParam String email,
            @RequestParam String nif,
            @RequestParam(required = false) String observacions,
            Model model) {

        logger.info("Creant client -> nom={}, cognom={}, email={}, nif={}", nom, cognom, email, nif);

        ClientCreateDTO dto = new ClientCreateDTO(
                nom, cognom, telefon, email, nif, observacions);

        try {
            ClientDTO saved = clientService.addClient(dto);
            logger.info("Client creat correctament amb id={}", saved.getId());
            return "redirect:/clients";

        } catch (Exception e) {
            logger.error("Error creant client {}", nom, e);
            prepararDatosFormulario(model, nom, cognom, telefon, email, nif, observacions);
            return prepararDatosError(model, e.getMessage());
        }
    }

    /**
     * Actualitza un client existent.
     *
     * @param id           ID del client
     * @param nom          Nom del client
     * @param cognom       Cognom del client
     * @param telefon      Telèfon
     * @param email        Correu electrònic
     * @param nif          NIF del client
     * @param observacions Observacions opcionals
     * @param model        Model per passar dades a la vista
     * @return Redirecció o vista amb error
     */
    @PostMapping("/update")
    public String updateClient(
            @RequestParam Long id,
            @RequestParam String nom,
            @RequestParam String cognom,
            @RequestParam(required = false) int telefon,
            @RequestParam String email,
            @RequestParam String nif,
            @RequestParam(required = false) String observacions,
            Model model) {

        logger.info("Actualitzant client id={}", id);

        ClientCreateDTO dto = new ClientCreateDTO(
                nom, cognom, telefon, email, nif, observacions);

        try {
            ClientDTO updated = clientService.updateClient(id, dto);
            logger.info("Client actualitzat id={}", updated.getId());
            return "redirect:/clients";

        } catch (Exception e) {
            logger.error("Error actualitzant client id={}", id, e);
            prepararDatosFormulario(model, nom, cognom, telefon, email, nif, observacions);
            return prepararDatosError(model, e.getMessage());
        }
    }

    /**
     * Elimina un client pel seu ID.
     *
     * @param id    ID del client
     * @param model Model per passar dades a la vista
     * @return Redirecció o vista amb error
     */
    @GetMapping("/delete/{id}")
    public String deleteClient(@PathVariable Long id, Model model) {

        logger.info("Eliminant client id={}", id);

        try {
            clientService.deleteClient(id);
            logger.info("Client eliminat id={}", id);
            return "redirect:/clients";

        } catch (DataIntegrityViolationException e) {
            logger.error("No es pot eliminar el client {} perquè està en ús", id, e);
            return prepararDatosError(model, "error.client.en.us");
        } catch (Exception e) {
            logger.error("Error eliminant client {}", id, e);
            return prepararDatosError(model, "error.client.eliminar");
        }

    }

    /**
     * Carrega al model les dades del formulari per reobrir el modal.
     */
    private void prepararDatosFormulario(Model model,
            String nom,
            String cognom,
            int telefon,
            String email,
            String nif,
            String observacions) {

        model.addAttribute("nom", nom);
        model.addAttribute("cognom", cognom);
        model.addAttribute("telefon", telefon);
        model.addAttribute("email", email);
        model.addAttribute("nif", nif);
        model.addAttribute("observacions", observacions);
        model.addAttribute("openModal", true);
    }

    /**
     * Carrega un missatge d'error i el llistat de clients.
     *
     * @param model        Model per passar dades
     * @param errorMessage Missatge d'error
     * @return Vista "clients"
     */
    private String prepararDatosError(Model model, String errorMessage) {
        model.addAttribute("errorMessage", errorMessage);
        model.addAttribute("clients", clientService.getAllClients());
        return "clients";
    }
}
