package cat.copernic.backendeasytraza.mapper;

import org.springframework.stereotype.Component;

import cat.copernic.backendeasytraza.dto.ProveidorCreateDTO;
import cat.copernic.backendeasytraza.dto.ProveidorDTO;
import cat.copernic.backendeasytraza.entities.Proveidor;

@Component
public class ProveidorMapper {

    public ProveidorDTO toDTO(Proveidor entity) {
        if (entity == null) {
            return null;
        }

        ProveidorDTO dto = new ProveidorDTO();

        dto.setId(entity.getId());
        dto.setNomProveidor(entity.getNomProveidor());
        dto.setCif(entity.getCif());
        dto.setAdreca(entity.getAdreca());
        dto.setAnotacions(entity.getAnotacions());

        return dto;
    }

    public Proveidor toEntity(ProveidorCreateDTO dto) {
        if (dto == null) {
            return null;
        }

        Proveidor entity = new Proveidor();

        entity.setNomProveidor(dto.getNomProveidor());
        entity.setCif(dto.getCif());
        entity.setAdreca(dto.getAdreca());
        entity.setAnotacions(dto.getAnotacions());

        // albarans NO se mapea (igual que MapStruct)
        return entity;
    }
}