package com.example.f1merch.di

import com.example.f1merch.data.local.AppDatabase
import com.example.f1merch.data.local.dao.CarritoDao
import com.example.f1merch.data.repository.CarritoRepository
import com.example.f1merch.data.repository.CarritoRepositoryImpl
import com.example.f1merch.data.repository.PedidoRepository
import com.example.f1merch.data.repository.PedidoRepositoryImpl
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class ModuloCompras {
    @Binds
    abstract fun carrito(impl: CarritoRepositoryImpl): CarritoRepository

    @Binds
    abstract fun pedidos(impl: PedidoRepositoryImpl): PedidoRepository

    companion object {
        @Provides
        fun carritoDao(db: AppDatabase): CarritoDao = db.carritoDao()
    }
}
