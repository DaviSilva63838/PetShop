package br.com.pataepelo.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import br.com.pataepelo.R
import br.com.pataepelo.databinding.ItemServicoBinding
import br.com.pataepelo.model.Servico

class ServicoAdapter(
    private val servicos: List<Servico>,
    private val agendar: (Servico) -> Unit
) : RecyclerView.Adapter<ServicoAdapter.Item>() {

    class Item(val binding: ItemServicoBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Item {
        return Item(ItemServicoBinding.inflate(LayoutInflater.from(parent.context), parent, false))
    }

    override fun getItemCount() = servicos.size

    override fun onBindViewHolder(holder: Item, position: Int) {
        val servico = servicos[position]
        val context = holder.itemView.context
        val imagem = when (servico.id) {
            1 -> R.drawable.pet_banho
            2 -> R.drawable.pet_tosa
            else -> R.drawable.pets_inicio
        }
        val nome = context.getString(servico.nome)
        holder.binding.imagemServico.setImageResource(imagem)
        holder.binding.nomeServico.text = nome
        holder.binding.descricaoServico.text = context.getString(servico.descricao)
        holder.binding.precoServico.text = context.getString(R.string.preco_formatado, servico.preco)
        holder.binding.botaoAgendar.text = context.getString(R.string.servico_agendar, nome.lowercase())
        holder.binding.botaoAgendar.setOnClickListener { agendar(servico) }
    }
}
