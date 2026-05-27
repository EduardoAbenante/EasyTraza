package cat.copernic.backendeasytraza.business;

import cat.copernic.backendeasytraza.dto.ProveidorCreateDTO;
import cat.copernic.backendeasytraza.dto.ProveidorDTO;
import cat.copernic.backendeasytraza.entities.Proveidor;
import cat.copernic.backendeasytraza.exceptions.proveidor.ProveidorJaExisteixException;
import cat.copernic.backendeasytraza.exceptions.proveidor.ProveidorNoTrobatException;
import cat.copernic.backendeasytraza.exceptions.proveidor.ProveidorCreacioException;
import cat.copernic.backendeasytraza.mapper.ProveidorMapper;
import cat.copernic.backendeasytraza.repository.ProveidorRepository;

import java.util.ArrayList;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

/**
 * Servei encarregat de gestionar les operacions de negoci relacionades amb els
 * proveïdors.
 *
 * <p>
 * Inclou:
 * </p>
 * <ul>
 * <li>Creació, actualització i eliminació</li>
 * <li>Validació de nom i CIF únics</li>
 * <li>Conversió entre entitats i DTOs</li>
 * </ul>
 */
@Service
public class ProveidorService {

    private static final Logger logger = LoggerFactory.getLogger(ProveidorService.class);

    @Autowired
    private ProveidorRepository proveidorRepo;

    @Autowired
    private ProveidorMapper proveidorMapper;

    /**
     * Crea un nou proveïdor després de validar que el nom i el CIF no existeixen.
     *
     * @param dto dades del nou proveïdor
     * @return proveïdor creat en format DTO
     *
     * @throws ProveidorJaExisteixException si el nom o el CIF ja existeixen
     * @throws ProveidorCreacioException    si hi ha un error de persistència
     */
    public ProveidorDTO addProveidor(ProveidorCreateDTO dto) {

        Proveidor nou = proveidorMapper.toEntity(dto);
        logger.info("Creant proveïdor {}", nou.getNomProveidor());

        validarNomICifUnics(nou.getNomProveidor(), nou.getCif(), null);

        try {
            Proveidor guardat = proveidorRepo.save(nou);
            return proveidorMapper.toDTO(guardat);

        } catch (DataIntegrityViolationException e) {
            logger.error("Error de integritat creant proveïdor {}", nou.getNomProveidor(), e);
            throw new ProveidorCreacioException("error.proveidor.creacio", e);
        }
    }

    /**
     * Obté un proveïdor pel seu ID.
     *
     * @param id identificador del proveïdor
     * @return proveïdor en format DTO
     *
     * @throws ProveidorNoTrobatException si no existeix
     */
    public ProveidorDTO getProveidor(Long id) {
        logger.info("Obtenint proveïdor amb id {}", id);
        Proveidor proveidor = getProveidorEntity(id);
        return proveidorMapper.toDTO(proveidor);
    }

    /**
     * Retorna tots els proveïdors ordenats pel nom.
     *
     * @return llista de proveïdors en format DTO
     */
    public List<ProveidorDTO> getAllProveidors() {
        logger.info("Obtenint tots els proveïdors");

        List<Proveidor> llista = proveidorRepo.findAllByOrderByNomProveidor();
        logger.info("Obtinguts {} proveïdors", llista.size());

        List<ProveidorDTO> dtos = new ArrayList<>();
        for (Proveidor p : llista) {
            dtos.add(proveidorMapper.toDTO(p));
        }

        return dtos;
    }

    public List<ProveidorDTO> getAllProveidors(String nomProveidor, String cif, String adreca) {
        logger.info("Filtrant proveidors -> nomProveidor={}, cif={}, adreca={}", nomProveidor, cif, adreca);

        List<Proveidor> proveidors = proveidorRepo.filtrarProveidors(nomProveidor, cif, adreca);
        List<ProveidorDTO> dtos = new ArrayList<>();
        for (Proveidor p : proveidors) {
            dtos.add(proveidorMapper.toDTO(p));
        }
        return dtos;
    }

