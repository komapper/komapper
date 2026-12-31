package integration.core

import kotlinx.serialization.KSerializer
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import org.komapper.core.spi.DataTypeConverter
import kotlin.reflect.KType
import kotlin.reflect.typeOf

@Serializable
public data class JsonAddress(val city: String, val street: String)

@Serializable
public data class JsonProfile(val name: String, val tags: List<String>)

public abstract class JsonConverter<T : Any>(
    override val exteriorType: KType,
    private val serializer: KSerializer<T>,
) : DataTypeConverter<T, String> {
    override val interiorType: KType = typeOf<String>()

    override fun unwrap(exterior: T): String {
        return Json.encodeToString(serializer, exterior)
    }

    override fun wrap(interior: String): T {
        return Json.decodeFromString(serializer, interior)
    }
}

public class JsonAddressConverter : JsonConverter<JsonAddress>(typeOf<JsonAddress>(), JsonAddress.serializer())

public class JsonProfileConverter : JsonConverter<JsonProfile>(typeOf<JsonProfile>(), JsonProfile.serializer())
