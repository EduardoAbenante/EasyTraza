package cat.copernic.backendeasytraza.business;

import java.util.ArrayList;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import cat.copernic.backendeasytraza.dto.ProducteCreateDTO;
import cat.copernic.backendeasytraza.dto.ProducteDTO;
import cat.copernic.backendeasytraza.entities.Producte;
import cat.copernic.backendeasytraza.exceptions.producte.ProducteJaExisteixException;
import cat.copernic.backendeasytraza.exceptions.producte.ProducteNoTrobatException;
import cat.copernic.backendeasytraza.exceptions.producte.ProducteCreacioException;
import cat.copernic.backendeasytraza.mapper.ProducteMapper;
import cat.copernic.backendeasytraza.repository.ProducteRepository;

/**
 * Servei encarregat de gestionar les operacions de negoci relacionades amb els
 * productes.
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
public class ProducteService {

    private static final Logger logger = LoggerFactory.getLogger(ProducteService.class);

    @Autowired
    private ProducteRepository productRepo;

    @Autowired
    private ProducteMapper producteMapper;

    /**
     * Crea un nou producte després de validar que el nom no existeix.
     *
     * @param dto dades del nou producte
     * @return producte creat en format DTO
     *
     * @throws ProducteJaExisteixException si el nom ja existeix
     * @throws ProducteCreacioException    si hi ha un error de persistència
     */
    public ProducteDTO addProducte(ProducteCreateDTO dto) {

        Producte nou = producteMapper.toEntity(dto);
        logger.info("Creant producte {}", nou.getNomProducte());

        validarNomUnic(nou.getNomProducte(), null);

        try {
            Producte guardat = productRepo.save(nou);
            return producteMapper.toDTO(guardat);

        } catch (DataIntegrityViolationException e) {
            logger.error("Error de integritat creant producte {}", nou.getNomProducte(), e);
            throw new ProducteCreacioException("error.producte.creacio", e);
        }
    }

    /**
     * Obté un producte pel seu ID.
     *
     * @param id identificador del producte
     * @return producte en format DTO
     *
     * @throws ProducteNoTrobatException si no existeix
     */
    public ProducteDTO getProducte(Long id) {
        logger.info("Obtenint producte amb id {}", id);
        Producte producte = getProducteEntity(id);
        return producteMapper.toDTO(producte);
    }

    /**
     * Retorna tots els productes ordenats pel nom.
     *
     * @return llista de productes en format DTO
     */
    public List<ProducteDTO> getAllProductes() {
        logger.info("Obtenint tots els productes");

        List<Producte> llista = productRepo.findAllByOrderByNomProducte();
        logger.info("Obtinguts {} productes", llista.size());

        List<ProducteDTO> dtos = new ArrayList<>();
        for (Producte p : llista) {
            dtos.add(producteMapper.toDTO(p));
        }

        return dtos;
    }

    public List<ProducteDTO> getAllProductes(String id, String nomProducte, String descripcio) {
        logger.info("Filtrant productes -> id={}, nomProducte={}, descripcio={}", id, nomProducte, descripcio);

        List<Producte> productes = productRepo.filtrarProductes(id, nomProducte, descripcio);
        List<ProducteDTO> dtos = new ArrayList<>();
        for (Producte p : productes) {
            dtos.add(producteMapper.toDTO(p));
        }
        return dtos;
    }

    /**
     * Actualitza un producte existent.
     *
     * @param id  identificador del producte
     * @param dto noves dades
     * @return producte actualitzat en format DTO
     *
     * @throws ProducteJaExisteixException si el nou nom ja existeix
     * @throws ProducteNoTrobatException   si no existeix
     */
    public ProducteDTO updateProducte(Long id, ProducteCreateDTO dto) {

        logger.info("Actualitzant producte amb id {}", id);

        Producte actual = getProducteEntity(id);
        Producte novesDades = producteMapper.toEntity(dto);

        if (novesDades.getNomProducte() != null
                && !novesDades.getNomProducte().equals(actual.getNomProducte())) {

            validarNomUnic(novesDades.getNomProducte(), id);
            actual.setNomProducte(novesDades.getNomProducte());
        }

        if (novesDades.getDescripcio() != null
                && !novesDades.getDescripcio().equals(actual.getDescripcio())) {
            actual.setDescripcio(novesDades.getDescripcio());
        }

        Producte guardat = productRepo.save(actual);
        return producteMapper.toDTO(guardat);
    }

    /**
     * Elimina un producte pel seu ID.
     *
     * @param id identificador del producte
     *
     * @throws ProducteNoTrobatException si no existeix
     */
    public void deleteProducte(Long id) {

        logger.info("Eliminant producte {}", id);

        if (!productRepo.existsById(id)) {
            throw new ProducteNoTrobatException("error.producte.no.trobat");
        }

        productRepo.deleteById(id);
        logger.info("Producte {} eliminat correctament", id);
    }

    /**
     * Obté l'entitat Producte associada a l'ID indicat.
     *
     * @param id identificador del producte
     * @return entitat Producte
     *
     * @throws ProducteNoTrobatException si no existeix
     */
    private Producte getProducteEntity(Long id) {
        return productRepo.findById(id)
                .orElseThrow(() -> new ProducteNoTrobatException("error.producte.no.trobat"));
    }

    /**
     * Valida que el nom del producte sigui únic dins del sistema.
     *
     * @param nom      nom del producte
     * @param idActual id del producte actual (null si és creació)
     *
     * @throws ProducteJaExisteixException si el nom ja existeix
     */
    private void validarNomUnic(String nom, Long idActual) {

        boolean existeix = (idActual == null)
                ? productRepo.existsByNomProducte(nom)
                : productRepo.existsByNomProducteAndIdNot(nom, idActual);

        if (existeix) {
            throw new ProducteJaExisteixException("error.producte.ja.existeix");
        }
    }
}
