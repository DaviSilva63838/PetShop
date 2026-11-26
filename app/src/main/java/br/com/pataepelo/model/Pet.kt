package br.com.pataepelo.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "pets")
data class Pet(
    val nome: String,
    val especie: String,
    val tutor: String,
    val imagemUri: String? = null,
    @PrimaryKey(autoGenerate = true) val id: Long = 0
)
