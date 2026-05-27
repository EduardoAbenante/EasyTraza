package cat.copernic.backendeasytraza.business;

import cat.copernic.backendeasytraza.dto.ClientCreateDTO;
import cat.copernic.backendeasytraza.dto.ClientDTO;
import cat.copernic.backendeasytraza.entities.Client;
import cat.copernic.backendeasytraza.exceptions.client.ClientCreacioException;
import cat.copernic.backendeasytraza.exceptions.client.ClientEmailJaExisteixException;
import cat.copernic.backendeasytraza.exceptions.client.ClientNifJaExisteixException;
import cat.copernic.backendeasytraza.exceptions.client.ClientNoTrobatException;
import cat.copernic.backendeasytraza.mapper.ClientMapper;
import cat.copernic.backendeasytraza.repository.ClientRepository;
import java.util.ArrayList;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

/**
 * Servei encarregat de gestionar les operacions CRUD dels clients.
 *
 * <p>
 * Inclou:
 * </p>
 * <ul>
 * <li>Creació de clients amb validació d'email i NIF únics</li>
 * <li>Consulta individual i llistat complet</li>
 * <li>Actualització amb comprovació de duplicats</li>
 * <li>Eliminació amb validació d'existència</li>
 * </ul>
 */
@Service
public class ClientService {

    private static final Logger logger = LoggerFactory.getLogger(ClientService.class);

    @Autowired
    private ClientRepository clientRepository;

    @Autowired
    private ClientMapper clientMapper;

    /**
     * Crea un nou client després de validar email i NIF únics.
     *
     * @param dto dades del client a crear
     * @return client creat en format DTO
     *
     * @throws ClientEmailJaExisteixException si l'email ja existeix
     * @throws ClientNifJaExisteixException   si el NIF ja existeix
     * @throws ClientCreacioException         si hi ha un error de persistència
     */
    public ClientDTO addClient(ClientCreateDTO dto) {

        logger.info("Creant client email={}, nif={}", dto.getEmail(), dto.getNif());

        Client nou = clientMapper.toEntity(dto);
        logger.debug("Entity mapejada: {}", nou);

        validarEmailUnic(nou.getEmail(), null);
        validarNifUnic(nou.getNif(), null);

        try {
            Client saved = clientRepository.save(nou);
            logger.info("Client guardat id={}", saved.getId());
            return clientMapper.toDTO(saved);

        } catch (DataIntegrityViolationException e) {
            logger.error("Constraint violation", e);
            throw new ClientCreacioException("error.client.creacio", e);
        }
    }

    /**
     * Retorna un client pel seu ID.
     *
     * @param id identificador del client
     * @return client en format DTO
     *
     * @throws ClientNoTrobatException si no existeix
     */
    public ClientDTO getClient(Long id) {

        logger.info("Obtenint client amb id {}", id);

        Client client = getClientEntity(id);
        return clientMapper.toDTO(client);
    }

    /**
     * Retorna tots els clients ordenats per nom.
     *
     * @return llista de clients en format DTO
     */
    public List<ClientDTO> getAllClients() {

        logger.info("Obtenint tots els clients");

        List<Client> llista = clientRepository.findAllByOrderByNomAsc();
        List<ClientDTO> result = new ArrayList<>();

        for (Client c : llista) {
            result.add(clientMapper.toDTO(c));
        }

        logger.info("Obtinguts {} clients", result.size());
        return result;
    }

    public List<ClientDTO> getAllClients(String id, String nom, String cognom, String email, String nif) {
        logger.info("Filtrant clients -> id={}, nom={}, cognom={}, email={}, nif={}", id, nom, cognom, email, nif);

        List<Client> clients = clientRepository.filtrarClients(id, nom, cognom, email, nif);
        List<ClientDTO> dtos = new ArrayList<>();
        for (Client c : clients) {
            dtos.add(clientMapper.toDTO(c));
        }
        return dtos;
    }

    /**
     * Actualitza un client existent, validant email i NIF si han canviat.
     *
     * @param id  identificador del client
     * @param dto noves dades del client
     * @return client actualitzat en format DTO
     *
     * @throws ClientEmailJaExisteixException si el nou email ja existeix
     * @throws ClientNifJaExisteixException   si el nou NIF ja existeix
     * @throws ClientNoTrobatException        si el client no existeix
     */
    public ClientDTO updateClient(Long id, ClientCreateDTO dto) {

        logger.info("Actualitzant client id={}", id);

        Client actual = getClientEntity(id);
        logger.debug("Client actual: {}", actual);

        Client novesDades = clientMapper.toEntity(dto);
        logger.debug("Dades noves: {}", novesDades);

        if (!actual.getEmail().equals(novesDades.getEmail())) {
            logger.info("Email canviat {} → {}", actual.getEmail(), novesDades.getEmail());
            validarEmailUnic(novesDades.getEmail(), id);
            actual.setEmail(novesDades.getEmail());
        }

        if (!actual.getNif().equals(novesDades.getNif())) {
            logger.info("NIF canviat {} → {}", actual.getNif(), novesDades.getNif());
            validarNifUnic(novesDades.getNif(), id);
            actual.setNif(novesDades.getNif());
        }

        actual.setNom(novesDades.getNom());
        actual.setCognom(novesDades.getCognom());
        actual.setTelefon(novesDades.getTelefon());
        actual.setObservacions(novesDades.getObservacions());

        Client saved = clientRepository.save(actual);
        logger.info("Client actualitzat id={}", saved.getId());

        return clientMapper.toDTO(saved);
    }

    /**
     * Elimina un client pel seu ID.
     *
     * @param id identificador del client
     *
     * @throws ClientNoTrobatException si no existeix
     */
    public void deleteClient(Long id) {

        logger.info("Eliminant client amb id {}", id);

        if (!clientRepository.existsById(id)) {
            throw new ClientNoTrobatException("error.client.no.trobat");
        }

        clientRepository.deleteById(id);
        logger.info("Client eliminat correctament");
    }

    /**
     * Obté l'entitat Client pel seu ID.
     *
     * @param id identificador del client
     * @return entitat Client
     *
     * @throws ClientNoTrobatException si no existeix
     */
    private Client getClientEntity(Long id) {
        return clientRepository.findById(id)
                .orElseThrow(() -> new ClientNoTrobatException("error.client.no.trobat"));
    }

    /**
     * Valida que l'email no existeixi a un altre client.
     */
    private void validarEmailUnic(String email, Long idActual) {

        boolean existeix = (idActual == null)
                ? clientRepository.existsByEmail(email)
                : clientRepository.existsByEmailAndIdNot(email, idActual);

        if (existeix) {
            throw new ClientEmailJaExisteixException("error.client.email.duplicat");
        }
    }

    /**
     * Valida que el NIF no existeixi a un altre client.
     */
    private void validarNifUnic(String nif, Long idActual) {

        boolean existeix = (idActual == null)
                ? clientRepository.existsByNif(nif)
                : clientRepository.existsByNifAndIdNot(nif, idActual);

        if (existeix) {
            throw new ClientNifJaExisteixException("error.client.nif.duplicat");
        }
    }
}
