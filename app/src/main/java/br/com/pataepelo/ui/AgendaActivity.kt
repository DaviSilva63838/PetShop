package br.com.pataepelo.ui

import br.com.pataepelo.R
import br.com.pataepelo.model.Agendamento
import br.com.pataepelo.model.Catalogo
import br.com.pataepelo.model.Pet
import br.com.pataepelo.model.RegrasAgendamento
import br.com.pataepelo.model.Servico
import android.app.DatePickerDialog
import android.content.Intent
import android.os.Bundle
import br.com.pataepelo.databinding.ActivityAgendaBinding
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.Spinner
import android.widget.Toast
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Calendar
import java.util.UUID

class AgendaActivity : TelaComBanco() {
    private lateinit var binding: ActivityAgendaBinding
    private lateinit var servico: Servico
    private lateinit var botaoData: Button
    private lateinit var horarios: Spinner
    private var pets = emptyList<Pet>()
    private var petSelecionado = 0L
    private var dataSelecionada = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAgendaBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val servicoEscolhido = Catalogo.buscar(intent.getIntExtra("servico_id", -1))
        if (servicoEscolhido == null) {
            Toast.makeText(this, R.string.agenda_servico_invalido, Toast.LENGTH_LONG).show()
            finish()
            return
        }
        servico = servicoEscolhido

        binding.btnVoltarAgenda.setOnClickListener { finish() }
        binding.txtServicoAgenda.text = getString(servico.nome)
        binding.txtPrecoAgenda.text = getString(R.string.agenda_preco, servico.preco)
        binding.btnCadastrarPetAgenda.setOnClickListener {
            startActivity(Intent(this, CadastroActivity::class.java))
        }

        petSelecionado = savedInstanceState?.getLong("pet_selecionado") ?: 0
        dataSelecionada = savedInstanceState?.getString("data_selecionada") ?: ""
        botaoData = binding.btnDataAgenda
        atualizarData()
        botaoData.setOnClickListener { escolherData() }

        horarios = binding.spnHorarioAgenda
        val adaptador = ArrayAdapter(this, android.R.layout.simple_spinner_item, RegrasAgendamento.horarios)
        adaptador.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        horarios.adapter = adaptador
        binding.btnConfirmarAgenda.setOnClickListener { confirmar() }
    }

    override fun onResume() {
        super.onResume()
        if (isFinishing) return
        binding.btnConfirmarAgenda.isEnabled = false
        consultar({ it.pets().listar() }) { cadastrados ->
            pets = cadastrados
            val nomes = pets.map { it.nome }
            val adaptador = ArrayAdapter(this, android.R.layout.simple_spinner_item, nomes)
            adaptador.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
            binding.spnPetAgenda.adapter = adaptador
            val posicao = pets.indexOfFirst { it.id == petSelecionado }
            if (posicao >= 0) binding.spnPetAgenda.setSelection(posicao)
            binding.spnPetAgenda.visibility = if (pets.isEmpty()) View.GONE else View.VISIBLE
            binding.txtPetAgenda.setText(if (pets.isEmpty()) R.string.agenda_sem_pet else R.string.agenda_escolher_pet)
            binding.btnCadastrarPetAgenda.visibility = if (pets.isEmpty()) View.VISIBLE else View.GONE
            binding.btnConfirmarAgenda.isEnabled = pets.isNotEmpty()
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        outState.putLong("pet_selecionado", pets.getOrNull(binding.spnPetAgenda.selectedItemPosition)?.id ?: 0)
        outState.putString("data_selecionada", dataSelecionada)
        super.onSaveInstanceState(outState)
    }

    private fun escolherData() {
        val inicial = if (dataSelecionada.isEmpty()) LocalDate.now() else LocalDate.parse(dataSelecionada)
        val calendario = DatePickerDialog(this, { _, ano, mes, dia ->
            dataSelecionada = LocalDate.of(ano, mes + 1, dia).toString()
            atualizarData()
        }, inicial.year, inicial.monthValue - 1, inicial.dayOfMonth)

        val hoje = Calendar.getInstance()
        hoje.set(Calendar.HOUR_OF_DAY, 0)
        hoje.set(Calendar.MINUTE, 0)
        hoje.set(Calendar.SECOND, 0)
        hoje.set(Calendar.MILLISECOND, 0)
        calendario.datePicker.minDate = hoje.timeInMillis
        calendario.show()
    }

    private fun atualizarData() {
        botaoData.text = if (dataSelecionada.isEmpty()) {
            getString(R.string.agenda_escolher_data)
        } else {
            LocalDate.parse(dataSelecionada).format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))
        }
    }

    private fun confirmar() {
        val pet = pets.getOrNull(binding.spnPetAgenda.selectedItemPosition) ?: return
        val hora = horarios.selectedItem.toString()
        val erro = RegrasAgendamento.erro(dataSelecionada, hora)
        if (erro != null) {
            Toast.makeText(this, erro, Toast.LENGTH_LONG).show()
            return
        }

        val agendamento = Agendamento(
            UUID.randomUUID().toString(), pet.nome, servico.id,
            getString(servico.nome), servico.preco, dataSelecionada, hora
        )
        binding.btnConfirmarAgenda.isEnabled = false
        consultar({ runCatching { it.agenda().inserir(agendamento) }.getOrNull() }) { id ->
            binding.btnConfirmarAgenda.isEnabled = true
            when (id) {
                null -> Toast.makeText(this, R.string.agenda_erro_salvar, Toast.LENGTH_LONG).show()
                -1L -> Toast.makeText(this, R.string.agenda_horario_ocupado, Toast.LENGTH_LONG).show()
                else -> {
                    Toast.makeText(this, R.string.agenda_salvo, Toast.LENGTH_SHORT).show()
                    val intent = Intent(this, AgendamentosActivity::class.java)
                    intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)
                    startActivity(intent)
                    finish()
                }
            }
        }
    }
}
