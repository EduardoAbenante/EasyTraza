package cat.copernic.backendeasytraza.apiService;

import cat.copernic.backendeasytraza.dto.ProveidorCreateDTO;
import cat.copernic.backendeasytraza.dto.ProveidorDTO;
import java.util.List;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.Path;

public interface ProveidorApiService {

    final String BASE_URL = "/rest/proveidor/";

    @GET(BASE_URL + "read/all")
    Call<List<ProveidorDTO>> findAll();

    @GET(BASE_URL + "read/byId/{id}")
    Call<ProveidorDTO> findById(@Path("id") Long id);

    @POST(BASE_URL + "create")
    Call<ProveidorDTO> create(@Body ProveidorCreateDTO dto);

    @POST(BASE_URL + "update/{id}")
    Call<ProveidorDTO> update(
            @Path("id") Long id,
            @Body ProveidorCreateDTO dto
    );

    @POST(BASE_URL + "delete/{id}")
    Call<Void> delete(@Path("id") Long id);
}