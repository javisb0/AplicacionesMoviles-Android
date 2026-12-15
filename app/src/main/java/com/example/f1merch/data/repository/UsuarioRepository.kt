package com.example.f1merch.data.repository

import com.example.f1merch.data.local.entity.Usuario
import kotlinx.coroutines.flow.Flow

interface UsuarioRepository {
    fun obtenerUsuarios(): Flow<List<Usuario>>
    suspend fun obtenerUsuarioPorEmail(email: String): Usuario?
    suspend fun insertarUsuario(usuario: Usuario)
    suspend fun eliminarUsuario(usuario: Usuario)
}