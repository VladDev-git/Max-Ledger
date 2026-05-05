package com.maxledger.strengthlog.di

import androidx.room.Room
import com.maxledger.strengthlog.data.MaxLedgerDatabase
import com.maxledger.strengthlog.data.repository.UnitPreferencesRepositoryImpl
import com.maxledger.strengthlog.data.repository.WorkoutRepositoryImpl
import com.maxledger.strengthlog.domain.repository.UnitPreferencesRepository
import com.maxledger.strengthlog.domain.repository.WorkoutRepository
import com.maxledger.strengthlog.viewmodel.ExerciseViewModel
import com.maxledger.strengthlog.viewmodel.HomeViewModel
import com.maxledger.strengthlog.viewmodel.SettingsViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val databaseModule = module {
    single {
        Room.databaseBuilder(
            get(),
            MaxLedgerDatabase::class.java,
            "max_ledger.db"
        ).build()
    }

    single { get<MaxLedgerDatabase>().workoutDao() }
}

val repositoryModule = module {
    single<WorkoutRepository> { WorkoutRepositoryImpl(get()) }
    single<UnitPreferencesRepository> { UnitPreferencesRepositoryImpl(get()) }
}

val viewModelModule = module {
    viewModel { HomeViewModel(get(), get()) }
    viewModel { ExerciseViewModel(get(), get()) }
    viewModel { SettingsViewModel(get()) }
}