package cat.copernic.easytraza.core.network

import android.os.Build
import android.util.Log
import androidx.annotation.RequiresApi
import cat.copernic.easytraza.core.datastore.SettingsDataStore
import cat.copernic.easytraza.core.session.SessionManager
import cat.copernic.easytraza.feature.albara.data.repository.remote.AlbaraApiService
import cat.copernic.easytraza.feature.lots.repository.remote.LotProveidorApiService
import cat.copernic.easytraza.feature.materiaPrimera.data.remote.MateriaPrimeraApiService
import cat.copernic.easytraza.feature.ocr.data.remote.OcrApiService
import cat.copernic.easytraza.feature.proveidor.data.remote.ProveidorApiService
import cat.copernic.easytraza.feature.usuari.data.remote.UsuariApiService
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Inject
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.Response
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.time.LocalDate
import javax.inject.Singleton

/**
 * Interceptor encarregat de substituir dinàmicament la IP base de totes les peticions.
 *
 * L'IP es recupera de [SettingsDataStore.serverIpFlow] i es manté en memòria
 * mitjançant la propietat [cachedIp]. Això permet canviar el servidor backend
 * sense reiniciar l'aplicació.
 *
 * @property settings DataStore que emet l'IP configurada per l'usuari.
 */
class BaseUrlInterceptor(
    private val settings: SettingsDataStore
) : Interceptor {

    /**
     * IP actual utilitzada per construir les URL de les peticions.
     *
     * Es marca com `@Volatile` per garantir visibilitat entre threads.
     */
    @Volatile
    private var cachedIp: String = "10.0.2.2"

    /**
     * Inicialitza la recollida del flux d'IP del servidor.
     *
     * Cada vegada que l'usuari modifica la IP, aquesta es reflecteix immediatament
     * en les peticions HTTP.
     */
    init {
        CoroutineScope(Dispatchers.IO).launch {
            settings.serverIpFlow.collect {
                if (it != null) {
                    cachedIp = it
                    Log.d("BaseUrlInterceptor", "🌐 IP actualitzada: $cachedIp")
                }
            }
        }
    }

    /**
     * Intercepta la petició i substitueix l'host i el port per la IP configurada.
     *
     * @param chain Cadena d'interceptors.
     * @return La resposta del servidor després de modificar la URL.
     */
    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()

        val newUrl = request.url.newBuilder()
            .host(cachedIp)
            .port(8080)
            .build()

        Log.d("API_CALL", "${request.method} $newUrl")
        Log.d("API_CALL", "Headers: ${request.headers}")

        val response = chain.proceed(
            request.newBuilder()
                .url(newUrl)
                .build()
        )

        Log.d("API_CALL", "⬅️ ${response.code} ${response.message}")
        Log.d("API_CALL", "URL FINAL: ${response.request.url}")

        return response
    }
}

/**
 * Interceptor que afegeix l'identificador de l'usuari autenticat a cada petició.
 *
 * Si hi ha un usuari loguejat, s'afegeix la capçalera `X-User-Id` amb el seu ID.
 * Això permet al backend identificar l'usuari que realitza la petició.
 *
 * @property sessionManager Gestor de sessió que conté el `userId` actual.
 */
class UserIdInterceptor @Inject constructor(
    private val sessionManager: SessionManager
) : Interceptor {

    /**
     * Afegeix la capçalera `X-User-Id` si hi ha un usuari autenticat.
     *
     * @param chain Cadena d'interceptors.
     * @return La resposta del servidor amb la capçalera afegida.
     */
    override fun intercept(chain: Interceptor.Chain): Response {
        val original = chain.request()
        val builder = original.newBuilder()

        sessionManager.userId?.let { id ->
            builder.addHeader("X-User-Id", id)
        }

        return chain.proceed(builder.build())
    }
}

/**
 * Mòdul de Hilt que proporciona les instàncies de Retrofit, OkHttp i els serveis API.
 *
 * Aquest objecte centralitza tota la configuració de xarxa de l'aplicació,
 * incloent interceptors, serialització i creació dels serveis remots.
 */
@Module
@InstallIn(SingletonComponent::class)
object RetrofitInstance {

    /**
     * Proporciona una instància configurada d'[OkHttpClient].
     *
     * Inclou:
     * - [BaseUrlInterceptor] per canviar la IP dinàmicament.
     * - [UserIdInterceptor] per afegir l'ID de l'usuari.
     * - [HttpLoggingInterceptor] per registrar el cos de les peticions.
     */
    @Provides
    @Singleton
    fun provideOkHttp(settings: SettingsDataStore, userIdInterceptor: UserIdInterceptor): OkHttpClient {

        val logging = HttpLoggingInterceptor { message ->
            Log.d("HTTP_BODY", message)
        }

        logging.level = HttpLoggingInterceptor.Level.BODY

        return OkHttpClient.Builder()
            .addInterceptor(BaseUrlInterceptor(settings))
            .addInterceptor(userIdInterceptor)
            .addInterceptor(logging)
            .build()
    }

    /**
     * Instància de Gson configurada amb l'adaptador de [LocalDate].
     */
    @RequiresApi(Build.VERSION_CODES.O)
    val gson: Gson = GsonBuilder()
        .registerTypeAdapter(LocalDate::class.java, LocalDateAdapter())
        .create()

    /**
     * Proporciona la instància principal de [Retrofit].
     *
     * @param okHttpClient Client HTTP configurat amb interceptors.
     */
    @RequiresApi(Build.VERSION_CODES.O)
    @Provides
    @Singleton
    fun provideRetrofit(okHttpClient: OkHttpClient): Retrofit {
        return Retrofit.Builder()
            .baseUrl("http://localhost/") // Obligatori encara que després es sobreescrigui
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create(gson))
            .build()
    }

    /** Proporciona el servei remot d'Albarans. */
    @Provides
    @Singleton
    fun provideAlbaraApiService(retrofit: Retrofit): AlbaraApiService =
        retrofit.create(AlbaraApiService::class.java)

    /** Proporciona el servei remot de Proveïdors. */
    @Provides
    @Singleton
    fun provideProveidorApiService(retrofit: Retrofit): ProveidorApiService =
        retrofit.create(ProveidorApiService::class.java)

    /** Proporciona el servei remot de Matèria Primera. */
    @Provides
    @Singleton
    fun provideMateriaPrimeraApiService(retrofit: Retrofit): MateriaPrimeraApiService =
        retrofit.create(MateriaPrimeraApiService::class.java)

    /** Proporciona el servei remot d'OCR. */
    @Provides
    @Singleton
    fun provideOcrApiService(retrofit: Retrofit): OcrApiService =
        retrofit.create(OcrApiService::class.java)

    /** Proporciona el servei remot de Lots de Proveïdor. */
    @Provides
    @Singleton
    fun provideLotProveidorApiService(retrofit: Retrofit): LotProveidorApiService =
        retrofit.create(LotProveidorApiService::class.java)

    /** Proporciona el servei remot d'Usuaris. */
    @Provides
    @Singleton
    fun provideUsuariApiService(retrofit: Retrofit): UsuariApiService =
        retrofit.create(UsuariApiService::class.java)
}
