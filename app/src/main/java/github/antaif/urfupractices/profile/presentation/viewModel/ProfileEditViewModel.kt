package github.antaif.urfupractices.profile.presentation.viewModel

import android.net.Uri
import androidx.core.net.toUri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import github.antaif.urfupractices.navigation.Route
import github.antaif.urfupractices.navigation.TopLevelBackStack
import github.antaif.urfupractices.profile.data.repository.ProfileRepository
import github.antaif.urfupractices.profile.domain.model.Profile
import github.antaif.urfupractices.profile.presentation.model.state.ProfileEditState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class ProfileEditViewModel(
    private val topLevelBackStack: TopLevelBackStack<Route>,
    private val profileRepository: ProfileRepository
) : ViewModel() {

    private val mutableState = MutableStateFlow(ProfileEditState())
    val state = mutableState.asStateFlow()

    init {
        loadProfile()
    }

    private fun loadProfile() {
        viewModelScope.launch {
            val profile = profileRepository.profile.first()
            updateState {
                copy(
                    fullName = profile.fullName,
                    position = profile.position,
                    resumeUrl = profile.resumeUrl,
                    avatarUri = profile.avatarUri?.toUri()
                )
            }
        }
    }

    fun onFullNameChange(fullName: String) {
        updateState { copy(fullName = fullName) }
    }

    fun onPositionChange(position: String) {
        updateState { copy(position = position) }
    }

    fun onResumeUrlChange(resumeUrl: String) {
        updateState { copy(resumeUrl = resumeUrl) }
    }

    fun onAvatarUriChange(avatarUri: Uri?) {
        updateState {
            copy(
                avatarUri = avatarUri,
                showImageSourceDialog = false
            )
        }
    }

    fun onShowImageSourceDialogChange(show: Boolean) {
        updateState { copy(showImageSourceDialog = show) }
    }

    fun onSave() {
        viewModelScope.launch {
            val currentState = state.value
            val updatedProfile = Profile(
                fullName = currentState.fullName,
                position = currentState.position,
                avatarUri = currentState.avatarUri?.toString(),
                resumeUrl = currentState.resumeUrl
            )
            profileRepository.saveProfile(updatedProfile)
            topLevelBackStack.removeLast()
        }
    }

    fun onBack() {
        topLevelBackStack.removeLast()
    }

    private fun updateState(update: ProfileEditState.() -> ProfileEditState) {
        mutableState.update(update)
    }
}