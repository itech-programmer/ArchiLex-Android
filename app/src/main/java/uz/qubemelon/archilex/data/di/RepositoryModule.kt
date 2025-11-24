package uz.qubemelon.archilex.data.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import uz.qubemelon.archilex.data.repository.DictionaryRepositoryImplementation
import uz.qubemelon.archilex.domain.repository.DictionaryRepository
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindDictionaryRepository(
        dictionaryRepositoryImplementation: DictionaryRepositoryImplementation
    ): DictionaryRepository

}