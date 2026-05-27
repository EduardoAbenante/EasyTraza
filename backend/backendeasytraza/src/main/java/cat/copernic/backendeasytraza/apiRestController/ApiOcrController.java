package cat.copernic.backendeasytraza.apiRestController;

import cat.copernic.backendeasytraza.business.OcrService;
import cat.copernic.backendeasytraza.dto.OcrAlbaraDTO;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/rest/ocr")
public class ApiOcrController {

    private static final Logger logger = LoggerFactory.getLogger(ApiOcrController.class);

    private final OcrService ocrService;

    public ApiOcrController(OcrService ocrService) {
        this.ocrService = ocrService;
    }

    /**
     * Processa una imatge i retorna el resultat OCR estructurat.
     */
    @PostMapping(value = "/process", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> process(@RequestParam("file") MultipartFile file) {

        logger.info("Rebuda petició OCR");

        if (file == null || file.isEmpty()) {
            return ResponseEntity
                    .badRequest()
                    .body("Fitxer OCR buit");
        }

        try {
            OcrAlbaraDTO dto = ocrService.procesarImagen(file);
            return ResponseEntity.ok(dto);

        } catch (RuntimeException e) {
            logger.error("Error processant OCR", e);
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(e.getMessage());

        } catch (Exception e) {
            logger.error("Error inesperat processant OCR", e);
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error intern processant OCR");
        }
    }
}
