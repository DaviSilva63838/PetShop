package br.com.pataepelo.model

import br.com.pataepelo.R
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.format.DateTimeParseException

object RegrasAgendamento {
    // Cada atendimento ocupa uma hora, com intervalo de almoço das 12h às 14h.
    val horarios = listOf("09:00", "10:00", "11:00", "14:00", "15:00", "16:00")

    fun erro(data: String, hora: String, agora: LocalDateTime = LocalDateTime.now()): Int? {
        if (data.isBlank()) return R.string.erro_data_vazia
        if (hora !in horarios) return R.string.erro_hora

        val dataEscolhida = try {
            LocalDate.parse(data)
        } catch (erro: DateTimeParseException) {
            return R.string.erro_data_invalida
        }

        val atendimento = dataEscolhida.atTime(LocalTime.parse(hora))
        if (!atendimento.isAfter(agora)) {
            return R.string.erro_data_passada
        }
        return null
    }

    fun horarioOcupado(agendamentos: List<Agendamento>, data: String, hora: String): Boolean {
        return agendamentos.any { it.data == data && it.hora == hora }
    }
}
