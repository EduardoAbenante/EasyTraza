package cat.copernic.easytraza.feature.ocr.di

import cat.copernic.easytraza.feature.ocr.data.remote.OcrRepositoryImpl
import cat.copernic.easytraza.feature.ocr.domain.OcrRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Mòdul de dependències per al flux d'OCR.
 *
 * Aquest mòdul vincula la interfície [OcrRepository] amb la seva
 * implementació concreta [OcrRepositoryImpl], permetent que Hilt
 * proporcioni automàticament la instància adequada quan es necessiti.
 */
@Module
@InstallIn(SingletonComponent::class)
abstract class OcrModule {

    /**
     * Proporciona la implementació de [OcrRepository] utilitzant
     * [OcrRepositoryImpl] com a classe concreta.
     *
     * La instància es manté com a singleton dins del component d'aplicació.
     *
     * @param impl Implementació concreta del repositori d'OCR.
     * @return La interfície [OcrRepository] vinculada a la seva implementació.
     */
    @Binds
    @Singleton
    abstract fun bindOcrRepository(
        impl: OcrRepositoryImpl
    ): OcrRepository
}
