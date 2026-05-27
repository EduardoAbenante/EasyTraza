/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package cat.copernic.backendeasytraza.repository;

import cat.copernic.backendeasytraza.entities.MateriaPrimera;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

/**
 *
 * @author eduab
 */
@Repository
public interface MateriaPrimeraRepository extends JpaRepository<MateriaPrimera, Long> {
    boolean existsByNomMateria (String nomMateriaPrimera);
    boolean findByNomMateria (String nomMateriaPrimera);
    boolean existsByNomMateriaAndIdNot(String nomMateriaPrimera, Long id);
    List<MateriaPrimera> findAllByOrderByNomMateria();

    @Query("""
            SELECT m FROM MateriaPrimera m
            WHERE (:id IS NULL OR str(m.id) LIKE %:id%)
            AND (:nomMateria IS NULL OR lower(m.nomMateria) LIKE lower(concat('%', :nomMateria, '%')))
            ORDER BY m.nomMateria
            """)
    List<MateriaPrimera> filtrarMateries(String id, String nomMateria);
}
