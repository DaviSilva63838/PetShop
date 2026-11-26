package br.com.pataepelo.ui

import br.com.pataepelo.R
import android.content.ActivityNotFoundException
import android.widget.Toast
import android.content.Intent
import android.net.Uri
import android.app.Activity
import android.os.Bundle
import br.com.pataepelo.databinding.ActivityMainBinding

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.botaoAgendamentos.setOnClickListener {
            startActivity(Intent(this, AgendamentosActivity::class.java))
        }
        binding.botaoPet.setOnClickListener {
            startActivity(Intent(this, PetsActivity::class.java))
        }
        binding.botaoServicos.setOnClickListener {
            startActivity(Intent(this, ServicosActivity::class.java))
        }
        binding.botaoSite.setOnClickListener {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://box.petiko.com.br/"))
            try {
                startActivity(intent)
            } catch (_: ActivityNotFoundException) {
                Toast.makeText(this, R.string.erro_navegador, Toast.LENGTH_SHORT).show()
            }
        }
    }
}
