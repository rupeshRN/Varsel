package com.varsel.expensetracker.ui.components.keypad

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.TextFieldColors
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.withStyle
import com.varsel.expensetracker.util.numeric.NumericKeypadMode
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Drop-in replacement for [OutlinedTextField] on **strictly numeric-only** inputs.
 *
 * When the user's **Custom Calculator Keypad** preference is enabled in General Settings,
 * tapping the field opens the compact slide-up keypad without showing the Android keyboard.
 * Expressions such as `500 + 18%` render directly inside this field alongside a pulsing
 * inline caret, while the live result appears inside the wide `=` button and commits to
 * [onValueChange] on `=` or Enter.
 */
@Composable
fun NumericKeypadOutlinedTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    mode: NumericKeypadMode = NumericKeypadMode.CALCULATOR,
    maxDecimals: Int = 2,
    enabled: Boolean = true,
    label: @Composable (() -> Unit)? = null,
    placeholder: @Composable (() -> Unit)? = null,
    leadingIcon: @Composable (() -> Unit)? = null,
    trailingIcon: @Composable (() -> Unit)? = null,
    prefix: @Composable (() -> Unit)? = null,
    suffix: @Composable (() -> Unit)? = null,
    supportingText: @Composable (() -> Unit)? = null,
    isError: Boolean = false,
    textStyle: TextStyle = LocalTextStyle.current,
    shape: Shape = OutlinedTextFieldDefaults.shape,
    colors: TextFieldColors? = null,
    keyboardOptions: KeyboardOptions = KeyboardOptions(
        keyboardType = if (mode == NumericKeypadMode.INTEGER) KeyboardType.Number else KeyboardType.Decimal
    ),
    keyboardActions: KeyboardActions = KeyboardActions.Default
) {
    val controller = LocalNumericKeypadController.current
    val isUsingCustom = controller != null && controller.isEnabled && enabled
    val fieldId = remember { Any() }
    val latestOnValueChange by rememberUpdatedState(onValueChange)
    val latestValue by rememberUpdatedState(value)

    val keyboardController = LocalSoftwareKeyboardController.current
    val interactionSource = remember { MutableInteractionSource() }
    val bringIntoViewRequester = remember { BringIntoViewRequester() }
    val scope = rememberCoroutineScope()

    val activeSession = controller?.activeSession
    val isActive = isUsingCustom && activeSession?.fieldId == fieldId

    DisposableEffect(controller, fieldId) {
        onDispose {
            controller?.dismissIfMatches(fieldId)
        }
    }

    LaunchedEffect(interactionSource, isUsingCustom, enabled) {
        if (!isUsingCustom || !enabled || controller == null) return@LaunchedEffect
        interactionSource.interactions.collect { interaction ->
            if (interaction is PressInteraction.Release) {
                keyboardController?.hide()
                scope.launch { bringIntoViewRequester.bringIntoView() }
                controller.open(
                    fieldId = fieldId,
                    mode = mode,
                    maxDecimals = maxDecimals,
                    initialValue = latestValue,
                    onCommit = { latestOnValueChange(it) }
                )
            }
        }
    }

    var caretVisible by remember { mutableStateOf(true) }
    LaunchedEffect(isActive) {
        if (!isActive) {
            caretVisible = false
            return@LaunchedEffect
        }
        caretVisible = true
        while (true) {
            delay(530)
            caretVisible = !caretVisible
        }
    }

    val caretColor = if (isError) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
    val activeTransformation = remember(isActive, caretVisible, caretColor) {
        if (!isActive) {
            VisualTransformation.None
        } else {
            BlinkingEndCaretTransformation(
                caretColor = if (caretVisible) caretColor else Color.Transparent
            )
        }
    }

    val baseColors = colors ?: OutlinedTextFieldDefaults.colors()
    val effectiveColors = if (isActive) {
        baseColors.copy(
            unfocusedIndicatorColor = if (isError) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
            unfocusedLabelColor = if (isError) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
            unfocusedLeadingIconColor = if (isError) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
        )
    } else {
        baseColors
    }

    val displayedValue = if (isActive && activeSession != null) {
        activeSession.currentExpression
    } else {
        value
    }

    OutlinedTextField(
        value = displayedValue,
        onValueChange = { next ->
            if (!isUsingCustom) {
                onValueChange(next)
            }
        },
        modifier = modifier.bringIntoViewRequester(bringIntoViewRequester),
        enabled = enabled,
        readOnly = isUsingCustom,
        textStyle = textStyle.copy(fontFeatureSettings = "tnum"),
        label = label,
        placeholder = placeholder,
        leadingIcon = leadingIcon,
        trailingIcon = trailingIcon,
        prefix = prefix,
        suffix = suffix,
        supportingText = supportingText,
        isError = isError,
        visualTransformation = activeTransformation,
        keyboardOptions = if (isUsingCustom) KeyboardOptions.Default else keyboardOptions,
        keyboardActions = keyboardActions,
        singleLine = true,
        shape = shape,
        colors = effectiveColors,
        interactionSource = interactionSource
    )
}

