package br.com.pataepelo.ui

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import br.com.pataepelo.R
import br.com.pataepelo.databinding.ActivityPetBinding
import br.com.pataepelo.model.Pet

class CadastroActivity : TelaComBanco() {
    private lateinit var binding: ActivityPetBinding
    private var foto: String? = null
    private val petId by lazy { intent.getLongExtra("pet_id", 0) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityPetBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.botaoVoltar.setOnClickListener { finish() }
        binding.botaoFoto.setOnClickListener {
            startActivityForResult(Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
                addCategory(Intent.CATEGORY_OPENABLE)
                type = "image/*"
            }, 1)
        }
        binding.botaoSalvar.setOnClickListener { salvar() }

        if (savedInstanceState != null) {
            foto = savedInstanceState.getString("foto")
        } else if (petId != 0L) {
            binding.botaoSalvar.isEnabled = false
            consultar({ it.pets().buscar(petId) }) { pet ->
                if (pet == null) {
                    finish()
                } else {
                    foto = pet.imagemUri
                    binding.campoNome.setText(pet.nome)
                    binding.campoTutor.setText(pet.tutor)
                    binding.campoEspecie.setSelection(if (pet.especie == "Gato") 1 else 0)
                    binding.botaoSalvar.isEnabled = true
                }
            }
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        outState.putString("foto", foto)
        super.onSaveInstanceState(outState)
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode != 1 || resultCode != RESULT_OK) return
        val uri: Uri = data?.data ?: return
        try {
            contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
            foto = uri.toString()
            Toast.makeText(this, R.string.foto_selecionada, Toast.LENGTH_SHORT).show()
        } catch (_: SecurityException) {
            Toast.makeText(this, R.string.erro_foto, Toast.LENGTH_SHORT).show()
        }
    }

    private fun salvar() {
        val nome = binding.campoNome.text.toString().trim()
        val tutor = binding.campoTutor.text.toString().trim()
        if (nome.isBlank()) {
            binding.campoNome.error = getString(R.string.pet_erro_nome)
            return
        }
        if (tutor.isBlank()) {
            binding.campoTutor.error = getString(R.string.pet_erro_tutor)
            return
        }
        val especie = if (binding.campoEspecie.selectedItemPosition == 1) "Gato" else "Cachorro"
        val pet = Pet(nome, especie, tutor, foto, petId)
        binding.botaoSalvar.isEnabled = false
        consultar({ banco ->
            runCatching {
                if (petId == 0L) banco.pets().inserir(pet) > 0 else banco.pets().atualizar(pet) == 1
            }.getOrDefault(false)
        }) { salvo ->
            binding.botaoSalvar.isEnabled = true
            if (salvo) finish()
            else Toast.makeText(this, R.string.pet_erro_salvar, Toast.LENGTH_SHORT).show()
        }
    }
}
