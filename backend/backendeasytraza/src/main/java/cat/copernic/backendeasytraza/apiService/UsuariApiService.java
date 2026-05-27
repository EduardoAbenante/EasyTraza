package cat.copernic.backendeasytraza.apiService;

import java.util.List;

import cat.copernic.backendeasytraza.dto.UsuariCreateDTO;
import cat.copernic.backendeasytraza.dto.UsuariDTO;

import retrofit2.Call;
import retrofit2.http.*;

public interface UsuariApiService {

    String BASE_URL = "/rest/usuaris/";

    @GET(BASE_URL + "read/all")
    Call<List<UsuariDTO>> findAll();

    @GET(BASE_URL + "{id}")
    Call<UsuariDTO> findById(@Path("id") Long id);

    @PUT(BASE_URL + "{id}")
    Call<UsuariDTO> update(@Path("id") Long id, @Body UsuariCreateDTO dto);

}
