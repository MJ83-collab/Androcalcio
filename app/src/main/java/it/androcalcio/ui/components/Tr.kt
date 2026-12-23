package it.androcalcio.ui.components

import androidx.compose.material3.LocalTextStyle
import androidx.compose.runtime.Composable
import androidx.compose.foundation.text.InlineTextContent
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import it.androcalcio.ui.Lingua
import it.androcalcio.ui.Traduzioni

/** Testo dell'app: come material3.Text, ma in inglese se la lingua scelta è l'inglese. Tutti i file importano questo. */
@Composable
fun Text(
    text: String, modifier: Modifier = Modifier, color: Color = Color.Unspecified, fontSize: TextUnit = TextUnit.Unspecified,
    fontStyle: FontStyle? = null, fontWeight: FontWeight? = null, fontFamily: FontFamily? = null,
    letterSpacing: TextUnit = TextUnit.Unspecified, textDecoration: TextDecoration? = null, textAlign: TextAlign? = null,
    lineHeight: TextUnit = TextUnit.Unspecified, overflow: TextOverflow = TextOverflow.Clip, softWrap: Boolean = true,
    maxLines: Int = Int.MAX_VALUE, minLines: Int = 1, onTextLayout: ((TextLayoutResult) -> Unit)? = null,
    style: TextStyle = LocalTextStyle.current
) {
    val t = if (Lingua.inglese) Traduzioni.en(text) else text
    androidx.compose.material3.Text(
        text = t, modifier = modifier, color = color, fontSize = fontSize, fontStyle = fontStyle, fontWeight = fontWeight,
        fontFamily = fontFamily, letterSpacing = letterSpacing, textDecoration = textDecoration, textAlign = textAlign,
        lineHeight = lineHeight, overflow = overflow, softWrap = softWrap, maxLines = maxLines, minLines = minLines,
        onTextLayout = onTextLayout, style = style)
}

@Composable
fun Text(
    text: AnnotatedString, modifier: Modifier = Modifier, color: Color = Color.Unspecified, fontSize: TextUnit = TextUnit.Unspecified,
    fontStyle: FontStyle? = null, fontWeight: FontWeight? = null, fontFamily: FontFamily? = null,
    letterSpacing: TextUnit = TextUnit.Unspecified, textDecoration: TextDecoration? = null, textAlign: TextAlign? = null,
    lineHeight: TextUnit = TextUnit.Unspecified, overflow: TextOverflow = TextOverflow.Clip, softWrap: Boolean = true,
    maxLines: Int = Int.MAX_VALUE, minLines: Int = 1, inlineContent: Map<String, InlineTextContent> = mapOf(),
    onTextLayout: (TextLayoutResult) -> Unit = {}, style: TextStyle = LocalTextStyle.current
) {
    androidx.compose.material3.Text(
        text = text, modifier = modifier, color = color, fontSize = fontSize, fontStyle = fontStyle, fontWeight = fontWeight,
        fontFamily = fontFamily, letterSpacing = letterSpacing, textDecoration = textDecoration, textAlign = textAlign,
        lineHeight = lineHeight, overflow = overflow, softWrap = softWrap, maxLines = maxLines, minLines = minLines,
        inlineContent = inlineContent, onTextLayout = onTextLayout, style = style)
}

/** Testo già tradotto e poi in MAIUSCOLO (pulsanti, menu, lettere in colonna): si traduce prima di cambiare le maiuscole. */
fun maiuscolo(s: String): String = (if (Lingua.inglese) Traduzioni.en(s) else s).uppercase()


/**
 * Lavoro 0: dimensione del testo perché un titolo stia su una riga senza tagli ("COPPE SUDAMERICANE").
 * [maxCaratteri] = quanti caratteri entrano alla dimensione [base]; mai sotto il 70%.
 */
fun dimAdattiva(testo: String, base: Float, maxCaratteri: Int): androidx.compose.ui.unit.TextUnit =
    androidx.compose.ui.unit.TextUnit((base * minOf(1f, maxCaratteri.toFloat() / testo.length.coerceAtLeast(1))).coerceAtLeast(base * 0.7f),
        androidx.compose.ui.unit.TextUnitType.Sp)

/** Come [dimAdattiva], ma guarda la parola più lunga: per le voci su due righe (le parole non si spezzano a metà). */
fun dimParola(testo: String, base: Float, maxCaratteri: Int): androidx.compose.ui.unit.TextUnit =
    dimAdattiva(testo.split(' ').maxByOrNull { it.length } ?: testo, base, maxCaratteri)
