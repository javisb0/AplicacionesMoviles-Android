package com.example.f1merch.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.f1merch.data.local.dao.UsuarioDao
import com.example.f1merch.data.local.entity.Usuario

@Database(entities = [Usuario::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun usuarioDao(): UsuarioDao
}
