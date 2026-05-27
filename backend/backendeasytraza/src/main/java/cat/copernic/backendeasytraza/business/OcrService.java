package cat.copernic.backendeasytraza.business;

import java.io.File;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import cat.copernic.backendeasytraza.dto.OcrAlbaraDTO;
import cat.copernic.backendeasytraza.exceptions.ocr.OcrProcessException;
import tools.jackson.databind.ObjectMapper;

/**
 * Servei encarregat de processar imatges mitjançant OCR.
 * Combina:
 * <ul>
 * <li>Extracció de text amb Tesseract</li>
 * <li>Conversió del text a JSON estructurat amb Groq</li>
 * <li>Mapeig del JSON a un DTO d'albarà</li>
 * </ul>
 *
 * Aquest servei gestiona també la creació i eliminació de fitxers temporals.
 */
@Service
public class OcrService {

    private static final Logger logger = LoggerFactory.getLogger(OcrService.class);

    private final TesseractOcrService tesseractService;
    private final GroqService groqService;
    private final ObjectMapper mapper;

    public OcrService(
            TesseractOcrService tesseractService,
            GroqService groqService,
            ObjectMapper mapper) {

        this.tesseractService = tesseractService;
        this.groqService = groqService;
        this.mapper = mapper;
    }

    /**
     * Processa una imatge rebuda com MultipartFile:
     * <ol>
     * <li>La desa temporalment</li>
     * <li>Extreu text amb OCR</li>
     * <li>Converteix el text a JSON estructurat</li>
     * <li>Mapeja el JSON a un OcrAlbaraDTO</li>
     * </ol>
     *
     * @param file Imatge rebuda del client
     * @return Dades OCR estructurades en un DTO
     */
    public OcrAlbaraDTO procesarImagen(MultipartFile file) {

        logger.info("Processant imatge OCR: {}", file.getOriginalFilename());

        File temp = null;

        try {
            temp = crearFitxerTemporal(file);

            String texto = tesseractService.extraerTexto(temp);

            String json = groqService.textToJson(texto);

            return mapper.readValue(json, OcrAlbaraDTO.class);

        } catch (Exception e) {

            logger.error("Error processant imatge OCR {}", file.getOriginalFilename(), e);
            throw new OcrProcessException("Error processant la imatge OCR", e);

        } finally {

            eliminarFitxerTemporal(temp);
        }
    }

    /**
     * Desa el MultipartFile en un fitxer temporal amb l'extensió correcta.
     */
    private File crearFitxerTemporal(MultipartFile file) throws Exception {

        String original = file.getOriginalFilename();
        String ext = ".jpg";

        if (original != null && original.contains(".")) {
            ext = original.substring(original.lastIndexOf("."));
        }

        File temp = File.createTempFile("ocr-", ext);
        file.transferTo(temp);

        return temp;
    }

    /**
     * Elimina el fitxer temporal si existeix.
     */
    private void eliminarFitxerTemporal(File temp) {
        if (temp != null && temp.exists()) {
            boolean deleted = temp.delete();
            if (!deleted) {
                logger.warn("No s'ha pogut eliminar el fitxer temporal {}", temp.getAbsolutePath());
            }
        }
    }
}
