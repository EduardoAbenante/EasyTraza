package cat.copernic.backendeasytraza.repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import cat.copernic.backendeasytraza.entities.AlbaraClient;
import cat.copernic.backendeasytraza.enums.EstatAlbaraClient;

public interface AlbaraClientRepository extends JpaRepository<AlbaraClient, Long> {

    List<AlbaraClient> findByClientId(Long clientId);

    Optional<AlbaraClient> findByClientNifAndDataProduccio(String nif, LocalDate dataProduccio);

    List<AlbaraClient> findByDataProduccioBetween(LocalDate inici, LocalDate fi);

    List<AlbaraClient> findByDataProduccioGreaterThanEqual(LocalDate inici);

    @Query("""
            SELECT a FROM AlbaraClient a
            WHERE (:id IS NULL OR str(a.id) LIKE %:id%)
            AND (:client IS NULL OR lower(a.client.nom) LIKE lower(concat('%', :client, '%')) OR lower(a.client.cognom) LIKE lower(concat('%', :client, '%')))
            AND (:estat IS NULL OR a.estat = :estat)
            AND (:dataInici IS NULL OR a.dataProduccio >= :dataInici)
            AND (:dataFi IS NULL OR a.dataProduccio <= :dataFi)
            ORDER BY a.dataProduccio DESC
            """)
    List<AlbaraClient> filtrarAlbarans(String id, String client, EstatAlbaraClient estat, LocalDate dataInici, LocalDate dataFi);

}