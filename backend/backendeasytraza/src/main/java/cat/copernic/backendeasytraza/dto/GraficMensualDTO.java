package cat.copernic.backendeasytraza.dto;

import java.util.List;

import lombok.Data;

@Data
public class GraficMensualDTO {
    private List<Integer> dies;
    private List<Double> quantitats;
    private Double totalMes;
    private String nomProducte;
}
