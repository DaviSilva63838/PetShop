package br.com.pataepelo.ui

import br.com.pataepelo.R
import br.com.pataepelo.model.Catalogo
import android.content.Intent
import android.app.Activity
import android.os.Bundle
import br.com.pataepelo.databinding.ItemServicoBinding
import br.com.pataepelo.databinding.ActivityServicosBinding
import android.widget.ImageView

class ServicosActivity : Activity() {
    private lateinit var binding: ActivityServicosBinding
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityServicosBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.botaoVoltar.setOnClickListener { finish() }

        val lista = binding.listaServicos
        for (servico in Catalogo.servicos) {
            val itemBinding = ItemServicoBinding.inflate(layoutInflater, lista, false)
            val imagem = when (servico.id) {
                1 -> R.drawable.pet_banho
                2 -> R.drawable.pet_tosa
                else -> R.drawable.pets_inicio
            }
            itemBinding.imagemServico.setImageResource(imagem)
            itemBinding.nomeServico.text = getString(servico.nome)
            itemBinding.descricaoServico.text = getString(servico.descricao)
            itemBinding.precoServico.text = getString(R.string.preco_formatado, servico.preco)
            val botaoAgendar = itemBinding.botaoAgendar
            botaoAgendar.text = getString(R.string.servico_agendar, getString(servico.nome).lowercase())
            botaoAgendar.setOnClickListener {
                val intent = Intent(this, AgendaActivity::class.java)
                intent.putExtra("servico_id", servico.id)
                startActivity(intent)
            }
            lista.addView(itemBinding.root)
        }
    }
}
