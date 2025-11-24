package uz.qubemelon.archilex.ui.screen

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import uz.qubemelon.archilex.ui.presentation.MainEvent
import uz.qubemelon.archilex.ui.presentation.MainViewModel
import uz.qubemelon.archilex.ui.screen.components.ShimmerEffectLoading
import uz.qubemelon.archilex.ui.screen.components.WordDefinitionContent

@Composable
fun MainScreen(
    viewModel: MainViewModel = hiltViewModel()
) {
    val mainState = viewModel.mainState.collectAsStateWithLifecycle().value
    val context = LocalContext.current
    val keyboardController = LocalSoftwareKeyboardController.current

    LaunchedEffect(Unit) {
        viewModel.uiEvent.collect { event ->
            when (event) {
                is MainViewModel.UiEvent.ShowToast -> {
                    Toast.makeText(context, event.message, Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            OutlinedTextField(
                value = mainState.inputWord,
                onValueChange = {
                    viewModel.onEvent(
                        MainEvent.OnInputWordChange(inputWord = it)
                    )
                },
                placeholder = {
                    Text(
                        text = "Enter a word...",
                        color = MaterialTheme.colorScheme.onSurface.copy(0.7f)
                    )
                },
                trailingIcon = {
                    AnimatedVisibility(visible = mainState.inputWord.isNotEmpty()) {
                        IconButton(
                            modifier = Modifier.padding(end = 8.dp),
                            onClick = {
                                keyboardController?.hide()
                                viewModel.onEvent(MainEvent.OnSearchClick)
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Default.Search,
                                contentDescription = "Search Icon"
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
                    focusedIndicatorColor = MaterialTheme.colorScheme.secondary.copy(0.6f),
                    unfocusedIndicatorColor = MaterialTheme.colorScheme.primary.copy(0.6f),
                    disabledIndicatorColor = Color.Transparent
                ),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions {
                    keyboardController?.hide()
                    if (mainState.inputWord.isNotEmpty()) {
                        viewModel.onEvent(MainEvent.OnSearchClick)
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 12.dp, end = 12.dp, top = 6.dp)
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(top = paddingValues.calculateTopPadding())
        ) {

            // верхняя часть: слово + фонетика (если есть)
            if (mainState.wordItem != null) {
                val wordItem = mainState.wordItem
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 26.dp)
                ) {
                    Spacer(modifier = Modifier.height(20.dp))

                    Text(
                        text = wordItem!!.word,
                        fontSize = MaterialTheme.typography.headlineMedium.fontSize,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = wordItem.phonetic,
                        fontSize = MaterialTheme.typography.labelMedium.fontSize,
                        color = MaterialTheme.colorScheme.onBackground.copy(0.6f)
                    )

                    Spacer(modifier = Modifier.height(20.dp))
                }
            } else {
                // просто отступ, чтобы поле поиска "дышало"
                Spacer(modifier = Modifier.height(16.dp))
            }

            // нижняя "карточка", как на макете
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .weight(1f)
                    .clip(RoundedCornerShape(topStart = 50.dp, topEnd = 50.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer)
            ) {
                when {
                    mainState.isLoading -> {
                        Column {
                            repeat(4) {
                                ShimmerEffectLoading()
                            }
                        }
                    }

                    mainState.wordItem != null -> {
                        WordDefinitionContent(wordItem = mainState.wordItem!!)
                    }

                    else -> {
                        // пустое состояние (ничего не искали)
                        Text(
                            text = "Type a word and tap search",
                            color = MaterialTheme.colorScheme.onBackground.copy(0.5f),
                            modifier = Modifier
                                .align(Alignment.Center)
                                .padding(horizontal = 32.dp)
                        )
                    }
                }
            }
        }
    }
}