package cz.utb.meteodenik.di

import cz.utb.meteodenik.data.MeteoRepository
import cz.utb.meteodenik.data.MeteoRepositoryImpl
import cz.utb.meteodenik.data.nastaveni.Nastaveni
import cz.utb.meteodenik.data.nastaveni.NastaveniUloziste
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

// Jediné místo, kde je řečeno, která implementace se skrývá za rozhraním. V testu se vymění.
@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModul {        // abstract class, protože @Binds nemá tělo

    @Binds
    @Singleton
    abstract fun vazMeteoRepository(impl: MeteoRepositoryImpl): MeteoRepository

    @Binds
    @Singleton
    abstract fun vazNastaveni(impl: NastaveniUloziste): Nastaveni
}
