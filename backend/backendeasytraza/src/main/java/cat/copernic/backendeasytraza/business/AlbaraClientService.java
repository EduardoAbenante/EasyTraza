package cat.copernic.backendeasytraza.business;

import java.util.ArrayList;
import java.util.List;
import cat.copernic.backendeasytraza.dto.AlbaraClientCreateDTO;
import cat.copernic.backendeasytraza.dto.AlbaraClientDTO;
import cat.copernic.backendeasytraza.dto.LiniaClientCreateDTO;
import cat.copernic.backendeasytraza.entities.AlbaraClient;
import cat.copernic.backendeasytraza.entities.Client;
import cat.copernic.backendeasytraza.entities.LiniaClient;
import cat.copernic.backendeasytraza.entities.Producte;
import cat.copernic.backendeasytraza.enums.EstatAlbaraClient;
import cat.copernic.backendeasytraza.exceptions.albara.AlbaraJaExisteixException;
import cat.copernic.backendeasytraza.exceptions.albara.AlbaraJaTancatException;
import cat.copernic.backendeasytraza.exceptions.albara.AlbaraNoEsPotEliminarException;
import cat.copernic.backendeasytraza.exceptions.albara.AlbaraNoTrobatException;
import cat.copernic.backendeasytraza.exceptions.client.ClientNoTrobatException;
import cat.copernic.backendeasytraza.exceptions.producte.ProducteNoTrobatException;
import cat.copernic.backendeasytraza.mapper.AlbaraClientMapper;
import cat.copernic.backendeasytraza.repository.AlbaraClientRepository;
import cat.copernic.backendeasytraza.repository.ClientRepository;
import cat.copernic.backendeasytraza.repository.ProducteRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.time.LocalDate;

/**
 * Servei encarregat de gestionar els albarans de client.
 * <p>
 * Funcionalitats principals:
 * <ul>
 * <li>Creació d'albarans amb línies</li>
 * <li>Actualització d'albarans existents</li>
 * <li>Tancament d'albarans</li>
 * <li>Consulta i eliminació</li>
 * <li>Validació d'unicitat per client i data</li>
 * </ul>
 */
@Service
public class AlbaraClientService {

    private static final Logger logger = LoggerFactory.getLogger(AlbaraClientService.class);

    @Autowired
    private AlbaraClientRepository albaraRepository;

    @Autowired
    private ClientRepository clientRepository;

    @Autowired
    private ProducteRepository producteRepository;

    /**
     * Crea un nou albarà de client amb totes les seves línies.
     *
     * @param dto dades necessàries per crear l'albarà i les seves línies
     * @return l'albarà creat en format DTO
     *
     * @throws ClientNoTrobatException   si el client no existeix
     * @throws ProducteNoTrobatException si algun producte de les línies no existeix
     * @throws AlbaraJaExisteixException si ja existeix un albarà per al mateix
     *                                   client i data
     */
    public AlbaraClientDTO createAlbara(AlbaraClientCreateDTO dto) {

        logger.info("Creant albarà clientId={}", dto.getClientId());

        Client client = clientRepository.findById(dto.getClientId())
                .orElseThrow(() -> new ClientNoTrobatException("error.client.no.trobat"));

        validarUnicitatAlbara(client.getNif(), dto.getDataProduccio());

        AlbaraClient albara = new AlbaraClient();
        albara.setClient(client);
        albara.setDataProduccio(dto.getDataProduccio());
        albara.setEstat(EstatAlbaraClient.NO_LLIURAT);

        List<LiniaClient> linies = new ArrayList<>();

        for (LiniaClientCreateDTO liniaDTO : dto.getLinies()) {

            Producte producte = producteRepository.findById(liniaDTO.getProducteId())
                    .orElseThrow(() -> new ProducteNoTrobatException("error.producte.no.trobat"));

            LiniaClient linia = new LiniaClient();
            linia.setAlbara(albara);
            linia.setProducte(producte);
            linia.setQuantitat(liniaDTO.getQuantitat());

            linies.add(linia);
        }

        albara.setLinies(linies);

        AlbaraClient saved = albaraRepository.save(albara);

        logger.info("Albarà creat id={}", saved.getId());

        return AlbaraClientMapper.toDTO(saved);
    }

