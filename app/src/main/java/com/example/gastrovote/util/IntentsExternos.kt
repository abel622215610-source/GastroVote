package com.example.gastrovote.util

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import com.example.gastrovote.R

// Intents implícitos: pedimos a otra app del móvil que haga algo
object IntentsExternos {

    fun llamar(context: Context, telefono: String) {
        val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:" + telefono.replace(" ", "")))
        lanzar(context, intent)
    }

    fun abrirWeb(context: Context, web: String) {
        lanzar(context, Intent(Intent.ACTION_VIEW, Uri.parse(web)))
    }

    fun comoLlegar(context: Context, direccion: String) {
        val uri = Uri.parse("geo:0,0?q=" + Uri.encode(direccion))
        lanzar(context, Intent(Intent.ACTION_VIEW, uri))
    }

    fun compartir(context: Context, texto: String) {
        val envio = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, texto)
        }
        val selector = Intent.createChooser(envio, context.getString(R.string.e2_compartir_con))
        lanzar(context, intentAComprobar = envio, intentALanzar = selector)
    }

    private fun lanzar(context: Context, intentAComprobar: Intent, intentALanzar: Intent = intentAComprobar) {
        if (intentAComprobar.resolveActivity(context.packageManager) != null) {
            context.startActivity(intentALanzar)
        } else {
            Toast.makeText(context, R.string.e2_sin_app, Toast.LENGTH_SHORT).show()
        }
    }
}
