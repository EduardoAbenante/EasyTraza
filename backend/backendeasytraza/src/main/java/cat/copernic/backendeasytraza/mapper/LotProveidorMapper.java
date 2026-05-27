package cat.copernic.backendeasytraza.mapper;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import cat.copernic.backendeasytraza.business.MateriaPrimeraService;
import cat.copernic.backendeasytraza.dto.LotProveidorCreateDTO;
import cat.copernic.backendeasytraza.dto.LotProveidorDTO;
import cat.copernic.backendeasytraza.entities.LotProveidor;
import cat.copernic.backendeasytraza.entities.MateriaPrimera;

@Component
public class LotProveidorMapper {

    @Autowired
    private MateriaPrimeraService materiaService;


    public LotProveidor toEntity(LotProveidorCreateDTO dto) {

        LotProveidor lot = new LotProveidor();

        lot.setIdLot(dto.getIdLot());
        lot.setQuantitat(dto.getQuantitat());
        lot.setEstat(dto.getEstat());
        lot.setActiu(dto.isActiu());

        MateriaPrimera mp = materiaService.getMateriaEntity(dto.getMateriaPrimeraId());
        lot.setMateriaPrimera(mp);

        lot.setDataObertura(dto.getDataObertura());
        lot.setDataCaducitat(dto.getDataCaducitat());
        lot.setDataTancament(dto.getDataTancament());

        return lot;
    }


    public LotProveidorDTO toDTO(LotProveidor lot) {

        LotProveidorDTO dto = new LotProveidorDTO();

        dto.setId(lot.getId());
        dto.setIdLot(lot.getIdLot());
        dto.setQuantitat(lot.getQuantitat());
        dto.setEstat(lot.getEstat() != null ? lot.getEstat().name() : null);

        dto.setMateriaPrimeraId(lot.getMateriaPrimera().getId());
        dto.setMateriaPrimeraNom(lot.getMateriaPrimera().getNomMateria());

        dto.setActiu(lot.isActiu());

        dto.setDataObertura(lot.getDataObertura());
        dto.setDataCaducitat(lot.getDataCaducitat());
        dto.setDataTancament(lot.getDataTancament());

        return dto;
    }


    public void updateEntityFromDTO(LotProveidorCreateDTO dto, LotProveidor lot) {

        lot.setIdLot(dto.getIdLot());
        lot.setQuantitat(dto.getQuantitat());
        lot.setEstat(dto.getEstat());
        lot.setActiu(dto.isActiu());

        MateriaPrimera mp = materiaService.getMateriaEntity(dto.getMateriaPrimeraId());
        lot.setMateriaPrimera(mp);

        lot.setDataObertura(dto.getDataObertura());
        lot.setDataCaducitat(dto.getDataCaducitat());
        lot.setDataTancament(dto.getDataTancament());
    }

        public List<LotProveidorDTO> toDTOList(List<LotProveidor> lots) {
        return lots.stream()
                   .map(this::toDTO)
                   .toList();
    }

}
