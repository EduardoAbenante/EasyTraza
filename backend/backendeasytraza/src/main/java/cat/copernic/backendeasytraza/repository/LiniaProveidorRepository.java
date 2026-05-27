package cat.copernic.backendeasytraza.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import cat.copernic.backendeasytraza.entities.LiniaProveidor;

@Repository
public interface LiniaProveidorRepository extends JpaRepository<LiniaProveidor, Long> {

}
