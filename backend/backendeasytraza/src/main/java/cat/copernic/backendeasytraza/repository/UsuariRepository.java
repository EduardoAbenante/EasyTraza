/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package cat.copernic.backendeasytraza.repository;

import cat.copernic.backendeasytraza.entities.Usuari;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

/**
 *
 * @author eduab
 */
@Repository
public interface UsuariRepository extends JpaRepository<Usuari, Long> {
    boolean existsByNomUsuari(String nomUsuari);
    boolean existsByEmail(String email);
    boolean existsByNomUsuariAndIdNot(String nomProveidor, Long id);
    boolean existsByEmailAndIdNot(String email, Long id);
    List<Usuari> findAllByOrderByNomUsuari();
    Optional<Usuari> findByEmail(String email);

    @Query("""
            SELECT u FROM Usuari u
            WHERE (:idUsuari IS NULL OR str(u.id) LIKE %:idUsuari%)
            AND (:nomUsuari IS NULL OR lower(u.nomUsuari) LIKE lower(concat('%', :nomUsuari, '%')))
            AND (:email IS NULL OR lower(u.email) LIKE lower(concat('%', :email, '%')))
            AND (:tipus IS NULL OR ((:tipus = 'ADMIN') AND u.esAdmin = true) OR ((:tipus <> 'ADMIN') AND u.esAdmin = false))
            ORDER BY u.nomUsuari
            """)
    List<Usuari> filtrarUsuaris(String idUsuari, String nomUsuari, String email, String tipus);
}
