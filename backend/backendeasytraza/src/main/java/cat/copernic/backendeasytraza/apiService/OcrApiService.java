package cat.copernic.backendeasytraza.apiService;

import cat.copernic.backendeasytraza.dto.OcrAlbaraDTO;
import okhttp3.MultipartBody;
import retrofit2.Call;
import retrofit2.http.Multipart;
import retrofit2.http.POST;
import retrofit2.http.Part;

public interface OcrApiService {

    String BASE_URL = "/rest/ocr/";

    @Multipart
    @POST(BASE_URL + "process")
    Call<OcrAlbaraDTO> processImage(
            @Part MultipartBody.Part file
    );
}
