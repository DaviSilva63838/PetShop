package br.com.pataepelo.data

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.Update
import br.com.pataepelo.model.Agendamento
import br.com.pataepelo.model.Pet
import java.util.concurrent.Executors

@Dao
interface PetDao {
    @Query("SELECT * FROM pets ORDER BY nome COLLATE NOCASE, id")
    fun listar(): List<Pet>

    @Query("SELECT * FROM pets WHERE id = :id")
    fun buscar(id: Long): Pet?

    @Insert
    fun inserir(pet: Pet): Long

    @Update
    fun atualizar(pet: Pet): Int

    @Query("DELETE FROM pets WHERE id = :id")
    fun excluir(id: Long): Int
}

@Dao
interface AgendaDao {
    @Query("SELECT * FROM agendamentos ORDER BY data, hora")
    fun listar(): List<Agendamento>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    fun inserir(agendamento: Agendamento): Long

    @Query("DELETE FROM agendamentos WHERE id = :id")
    fun cancelar(id: String): Int
}

@Database(entities = [Pet::class, Agendamento::class], version = 1, exportSchema = false)
abstract class Banco : RoomDatabase() {
    abstract fun pets(): PetDao
    abstract fun agenda(): AgendaDao

    companion object {
        val fila = Executors.newSingleThreadExecutor()
        private var instancia: Banco? = null

        @Synchronized
        fun abrir(contexto: Context): Banco {
            instancia?.let { return it }
            val app = contexto.applicationContext
            val banco = Room.databaseBuilder(app, Banco::class.java, "pataepelo.db").build()
            val preferencias = app.getSharedPreferences("pataepelo", Context.MODE_PRIVATE)
            if (!preferencias.getBoolean("migrado_room", false)) {
                try {
                    banco.runInTransaction {
                        if (banco.pets().listar().isEmpty()) {
                            PetStorage(app).carregar()?.let { banco.pets().inserir(it) }
                        }
                        AgendaStorage(app).listar().forEach { banco.agenda().inserir(it) }
                    }
                    preferencias.edit().putBoolean("migrado_room", true).commit()
                } catch (erro: RuntimeException) {
                    banco.close()
                    throw erro
                }
            }
            instancia = banco
            return banco
        }
    }
}
