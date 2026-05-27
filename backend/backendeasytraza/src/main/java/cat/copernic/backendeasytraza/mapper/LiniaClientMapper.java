package cat.copernic.backendeasytraza.mapper;

import cat.copernic.backendeasytraza.dto.LiniaClientDTO;
import cat.copernic.backendeasytraza.entities.LiniaClient;

public class LiniaClientMapper {

    public static LiniaClientDTO toDTO(LiniaClient linia) {

        LiniaClientDTO dto = new LiniaClientDTO();

        dto.setId(linia.getId());

        dto.setProducteId(linia.getProducte().getId());

        dto.setNomProducte(linia.getProducte().getNomProducte());

        dto.setQuantitat(linia.getQuantitat());

        return dto;
    }
}