/**
 * Drop-in replacement for hero [BasicTextField] numeric inputs (such as large `₹ 0.00`
 * transaction entry headers). Preserves exact typography, cursor brush, and placeholder
 * decoration while rendering live expressions like `500 + 18%` inline.
 */
@Composable
fun NumericKeypadBasicTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    mode: NumericKeypadMode = NumericKeypadMode.CALCULATOR,
    maxDecimals: Int = 2,
    textStyle: TextStyle = LocalTextStyle.current,
    cursorBrush: Brush = SolidColor(MaterialTheme.colorScheme.primary),
    decorationBox: @Composable (innerTextField: @Composable () -> Unit) -> Unit = { inner -> inner() }
) {
    val controller = LocalNumericKeypadController.current
    val isUsingCustom = controller != null && controller.isEnabled
    val fieldId = remember { Any() }
    val latestOnValueChange by rememberUpdatedState(onValueChange)
    val latestValue by rememberUpdatedState(value)

    val keyboardController = LocalSoftwareKeyboardController.current
    val interactionSource = remember { MutableInteractionSource() }
    val bringIntoViewRequester = remember { BringIntoViewRequester() }
    val scope = rememberCoroutineScope()

    val activeSession = controller?.activeSession
    val isActive = isUsingCustom && activeSession?.fieldId == fieldId

    DisposableEffect(controller, fieldId) {
        onDispose {
            controller?.dismissIfMatches(fieldId)
        }
    }

    LaunchedEffect(interactionSource, isUsingCustom) {
        if (!isUsingCustom || controller == null) return@LaunchedEffect
        interactionSource.interactions.collect { interaction ->
            if (interaction is PressInteraction.Release) {
                keyboardController?.hide()
                scope.launch { bringIntoViewRequester.bringIntoView() }
                controller.open(
                    fieldId = fieldId,
                    mode = mode,
                    maxDecimals = maxDecimals,
                    initialValue = latestValue,
                    onCommit = { latestOnValueChange(it) }
                )
            }
        }
    }

    var caretVisible by remember { mutableStateOf(true) }
    LaunchedEffect(isActive) {
        if (!isActive) {
            caretVisible = false
            return@LaunchedEffect
        }
        caretVisible = true
        while (true) {
            delay(530)
            caretVisible = !caretVisible
        }
    }

    val caretColor = MaterialTheme.colorScheme.primary
    val activeTransformation = remember(isActive, caretVisible, caretColor) {
        if (!isActive) {
            VisualTransformation.None
        } else {
            BlinkingEndCaretTransformation(
                caretColor = if (caretVisible) caretColor else Color.Transparent
            )
        }
    }

    val displayedValue = if (isActive && activeSession != null) {
        activeSession.currentExpression
    } else {
        value
    }

    BasicTextField(
        value = displayedValue,
        onValueChange = { next ->
            if (!isUsingCustom) {
                onValueChange(next)
            }
        },
        textStyle = textStyle.copy(fontFeatureSettings = "tnum"),
        cursorBrush = cursorBrush,
        readOnly = isUsingCustom,
        singleLine = true,
        visualTransformation = activeTransformation,
        keyboardOptions = if (isUsingCustom) {
            KeyboardOptions.Default
        } else {
            KeyboardOptions(
                keyboardType = if (mode == NumericKeypadMode.INTEGER) KeyboardType.Number else KeyboardType.Decimal
            )
        },
        interactionSource = interactionSource,
        decorationBox = decorationBox,
        modifier = modifier.bringIntoViewRequester(bringIntoViewRequester)
    )
}

private class BlinkingEndCaretTransformation(
    private val caretColor: Color
) : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        val out = buildAnnotatedString {
            append(text)
            withStyle(SpanStyle(color = caretColor)) {
                append("|")
            }
        }
        val originalLength = text.length
        val offsetMapping = object : OffsetMapping {
            override fun originalToTransformed(offset: Int): Int = offset.coerceIn(0, originalLength)
            override fun transformedToOriginal(offset: Int): Int = offset.coerceIn(0, originalLength)
        }
        return TransformedText(out, offsetMapping)
    }
}
