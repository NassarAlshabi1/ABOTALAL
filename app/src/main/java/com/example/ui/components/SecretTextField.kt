package com.example.ui.components
import com.example.ui.theme.Radii

import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.example.ui.theme.CairoFontFamily

/**
 * The one secret-input component: masked by default, eye toggle with an
 * Arabic dynamic description and a 48dp target, password keyboard with
 * autocorrect off (the keyboard must not learn the secret), single line.
 *
 * Visibility resets whenever [resetKey] changes (e.g. switching bot or
 * provider), so a revealed secret never carries over to another account.
 */
@Composable
fun SecretTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    placeholder: String? = null,
    supportingText: String? = null,
    isError: Boolean = false,
    enabled: Boolean = true,
    resetKey: Any? = null,
    shape: Shape = RoundedCornerShape(Radii.sm),
) {
    var visible by remember(resetKey) { mutableStateOf(false) }
    OutlinedTextField(
        value = value,
        onValueChange = { onValueChange(it.capped(FieldLimits.SECRET)) },
        label = { Text(label, fontFamily = CairoFontFamily) },
        placeholder = placeholder?.let { { Text(it, fontFamily = CairoFontFamily) } },
        supportingText = supportingText?.let { { Text(it, fontFamily = CairoFontFamily) } },
        isError = isError,
        enabled = enabled,
        singleLine = true,
        visualTransformation = if (visible) VisualTransformation.None else PasswordVisualTransformation(),
        keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.Password,
            autoCorrectEnabled = false,
        ),
        trailingIcon = {
            IconButton(
                onClick = { visible = !visible },
                enabled = enabled,
                modifier = Modifier.size(48.dp),
            ) {
                Icon(
                    imageVector = if (visible) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                    contentDescription = if (visible) "إخفاء السر" else "إظهار السر",
                )
            }
        },
        modifier = modifier,
        shape = shape,
    )
}
