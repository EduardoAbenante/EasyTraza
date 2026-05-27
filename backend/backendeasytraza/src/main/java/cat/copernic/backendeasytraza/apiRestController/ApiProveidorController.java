package cat.copernic.backendeasytraza.apiRestController;

import cat.copernic.backendeasytraza.business.ProveidorService;
import cat.copernic.backendeasytraza.dto.ProveidorCreateDTO;
import cat.copernic.backendeasytraza.dto.ProveidorDTO;
import cat.copernic.backendeasytraza.entities.Proveidor;
import cat.copernic.backendeasytraza.exceptions.proveidor.ProveidorJaExisteixException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/rest/proveidor")
public class ApiProveidorController {

    private static final Logger logger = LoggerFactory.getLogger(ApiProveidorController.class);

    @Autowired
    private ProveidorService service;

    /**
     * Construye una respuesta de error estándar.
     */
    private ResponseEntity<?> error(HttpStatus status, String message, Exception e) {
        if (e != null) {
            logger.error(message, e);
        } else {
            logger.error(message);
        }
        return ResponseEntity.status(status).body(message);
    }

    /**
     * Retorna tots els proveïdors.
     */
    @GetMapping("/read/all")
    public ResponseEntity<?> getAll() {

        logger.info("Consultant tots els proveïdors");

        try {
            List<ProveidorDTO> list = service.getAllProveidors();
            return ResponseEntity.ok(list);

        } catch (Exception e) {
            return error(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "Error obtenint proveïdors",
                    e);
        }
    }

    /**
     * Retorna un proveïdor pel seu ID.
     */
    @GetMapping("/read/byId/{id}")
    public ResponseEntity<?> getById(@PathVariable Long id) {

        logger.info("Consultant proveïdor id={}", id);

        try {
            ProveidorDTO dto = service.getProveidor(id);
            return ResponseEntity.ok(dto);

        } catch (RuntimeException e) {
            return error(
                    HttpStatus.NOT_FOUND,
                    "Proveïdor no trobat: " + id,
                    e);
        }
    }

    /**
     * Crea un nou proveïdor.
     */
    @PostMapping("/create")
    public ResponseEntity<?> create(@RequestBody ProveidorCreateDTO dto) {

        logger.info("Creant proveïdor");

        if (dto == null) {
            return error(
                    HttpStatus.BAD_REQUEST,
                    "No s'han rebut dades del proveïdor",
                    null);
        }

        try {
            ProveidorDTO created = service.addProveidor(dto);
            return ResponseEntity.status(HttpStatus.CREATED).body(created);

        } catch (ProveidorJaExisteixException e) {
            return error(
                    HttpStatus.CONFLICT,
                    e.getMessage(),
                    e);

        } catch (Exception e) {
            return error(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "Error creant proveïdor",
                    e);
        }
    }

    /**
     * Actualitza un proveïdor existent.
     */
    @PostMapping("/update/{id}")
    public ResponseEntity<?> update(
            @PathVariable Long id,
            @RequestBody ProveidorCreateDTO dto) {

        logger.info("Actualitzant proveïdor id={}", id);

        try {
            ProveidorDTO updated = service.updateProveidor(id, dto);
            return ResponseEntity.ok(updated);

        } catch (RuntimeException e) {
            return error(
                    HttpStatus.BAD_REQUEST,
                    "Error actualitzant proveïdor " + id,
                    e);
        }
    }

    /**
     * Elimina un proveïdor.
     */
    @PostMapping("/delete/{id}")
    public ResponseEntity<?> delete(@PathVariable Long id) {

        logger.info("Eliminant proveïdor id={}", id);

        try {
            service.deleteProveidor(id);
            return ResponseEntity.ok().build();

        } catch (Exception e) {
            return error(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "Error eliminant proveïdor " + id,
                    e);
        }
    }

    /**
     * Endpoint intern per obtenir l'entitat completa.
     */
    @GetMapping("/entity/{id}")
    public Proveidor getEntity(@PathVariable Long id) {
        return service.getProveidorEntity(id);
    }
}
