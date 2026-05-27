package cat.copernic.easytraza.core.di

import cat.copernic.easytraza.feature.settings.data.repository.SettingsRepositoryImpl
import cat.copernic.easytraza.feature.settings.domain.SettingsRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

/**
 * Mòdul de dependències per a la gestió de configuracions de l'aplicació.
 *
 * Aquest mòdul vincula la interfície [SettingsRepository] amb la seva
 * implementació concreta [SettingsRepositoryImpl], permetent que Hilt
 * proporcioni automàticament la instància adequada quan es necessiti.
 */
@Module
@InstallIn(SingletonComponent::class)
abstract class SettingsModule {

    /**
     * Proporciona la implementació de [SettingsRepository] utilitzant
     * [SettingsRepositoryImpl] com a classe concreta.
     *
     * @param impl Implementació concreta del repositori de configuracions.
     * @return La interfície [SettingsRepository] vinculada a la seva implementació.
     */
    @Binds
    abstract fun bindSettingsRepository(
        impl: SettingsRepositoryImpl
    ): SettingsRepository
}
