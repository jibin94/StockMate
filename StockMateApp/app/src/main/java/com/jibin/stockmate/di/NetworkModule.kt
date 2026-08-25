package com.jibin.stockmate.di

import com.jibin.stockmate.data.remote.api.AuthApi
import com.jibin.stockmate.data.remote.api.CategoryApi
import com.jibin.stockmate.data.remote.api.DashboardApi
import com.jibin.stockmate.data.remote.api.ProductApi
import com.jibin.stockmate.data.remote.api.StockApi
import com.jibin.stockmate.data.remote.api.UserApi
import com.jibin.stockmate.data.remote.interceptor.AuthInterceptor
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

	// 10.0.2.2 is the Android emulator's alias for the host machine's localhost — the backend runs
	// separately on the host (see docs/PROJECT_ARCHITECTURE.md §12). For a physical device, swap
	// this to the host machine's LAN IP instead (device and host must share a network, and the
	// host's firewall must allow inbound connections on port 8080).
	private const val BASE_URL = "http://192.168.1.11:8080/"

	@Provides
	@Singleton
	fun provideJson(): Json = Json {
		ignoreUnknownKeys = true
		// Omit nulls from outgoing JSON instead of sending them explicitly — request DTOs like
		// UpdateUserRequestDto.newPassword rely on "field absent" vs "field null" meaning the
		// same thing to the backend (leave unchanged), so we never want to send explicit nulls.
		explicitNulls = false
	}

	@Provides
	@Singleton
	fun provideOkHttpClient(authInterceptor: AuthInterceptor): OkHttpClient =
		OkHttpClient.Builder()
			.addInterceptor(authInterceptor)
			// BASIC, not BODY/HEADERS — request/response bodies can carry passwords and the auth
			// token, so we only log method/URL/status to avoid leaking credentials into logcat.
			.addInterceptor(HttpLoggingInterceptor().apply { level = HttpLoggingInterceptor.Level.BASIC })
			.build()

	@Provides
	@Singleton
	fun provideRetrofit(okHttpClient: OkHttpClient, json: Json): Retrofit =
		Retrofit.Builder()
			.baseUrl(BASE_URL)
			.client(okHttpClient)
			.addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
			.build()

	@Provides
	@Singleton
	fun provideAuthApi(retrofit: Retrofit): AuthApi = retrofit.create(AuthApi::class.java)

	@Provides
	@Singleton
	fun provideProductApi(retrofit: Retrofit): ProductApi = retrofit.create(ProductApi::class.java)

	@Provides
	@Singleton
	fun provideCategoryApi(retrofit: Retrofit): CategoryApi = retrofit.create(CategoryApi::class.java)

	@Provides
	@Singleton
	fun provideStockApi(retrofit: Retrofit): StockApi = retrofit.create(StockApi::class.java)

	@Provides
	@Singleton
	fun provideDashboardApi(retrofit: Retrofit): DashboardApi = retrofit.create(DashboardApi::class.java)

	@Provides
	@Singleton
	fun provideUserApi(retrofit: Retrofit): UserApi = retrofit.create(UserApi::class.java)
}
