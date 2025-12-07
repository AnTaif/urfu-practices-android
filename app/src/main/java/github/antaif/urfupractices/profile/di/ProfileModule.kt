package github.antaif.urfupractices.profile.di

import github.antaif.urfupractices.profile.data.repository.ProfileRepository
import github.antaif.urfupractices.profile.presentation.viewModel.ProfileEditViewModel
import github.antaif.urfupractices.profile.presentation.viewModel.ProfileViewModel
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val profileModule = module {
    single { ProfileRepository(androidContext()) }

    viewModel { ProfileViewModel(get(), get()) }
    viewModel { ProfileEditViewModel(get(), get()) }
}

