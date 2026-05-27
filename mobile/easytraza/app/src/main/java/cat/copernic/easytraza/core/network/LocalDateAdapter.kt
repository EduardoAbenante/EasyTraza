package cat.copernic.easytraza.core.network

import android.os.Build
import androidx.annotation.RequiresApi
import com.google.gson.*
import java.lang.reflect.Type
import java.time.LocalDate

/**
 * Adaptador de Gson per convertir objectes [LocalDate] a JSON i viceversa.
 *
 * Aquest adaptador permet serialitzar dates en format ISO-8601 (`yyyy-MM-dd`)
 * i deserialitzar-les de nou a instàncies de [LocalDate]. És necessari perquè
 * Gson no ofereix suport natiu per al tipus `LocalDate`.
 */
class LocalDateAdapter : JsonSerializer<LocalDate>, JsonDeserializer<LocalDate> {

    /**
     * Serialitza un [LocalDate] a una representació JSON en format ISO-8601.
     *
     * @param src Data a serialitzar.
     * @param typeOfSrc Tipus original de l'objecte.
     * @param context Context de serialització de Gson.
     * @return Un [JsonPrimitive] amb la data en format text.
     */
    override fun serialize(
        src: LocalDate?,
        typeOfSrc: Type?,
        context: JsonSerializationContext?
    ): JsonElement {
        return JsonPrimitive(src.toString())
    }

    /**
     * Deserialitza una cadena ISO-8601 a un objecte [LocalDate].
     *
     * @param json Element JSON que conté la data en format text.
     * @param typeOfT Tipus objectiu de deserialització.
     * @param context Context de deserialització de Gson.
     * @return Una instància de [LocalDate] corresponent al valor del JSON.
     */
    @RequiresApi(Build.VERSION_CODES.O)
    override fun deserialize(
        json: JsonElement?,
        typeOfT: Type?,
        context: JsonDeserializationContext?
    ): LocalDate {
        return LocalDate.parse(json?.asString)
    }
}
