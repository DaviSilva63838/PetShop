package br.com.pataepelo.model

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "agendamentos", indices = [Index(value = ["data", "hora"], unique = true)])
// Guardamos o nome do pet e o serviço para preservar o histórico do agendamento.
data class Agendamento(
    @PrimaryKey val id: String,
    val petNome: String,
    val servicoId: Int,
    val servicoNome: String,
    val preco: Int,
    val data: String, // Formato usado para salvar: yyyy-MM-dd.
    val hora: String // Formato usado para salvar: HH:mm.
)
