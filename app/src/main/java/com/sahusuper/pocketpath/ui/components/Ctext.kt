package com.sahusuper.pocketpath.ui.components

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

/**
 * A customized Text component that integrates with the project's Typography and Theme.
 *
 * @param style Use [MaterialTheme.typography] styles (e.g., .headlineMedium, .bodyLarge).
 */
@Composable
fun CText(
    text: String,
    modifier: Modifier = Modifier,
    style: TextStyle = MaterialTheme.typography.bodyLarge,
    fontWeight: FontWeight? = null,
    fontStyle: FontStyle = FontStyle.Normal,
    fontSize: Int? = null,
    color: Color = Color.Unspecified
) {
    Text(
        text = text,
        style = style.copy(
            fontWeight = fontWeight ?: style.fontWeight,
            fontStyle = fontStyle,
            fontSize = fontSize?.sp ?: style.fontSize,
        ),
        // Automatically picks light/dark text color from theme if not specified
        color = if (color == Color.Unspecified) MaterialTheme.colorScheme.onBackground else color,
        modifier = modifier
    )
}
