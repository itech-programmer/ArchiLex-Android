package uz.qubemelon.archilex.ui.screen.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.text.HtmlCompat
import uz.qubemelon.archilex.domain.model.DictionaryLanguage
import uz.qubemelon.archilex.domain.model.WordItem

/**
 * Подпись для поля definition по языку блока: EN — "Definition", UZ — "Tarjima", RU — "Перевод".
 */
private fun getDefinitionLabel(lang: String): String = when (lang.uppercase()) {
    "EN" -> "Definition"
    "UZ" -> "Tarjima"
    "RU" -> "Перевод"
    else -> "Definition"
}

@Composable
fun WordDefinitionContent(
    wordItem: WordItem,
    requestLanguage: DictionaryLanguage,
    source: String
) {
    val requestLangValue = requestLanguage.apiValue.lowercase()

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(vertical = 32.dp, horizontal = 4.dp)
    ) {
        itemsIndexed(wordItem.meanings) { index, meaning ->
            val brush = Brush.horizontalGradient(
                listOf(
                    MaterialTheme.colorScheme.primary,
                    MaterialTheme.colorScheme.primary.copy(alpha = 0.3f),
                    Color.Transparent
                )
            )

            val translationsToShow = meaning.translations.filter { t ->
                t.lang.isNotBlank() && t.lang.lowercase() != requestLangValue
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp)
            ) {
                if (meaning.partOfSpeech.isNotBlank()) {
                    Row(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = "${index + 1}.",
                            fontSize = 17.sp,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Medium
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(20.dp))
                                .background(brush = brush),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            Text(
                                text = "  ${meaning.partOfSpeech}",
                                fontSize = MaterialTheme.typography.labelLarge.fontSize,
                                color = MaterialTheme.colorScheme.onPrimary,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                }

                translationsToShow.forEach { translation ->
                    key("${translation.lang}_${translation.word}") {
                        val lineBrush = Brush.horizontalGradient(
                            listOf(
                                MaterialTheme.colorScheme.primary,
                                MaterialTheme.colorScheme.primary.copy(alpha = 0.3f),
                                Color.Transparent
                            )
                        )
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp)
                        ) {
                            // Язык в пилюле (светлый фон, как на скрине)
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(20.dp))
                                    .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.8f))
                                    .padding(horizontal = 14.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = translation.lang.uppercase(),
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            // Горизонтальная полоска с градиентом (как в ui-design)
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(2.dp)
                                    .background(lineBrush)
                            )
                            Spacer(modifier = Modifier.height(10.dp))

                            // Подпись синим, слово после двоеточия — белым
                            val label = getDefinitionLabel(translation.lang)
                            Row(modifier = Modifier.fillMaxWidth()) {
                                Text(
                                    text = "$label: ",
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 15.sp,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                if (translation.word.isNotBlank()) {
                                    Text(
                                        text = translation.word,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 15.sp,
                                        color = MaterialTheme.colorScheme.onBackground
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(6.dp))

                            // Текст определения на всю ширину
                            if (translation.definition.isNotBlank()) {
                                Box(modifier = Modifier.fillMaxWidth()) {
                                    if (source == "dictionaries") {
                                        HtmlText(
                                            html = translation.definition,
                                            color = MaterialTheme.colorScheme.onBackground
                                        )
                                    } else {
                                        Text(
                                            text = translation.definition,
                                            color = MaterialTheme.colorScheme.onBackground,
                                            fontSize = MaterialTheme.typography.bodyLarge.fontSize,
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                            }

                            if (!translation.example.isNullOrBlank()) {
                                Text(
                                    text = "example:",
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 15.sp,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = translation.example,
                                    color = MaterialTheme.colorScheme.onBackground,
                                    fontSize = MaterialTheme.typography.bodyLarge.fontSize,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                            }
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                    }
                }

                if (meaning.synonyms.isNotEmpty()) {
                    Row(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = "Synonyms:",
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 15.sp,
                            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),
                            modifier = Modifier.widthIn(min = 100.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = meaning.synonyms.joinToString(", "),
                            color = MaterialTheme.colorScheme.onBackground,
                            fontSize = MaterialTheme.typography.bodyLarge.fontSize,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                }

                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

@Composable
private fun HtmlText(
    html: String,
    color: Color
) {
    val fontSizeSp = MaterialTheme.typography.bodyLarge.fontSize.value
    AndroidView(
        factory = {
            android.widget.TextView(it).apply {
                setTextColor(color.toArgb())
                setTextSize(android.util.TypedValue.COMPLEX_UNIT_SP, fontSizeSp)
            }
        },
        update = { textView ->
            textView.text = HtmlCompat.fromHtml(html, HtmlCompat.FROM_HTML_MODE_LEGACY)
        }
    )
}
