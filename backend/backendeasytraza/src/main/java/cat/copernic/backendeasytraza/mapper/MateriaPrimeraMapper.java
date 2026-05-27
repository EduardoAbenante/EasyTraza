package cat.copernic.backendeasytraza.mapper;

import org.springframework.stereotype.Component;

import cat.copernic.backendeasytraza.dto.MateriaPrimeraCreateDTO;
import cat.copernic.backendeasytraza.dto.MateriaPrimeraDTO;
import cat.copernic.backendeasytraza.entities.MateriaPrimera;

@Component
public class MateriaPrimeraMapper {

    public MateriaPrimeraDTO toDTO(MateriaPrimera entity) {
        if (entity == null) {
            return null;
        }

        MateriaPrimeraDTO dto = new MateriaPrimeraDTO();

        dto.setId(entity.getId());
        dto.setNomMateria(entity.getNomMateria());

        return dto;
    }

    public MateriaPrimera toEntity(MateriaPrimeraCreateDTO dto) {
        if (dto == null) {
            return null;
        }

        MateriaPrimera entity = new MateriaPrimera();

        entity.setNomMateria(dto.getNomMateria());

        // lots NO se mapea (igual que MapStruct)
        return entity;
    }
}