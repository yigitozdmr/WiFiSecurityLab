package dev.wifisecuritylab.app.data.wifi

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class ScannerModule {
    @Binds abstract fun scanner(implementation: WifiScanner): Scanner
}
