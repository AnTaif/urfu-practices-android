package github.antaif.urfupractices.profile.presentation.model.state

import android.net.Uri

data class ProfileEditState(
    val fullName: String = "",
    val position: String = "",
    val resumeUrl: String = "",
    val avatarUri: Uri? = null,
    val showImageSourceDialog: Boolean = false
)

