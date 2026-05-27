/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package cat.copernic.backendeasytraza.repository;

import cat.copernic.backendeasytraza.entities.Proveidor;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

/**
 *
 * @author eduab
 */
@Repository
public interface ProveidorRepository extends JpaRepository<Proveidor, Long> {
    boolean existsByNomProveidor(String nomProveidor);

    boolean existsByCif(String cif);

    boolean findByNomProveidor(String nomProveidor);

    boolean existsByNomProveidorAndIdNot(String nomProveidor, Long id);

    List<Proveidor> findAllByOrderByNomProveidor();
    boolean existsByCifAndIdNot(String cif, Long id);

    @Query("""
            SELECT p FROM Proveidor p
            WHERE (:nomProveidor IS NULL OR lower(p.nomProveidor) LIKE lower(concat('%', :nomProveidor, '%')))
            AND (:cif IS NULL OR lower(p.cif) LIKE lower(concat('%', :cif, '%')))
            AND (:adreca IS NULL OR lower(p.adreca) LIKE lower(concat('%', :adreca, '%')))
            ORDER BY p.nomProveidor
            """)
    List<Proveidor> filtrarProveidors(String nomProveidor, String cif, String adreca);

}
