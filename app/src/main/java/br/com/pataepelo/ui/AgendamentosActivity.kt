package br.com.pataepelo.ui

import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.recyclerview.widget.LinearLayoutManager
import br.com.pataepelo.R
import br.com.pataepelo.adapter.AgendamentoAdapter
import br.com.pataepelo.databinding.ActivityAgendamentosBinding
import br.com.pataepelo.model.Agendamento
import br.com.pataepelo.model.Catalogo

class AgendamentosActivity : TelaComBanco() {
    private lateinit var binding: ActivityAgendamentosBinding
    private val adapter = AgendamentoAdapter { agendamento, data ->
        confirmarCancelamento(agendamento, data)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAgendamentosBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.listaAgendamentos.layoutManager = LinearLayoutManager(this)
        binding.listaAgendamentos.adapter = adapter
        binding.btnVoltarAgendamentos.setOnClickListener { finish() }
        binding.btnNovoAgendamento.setOnClickListener {
            startActivity(Intent(this, ServicosActivity::class.java))
        }
    }

    override fun onResume() {
        super.onResume()
        carregarAgendamentos()
    }

    private fun carregarAgendamentos() {
        consultar({ it.agenda().listar() }) { agendamentos ->
            adapter.mostrar(agendamentos)
            binding.txtAgendaVazia.visibility = if (agendamentos.isEmpty()) View.VISIBLE else View.GONE
        }
    }

    private fun confirmarCancelamento(agendamento: Agendamento, data: String) {
        val servico = nomeServico(agendamento)
        AlertDialog.Builder(this)
            .setTitle(R.string.agenda_cancelar_titulo)
            .setMessage(getString(R.string.agenda_cancelar_mensagem, servico, agendamento.petNome, data, agendamento.hora))
            .setNegativeButton(R.string.agenda_manter, null)
            .setPositiveButton(R.string.agenda_cancelar_confirmar) { _, _ ->
                consultar({ it.agenda().cancelar(agendamento.id) > 0 }) { removido ->
                    val mensagem = if (removido) R.string.agenda_cancelado else R.string.agenda_nao_encontrado
                    Toast.makeText(this, mensagem, Toast.LENGTH_SHORT).show()
                    carregarAgendamentos()
                }
            }
            .show()
    }

    private fun nomeServico(agendamento: Agendamento): String {
        val servico = Catalogo.buscar(agendamento.servicoId)
        return if (servico == null) agendamento.servicoNome else getString(servico.nome)
    }
}
