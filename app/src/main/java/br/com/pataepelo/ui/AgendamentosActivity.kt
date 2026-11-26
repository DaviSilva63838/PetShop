package br.com.pataepelo.ui

import br.com.pataepelo.R
import br.com.pataepelo.model.Agendamento
import br.com.pataepelo.model.Catalogo
import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import br.com.pataepelo.databinding.ItemAgendamentoBinding
import br.com.pataepelo.databinding.ActivityAgendamentosBinding
import android.view.View
import android.widget.Toast
import java.time.LocalDate
import java.time.format.DateTimeFormatter

class AgendamentosActivity : TelaComBanco() {
    private lateinit var binding: ActivityAgendamentosBinding
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAgendamentosBinding.inflate(layoutInflater)
        setContentView(binding.root)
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
        consultar({ it.agenda().listar() }) { mostrarAgendamentos(it) }
    }

    private fun mostrarAgendamentos(agendamentos: List<Agendamento>) {
        val lista = binding.listaAgendamentos
        val mensagem = binding.txtAgendaVazia
        lista.removeAllViews()
        mensagem.setText(R.string.agenda_vazia)
        mensagem.visibility = if (agendamentos.isEmpty()) View.VISIBLE else View.GONE

        for (agendamento in agendamentos) {
            val itemBinding = ItemAgendamentoBinding.inflate(layoutInflater, lista, false)
            val data = LocalDate.parse(agendamento.data).format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))
            itemBinding.txtItemServico.text = nomeServico(agendamento)
            itemBinding.txtItemPet.text = getString(R.string.agenda_pet_nome, agendamento.petNome)
            itemBinding.txtItemData.text = getString(R.string.agenda_data_hora, data, agendamento.hora)
            itemBinding.txtItemPreco.text = getString(R.string.agenda_preco, agendamento.preco)
            val botaoCancelar = itemBinding.btnCancelarAgendamento
            botaoCancelar.contentDescription = getString(
                R.string.agenda_cancelar_descricao, nomeServico(agendamento), agendamento.petNome, data, agendamento.hora
            )
            botaoCancelar.setOnClickListener { confirmarCancelamento(agendamento, data) }
            lista.addView(itemBinding.root)
        }
    }

    private fun confirmarCancelamento(agendamento: Agendamento, data: String) {
        AlertDialog.Builder(this)
            .setTitle(R.string.agenda_cancelar_titulo)
            .setMessage(getString(R.string.agenda_cancelar_mensagem, nomeServico(agendamento), agendamento.petNome, data, agendamento.hora))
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
