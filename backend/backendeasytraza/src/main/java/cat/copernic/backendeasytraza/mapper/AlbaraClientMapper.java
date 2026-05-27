package cat.copernic.backendeasytraza.mapper;

import java.util.stream.Collectors;

import org.springframework.stereotype.Component;

import cat.copernic.backendeasytraza.dto.AlbaraClientDTO;
import cat.copernic.backendeasytraza.entities.AlbaraClient;

@Component
public class AlbaraClientMapper {

    public static AlbaraClientDTO toDTO(AlbaraClient albara) {

        AlbaraClientDTO dto = new AlbaraClientDTO();

        dto.setId(albara.getId());

        dto.setClientId(albara.getClient().getId());

        dto.setClientNom(
                albara.getClient().getNom() + " "
                + albara.getClient().getCognom()
        );

        dto.setClientNif(albara.getClient().getNif());

        dto.setDataProduccio(albara.getDataProduccio());

        dto.setEstat(albara.getEstat());

        dto.setLinies(
                albara.getLinies()
                        .stream()
                        .map(LiniaClientMapper::toDTO)
                        .collect(Collectors.toList())
        );

        return dto;
    }
}