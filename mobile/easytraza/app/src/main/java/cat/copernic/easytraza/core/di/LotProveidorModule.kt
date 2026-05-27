package cat.copernic.easytraza.core.di

import cat.copernic.easytraza.feature.lots.domain.LotProveidorRepository
import cat.copernic.easytraza.feature.lots.repository.LotProveidorRepositoryImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Mòdul de dependències per al flux de gestió de lots de proveïdor.
 *
 * Aquest mòdul vincula la interfície [LotProveidorRepository] amb la seva
 * implementació concreta [LotProveidorRepositoryImpl], permetent que Hilt
 * proporcioni automàticament la instància adequada quan es necessiti.
 */
@Module
@InstallIn(SingletonComponent::class)
abstract class LotProveidorModule {

    /**
     * Proporciona la implementació de [LotProveidorRepository] utilitzant
     * [LotProveidorRepositoryImpl] com a classe concreta.
     *
     * La instància es manté com a singleton dins del component d'aplicació.
     *
     * @param impl Implementació concreta del repositori de lots de proveïdor.
     * @return La interfície [LotProveidorRepository] vinculada a la seva implementació.
     */
    @Binds
    @Singleton
    abstract fun bindLotProveidorRepository(
        impl: LotProveidorRepositoryImpl
    ): LotProveidorRepository
}
