package cat.copernic.backendeasytraza.dto;

import lombok.Data;

@Data
public class OcrLiniaDTO {

    private String idLot;

    private String materiaPrimeraNom;

    private Double quantitat;

    private String unitat;

    private String dataCaducitat;
}