package com.example.f1merch.di

import android.content.Context
import androidx.room.Room
import com.example.f1merch.data.local.AppDatabase
import com.example.f1merch.data.local.dao.CarritoDao
import com.example.f1merch.data.local.dao.ProductoDao
import com.example.f1merch.data.local.dao.UsuarioDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object ModuloDatabase {
    @Provides
    @Singleton
    fun provideAppDatabase(@ApplicationContext context: Context): AppDatabase{
        return Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            "f1merch_database"
        ).addMigrations(AppDatabase.MIGRATION_1_2, AppDatabase.MIGRATION_2_3)
            .addCallback(AppDatabase.precarga)
            .build()
    }
    @Provides
    fun provideUsuarioDao(database: AppDatabase): UsuarioDao{
        return database.usuarioDao()
    }

    @Provides
    fun provideProductoDao(database: AppDatabase): ProductoDao {
        return database.productoDao()
    }

    @Provides
    fun provideCarritoDao(db: AppDatabase): CarritoDao {
        return db.carritoDao()
    }
}
