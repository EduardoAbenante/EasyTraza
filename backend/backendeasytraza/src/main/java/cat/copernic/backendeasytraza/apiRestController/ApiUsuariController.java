package cat.copernic.backendeasytraza.apiRestController;

import cat.copernic.backendeasytraza.business.UsuariService;
import cat.copernic.backendeasytraza.dto.UsuariCreateDTO;
import cat.copernic.backendeasytraza.dto.UsuariDTO;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/rest/usuaris")
public class ApiUsuariController {

    private static final Logger logger = LoggerFactory.getLogger(ApiUsuariController.class);

    @Autowired
    private UsuariService service;

    /**
     * Retorna tots els usuaris.
     */
    @GetMapping("/read/all")
    public ResponseEntity<?> getAll() {

        logger.info("Consultant tots els usuaris");

        try {
            List<UsuariDTO> usuaris = service.getAllUsuaris();
            return ResponseEntity.ok(usuaris);

        } catch (Exception e) {
            logger.error("Error obtenint usuaris", e);
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error obtenint usuaris");
        }
    }

    /**
     * Retorna un usuari pel seu ID.
     */
    @GetMapping("/{id}")
    public ResponseEntity<?> getById(@PathVariable Long id) {

        logger.info("Consultant usuari id={}", id);

        try {
            UsuariDTO usuari = service.getUsuari(id);
            return ResponseEntity.ok(usuari);

        } catch (RuntimeException e) {
            logger.error("Usuari {} no trobat", id, e);
            return ResponseEntity
                    .status(HttpStatus.NOT_FOUND)
                    .body("Usuari no trobat: " + id);

        } catch (Exception e) {
            logger.error("Error consultant usuari {}", id, e);
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error consultant usuari");
        }
    }

    /**
     * Actualitza un usuari existent.
     */
    @PutMapping("/{id}")
    public ResponseEntity<?> update(
            @PathVariable Long id,
            @RequestBody UsuariCreateDTO dto) {

        logger.info("Actualitzant usuari id={}", id);

        try {
            UsuariDTO actualitzat = service.updateUsuari(id, dto);
            return ResponseEntity.ok(actualitzat);

        } catch (RuntimeException e) {
            logger.error("Error actualitzant usuari {}", id, e);
            return ResponseEntity
                    .badRequest()
                    .body(e.getMessage());

        } catch (Exception e) {
            logger.error("Error inesperat actualitzant usuari {}", id, e);
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error intern actualitzant usuari");
        }
    }
}
