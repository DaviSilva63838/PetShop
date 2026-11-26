package br.com.pataepelo.data

import br.com.pataepelo.model.Pet
import android.content.Context

internal class PetStorage(context: Context) {
    private val preferencias = context.getSharedPreferences("pataepelo", Context.MODE_PRIVATE)

    fun carregar(): Pet? {
        val nome = preferencias.getString("pet_nome", null) ?: return null
        val especie = preferencias.getString("pet_especie", "Cachorro") ?: "Cachorro"
        val tutor = preferencias.getString("pet_tutor", "") ?: ""
        return Pet(nome, especie, tutor)
    }
}
