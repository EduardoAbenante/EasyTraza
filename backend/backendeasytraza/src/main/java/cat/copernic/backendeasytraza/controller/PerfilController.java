package cat.copernic.backendeasytraza.controller;

import cat.copernic.backendeasytraza.business.UsuariService;
import cat.copernic.backendeasytraza.dto.UsuariDTO;
import cat.copernic.backendeasytraza.dto.UsuariPerfilUpdateDTO;
import cat.copernic.backendeasytraza.entities.Usuari;

import java.util.Base64;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

/**
 * Controlador encarregat de gestionar la visualització i actualització exclusivament del
 * perfil de l'usuari autenticat. 
 * Permet consultar les dades personals i modificar-les,
 * incloent la pujada d'una fotografia de perfil.
 */
@Controller
@RequestMapping("/perfil")
public class PerfilController {

    private static final Logger logger = LoggerFactory.getLogger(PerfilController.class);

    @Autowired
    private UsuariService usuariService;

    /**
     * Mostra la pàgina de perfil de l'usuari autenticat.
     * Inclou la conversió de la fotografia a Base64 per poder mostrar-la al
     * frontend.
     *
     * @param userDetails Informació de l'usuari autenticat proporcionada per Spring
     *                    Security
     * @param model       Model per passar dades a la vista
     * @return Vista "perfil"
     */
    @GetMapping
    public String mostrarPerfil(@AuthenticationPrincipal UserDetails userDetails, Model model) {

        Usuari usuari = usuariService.getUsuariByEmail(userDetails.getUsername());
        UsuariDTO dto = usuariService.getUsuari(usuari.getId());

        if (dto.getFoto() != null) {
            String base64 = Base64.getEncoder().encodeToString(dto.getFoto());
            model.addAttribute("fotoBase64", base64);
        }

        model.addAttribute("usuari", dto);

        return "perfil";
    }

    /**
     * Actualitza les dades del perfil de l'usuari autenticat.
     * Permet modificar nom, email, contrasenya i fotografia.
     *
     * @param userDetails Informació de l'usuari autenticat
     * @param nomUsuari   Nou nom d'usuari
     * @param email       Nou correu electrònic
     * @param password    Nova contrasenya (opcional)
     * @param foto        Nova fotografia de perfil (opcional)
     * @param model       Model per passar dades a la vista en cas d'error
     * @return Redirecció a /perfil o vista amb error
     */
    @PostMapping("/update")
    public String updatePerfil(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestParam String nomUsuari,
            @RequestParam String email,
            @RequestParam(required = false) String password,
            @RequestParam(required = false) MultipartFile foto,
            Model model) {

        try {
            Usuari usuari = usuariService.getUsuariByEmail(userDetails.getUsername());

            UsuariPerfilUpdateDTO dto = new UsuariPerfilUpdateDTO(
                    nomUsuari,
                    email,
                    password,
                    foto);

            usuariService.updatePerfil(usuari.getId(), dto);

            return "redirect:/perfil?success";

        } catch (Exception e) {
            logger.error("Error actualitzant el perfil de l'usuari {}", userDetails.getUsername(), e);

            model.addAttribute("errorMessage", e.getMessage());
            model.addAttribute("nomUsuari", nomUsuari);
            model.addAttribute("email", email);

            return "perfil";
        }
    }
}
