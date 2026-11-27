package br.com.pataepelo.ui

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import androidx.recyclerview.widget.LinearLayoutManager
import br.com.pataepelo.adapter.ServicoAdapter
import br.com.pataepelo.databinding.ActivityServicosBinding
import br.com.pataepelo.model.Catalogo

class ServicosActivity : Activity() {
    private lateinit var binding: ActivityServicosBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityServicosBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.botaoVoltar.setOnClickListener { finish() }
        binding.listaServicos.layoutManager = LinearLayoutManager(this)
        binding.listaServicos.adapter = ServicoAdapter(Catalogo.servicos) { servico ->
            startActivity(Intent(this, AgendaActivity::class.java).putExtra("servico_id", servico.id))
        }
    }
}
