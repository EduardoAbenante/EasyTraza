package cat.copernic.backendeasytraza.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import cat.copernic.backendeasytraza.dto.ProducteDTO;
import cat.copernic.backendeasytraza.entities.Producte;

/**
 *
 * @author eduab
 */
@Repository
public interface ProducteRepository extends JpaRepository<Producte, Long> {
    boolean existsByNomProducte (String nomMateriaPrimera);
    boolean findByNomProducte (String nomMateriaPrimera);
    boolean existsByNomProducteAndIdNot(String nomMateriaPrimera, Long id);
    List<Producte> findAllByOrderByNomProducte();
    
    @Query("""
            SELECT p FROM Producte p
            WHERE (:id IS NULL OR str(p.id) LIKE %:id%)
            AND (:nomProducte IS NULL OR lower(p.nomProducte) LIKE lower(concat('%', :nomProducte, '%')))
            AND (:descripcio IS NULL OR lower(p.descripcio) LIKE lower(concat('%', :descripcio, '%')))
            ORDER BY p.nomProducte
            """)
    List<Producte> filtrarProductes(String id, String nomProducte, String descripcio);
    
    @Query("SELECT p.nomProducte FROM Producte p WHERE p.id = :id")
    String findNomById(Long id);

    @Query("SELECT new cat.copernic.backendeasytraza.dto.ProducteDTO(p.id, p.nomProducte, p.descripcio) FROM Producte p")
    List<ProducteDTO> findAllProductesDTO();


}
