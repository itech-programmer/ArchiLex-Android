package uz.qubemelon.archilex.ui.screen

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SentimentSatisfied
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.TextButton
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import uz.qubemelon.archilex.core.common.Constants
import uz.qubemelon.archilex.ui.theme.AccentBlue
import uz.qubemelon.archilex.ui.theme.CardDark
import uz.qubemelon.archilex.ui.theme.TextSecondary
import uz.qubemelon.archilex.domain.model.DictionaryLanguage
import uz.qubemelon.archilex.ui.presentation.MainEvent
import uz.qubemelon.archilex.ui.presentation.MainViewModel
import uz.qubemelon.archilex.ui.screen.components.ShimmerEffectLoading
import uz.qubemelon.archilex.ui.screen.components.WordDefinitionContent

private val SideBarWidth = 56.dp
private val SideBarShape = RoundedCornerShape(
    topStart = 0.dp,
    topEnd = 20.dp,
    bottomEnd = 20.dp,
    bottomStart = 0.dp
)

@Composable
fun MainScreen(
    viewModel: MainViewModel = hiltViewModel()
) {
    val mainState = viewModel.mainState.collectAsStateWithLifecycle().value
    val context = LocalContext.current
    val keyboardController = LocalSoftwareKeyboardController.current

    var showFeedbackDialog by remember { mutableStateOf(false) }
    var menuExpanded by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.uiEvent.collect { event ->
            when (event) {
                is MainViewModel.UiEvent.ShowToast -> {
                    Toast.makeText(context, event.message, Toast.LENGTH_SHORT).show()
                }
                is MainViewModel.UiEvent.FeedbackSent -> {
                    showFeedbackDialog = false
                }
            }
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background
    ) { paddingValues ->
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // Плавающая вертикальная панель слева
            Column(
                modifier = Modifier
                    .width(SideBarWidth)
                    .fillMaxHeight()
                    .padding(top = 24.dp, start = 8.dp)
                    .clip(SideBarShape)
                    .background(CardDark)
                    .padding(vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                IconButton(onClick = { /* TODO: voice input */ }) {
                    Icon(
                        imageVector = Icons.Default.Mic,
                        contentDescription = "Voice",
                        tint = MaterialTheme.colorScheme.onSurface
                    )
                }
                IconButton(onClick = { viewModel.onEvent(MainEvent.OnInputWordChange("")) }) {
                    Icon(
                        imageVector = Icons.Default.Clear,
                        contentDescription = "Clear",
                        tint = MaterialTheme.colorScheme.onSurface
                    )
                }
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(AccentBlue.copy(alpha = 0.3f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "Search",
                        tint = AccentBlue
                    )
                }
                IconButton(onClick = { showFeedbackDialog = true }) {
                    Icon(
                        imageVector = Icons.Default.SentimentSatisfied,
                        contentDescription = "Feedback",
                        tint = MaterialTheme.colorScheme.onSurface
                    )
                }
                Box {
                    IconButton(onClick = { menuExpanded = true }) {
                        Icon(
                            imageVector = Icons.Default.Menu,
                            contentDescription = "Menu",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    DropdownMenu(
                        expanded = menuExpanded,
                        onDismissRequest = { menuExpanded = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text("Скачать приложение") },
                            onClick = {
                                menuExpanded = false
                                context.startActivity(
                                    Intent(Intent.ACTION_VIEW, Uri.parse(Constants.DOWNLOAD_APP_URL))
                                        .let { Intent.createChooser(it, null) }
                                )
                            }
                        )
                    }
                }
            }

            // Контент: язык + поле поиска, затем результаты, внизу — категории
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background)
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                var langExpanded by remember { mutableStateOf(false) }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f))
                                .clickable { langExpanded = true }
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = mainState.selectedLanguage.apiValue.uppercase(),
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        DropdownMenu(
                            expanded = langExpanded,
                            onDismissRequest = { langExpanded = false },
                            modifier = Modifier.widthIn(min = 120.dp)
                        ) {
                            DictionaryLanguage.entries.forEach { lang ->
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            lang.apiValue.uppercase(),
                                            fontWeight = if (mainState.selectedLanguage == lang) FontWeight.SemiBold else FontWeight.Normal
                                        )
                                    },
                                    onClick = {
                                        viewModel.onEvent(MainEvent.OnLanguageSelect(lang))
                                        langExpanded = false
                                    }
                                )
                            }
                        }
                    }
                    OutlinedTextField(
                        value = mainState.inputWord,
                        onValueChange = {
                            viewModel.onEvent(MainEvent.OnInputWordChange(it))
                        },
                        placeholder = {
                            Text(
                                text = "Enter a word...",
                                color = TextSecondary
                            )
                        },
                        trailingIcon = {
                            AnimatedVisibility(visible = mainState.inputWord.isNotEmpty()) {
                                IconButton(
                                    onClick = {
                                        keyboardController?.hide()
                                        viewModel.onEvent(MainEvent.OnSearchClick)
                                    }
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Search,
                                        contentDescription = "Search",
                                        tint = AccentBlue
                                    )
                                }
                            }
                        },
                        shape = RoundedCornerShape(16.dp),
                        singleLine = true,
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = Color.Transparent,
                            unfocusedContainerColor = Color.Transparent,
                            disabledContainerColor = Color.Transparent,
                            focusedIndicatorColor = AccentBlue.copy(0.6f),
                            unfocusedIndicatorColor = TextSecondary.copy(0.5f),
                            disabledIndicatorColor = Color.Transparent,
                            cursorColor = AccentBlue,
                            focusedTextColor = MaterialTheme.colorScheme.onBackground,
                            unfocusedTextColor = MaterialTheme.colorScheme.onBackground
                        ),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                        keyboardActions = KeyboardActions {
                            keyboardController?.hide()
                            if (mainState.inputWord.isNotEmpty()) {
                                viewModel.onEvent(MainEvent.OnSearchClick)
                            }
                        },
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Column(modifier = Modifier.weight(1f).fillMaxWidth()) {
                    when {
                        mainState.isLoading -> {
                            Column(modifier = Modifier.fillMaxSize().fillMaxWidth()) {
                                repeat(4) { ShimmerEffectLoading() }
                            }
                        }
                        mainState.wordItem != null -> {
                            val wordItem = mainState.wordItem!!
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f)
                            ) {
                            Text(
                                text = wordItem.word,
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = wordItem.phonetic,
                                style = MaterialTheme.typography.labelMedium,
                                color = TextSecondary
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
                                    .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f))
                            ) {
                                WordDefinitionContent(
                                    wordItem = wordItem,
                                    requestLanguage = mainState.selectedLanguage,
                                    source = wordItem.source
                                )
                            }
                        }
                    }
                        else -> {
                            Box(
                                modifier = Modifier.fillMaxSize().fillMaxWidth(),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "Search for a word",
                                    color = TextSecondary,
                                    style = MaterialTheme.typography.bodyLarge
                                )
                            }
                        }
                    }
                }

            }
        }
    }

    if (showFeedbackDialog) {
        FeedbackDialog(
            onDismiss = { showFeedbackDialog = false },
            onSend = { message, email ->
                viewModel.onEvent(MainEvent.OnSendFeedback(message, email.ifBlank { null }))
            }
        )
    }
}

@Composable
private fun FeedbackDialog(
    onDismiss: () -> Unit,
    onSend: (message: String, email: String) -> Unit
) {
    var message by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Обратная связь") },
        text = {
            Column {
                OutlinedTextField(
                    value = message,
                    onValueChange = { message = it },
                    label = { Text("Сообщение") },
                    placeholder = { Text("Ваше сообщение...") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 3,
                    colors = TextFieldDefaults.colors(
                        focusedIndicatorColor = AccentBlue,
                        cursorColor = AccentBlue,
                        focusedLabelColor = AccentBlue
                    )
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Email (необязательно)") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = TextFieldDefaults.colors(
                        focusedIndicatorColor = AccentBlue,
                        cursorColor = AccentBlue,
                        focusedLabelColor = AccentBlue
                    )
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    if (message.isNotBlank()) onSend(message.trim(), email.trim())
                }
            ) {
                Text("Отправить", color = AccentBlue)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Отмена", color = TextSecondary)
            }
        }
    )
}
