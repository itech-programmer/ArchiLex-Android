package uz.qubemelon.archilex.core.di

import com.google.gson.Gson
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import java.io.IOException
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import uz.qubemelon.archilex.core.common.Constants
import uz.qubemelon.archilex.data.remote.DictionaryApi
import javax.inject.Named
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideGson(): Gson = Gson()

    @Provides
    @Singleton
    fun provideHttpLoggingInterceptor(): HttpLoggingInterceptor {
        return HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }
    }

    @Provides
    @Singleton
    @Named("AcceptJson")
    fun provideAcceptJsonInterceptor(): Interceptor = Interceptor { chain ->
        val request = chain.request().newBuilder()
            .addHeader("Accept", "application/json")
            .build()
        chain.proceed(request)
    }

    @Provides
    @Singleton
    @Named("ApiResponse")
    fun provideApiResponseInterceptor(): Interceptor = Interceptor { chain ->
        val response = chain.proceed(chain.request())
        val contentType = response.header("Content-Type")?.lowercase() ?: ""
        if (response.isSuccessful && contentType.contains("text/html")) {
            response.close()
            throw IOException("Server returned a verification page. Please try again in a moment.")
        }
        response
    }

    @Provides
    @Singleton
    fun provideOkHttpClient(
        interceptor: HttpLoggingInterceptor,
        @Named("AcceptJson") acceptJsonInterceptor: Interceptor,
        @Named("ApiResponse") apiResponseInterceptor: Interceptor
    ): OkHttpClient {
        return OkHttpClient.Builder()
            .addInterceptor(acceptJsonInterceptor)
            .addInterceptor(interceptor)
            .addInterceptor(apiResponseInterceptor)
            .build()
    }

    @Singleton
    @Provides
    fun provideDictionaryApi(client: OkHttpClient, gson: Gson): DictionaryApi =
        Retrofit.Builder()
            .baseUrl(Constants.BASE_URL)
            .addConverterFactory(GsonConverterFactory.create(gson))
            .client(client)
            .build()
            .create(DictionaryApi::class.java)
}