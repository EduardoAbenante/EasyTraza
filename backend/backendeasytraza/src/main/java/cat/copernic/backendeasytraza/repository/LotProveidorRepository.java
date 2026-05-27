package cat.copernic.backendeasytraza.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import cat.copernic.backendeasytraza.entities.LotProveidor;
import cat.copernic.backendeasytraza.entities.MateriaPrimera;
import cat.copernic.backendeasytraza.enums.EstatLot;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface LotProveidorRepository extends JpaRepository<LotProveidor, Long> {

    boolean existsByIdLot(String idLot);

    LotProveidor findByIdLot(String idLot);

    List<LotProveidor> findByActiuTrue();

    List<LotProveidor> findByEstatAndMateriaPrimera(EstatLot estat, MateriaPrimera materiaPrimera);

    Optional<LotProveidor> findByIdLotAndMateriaPrimera(
            String idLot,
            MateriaPrimera materiaPrimera
    );

    boolean existsByIdLotAndMateriaPrimera(
            String idLot,
            MateriaPrimera materiaPrimera
    );

    List<LotProveidor> findByMateriaPrimeraId(Long idMateria);

        @Query("""
        SELECT l FROM LotProveidor l
        WHERE (:idLot IS NULL OR l.idLot LIKE %:idLot%)
        AND (:estat IS NULL OR l.estat = :estat)
        AND (:materia IS NULL OR l.materiaPrimera.nomMateria LIKE %:materia%)
        AND (:dataInici IS NULL OR l.dataObertura >= :dataInici)
        AND (:dataFi IS NULL OR l.dataObertura <= :dataFi)
        """)
        List<LotProveidor> filtrarLots(String idLot, EstatLot estat,
                String materia, LocalDate dataInici, LocalDate dataFi);


}
