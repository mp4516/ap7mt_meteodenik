package cz.utb.meteodenik.data

import androidx.room.*
import cz.utb.meteodenik.model.*
import kotlinx.coroutines.flow.Flow
import kotlinx.serialization.json.Json

@Entity(tableName = "cities")
data class SavedCity(
    @PrimaryKey val id: Int,
    val name: String,
    val area: String,
    val latitude: Double,
    val longitude: Double,
    val weather: Weather? = null
) {
    fun toCity() = City(Place(id, name, area, latitude, longitude), weather)
}

class WeatherConverter {
    @TypeConverter fun encode(value: Weather?): String? = value?.let { Json.encodeToString(Weather.serializer(), it) }
    @TypeConverter fun decode(value: String?): Weather? = value?.let { Json.decodeFromString(Weather.serializer(), it) }
}

@Dao
interface CityDao {
    @Query("SELECT * FROM cities ORDER BY name COLLATE NOCASE, area, id")
    fun observeCities(): Flow<List<SavedCity>>
    @Query("SELECT * FROM cities ORDER BY id") suspend fun getCities(): List<SavedCity>
    @Query("SELECT * FROM cities WHERE id = :id") suspend fun getCity(id: Int): SavedCity?
    @Insert(onConflict = OnConflictStrategy.IGNORE) suspend fun add(city: SavedCity): Long
    @Query("DELETE FROM cities WHERE id = :id") suspend fun remove(id: Int)
    @Query("UPDATE cities SET weather = :weather WHERE id = :id")
    suspend fun updateWeather(id: Int, weather: Weather): Int
}

@Database(entities = [SavedCity::class], version = 1, exportSchema = true)
@TypeConverters(WeatherConverter::class)
abstract class CityDatabase: RoomDatabase() {
    abstract fun cities(): CityDao
}
