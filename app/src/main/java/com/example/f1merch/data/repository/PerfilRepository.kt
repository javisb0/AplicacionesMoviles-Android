package com.example.f1merch.data.repository

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.AtomicFile
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.io.File
import java.io.IOException
import javax.inject.Inject

private val Context.ajustes by preferencesDataStore(name = "ajustes")

class PerfilRepository @Inject constructor(@ApplicationContext private val contexto: Context) {
    private val oscuro = booleanPreferencesKey("modo_oscuro")

    val modoOscuro = contexto.ajustes.data.catch {
        if (it is IOException) emit(emptyPreferences()) else throw it
    }.map { it[oscuro] ?: true }

    suspend fun cambiarTema(activado: Boolean) {
        contexto.ajustes.edit { it[oscuro] = activado }
    }

    private fun archivo(id: Int) = AtomicFile(File(contexto.filesDir, "perfil_$id.jpg"))

    suspend fun leerFoto(id: Int) = withContext(Dispatchers.IO) {
        try {
            archivo(id).openRead().use { BitmapFactory.decodeStream(it) }
        } catch (_: IOException) {
            null
        }
    }

    suspend fun guardarFoto(id: Int, foto: Bitmap) = withContext(Dispatchers.IO) {
        val destino = archivo(id)
        val salida = destino.startWrite()
        try {
            if (!foto.compress(Bitmap.CompressFormat.JPEG, 90, salida)) throw IOException()
            destino.finishWrite(salida)
        } catch (error: Exception) {
            destino.failWrite(salida)
            throw error
        }
    }
}