    /**
     * Actualitza un proveïdor existent.
     *
     * @param id  identificador del proveïdor
     * @param dto noves dades
     * @return proveïdor actualitzat en format DTO
     *
     * @throws ProveidorJaExisteixException si el nom o el CIF ja existeixen
     * @throws ProveidorNoTrobatException   si no existeix
     */
    public ProveidorDTO updateProveidor(Long id, ProveidorCreateDTO dto) {

        logger.info("Actualitzant proveïdor amb id {}", id);

        Proveidor actual = getProveidorEntity(id);
        Proveidor novesDades = proveidorMapper.toEntity(dto);

        if (novesDades.getNomProveidor() != null
                && !novesDades.getNomProveidor().isBlank()
                && !novesDades.getNomProveidor().equals(actual.getNomProveidor())) {

            validarNomUnic(novesDades.getNomProveidor(), id);
            actual.setNomProveidor(novesDades.getNomProveidor().trim());
        }

        if (novesDades.getAdreca() != null
                && !novesDades.getAdreca().equals(actual.getAdreca())) {
            actual.setAdreca(novesDades.getAdreca().trim());
        }

        if (novesDades.getAnotacions() != null
                && !novesDades.getAnotacions().equals(actual.getAnotacions())) {
            actual.setAnotacions(novesDades.getAnotacions().trim());
        }

        Proveidor guardat = proveidorRepo.save(actual);
        return proveidorMapper.toDTO(guardat);
    }

    /**
     * Elimina un proveïdor pel seu ID.
     *
     * @param id identificador del proveïdor
     *
     * @throws ProveidorNoTrobatException si no existeix
     */
    public void deleteProveidor(Long id) {

        logger.info("Eliminant proveïdor {}", id);

        if (!proveidorRepo.existsById(id)) {
            throw new ProveidorNoTrobatException("error.proveidor.no.trobat");
        }

        proveidorRepo.deleteById(id);
        logger.info("Proveïdor {} eliminat correctament", id);
    }

    /**
     * Obté l'entitat Proveïdor associada a l'ID indicat.
     *
     * @param id identificador del proveïdor
     * @return entitat Proveïdor
     *
     * @throws ProveidorNoTrobatException si no existeix
     */
    public Proveidor getProveidorEntity(Long id) {
        return proveidorRepo.findById(id)
                .orElseThrow(() -> new ProveidorNoTrobatException("error.proveidor.no.trobat"));
    }

    /**
     * Valida que el nom i el CIF siguin únics dins del sistema.
     *
     * @param nom      nom del proveïdor
     * @param cif      CIF del proveïdor
     * @param idActual id del proveïdor actual (null si és creació)
     *
     * @throws ProveidorJaExisteixException si algun valor ja existeix
     */
    private void validarNomICifUnics(String nom, String cif, Long idActual) {

        if (idActual == null) {
            if (proveidorRepo.existsByNomProveidor(nom) && proveidorRepo.existsByCif(cif)) {
                throw new ProveidorJaExisteixException("error.proveidor.nom.i.cif.duplicats");
            }
        }

        validarNomUnic(nom, idActual);
        validarCifUnic(cif, idActual);
    }

    private void validarNomUnic(String nom, Long idActual) {
        boolean existeix = (idActual == null)
                ? proveidorRepo.existsByNomProveidor(nom)
                : proveidorRepo.existsByNomProveidorAndIdNot(nom, idActual);

        if (existeix) {
            throw new ProveidorJaExisteixException("error.proveidor.nom.duplicat");
        }
    }

    private void validarCifUnic(String cif, Long idActual) {
        boolean existeix = (idActual == null)
                ? proveidorRepo.existsByCif(cif)
                : proveidorRepo.existsByCifAndIdNot(cif, idActual);

        if (existeix) {
            throw new ProveidorJaExisteixException("error.proveidor.cif.duplicat");
        }
    }
}
