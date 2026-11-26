package br.com.pataepelo.model

import br.com.pataepelo.R

// Os preços são valores inteiros em reais.
data class Servico(
    val id: Int,
    val nome: Int,
    val descricao: Int,
    val preco: Int
)

object Catalogo {
    val servicos = listOf(
        Servico(1, R.string.servico_banho, R.string.servico_banho_descricao, 40),
        Servico(2, R.string.servico_tosa, R.string.servico_tosa_descricao, 50),
        Servico(3, R.string.servico_combo, R.string.servico_combo_descricao, 75)
    )

    fun buscar(id: Int): Servico? {
        return servicos.find { it.id == id }
    }
}
