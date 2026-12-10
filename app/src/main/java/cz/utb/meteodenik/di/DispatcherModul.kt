package cz.utb.meteodenik.di

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import javax.inject.Named

/** Dispatcher se nepíše natvrdo do tříd, ale dodá ho Hilt. V testu se dá podstrčit testovací. */
@Module
@InstallIn(SingletonComponent::class)
object DispatcherModul {
    @Provides
    @Named("io")       // stejný trik jako dva Retrofity v SitModul
    fun poskytniIoDispatcher(): CoroutineDispatcher = Dispatchers.IO
}
