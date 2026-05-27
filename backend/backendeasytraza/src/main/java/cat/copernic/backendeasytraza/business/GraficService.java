package cat.copernic.backendeasytraza.business;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import cat.copernic.backendeasytraza.dto.GraficMensualDTO;
import cat.copernic.backendeasytraza.dto.ProducteDTO;
import cat.copernic.backendeasytraza.repository.LiniaClientRepository;
import cat.copernic.backendeasytraza.repository.ProducteRepository;

/**
 * Servei encarregat de generar dades per a gràfics mensuals de vendes.
 * Inclou:
 * <ul>
 * <li>Obtenció de quantitats venudes per dia</li>
 * <li>Càlcul del total mensual</li>
 * <li>Obtenció del nom del producte</li>
 * </ul>
 */
@Service
public class GraficService {

    private static final Logger logger = LoggerFactory.getLogger(GraficService.class);

    @Autowired
    private LiniaClientRepository liniaClientRepo;

    @Autowired
    private ProducteRepository producteRepo;

    /**
     * Retorna les dades mensuals d'un producte concret (o tots).
     *
     * @param mes        Mes i any a consultar
     * @param producteId ID del producte (null = tots)
     * @return DTO amb dies, quantitats i total mensual
     */
    public GraficMensualDTO getDadesMensuals(YearMonth mes, Long producteId) {

        logger.info("Obtenint dades mensuals -> mes={}, producteId={}", mes, producteId);

        LocalDate inici = mes.atDay(1);
        LocalDate fi = mes.atEndOfMonth();

        logger.info("Rang de dates -> inici={}, fi={}", inici, fi);

        List<Object[]> resultats = liniaClientRepo.findQuantitatPerDia(inici, fi, producteId);

        logger.info("Resultats SQL (dies i quantitats): {}", resultats);

        List<Integer> dies = new ArrayList<>();
        List<Double> quantitats = new ArrayList<>();

        for (Object[] fila : resultats) {
            Integer dia = (Integer) fila[0];
            Double quant = ((Number) fila[1]).doubleValue();

            dies.add(dia);
            quantitats.add(quant);

            logger.info("Dia {} -> {} unitats", dia, quant);
        }

        double totalMes = quantitats.stream().mapToDouble(Double::doubleValue).sum();
        logger.info("Total unitats del mes: {}", totalMes);

        String nomProducte = obtenirNomProducte(producteId);

        GraficMensualDTO dto = new GraficMensualDTO();
        dto.setDies(dies);
        dto.setQuantitats(quantitats);
        dto.setTotalMes(totalMes);
        dto.setNomProducte(nomProducte);

        logger.info("DTO generat correctament: {}", dto);

        return dto;
    }

    /**
     * Retorna tots els productes disponibles per a filtres de gràfics.
     *
     * @return Llista de ProducteDTO
     */
    public List<ProducteDTO> getProductesDisponibles() {
        logger.info("Obtenint llista de productes disponibles");
        return producteRepo.findAllProductesDTO();
    }



    /**
     * Obté el nom del producte o un text genèric si producteId és null.
     */
    private String obtenirNomProducte(Long producteId) {
        if (producteId == null) {
            return "Tots els productes";
        }
        return producteRepo.findNomById(producteId);
    }
}
