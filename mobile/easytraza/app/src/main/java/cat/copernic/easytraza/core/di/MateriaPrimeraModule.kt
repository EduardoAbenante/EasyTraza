package cat.copernic.easytraza.core.di

import cat.copernic.easytraza.feature.materiaPrimera.domain.repository.MateriaPrimeraRepository
import cat.copernic.easytraza.feature.materiaPrimera.data.MateriaPrimeraRepositoryImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class MateriaPrimeraModule {

    @Binds
    @Singleton
    abstract fun bindMateriaPrimeraRepository(
        impl: MateriaPrimeraRepositoryImpl
    ): MateriaPrimeraRepository
}
