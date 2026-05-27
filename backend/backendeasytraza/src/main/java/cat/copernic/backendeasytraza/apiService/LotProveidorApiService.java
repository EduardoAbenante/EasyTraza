package cat.copernic.backendeasytraza.apiService;

import java.util.List;

import cat.copernic.backendeasytraza.dto.LotObrirPreviewDTO;
import cat.copernic.backendeasytraza.dto.LotProveidorDTO;

import retrofit2.Call;
import retrofit2.http.*;

public interface LotProveidorApiService {

    String BASE_URL = "/rest/lot-proveidor/";

    @GET(BASE_URL + "read/all")
    Call<List<LotProveidorDTO>> findAll();

    @GET(BASE_URL + "{id}")
    Call<LotProveidorDTO> findById(@Path("id") Long id);

    @GET(BASE_URL + "{id}/preobrir")
    Call<LotObrirPreviewDTO> preObrir(@Path("id") Long id);

    @POST(BASE_URL + "{id}/obrir")
    Call<Void> obrir(@Path("id") Long id);

    @POST(BASE_URL + "{id}/tancar")
    Call<Void> tancar(@Path("id") Long id);

    @GET(BASE_URL + "read/by-materia/{idMateria}")
    Call<List<LotProveidorDTO>> findByMateria(@Path("idMateria") Long idMateria);

}
