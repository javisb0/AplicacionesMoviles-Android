package com.example.f1merch.di

import com.example.f1merch.data.repository.CarritoRepository
import com.example.f1merch.data.repository.CarritoRepositoryImpl
import com.example.f1merch.data.repository.PedidoRepository
import com.example.f1merch.data.repository.PedidoRepositoryImpl
import com.example.f1merch.data.repository.ProductoRepository
import com.example.f1merch.data.repository.ProductoRepositoryImpl
import com.example.f1merch.data.repository.UsuarioRepository
import com.example.f1merch.data.repository.UsuarioRepositoryImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class ModuloRepository {
    @Binds
    @Singleton
    abstract fun bindUsuarioRepository(
        usuarioRepositoryImpl: UsuarioRepositoryImpl
    ): UsuarioRepository

    @Binds
    @Singleton
    abstract fun bindProductoRepository(
        productoRepositoryImpl: ProductoRepositoryImpl
    ): ProductoRepository

    @Binds
    @Singleton
    abstract fun bindCarritoRepository(
        carritoRepositoryImpl: CarritoRepositoryImpl
    ): CarritoRepository

    @Binds
    @Singleton
    abstract fun bindPedidosRepository(
        pedidoRepositoryImpl: PedidoRepositoryImpl
    ): PedidoRepository
}
