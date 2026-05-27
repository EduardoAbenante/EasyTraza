package cat.copernic.backendeasytraza.business;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import cat.copernic.backendeasytraza.dto.TrazaDTO;
import cat.copernic.backendeasytraza.entities.AlbaraClient;
import cat.copernic.backendeasytraza.entities.LotProveidor;
import cat.copernic.backendeasytraza.exceptions.lots.LotProveidorNoTrobatException;
import cat.copernic.backendeasytraza.repository.AlbaraClientRepository;
import cat.copernic.backendeasytraza.repository.LotProveidorRepository;
import lombok.RequiredArgsConstructor;

/**
 * Servei encarregat de generar la traçabilitat d'un lot de proveïdor.
 * Permet:
 * <ul>
 * <li>Obtenir el lot origen</li>
 * <li>Localitzar els albarans de client relacionats</li>
 * <li>Construir una llista de TrazaDTO amb informació detallada</li>
 * </ul>
 *
 * Aquest servei només consulta i transforma dades; no modifica l'estat del
 * sistema.
 */
@Service
@RequiredArgsConstructor
public class TracabilitatService {

    private static final Logger logger = LoggerFactory.getLogger(TracabilitatService.class);

    private final LotProveidorRepository lotRepo;
    private final AlbaraClientRepository albaraRepo;

    /**
     * Obté la traçabilitat completa d'un lot, incloent tots els albarans de client
     * que han utilitzat productes derivats d'aquest lot.
     *
     * @param idLot ID del lot de proveïdor
     * @return Llista de TrazaDTO amb informació detallada de cada moviment
     */
    public List<TrazaDTO> getTrazabilidadByLot(Long idLot) {

        logger.info("Generant traçabilitat per al lot {}", idLot);

        LotProveidor lot = lotRepo.findById(idLot)
                .orElseThrow(() -> new LotProveidorNoTrobatException("Lot amb id " + idLot + " no trobat"));

        LocalDate inici = lot.getDataObertura();
        LocalDate fi = lot.getDataTancament();

        List<AlbaraClient> albarans = obtenirAlbaransAssociats(inici, fi);

        return albarans.stream()
                .flatMap(albara -> albara.getLinies().stream()
                        .map(linia -> new TrazaDTO(
                                linia.getProducte().getNomProducte(),
                                linia.getQuantitat(),
                                albara.getClient().getNom() + " " + albara.getClient().getCognom(),
                                albara.getId(),
                                albara.getDataProduccio())))
                .collect(Collectors.toList());
    }

    /**
     * Obté els albarans de client associats al període d'activitat del lot.
     *
     * @param inici Data d'obertura del lot
     * @param fi    Data de tancament del lot (pot ser null)
     * @return Llista d'albarans de client
     */
    private List<AlbaraClient> obtenirAlbaransAssociats(LocalDate inici, LocalDate fi) {

        if (fi == null) {
            logger.info("Lot obert. Cercant albarans des de {}", inici);
            return albaraRepo.findByDataProduccioGreaterThanEqual(inici);
        }

        logger.info("Cercant albarans entre {} i {}", inici, fi);
        return albaraRepo.findByDataProduccioBetween(inici, fi);
    }
}