    /**
     * Actualitza un albarà existent amb noves dades i línies.
     *
     * @param id  identificador de l'albarà a modificar
     * @param dto dades noves de l'albarà
     * @return l'albarà actualitzat en format DTO
     *
     * @throws ClientNoTrobatException   si el client indicat no existeix
     * @throws ProducteNoTrobatException si algun producte de les línies no existeix
     * @throws AlbaraNoTrobatException   si l'albarà no existeix
     */
    public AlbaraClientDTO updateAlbara(Long id, AlbaraClientCreateDTO dto) {

        logger.info("Actualitzant albarà id={}", id);

        AlbaraClient albara = getAlbaraEntity(id);

        Client client = clientRepository.findById(dto.getClientId())
                .orElseThrow(() -> new ClientNoTrobatException("error.client.no.trobat"));

        albara.setClient(client);

        if (dto.getDataProduccio() != null) {
            albara.setDataProduccio(dto.getDataProduccio());
        }

        albara.getLinies().clear();

        for (LiniaClientCreateDTO l : dto.getLinies()) {

            Producte producte = producteRepository.findById(l.getProducteId())
                    .orElseThrow(() -> new ProducteNoTrobatException("error.producte.no.trobat"));

            LiniaClient linia = new LiniaClient();
            linia.setAlbara(albara);
            linia.setProducte(producte);
            linia.setQuantitat(l.getQuantitat());

            albara.getLinies().add(linia);
        }

        AlbaraClient saved = albaraRepository.save(albara);

        logger.info("Albarà actualitzat id={}", saved.getId());

        return AlbaraClientMapper.toDTO(saved);
    }

    /**
     * Marca un albarà com a lliurat.
     *
     * @param id identificador de l'albarà
     * @return l'albarà tancat en format DTO
     *
     * @throws AlbaraJaTancatException si l'albarà ja estava lliurat
     * @throws AlbaraNoTrobatException si l'albarà no existeix
     */
    public AlbaraClientDTO tancarAlbara(Long id) {

        AlbaraClient albara = getAlbaraEntity(id);

        if (albara.getEstat() == EstatAlbaraClient.LLIURAT) {
            throw new AlbaraJaTancatException("error.albara.ja.tancat");
        }

        albara.setEstat(EstatAlbaraClient.LLIURAT);

        AlbaraClient saved = albaraRepository.save(albara);

        logger.info("Albarà tancat id={}", id);

        return AlbaraClientMapper.toDTO(saved);
    }

    /**
     * Obté un albarà pel seu ID.
     *
     * @param id identificador de l'albarà
     * @return l'albarà en format DTO
     *
     * @throws AlbaraNoTrobatException si no existeix
     */
    public AlbaraClientDTO getAlbara(Long id) {

        logger.info("Obtenint albarà id={}", id);

        AlbaraClient albara = getAlbaraEntity(id);

        return AlbaraClientMapper.toDTO(albara);
    }

    /**
     * Retorna tots els albarans existents.
     *
     * @return llista de tots els albarans en format DTO
     */
    public List<AlbaraClientDTO> getAllAlbarans() {

        logger.info("Obtenint tots els albarans");

        List<AlbaraClient> llista = albaraRepository.findAll();

        List<AlbaraClientDTO> result = new ArrayList<>();

        for (AlbaraClient a : llista) {
            result.add(AlbaraClientMapper.toDTO(a));
        }

        return result;
    }

    /** Retorna albarans filtrats segons paràmetres opcionals. */
    public List<AlbaraClientDTO> getAllAlbarans(String id, String client, LocalDate dataInici, LocalDate dataFi, EstatAlbaraClient estat) {

        List<AlbaraClient> llista = albaraRepository.filtrarAlbarans(id, client, estat, dataInici, dataFi);

        List<AlbaraClientDTO> result = new ArrayList<>();

        for (AlbaraClient a : llista) {
            result.add(AlbaraClientMapper.toDTO(a));
        }

        return result;
    }

    /**
     * Elimina un albarà si no està lliurat.
     *
     * @param id identificador de l'albarà
     *
     * @throws AlbaraNoEsPotEliminarException si l'albarà està lliurat
     * @throws AlbaraNoTrobatException        si no existeix
     */
    public void deleteAlbara(Long id) {

        logger.info("Eliminant albarà id={}", id);

        AlbaraClient albara = getAlbaraEntity(id);

        if (albara.getEstat() == EstatAlbaraClient.LLIURAT) {
            logger.warn("Intent eliminació albarà lliurat id={}", id);
            throw new AlbaraNoEsPotEliminarException("error.albara.no.es.pot.eliminar");
        }

        albaraRepository.delete(albara);

        logger.info("Albarà eliminat");
    }

    /**
     * Obté l'entitat d'un albarà pel seu ID.
     *
     * @param id identificador de l'albarà
     * @return entitat AlbaraClient
     *
     * @throws AlbaraNoTrobatException si no existeix
     */
    private AlbaraClient getAlbaraEntity(Long id) {
        return albaraRepository.findById(id)
                .orElseThrow(() -> new AlbaraNoTrobatException("error.albara.no.trobat"));
    }

    /**
     * Valida que no existeixi un albarà amb el mateix NIF i data.
     *
     * @param nif  NIF del client
     * @param data data de producció
     *
     * @throws AlbaraJaExisteixException si ja existeix un albarà per aquest client
     *                                   i data
     */
    private void validarUnicitatAlbara(String nif, java.time.LocalDate data) {
        if (albaraRepository.findByClientNifAndDataProduccio(nif, data).isPresent()) {
            throw new AlbaraJaExisteixException("error.albara.ja.existeix");
        }
    }
}
