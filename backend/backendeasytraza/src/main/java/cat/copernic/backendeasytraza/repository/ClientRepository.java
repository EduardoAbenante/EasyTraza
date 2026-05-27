package cat.copernic.backendeasytraza.repository;

import cat.copernic.backendeasytraza.entities.Client;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface ClientRepository extends JpaRepository<Client, Long> {

    boolean existsByNif(String nif);
    boolean existsByNifAndIdNot(String nif, Long id);
    boolean existsByEmail(String email);
    boolean existsByEmailAndIdNot(String email, Long id);
    List<Client> findAllByOrderByNomAsc();
    boolean existsByNomAndCognom(String nom, String cognom);
    boolean existsByNomAndCognomAndIdNot(String nom, String cognom, Long id);

    @Query("""
            SELECT c FROM Client c
            WHERE (:id IS NULL OR str(c.id) LIKE %:id%)
            AND (:nom IS NULL OR lower(c.nom) LIKE lower(concat('%', :nom, '%')))
            AND (:cognom IS NULL OR lower(c.cognom) LIKE lower(concat('%', :cognom, '%')))
            AND (:email IS NULL OR lower(c.email) LIKE lower(concat('%', :email, '%')))
            AND (:nif IS NULL OR lower(c.nif) LIKE lower(concat('%', :nif, '%')))
            ORDER BY c.nom
            """)
    List<Client> filtrarClients(String id, String nom, String cognom, String email, String nif);
}