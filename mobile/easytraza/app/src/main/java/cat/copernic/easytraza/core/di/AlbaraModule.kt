package cat.copernic.easytraza.feature.albara.di

import cat.copernic.easytraza.feature.albara.data.repository.AlbaraRepositoryImpl
import cat.copernic.easytraza.feature.albara.domain.repository.AlbaraRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Mòdul de dependències per al flux d'Albarans.
 *
 * Aquest mòdul defineix les vinculacions entre les interfícies del domini
 * i les seves implementacions concretes. Permet que Hilt proporcioni
 * automàticament la instància correcta quan es requereixi un
 * [AlbaraRepository].
 */
@Module
@InstallIn(SingletonComponent::class)
abstract class AlbaraModule {

    /**
     * Proporciona la implementació de [AlbaraRepository] utilitzant
     * [AlbaraRepositoryImpl] com a classe concreta.
     *
     * La instància es manté com a singleton dins del component d'aplicació.
     *
     * @param impl Implementació concreta del repositori d'albarans.
     * @return La interfície [AlbaraRepository] vinculada a la seva implementació.
     */
    @Binds
    @Singleton
    abstract fun bindAlbaraRepository(
        impl: AlbaraRepositoryImpl
    ): AlbaraRepository
}
