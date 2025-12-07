package github.antaif.urfupractices.profile.presentation.viewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import github.antaif.urfupractices.navigation.Route
import github.antaif.urfupractices.navigation.Routes
import github.antaif.urfupractices.navigation.TopLevelBackStack
import github.antaif.urfupractices.profile.data.repository.ProfileRepository
import github.antaif.urfupractices.profile.domain.model.Profile
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

class ProfileViewModel(
    private val topLevelBackStack: TopLevelBackStack<Route>,
    profileRepository: ProfileRepository
) : ViewModel() {

    val profile: StateFlow<Profile> = profileRepository.profile
        .stateIn(
            scope = viewModelScope,
            started = kotlinx.coroutines.flow.SharingStarted.WhileSubscribed(5000),
            initialValue = Profile()
        )

    fun onEditClick() {
        topLevelBackStack.add(Routes.EditProfile)
    }
}

