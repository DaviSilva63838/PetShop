package br.com.pataepelo.data

import br.com.pataepelo.model.Agendamento
import android.content.Context
import org.json.JSONArray
import org.json.JSONException

internal class AgendaStorage(context: Context) {
    private val preferencias = context.getSharedPreferences("pataepelo", Context.MODE_PRIVATE)

    fun listar(): List<Agendamento> {
        val texto = preferencias.getString("agendamentos", "[]") ?: "[]"
        val agendamentos = mutableListOf<Agendamento>()

        try {
            val lista = JSONArray(texto)
            for (i in 0 until lista.length()) {
                val item = lista.getJSONObject(i)
                agendamentos.add(
                    Agendamento(
                        id = item.getString("id"),
                        petNome = item.getString("petNome"),
                        servicoId = item.getInt("servicoId"),
                        servicoNome = item.getString("servicoNome"),
                        preco = item.getInt("preco"),
                        data = item.getString("data"),
                        hora = item.getString("hora")
                    )
                )
            }
        } catch (erro: JSONException) {
            // Não substituir dados que não puderam ser lidos por uma lista vazia.
            throw IllegalStateException("Não foi possível ler os agendamentos salvos.", erro)
        }

        return agendamentos.sortedWith(compareBy({ it.data }, { it.hora }))
    }
}
