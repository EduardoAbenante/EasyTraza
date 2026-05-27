package cat.copernic.backendeasytraza.apiRestController;

import cat.copernic.backendeasytraza.business.MateriaPrimeraService;
import cat.copernic.backendeasytraza.dto.MateriaPrimeraCreateDTO;
import cat.copernic.backendeasytraza.dto.MateriaPrimeraDTO;
import cat.copernic.backendeasytraza.exceptions.materiaPrimera.MateriaJaExisteix;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/rest/materia-primera")
public class ApiMateriaPrimeraController {

    private static final Logger logger = LoggerFactory.getLogger(ApiMateriaPrimeraController.class);

    @Autowired
    private MateriaPrimeraService service;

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
     * Retorna totes les matèries primeres.
     */
    @GetMapping("/read/all")
    public ResponseEntity<?> getAll() {

        logger.info("Consultant totes les matèries primeres");

        try {
            List<MateriaPrimeraDTO> list = service.getAllMateries();
            return ResponseEntity.ok(list);

        } catch (Exception e) {
            return error(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "Error obtenint matèries primeres",
                    e);
        }
    }

    /**
     * Retorna una matèria primera pel seu ID.
     */
    @GetMapping("/read/byId/{id}")
    public ResponseEntity<?> getById(@PathVariable Long id) {

        logger.info("Consultant matèria primera id={}", id);

        try {
            MateriaPrimeraDTO dto = service.getMateria(id);
            return ResponseEntity.ok(dto);

        } catch (RuntimeException e) {
            return error(
                    HttpStatus.NOT_FOUND,
                    "Matèria primera no trobada: " + id,
                    e);
        }
    }

    /**
     * Crea una nova matèria primera.
     */
    @PostMapping("/create")
    public ResponseEntity<?> create(@RequestBody MateriaPrimeraCreateDTO dto) {

        logger.info("Creant matèria primera");

        if (dto == null) {
            return error(
                    HttpStatus.BAD_REQUEST,
                    "Dades buides",
                    null);
        }

        try {
            MateriaPrimeraDTO created = service.addMateria(dto);
            return ResponseEntity.status(HttpStatus.CREATED).body(created);

        } catch (MateriaJaExisteix e) {
            return error(
                    HttpStatus.CONFLICT,
                    e.getMessage(),
                    e);

        } catch (Exception e) {
            return error(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "Error creant matèria primera",
                    e);
        }
    }

    /**
     * Actualitza una matèria primera existent.
     */
    @PostMapping("/update/{id}")
    public ResponseEntity<?> update(
            @PathVariable Long id,
            @RequestBody MateriaPrimeraCreateDTO dto) {

        logger.info("Actualitzant matèria primera id={}", id);

        try {
            MateriaPrimeraDTO updated = service.updateMateria(id, dto);
            return ResponseEntity.ok(updated);

        } catch (MateriaJaExisteix e) {
            return error(
                    HttpStatus.CONFLICT,
                    e.getMessage(),
                    e);

        } catch (Exception e) {
            return error(
                    HttpStatus.BAD_REQUEST,
                    "Error actualitzant matèria primera " + id,
                    e);
        }
    }

    /**
     * Elimina una matèria primera.
     */
    @PostMapping("/delete/{id}")
    public ResponseEntity<?> delete(@PathVariable Long id) {

        logger.info("Eliminant matèria primera id={}", id);

        try {
            service.deleteMateria(id);
            return ResponseEntity.ok().build();

        } catch (Exception e) {
            return error(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "Error eliminant matèria primera " + id,
                    e);
        }
    }
}
