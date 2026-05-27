package cat.copernic.easytraza.feature.proveidor.di

import cat.copernic.easytraza.feature.proveidor.data.ProveidorRepositoryImpl
import cat.copernic.easytraza.feature.proveidor.data.remote.ProveidorApiService
import cat.copernic.easytraza.feature.proveidor.domain.ProveidorRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import javax.inject.Singleton

/**
 * Mòdul de xarxa per al flux de Proveïdors.
 *
 * Aquest objecte actua com a contenidor per a tots els mòduls relacionats
 * amb la comunicació remota del feature de proveïdors. Permet agrupar
 * configuracions i vinculacions dins del mateix espai lògic.
 */
@Module
@InstallIn(SingletonComponent::class)
object ProveidorNetworkModule {

    /**
     * Mòdul responsable de vincular la interfície [ProveidorRepository]
     * amb la seva implementació concreta [ProveidorRepositoryImpl].
     *
     * S'utilitza `@Binds` perquè la implementació ja és proporcionada
     * per Hilt i només cal especificar la relació interfície–implementació.
     */
    @Module
    @InstallIn(SingletonComponent::class)
    abstract class ProveidorModule {

        /**
         * Proporciona la implementació de [ProveidorRepository] utilitzant
         * [ProveidorRepositoryImpl] com a classe concreta.
         *
         * @param impl Implementació concreta del repositori de proveïdors.
         * @return La interfície [ProveidorRepository] vinculada a la seva implementació.
         */
        @Binds
        abstract fun bindProveidorRepository(
            impl: ProveidorRepositoryImpl
        ): ProveidorRepository
    }
}
