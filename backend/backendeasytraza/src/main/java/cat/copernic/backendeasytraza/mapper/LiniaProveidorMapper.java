package cat.copernic.backendeasytraza.mapper;

import org.springframework.stereotype.Component;

import cat.copernic.backendeasytraza.dto.LiniaProveidorCreateDTO;
import cat.copernic.backendeasytraza.dto.LiniaProveidorDTO;
import cat.copernic.backendeasytraza.entities.LiniaProveidor;

@Component
public class LiniaProveidorMapper {

    // DTO → ENTITY
    public LiniaProveidor toEntity(LiniaProveidorCreateDTO dto) {

        if (dto == null)
            return null;

        LiniaProveidor entity = new LiniaProveidor();

        entity.setQuantitat(dto.getQuantitat());
        entity.setUnitat(dto.getUnitat());

        return entity;
    }

    // ENTITY → DTO
    public LiniaProveidorDTO toDTO(LiniaProveidor entity) {

        if (entity == null)
            return null;

        LiniaProveidorDTO dto = new LiniaProveidorDTO();

        dto.setId(entity.getId());

        dto.setQuantitat(entity.getQuantitat());
        dto.setUnitat(entity.getUnitat());

        if (entity.getLot() != null) {

            dto.setIdLot(entity.getLot().getIdLot());

            if (entity.getLot().getMateriaPrimera() != null) {
                dto.setMateriaPrimeraId(entity.getLot().getMateriaPrimera().getId());
                dto.setMateriaPrimeraNom(entity.getLot().getMateriaPrimera().getNomMateria());
            }

            if (entity.getLot().getDataCaducitat() != null) {
                dto.setDataCaducitat(entity.getLot().getDataCaducitat().toString());
            }
        }

        return dto;
    }
}