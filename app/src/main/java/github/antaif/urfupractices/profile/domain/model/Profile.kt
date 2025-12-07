package github.antaif.urfupractices.profile.domain.model

data class Profile(
    val fullName: String = "",
    val position: String = "",
    val avatarUri: String? = null,
    val resumeUrl: String = ""
)
