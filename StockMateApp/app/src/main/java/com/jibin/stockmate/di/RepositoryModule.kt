package com.jibin.stockmate.di

import com.jibin.stockmate.data.repository.AuthRepositoryImpl
import com.jibin.stockmate.data.repository.CategoryRepositoryImpl
import com.jibin.stockmate.data.repository.DashboardRepositoryImpl
import com.jibin.stockmate.data.repository.ProductRepositoryImpl
import com.jibin.stockmate.data.repository.StaffRepositoryImpl
import com.jibin.stockmate.data.repository.StockRepositoryImpl
import com.jibin.stockmate.domain.repository.AuthRepository
import com.jibin.stockmate.domain.repository.CategoryRepository
import com.jibin.stockmate.domain.repository.DashboardRepository
import com.jibin.stockmate.domain.repository.ProductRepository
import com.jibin.stockmate.domain.repository.StaffRepository
import com.jibin.stockmate.domain.repository.StockRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

	@Binds
	@Singleton
	abstract fun bindAuthRepository(impl: AuthRepositoryImpl): AuthRepository

	@Binds
	@Singleton
	abstract fun bindProductRepository(impl: ProductRepositoryImpl): ProductRepository

	@Binds
	@Singleton
	abstract fun bindCategoryRepository(impl: CategoryRepositoryImpl): CategoryRepository

	@Binds
	@Singleton
	abstract fun bindStockRepository(impl: StockRepositoryImpl): StockRepository

	@Binds
	@Singleton
	abstract fun bindDashboardRepository(impl: DashboardRepositoryImpl): DashboardRepository

	@Binds
	@Singleton
	abstract fun bindStaffRepository(impl: StaffRepositoryImpl): StaffRepository
}
