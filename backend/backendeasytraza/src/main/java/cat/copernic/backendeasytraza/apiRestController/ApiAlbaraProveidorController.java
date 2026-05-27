package cat.copernic.backendeasytraza.apiRestController;

import cat.copernic.backendeasytraza.dto.AlbaraProveidorCreateDTO;
import cat.copernic.backendeasytraza.business.AlbaraProveidorService;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/rest/albara")
public class ApiAlbaraProveidorController {

    private static final Logger logger = LoggerFactory.getLogger(ApiAlbaraProveidorController.class);

    @Autowired
    private AlbaraProveidorService service;

    /**
     * Crea un nou albarà de proveïdor.
     */
    @PostMapping("/create")
    public ResponseEntity<?> create(
            @RequestBody AlbaraProveidorCreateDTO dto,
            HttpServletRequest request) {

        logger.info("Rebuda petició de creació d'albarà");

        if (dto == null) {
            return ResponseEntity
                    .badRequest()
                    .body("Dades de l'albarà buides");
        }

        try {
            return ResponseEntity
                    .status(HttpStatus.CREATED)
                    .body(service.createAlbara(dto, request));

        } catch (RuntimeException e) {
            logger.error("Error creant albarà", e);
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(e.getMessage());

        } catch (Exception e) {
            logger.error("Error inesperat creant albarà", e);
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error intern creant albarà");
        }
    }

    /**
     * Retorna un albarà pel seu ID.
     */
    @GetMapping("/{id}")
    public ResponseEntity<?> getById(@PathVariable Long id) {

        logger.info("Consultant albarà id={}", id);

        try {
            return ResponseEntity.ok(service.get(id));

        } catch (RuntimeException e) {
            return ResponseEntity
                    .status(HttpStatus.NOT_FOUND)
                    .body("Albarà no trobat: " + id);
        }
    }

    /**
     * Retorna tots els albarans.
     */
    @GetMapping("/read/all")
    public ResponseEntity<?> getAll() {

        logger.info("Consultant tots els albarans");

        try {
            return ResponseEntity.ok(service.getAll());

        } catch (Exception e) {
            logger.error("Error obtenint albarans", e);
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error obtenint albarans");
        }
    }

    /**
     * Actualitza un albarà existent.
     */
    @PostMapping("/update/{id}")
    public ResponseEntity<?> update(
            @PathVariable Long id,
            @RequestBody AlbaraProveidorCreateDTO dto,
            HttpServletRequest request) {

        logger.info("Actualitzant albarà id={}", id);

        try {
            return ResponseEntity.ok(service.updateAlbara(id, dto, request));

        } catch (RuntimeException e) {
            logger.error("Error actualitzant albarà {}", id, e);
            return ResponseEntity
                    .badRequest()
                    .body(e.getMessage());

        } catch (Exception e) {
            logger.error("Error inesperat actualitzant albarà {}", id, e);
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error intern actualitzant albarà");
        }
    }

    /**
     * Elimina un albarà.
     */
    @PostMapping("/delete/{id}")
    public ResponseEntity<?> delete(@PathVariable Long id) {

        logger.info("Eliminant albarà id={}", id);

        try {
            service.delete(id);
            return ResponseEntity.ok().build();

        } catch (RuntimeException e) {
            logger.error("Error eliminant albarà {}", id, e);
            return ResponseEntity
                    .badRequest()
                    .body(e.getMessage());

        } catch (Exception e) {
            logger.error("Error inesperat eliminant albarà {}", id, e);
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error intern eliminant albarà");
        }
    }
}
