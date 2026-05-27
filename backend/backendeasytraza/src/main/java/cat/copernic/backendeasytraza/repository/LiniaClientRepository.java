package cat.copernic.backendeasytraza.repository;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import cat.copernic.backendeasytraza.entities.LiniaClient;

public interface LiniaClientRepository extends JpaRepository<LiniaClient, Long> {

    List<LiniaClient> findByAlbaraId(Long albaraId);

    @Query("""
        SELECT DAY(l.albara.dataProduccio) AS dia, SUM(l.quantitat) AS total
        FROM LiniaClient l
        WHERE l.albara.dataProduccio BETWEEN :inici AND :fi
        AND (:producteId IS NULL OR l.producte.id = :producteId)
        GROUP BY DAY(l.albara.dataProduccio)
        ORDER BY dia
    """)
    List<Object[]> findQuantitatPerDia(LocalDate inici, LocalDate fi, Long producteId);

}