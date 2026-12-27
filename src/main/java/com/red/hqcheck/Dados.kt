package com.red.hqcheck

import android.content.Context
import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Entity
data class Hq(
    @PrimaryKey val titulo: String = "",
    val ano: Int = 0,
    val categoria: String = "",
    val status: Int = 0, // 0 não lida, 1 lendo, 2 concluída
    val atualizado: Long = 0,
    val lidaEm: Long? = null
)

@Dao
interface HqDao {
    @Query("SELECT * FROM Hq ORDER BY ano, titulo") fun todas(): Flow<List<Hq>>
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun salvar(hq: Hq)
    @Query("DELETE FROM Hq") suspend fun limpar()
}

@Database(entities = [Hq::class], version = 1, exportSchema = false)
abstract class Banco : RoomDatabase() {
    abstract fun dao(): HqDao
    companion object {
        fun abrir(c: Context) = Room.databaseBuilder(c, Banco::class.java, "hq.db").build()
    }
}
