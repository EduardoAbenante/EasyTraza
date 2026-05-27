package cat.copernic.backendeasytraza.business;

import cat.copernic.backendeasytraza.dto.MateriaPrimeraCreateDTO;
import cat.copernic.backendeasytraza.dto.MateriaPrimeraDTO;
import cat.copernic.backendeasytraza.entities.MateriaPrimera;
import cat.copernic.backendeasytraza.exceptions.materiaPrimera.MateriaCreacioException;
import cat.copernic.backendeasytraza.exceptions.materiaPrimera.MateriaJaExisteix;
import cat.copernic.backendeasytraza.exceptions.materiaPrimera.MateriaPrimeraNoTrobadaException;
import cat.copernic.backendeasytraza.mapper.MateriaPrimeraMapper;
import cat.copernic.backendeasytraza.repository.MateriaPrimeraRepository;
import java.util.ArrayList;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

/**
 * Servei encarregat de gestionar les operacions de negoci relacionades amb les
 * matèries primeres.
 *
 * <p>
 * Inclou:
 * </p>
 * <ul>
 * <li>Creació, actualització i eliminació</li>
 * <li>Validació de nom únic</li>
 * <li>Conversió entre entitats i DTOs</li>
 * </ul>
 */
@Service
public class MateriaPrimeraService {

    private static final Logger logger = LoggerFactory.getLogger(MateriaPrimeraService.class);

    @Autowired
    private MateriaPrimeraRepository materiaRepo;

    @Autowired
    private MateriaPrimeraMapper materiaMapper;

    /**
     * Crea una nova matèria primera després de validar que el nom no existeix.
     *
     * @param dto dades de la nova matèria primera
     * @return matèria primera creada en format DTO
     *
     * @throws MateriaJaExisteix       si el nom ja existeix
     * @throws MateriaCreacioException si hi ha un error de persistència
     */
    public MateriaPrimeraDTO addMateria(MateriaPrimeraCreateDTO dto) {

        MateriaPrimera nova = materiaMapper.toEntity(dto);
        logger.info("Creant matèria primera {}", nova.getNomMateria());

        validarNomUnic(nova.getNomMateria(), null);

        try {
            MateriaPrimera guardada = materiaRepo.save(nova);
            return materiaMapper.toDTO(guardada);

        } catch (DataIntegrityViolationException e) {
            logger.error("Error de integritat creant matèria primera {}", nova.getNomMateria(), e);
            throw new MateriaCreacioException("error.materia.creacio", e);
        }
    }

    /**
     * Obté una matèria primera pel seu ID.
     *
     * @param id identificador de la matèria primera
     * @return matèria primera en format DTO
     *
     * @throws MateriaPrimeraNoTrobadaException si no existeix
     */
    public MateriaPrimeraDTO getMateria(Long id) {
        logger.info("Obtenint matèria primera amb id {}", id);
        MateriaPrimera materia = getMateriaEntity(id);
        return materiaMapper.toDTO(materia);
    }

    /**
     * Retorna totes les matèries primeres ordenades pel nom.
     *
     * @return llista de matèries primeres en format DTO
     */
    public List<MateriaPrimeraDTO> getAllMateries() {
        logger.info("Obtenint totes les matèries primeres");

        List<MateriaPrimera> llista = materiaRepo.findAllByOrderByNomMateria();
        logger.info("Obtingudes {} matèries primeres", llista.size());

        List<MateriaPrimeraDTO> dtos = new ArrayList<>();
        for (MateriaPrimera m : llista) {
            dtos.add(materiaMapper.toDTO(m));
        }

        return dtos;
    }

    public List<MateriaPrimeraDTO> getAllMateries(String id, String nomMateria) {
        logger.info("Filtrant matèries primeres -> id={}, nomMateria={}", id, nomMateria);

        List<MateriaPrimera> materies = materiaRepo.filtrarMateries(id, nomMateria);
        List<MateriaPrimeraDTO> dtos = new ArrayList<>();
        for (MateriaPrimera m : materies) {
            dtos.add(materiaMapper.toDTO(m));
        }
        return dtos;
    }

    /**
     * Actualitza una matèria primera existent.
     *
     * @param id  identificador de la matèria primera
     * @param dto noves dades
     * @return matèria primera actualitzada en format DTO
     *
     * @throws MateriaJaExisteix                si el nou nom ja existeix
     * @throws MateriaPrimeraNoTrobadaException si no existeix
     */
    public MateriaPrimeraDTO updateMateria(Long id, MateriaPrimeraCreateDTO dto) {

        logger.info("Actualitzant matèria primera amb id {}", id);

        MateriaPrimera actual = getMateriaEntity(id);
        MateriaPrimera novesDades = materiaMapper.toEntity(dto);

        if (!actual.getNomMateria().equals(novesDades.getNomMateria())) {
            validarNomUnic(novesDades.getNomMateria(), id);
            actual.setNomMateria(novesDades.getNomMateria());
        }

        MateriaPrimera guardada = materiaRepo.save(actual);
        return materiaMapper.toDTO(guardada);
    }

    /**
     * Elimina una matèria primera pel seu ID.
     *
     * @param id identificador de la matèria primera
     *
     * @throws MateriaPrimeraNoTrobadaException si no existeix
     */
    public void deleteMateria(Long id) {

        logger.info("Eliminant matèria primera {}", id);

        if (!materiaRepo.existsById(id)) {
            throw new MateriaPrimeraNoTrobadaException("error.materia.no.trobada");
        }

        materiaRepo.deleteById(id);
        logger.info("Matèria primera {} eliminada correctament", id);
    }

    /**
     * Obté l'entitat MateriaPrimera associada a l'ID indicat.
     *
     * @param id identificador de la matèria primera
     * @return entitat MateriaPrimera
     *
     * @throws MateriaPrimeraNoTrobadaException si no existeix
     */
    public MateriaPrimera getMateriaEntity(Long id) {
        return materiaRepo.findById(id)
                .orElseThrow(() -> new MateriaPrimeraNoTrobadaException("error.materia.no.trobada"));
    }

    /**
     * Valida que el nom de la matèria primera sigui únic dins del sistema.
     *
     * @param nom      nom de la matèria primera
     * @param idActual id de la matèria actual (null si és creació)
     *
     * @throws MateriaJaExisteix si el nom ja existeix
     */
    private void validarNomUnic(String nom, Long idActual) {

        boolean existeix = (idActual == null)
                ? materiaRepo.existsByNomMateria(nom)
                : materiaRepo.existsByNomMateriaAndIdNot(nom, idActual);

        if (existeix) {
            throw new MateriaJaExisteix("error.materia.ja.existeix");
        }
    }
}
