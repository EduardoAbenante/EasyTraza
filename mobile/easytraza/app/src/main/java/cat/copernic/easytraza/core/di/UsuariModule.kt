package cat.copernic.easytraza.core.di

import cat.copernic.easytraza.feature.user.data.UsuariRepositoryImpl
import cat.copernic.easytraza.feature.usuari.domain.repository.UsuariRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Mòdul de dependències per al flux de gestió d'usuaris.
 *
 * Aquest mòdul vincula la interfície [UsuariRepository] amb la seva
 * implementació concreta [UsuariRepositoryImpl], permetent que Hilt
 * proporcioni automàticament la instància adequada quan es necessiti.
 */
@Module
@InstallIn(SingletonComponent::class)
abstract class UsuariModule {

    /**
     * Proporciona la implementació de [UsuariRepository] utilitzant
     * [UsuariRepositoryImpl] com a classe concreta.
     *
     * La instància es manté com a singleton dins del component d'aplicació.
     *
     * @param impl Implementació concreta del repositori d'usuaris.
     * @return La interfície [UsuariRepository] vinculada a la seva implementació.
     */
    @Binds
    @Singleton
    abstract fun bindUsuariRepository(
        impl: UsuariRepositoryImpl
    ): UsuariRepository
}
