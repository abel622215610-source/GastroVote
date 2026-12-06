package com.example.gastrovote.util

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import androidx.annotation.StringRes
import com.example.gastrovote.R

enum class TipoConexion(@StringRes val mensaje: Int) {
    WIFI(R.string.e2_conexion_wifi),
    DATOS(R.string.e2_conexion_datos),
    OTRA(R.string.e2_conexion_otra),
    SIN_CONEXION(R.string.e2_sin_conexion)
}

fun comprobarConexion(context: Context): TipoConexion {
    val manager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
    val capacidades = manager.getNetworkCapabilities(manager.activeNetwork)

    return when {
        capacidades == null ||
            !capacidades.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) -> TipoConexion.SIN_CONEXION
        capacidades.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> TipoConexion.WIFI
        capacidades.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> TipoConexion.DATOS
        else -> TipoConexion.OTRA
    }
}
