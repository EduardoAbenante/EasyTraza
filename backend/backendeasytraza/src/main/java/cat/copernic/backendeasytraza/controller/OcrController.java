package cat.copernic.backendeasytraza.controller;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import org.springframework.http.MediaType;

import cat.copernic.backendeasytraza.business.OcrService;
import cat.copernic.backendeasytraza.dto.OcrAlbaraDTO;

/**
 * Controlador REST encarregat de gestionar el processament OCR d'imatges.
 * Rep un fitxer en format multipart, el processa mitjançant {@link OcrService}
 * i retorna un objecte estructurat amb les dades extretes.
 *
 * Aquest controlador està pensat per ser consumit des del frontend o des de
 * aplicacions mòbils que necessiten enviar imatges per reconeixement automàtic.
 */
@RestController
@RequestMapping("/ocr")
public class OcrController {

    private final OcrService ocrService;

    /**
     * Constructor que injecta el servei OCR.
     *
     * @param processingService Implementació del servei encarregat de processar
     *                          imatges OCR
     */
    public OcrController(OcrService processingService) {
        this.ocrService = processingService;
    }

    /**
     * Processa una imatge enviada com a multipart/form-data i retorna les dades OCR
     * estructurades en un {@link OcrAlbaraDTO}.
     *
     * @param file Imatge enviada pel client
     * @return Resultat OCR estructurat
     */
    @PostMapping(value = "/process", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public OcrAlbaraDTO processImage(@RequestParam("file") MultipartFile file) {
        return ocrService.procesarImagen(file);
    }
}
