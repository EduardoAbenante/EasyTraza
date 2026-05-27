package cat.copernic.backendeasytraza.business;

import java.util.List;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import cat.copernic.backendeasytraza.exceptions.groq.GroqServiceException;

/**
 * Servei encarregat d'enviar text OCR al model de Groq
 * i obtenir una resposta JSON estructurada segons el format requerit.
 *
 * <p>
 * Responsabilitats:
 * </p>
 * <ul>
 * <li>Construcció del prompt</li>
 * <li>Crida HTTP al servei Groq</li>
 * <li>Validació de la resposta</li>
 * </ul>
 */
@Service
public class GroqService {

  private static final Logger logger = LoggerFactory.getLogger(GroqService.class);

  private final RestTemplate restTemplate = new RestTemplate();

  private static final String API_KEY = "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";
  private static final String GROQ_URL = "https://api.groq.com/openai/v1/chat/completions";

  /**
   * Envia text OCR al model de Groq i retorna JSON estructurat.
   *
   * @param textoOCR Text extret per OCR
   * @return JSON generat pel model
   *
   * @throws GroqServiceException si la resposta és invàlida o incompleta
   */
  public String textToJson(String textoOCR) {

    logger.info("Enviant text OCR a Groq ({} caràcters)", textoOCR.length());

    String prompt = construirPrompt(textoOCR);

    Map<String, Object> body = Map.of(
        "model", "llama-3.1-8b-instant",
        "messages", List.of(
            Map.of(
                "role", "user",
                "content", prompt)),
        "temperature", 0.1);

    HttpHeaders headers = new HttpHeaders();
    headers.set("Authorization", "Bearer " + API_KEY);
    headers.set("Content-Type", "application/json");

    HttpEntity<Map<String, Object>> request = new HttpEntity<>(body, headers);

    Map response = restTemplate.postForObject(GROQ_URL, request, Map.class);

    if (response == null || !response.containsKey("choices")) {
      logger.error("Resposta invàlida rebuda de Groq");
      throw new GroqServiceException("Error en resposta de Groq");
    }

    Map choice = (Map) ((List<?>) response.get("choices")).get(0);
    Map message = (Map) choice.get("message");

    String content = (String) message.get("content");

    logger.info("Resposta Groq rebuda correctament ({} caràcters)", content.length());

    return content;
  }

  /**
   * Construeix el prompt que s'envia al model Groq.
   *
   * @param textoOCR text extret per OCR
   * @return prompt complet preparat per enviar al model
   */
  private String construirPrompt(String textoOCR) {

    return """
        Extrae información del siguiente OCR y devuelve SOLO JSON válido.

        Formato obligatorio:

        {
          "proveidorNom": "",
          "dataRecepcio": "",
          "linies": [
            {
              "idLot": "",
              "materiaPrimeraNom": "",
              "quantitat": 0,
              "unitat": "",
              "dataCaducitat": ""
            }
          ]
        }

        REGLAS:
        - Solo JSON
        - Sin markdown
        - Sin explicaciones
        - Si falta un valor usa null
        - Detecta múltiples líneas de producto si existen
        - Las fechas deben estar SIEMPRE en formato yyyy-MM-dd
        - Nunca uses formato dd/MM/yyyy
        - Si aparece una fecha de caducidad, extraerla SIEMPRE
        - Si no aparece, poner null

        OCR:
        \"\"\"%s\"\"\"
        """.formatted(textoOCR);
  }
}
