package cat.copernic.backendeasytraza.mapper;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Component;

import cat.copernic.backendeasytraza.dto.AlbaraProveidorCreateDTO;
import cat.copernic.backendeasytraza.dto.AlbaraProveidorDTO;
import cat.copernic.backendeasytraza.entities.AlbaraProveidor;
import cat.copernic.backendeasytraza.entities.LiniaProveidor;
import cat.copernic.backendeasytraza.enums.EstatLot;

@Component
public class AlbaraProveidorMapper {

    private final LiniaProveidorMapper liniaMapper;

    public AlbaraProveidorMapper(LiniaProveidorMapper liniaMapper) {
        this.liniaMapper = liniaMapper;
    }

    public AlbaraProveidorDTO toDTO(AlbaraProveidor entity) {

        if (entity == null)
            return null;

        AlbaraProveidorDTO dto = new AlbaraProveidorDTO();

        dto.setId(entity.getId());
        dto.setDataRecepcio(entity.getDataRecepcio());

        if (entity.getProveidor() != null) {
            dto.setProveidorId(entity.getProveidor().getId());
            dto.setProveidorNom(entity.getProveidor().getNomProveidor());
        }

        if (entity.getLinies() != null) {
            dto.setLinies(
                    entity.getLinies()
                            .stream()
                            .map(liniaMapper::toDTO)
                            .collect(Collectors.toList()));
        }

        boolean editable = entity.getLinies().stream()
                .map(LiniaProveidor::getLot)
                .noneMatch(lot ->
                        lot.getEstat() == EstatLot.OBERT ||
                        lot.getEstat() == EstatLot.TANCAT
                );

        dto.setEditable(editable);

        return dto;
    }

    public AlbaraProveidor toEntity(AlbaraProveidorCreateDTO dto) {

        if (dto == null)
            return null;

        AlbaraProveidor entity = new AlbaraProveidor();

        entity.setDataRecepcio(dto.getDataRecepcio());

        if (dto.getLinies() != null) {

            List<LiniaProveidor> linies = dto.getLinies()
                    .stream()
                    .map(liniaMapper::toEntity)
                    .collect(Collectors.toList());

            linies.forEach(l -> l.setAlbara(entity));

            entity.setLinies(linies);
        }

        return entity;
    }
}
