package cat.copernic.backendeasytraza.business;

import java.io.File;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import cat.copernic.backendeasytraza.exceptions.ocr.OcrProcessException;
import net.sourceforge.tess4j.Tesseract;

/**
 * Servei encarregat de realitzar OCR sobre imatges utilitzant la llibreria
 * Tesseract.
 *
 * <p>
 * Responsabilitats:
 * </p>
 * <ul>
 * <li>Extracció de text d'una imatge</li>
 * <li>Gestió d'errors de processament</li>
 * </ul>
 */
@Service
public class TesseractOcrService {

    private static final Logger logger = LoggerFactory.getLogger(TesseractOcrService.class);

    private final Tesseract tesseract;

    /**
     * Constructor amb injecció de dependències.
     *
     * @param tesseract instància configurada de Tesseract
     */
    public TesseractOcrService(Tesseract tesseract) {
        this.tesseract = tesseract;
    }

    /**
     * Extreu text d'una imatge utilitzant Tesseract OCR.
     *
     * @param imagen fitxer d'imatge a processar
     * @return text extret de la imatge
     *
     * @throws OcrProcessException si es produeix un error durant el processament
     *                             OCR
     */
    public String extraerTexto(File imagen) {

        logger.info("Processant imatge amb OCR: {}", imagen.getName());

        try {
            return tesseract.doOCR(imagen);

        } catch (Exception e) {
            logger.error("Error processant imatge {}", imagen.getName(), e);
            throw new OcrProcessException("error.ocr.general", e);
        }
    }
}
