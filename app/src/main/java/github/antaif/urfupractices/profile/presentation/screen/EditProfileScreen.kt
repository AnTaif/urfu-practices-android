package github.antaif.urfupractices.profile.presentation.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import github.antaif.urfupractices.profile.presentation.viewModel.ProfileEditViewModel
import github.antaif.urfupractices.profile.utils.ImagePicker
import github.antaif.urfupractices.uikit.GlideImage
import github.antaif.urfupractices.uikit.HeightSpacer
import github.antaif.urfupractices.uikit.Spacing
import org.koin.androidx.compose.koinViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditProfileScreen() {
    val viewModel = koinViewModel<ProfileEditViewModel>()
    val state by viewModel.state.collectAsStateWithLifecycle()

    val (openCamera, openGallery) = ImagePicker.rememberImagePickerLauncher { uri ->
        viewModel.onAvatarUriChange(uri)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Редактирование") },
                navigationIcon = {
                    IconButton(onClick = { viewModel.onBack() }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Назад"
                        )
                    }
                },
                actions = {
                    IconButton(
                        onClick = { viewModel.onSave() }
                    ) {
                        Icon(Icons.Default.Check, contentDescription = "Готово")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(Spacing.medium),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(Spacing.medium)
        ) {
            HeightSpacer(Spacing.medium)

            Box(
                modifier = Modifier.size(120.dp),
                contentAlignment = Alignment.Center
            ) {
                if (state.avatarUri != null) {
                    GlideImage(
                        model = state.avatarUri,
                        contentDescription = "Аватар",
                        modifier = Modifier
                            .size(120.dp)
                            .clip(CircleShape)
                            .clickable { viewModel.onShowImageSourceDialogChange(true) },
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .size(120.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                            .clickable { viewModel.onShowImageSourceDialogChange(true) },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = state.fullName.takeIf { it.isNotEmpty() }?.firstOrNull()?.toString() ?: "?",
                            style = MaterialTheme.typography.headlineLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Text(
                text = "Нажмите на аватар для изменения",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            HeightSpacer(Spacing.small)

            OutlinedTextField(
                value = state.fullName,
                onValueChange = { viewModel.onFullNameChange(it) },
                label = { Text("Имя") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            OutlinedTextField(
                value = state.position,
                onValueChange = { viewModel.onPositionChange(it) },
                label = { Text("Должность") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            OutlinedTextField(
                value = state.resumeUrl,
                onValueChange = { viewModel.onResumeUrlChange(it) },
                label = { Text("URL резюме") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                placeholder = { Text("https://example.com/resume.pdf") }
            )

            Spacer(modifier = Modifier.weight(1f))
        }
    }

    if (state.showImageSourceDialog) {
        AlertDialog(
            onDismissRequest = { viewModel.onShowImageSourceDialogChange(false) },
            title = { Text("Выберите источник") },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(Spacing.small)
                ) {
                    Button(
                        onClick = {
                            openCamera()
                            viewModel.onShowImageSourceDialogChange(false)
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Камера")
                    }
                    Button(
                        onClick = {
                            openGallery()
                            viewModel.onShowImageSourceDialogChange(false)
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Галерея")
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { viewModel.onShowImageSourceDialogChange(false) }) {
                    Text("Отмена")
                }
            }
        )
    }
}

