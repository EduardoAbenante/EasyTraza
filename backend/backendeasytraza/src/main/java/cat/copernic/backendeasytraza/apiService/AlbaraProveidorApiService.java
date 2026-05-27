package cat.copernic.backendeasytraza.apiService;


import cat.copernic.backendeasytraza.dto.AlbaraProveidorCreateDTO;
import cat.copernic.backendeasytraza.dto.AlbaraProveidorDTO;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.Path;

public interface AlbaraProveidorApiService {

    final String BASE_URL = "/rest/albara/";

    @POST(BASE_URL + "create")
    Call<AlbaraProveidorDTO> create(@Body AlbaraProveidorCreateDTO dto);

    @GET(BASE_URL + "read/all")
    Call<List<AlbaraProveidorDTO>> findAll();

    @GET(BASE_URL + "{id}")
    Call<AlbaraProveidorDTO> findById(@Path("id") Long id);

    @POST(BASE_URL + "update/{id}")
    Call<AlbaraProveidorDTO> update(
            @Path("id") Long id,
            @Body AlbaraProveidorCreateDTO dto
    );

    @POST(BASE_URL + "delete/{id}")
    Call<Void> delete(@Path("id") Long id);
}