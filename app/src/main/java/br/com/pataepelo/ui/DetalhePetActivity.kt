package br.com.pataepelo.ui

import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import br.com.pataepelo.R
import br.com.pataepelo.adapter.mostrarFoto
import br.com.pataepelo.databinding.ActivityDetalhePetBinding

class DetalhePetActivity : TelaComBanco() {
    private lateinit var binding: ActivityDetalhePetBinding
    private val petId by lazy { intent.getLongExtra("pet_id", 0) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDetalhePetBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.voltar.setOnClickListener { finish() }
        binding.editar.setOnClickListener {
            startActivity(Intent(this, CadastroActivity::class.java).putExtra("pet_id", petId))
        }
        binding.excluir.setOnClickListener {
            AlertDialog.Builder(this)
                .setMessage(R.string.pet_excluir_pergunta)
                .setNegativeButton(android.R.string.cancel, null)
                .setPositiveButton(R.string.pet_excluir) { _, _ ->
                    consultar({ it.pets().excluir(petId) }) { finish() }
                }
                .show()
        }
    }

    override fun onResume() {
        super.onResume()
        consultar({ it.pets().buscar(petId) }) { pet ->
            if (pet == null) {
                finish()
            } else {
                binding.nome.text = pet.nome
                binding.tutor.text = getString(R.string.pet_tutor_detalhe, pet.tutor)
                val especies = resources.getStringArray(R.array.especies)
                binding.especie.text = especies[if (pet.especie == "Gato") 1 else 0]
                mostrarFoto(binding.foto, pet.imagemUri)
            }
        }
    }
}
