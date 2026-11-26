package br.com.pataepelo.ui

import android.app.Activity
import android.widget.Toast
import br.com.pataepelo.R
import br.com.pataepelo.data.Banco

abstract class TelaComBanco : Activity() {
    protected fun <T> consultar(operacao: (Banco) -> T, resultado: (T) -> Unit) {
        Banco.fila.execute {
            val resposta = runCatching { operacao(Banco.abrir(applicationContext)) }
            runOnUiThread {
                if (!isFinishing && !isDestroyed) {
                    resposta.onSuccess(resultado).onFailure {
                        Toast.makeText(this, R.string.erro_banco, Toast.LENGTH_LONG).show()
                    }
                }
            }
        }
    }
}
