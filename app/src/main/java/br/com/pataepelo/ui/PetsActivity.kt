package br.com.pataepelo.ui

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.recyclerview.widget.LinearLayoutManager
import br.com.pataepelo.adapter.PetAdapter
import br.com.pataepelo.databinding.ActivityPetsBinding

class PetsActivity : TelaComBanco() {
    private lateinit var binding: ActivityPetsBinding
    private val adapter = PetAdapter { pet ->
        startActivity(Intent(this, DetalhePetActivity::class.java).putExtra("pet_id", pet.id))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityPetsBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.lista.layoutManager = LinearLayoutManager(this)
        binding.lista.adapter = adapter
        binding.novo.setOnClickListener { startActivity(Intent(this, CadastroActivity::class.java)) }
        binding.voltar.setOnClickListener { finish() }
    }

    override fun onResume() {
        super.onResume()
        consultar({ it.pets().listar() }) { pets ->
            adapter.mostrar(pets)
            binding.vazio.visibility = if (pets.isEmpty()) View.VISIBLE else View.GONE
        }
    }
}
