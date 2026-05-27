package cat.copernic.backendeasytraza.mapper;

import org.springframework.stereotype.Component;

import cat.copernic.backendeasytraza.dto.UsuariCreateDTO;
import cat.copernic.backendeasytraza.dto.UsuariDTO;
import cat.copernic.backendeasytraza.entities.Usuari;

@Component
public class UsuariMapper {

    public UsuariDTO toDTO(Usuari entity) {
        if (entity == null) {
            return null;
        }

        UsuariDTO dto = new UsuariDTO();

        dto.setId(entity.getId());
        dto.setNomUsuari(entity.getNomUsuari());
        dto.setEsAdmin(Boolean.TRUE.equals(entity.getEsAdmin()));
        dto.setEmail(entity.getEmail());
        dto.setFoto(entity.getFoto()); 

        return dto;
    }

    public Usuari toEntity(UsuariCreateDTO dto) {
        if (dto == null) {
            return null;
        }

        Usuari entity = new Usuari();

        entity.setNomUsuari(dto.getNomUsuari());
        entity.setEsAdmin(dto.isEsAdmin());
        entity.setEmail(dto.getEmail());
        entity.setPassword(dto.getPassword());

        return entity;
    }
}
