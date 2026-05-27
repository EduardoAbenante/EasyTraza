package cat.copernic.backendeasytraza.mapper;

import org.springframework.stereotype.Component;

import cat.copernic.backendeasytraza.dto.ProducteCreateDTO;
import cat.copernic.backendeasytraza.dto.ProducteDTO;
import cat.copernic.backendeasytraza.entities.Producte;

@Component
public class ProducteMapper {

    public ProducteDTO toDTO(Producte entity) {
        if (entity == null) {
            return null;
        }

        ProducteDTO dto = new ProducteDTO();

        dto.setId(entity.getId());
        dto.setNomProducte(entity.getNomProducte());
        dto.setDescripcio(entity.getDescripcio());

        return dto;
    }

    public Producte toEntity(ProducteCreateDTO dto) {
        if (dto == null) {
            return null;
        }

        Producte entity = new Producte();

        entity.setNomProducte(dto.getNomProducte());
        entity.setDescripcio(dto.getDescripcio());

        return entity;
    }
}