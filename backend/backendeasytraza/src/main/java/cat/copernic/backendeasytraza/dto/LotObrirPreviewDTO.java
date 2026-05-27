package cat.copernic.backendeasytraza.dto;

import lombok.Data;
import lombok.Getter;
import lombok.Setter;

@Data
@Getter
@Setter
public class LotObrirPreviewDTO {

    private boolean hiHaLotAnterior;

    private Long lotAnteriorId;

    private String lotAnteriorIdLot;

    private String materiaNom;

}
