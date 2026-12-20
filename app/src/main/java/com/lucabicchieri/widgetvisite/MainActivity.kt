package com.lucabicchieri.widgetvisite

import android.app.Activity
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import java.text.NumberFormat
import java.util.Locale

/** Schermata unica: dati di Cloudflare e prova di collegamento. */
class MainActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val store = Store(this)
        val token = findViewById<EditText>(R.id.token)
        val account = findViewById<EditText>(R.id.account)
        val site1 = findViewById<EditText>(R.id.site1)
        val site2 = findViewById<EditText>(R.id.site2)
        val status = findViewById<TextView>(R.id.status)

        token.setText(store.token)
        account.setText(store.account)
        site1.setText(store.site1)
        site2.setText(store.site2)

        findViewById<Button>(R.id.save).setOnClickListener {
            store.token = token.text.toString().trim()
            store.account = account.text.toString().trim()
            store.site1 = site1.text.toString().trim()
            store.site2 = site2.text.toString().trim()

            if (!store.configured) {
                status.text = "Compila tutti e quattro i campi."
                return@setOnClickListener
            }
            status.text = "Provo il collegamento…"
            Thread {
                val msg = try {
                    val a = Cloudflare.fetchToday(store.token, store.account, store.site1)
                    val b = Cloudflare.fetchToday(store.token, store.account, store.site2)
                    val nf = NumberFormat.getIntegerInstance(Locale.ITALY)
                    "Funziona. Oggi NRGRank ${nf.format(a.total)} visite, PadelMetrix ${nf.format(b.total)}.\n" +
                        "Ora aggiungi il widget dalla schermata Home."
                } catch (e: Exception) {
                    "Non riesco a leggere i dati: ${e.message}"
                }
                runOnUiThread { status.text = msg }
                RefreshWorker.refreshNow(this)
                RefreshWorker.schedule(this)
            }.start()
        }
    }
}
