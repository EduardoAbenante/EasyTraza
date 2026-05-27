package cat.copernic.backendeasytraza.repository;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import cat.copernic.backendeasytraza.entities.AlbaraProveidor;

public interface AlbaraProveidorRepository extends JpaRepository<AlbaraProveidor, Long> {
    boolean findByProveidor(String proveidor);

    List<AlbaraProveidor> findByProveidorId(Long proveidorId);

        @Query("""
            SELECT a FROM AlbaraProveidor a
            WHERE (:id IS NULL OR str(a.id) LIKE %:id%)
            AND (:proveidor IS NULL OR lower(a.proveidor.nomProveidor) LIKE lower(concat('%', :proveidor, '%')))
            AND (:materia IS NULL OR exists (SELECT l FROM a.linies l WHERE lower(l.lot.materiaPrimera.nomMateria) LIKE lower(concat('%', :materia, '%'))))
            AND (:dataInici IS NULL OR a.dataRecepcio >= :dataInici)
            AND (:dataFi IS NULL OR a.dataRecepcio <= :dataFi)
            ORDER BY a.dataRecepcio DESC
            """)
        List<AlbaraProveidor> filtrarAlbarans(String id, String proveidor, String materia, LocalDate dataInici, LocalDate dataFi);

}
