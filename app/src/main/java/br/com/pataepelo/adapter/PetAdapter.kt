package br.com.pataepelo.adapter

import android.net.Uri
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.ImageView
import androidx.recyclerview.widget.RecyclerView
import br.com.pataepelo.R
import br.com.pataepelo.databinding.ItemPetBinding
import br.com.pataepelo.model.Pet

class PetAdapter(private val abrir: (Pet) -> Unit) : RecyclerView.Adapter<PetAdapter.Item>() {
    private var pets = emptyList<Pet>()

    class Item(val binding: ItemPetBinding) : RecyclerView.ViewHolder(binding.root)

    fun mostrar(lista: List<Pet>) {
        pets = lista
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Item {
        return Item(ItemPetBinding.inflate(LayoutInflater.from(parent.context), parent, false))
    }

    override fun getItemCount() = pets.size

    override fun onBindViewHolder(holder: Item, position: Int) {
        val pet = pets[position]
        holder.binding.nome.text = pet.nome
        mostrarFoto(holder.binding.foto, pet.imagemUri)
        holder.binding.root.setOnClickListener { abrir(pet) }
    }
}

fun mostrarFoto(imagem: ImageView, uri: String?) {
    if (uri != null) {
        imagem.setImageURI(Uri.parse(uri))
        if (imagem.drawable != null) return
    }
    imagem.setImageResource(R.drawable.pets_inicio)
}
