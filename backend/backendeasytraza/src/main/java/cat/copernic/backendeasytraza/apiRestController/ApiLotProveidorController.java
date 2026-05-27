package cat.copernic.backendeasytraza.apiRestController;

import cat.copernic.backendeasytraza.business.LotProveidorService;
import cat.copernic.backendeasytraza.dto.LotObrirPreviewDTO;
import cat.copernic.backendeasytraza.dto.LotProveidorDTO;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/rest/lot-proveidor")
public class ApiLotProveidorController {

    private static final Logger logger = LoggerFactory.getLogger(ApiLotProveidorController.class);

    @Autowired
    private LotProveidorService service;

    /**
     * Retorna tots els lots.
     */
    @GetMapping("/read/all")
    public ResponseEntity<?> getAll() {

        logger.info("Consultant tots els lots de proveïdor");

        try {
            List<LotProveidorDTO> lots = service.getAllLots();
            return ResponseEntity.ok(lots);

        } catch (Exception e) {
            logger.error("Error obtenint lots proveïdor", e);
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error obtenint lots proveïdor");
        }
    }

    /**
     * Retorna la previsualització d'obertura d'un lot (disseny original).
     * GET /rest/lot-proveidor/{id}
     */
    @GetMapping("/{id}")
    public ResponseEntity<?> getPreObrirById(@PathVariable Long id) {

        logger.info("Previsualitzant lot (GET /{id}) id={}", id);

        try {
            LotObrirPreviewDTO dto = service.preObrirLot(id);
            return ResponseEntity.ok(dto);

        } catch (RuntimeException e) {
            logger.error("Lot no trobat id={}", id, e);
            return ResponseEntity
                    .status(HttpStatus.NOT_FOUND)
                    .body("Lot no trobat: " + id);

        } catch (Exception e) {
            logger.error("Error consultant lot {}", id, e);
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error consultant lot " + id);
        }
    }

    /**
     * Previsualitza l'obertura d'un lot (endpoint explícit).
     * GET /rest/lot-proveidor/{id}/preobrir
     */
    @GetMapping("/{id}/preobrir")
    public ResponseEntity<?> preObrir(@PathVariable Long id) {

        logger.info("Previsualitzant obertura del lot {}", id);

        try {
            LotObrirPreviewDTO dto = service.preObrirLot(id);
            return ResponseEntity.ok(dto);

        } catch (RuntimeException e) {
            logger.error("Error previsualitzant lot {}", id, e);
            return ResponseEntity
                    .badRequest()
                    .body(e.getMessage());

        } catch (Exception e) {
            logger.error("Error inesperat previsualitzant lot {}", id, e);
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error intern previsualitzant lot");
        }
    }

    /**
     * Obre un lot.
     */
    @PostMapping("/{id}/obrir")
    public ResponseEntity<?> obrir(
            @PathVariable Long id,
            HttpServletRequest request) {

        logger.info("Obrint lot {}", id);

        try {
            service.confirmarObrirLot(id, request);
            return ResponseEntity.ok().build();

        } catch (RuntimeException e) {
            logger.error("Error obrint lot {}", id, e);
            return ResponseEntity
                    .badRequest()
                    .body(e.getMessage());

        } catch (Exception e) {
            logger.error("Error inesperat obrint lot {}", id, e);
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error intern obrint lot");
        }
    }

    /**
     * Tanca un lot.
     */
    @PostMapping("/{id}/tancar")
    public ResponseEntity<?> tancar(
            @PathVariable Long id,
            HttpServletRequest request) {

        logger.info("Tancant lot {}", id);

        try {
            service.tancarLot(id, request);
            return ResponseEntity.ok().build();

        } catch (RuntimeException e) {
            logger.error("Error tancant lot {}", id, e);
            return ResponseEntity
                    .badRequest()
                    .body(e.getMessage());

        } catch (Exception e) {
            logger.error("Error inesperat tancant lot {}", id, e);
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error intern tancant lot");
        }
    }

    /**
     * Retorna lots filtrats per matèria primera.
     */
    @GetMapping("/read/by-materia/{idMateria}")
    public ResponseEntity<?> getByMateria(@PathVariable Long idMateria) {

        logger.info("Consultant lots per matèria {}", idMateria);

        try {
            List<LotProveidorDTO> lots = service.getLotsByMateria(idMateria);
            return ResponseEntity.ok(lots);

        } catch (RuntimeException e) {
            logger.error("Error consultant lots per matèria {}", idMateria, e);
            return ResponseEntity
                    .badRequest()
                    .body(e.getMessage());

        } catch (Exception e) {
            logger.error("Error inesperat consultant lots per matèria {}", idMateria, e);
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error intern consultant lots per matèria");
        }
    }
}
