package br.com.pataepelo.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import br.com.pataepelo.R
import br.com.pataepelo.databinding.ItemAgendamentoBinding
import br.com.pataepelo.model.Agendamento
import br.com.pataepelo.model.Catalogo
import java.time.LocalDate
import java.time.format.DateTimeFormatter

class AgendamentoAdapter(
    private val cancelar: (Agendamento, String) -> Unit
) : RecyclerView.Adapter<AgendamentoAdapter.Item>() {
    private var agendamentos = emptyList<Agendamento>()
    private val formatoData = DateTimeFormatter.ofPattern("dd/MM/yyyy")

    class Item(val binding: ItemAgendamentoBinding) : RecyclerView.ViewHolder(binding.root)

    fun mostrar(lista: List<Agendamento>) {
        agendamentos = lista
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Item {
        return Item(ItemAgendamentoBinding.inflate(LayoutInflater.from(parent.context), parent, false))
    }

    override fun getItemCount() = agendamentos.size

    override fun onBindViewHolder(holder: Item, position: Int) {
        val agendamento = agendamentos[position]
        val context = holder.itemView.context
        val data = LocalDate.parse(agendamento.data).format(formatoData)
        val servico = Catalogo.buscar(agendamento.servicoId)?.let { context.getString(it.nome) }
            ?: agendamento.servicoNome

        holder.binding.txtItemServico.text = servico
        holder.binding.txtItemPet.text = context.getString(R.string.agenda_pet_nome, agendamento.petNome)
        holder.binding.txtItemData.text = context.getString(R.string.agenda_data_hora, data, agendamento.hora)
        holder.binding.txtItemPreco.text = context.getString(R.string.agenda_preco, agendamento.preco)
        holder.binding.btnCancelarAgendamento.contentDescription = context.getString(
            R.string.agenda_cancelar_descricao, servico, agendamento.petNome, data, agendamento.hora
        )
        holder.binding.btnCancelarAgendamento.setOnClickListener { cancelar(agendamento, data) }
    }
}
