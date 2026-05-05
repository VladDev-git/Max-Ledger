package com.maxledger.strengthlog

import android.app.Application
import com.maxledger.strengthlog.di.databaseModule
import com.maxledger.strengthlog.di.repositoryModule
import com.maxledger.strengthlog.di.viewModelModule
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.GlobalContext.startKoin

class MaxLedgerApp : Application() {
    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidContext(this@MaxLedgerApp)
            modules(databaseModule, repositoryModule, viewModelModule)
        }
    }
}