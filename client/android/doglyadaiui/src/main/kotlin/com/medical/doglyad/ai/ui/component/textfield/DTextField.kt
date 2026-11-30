package com.medical.doglyad.ai.ui

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.focus.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.layout.*
import androidx.compose.ui.text.input.*
import androidx.compose.ui.unit.*

@Composable
fun <Focus> DTextField(
    controller: DTextFieldController,
    focus: DTextFieldFocus<Focus>? = null,
    title: String,
    placeholder: String,
    mode: DTextFieldModeInterface =
        DTextFieldSingleLineMode(),
    keyboardType: KeyboardType = KeyboardType.Text,
    autocapitalization: KeyboardCapitalization =
        KeyboardCapitalization.Sentences,
    leading: (@Composable () -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
    onSubmit: () -> Unit = {},
    isDisabled: Boolean = false,
    accessibilityElement: DAccessibilityChildBehavior? =
        null,
    accessibilityIdentifier: String? = null,
) {
    val theme = DTheme.current
    val requester = remember { FocusRequester() }
    val previewFocusedField = LocalDPreviewFocusedField.current
    LaunchedEffect(
        previewFocusedField,
    ) {
        if (focus != null && previewFocusedField == focus.value && !isDisabled) {

            kotlinx.coroutines.delay(
                200,
            )
            requester.requestFocus()
        }
    }
    val scrollController = LocalDFocusScrollController.current
    val scrollState = LocalDFocusScrollState.current
    DisposableEffect(
        scrollController,
        focus?.value,
    ) {
        onDispose {
            focus?.value?.let {
                scrollController?.removeItem(
                    it as Any,
                )
            }
        }
    }
    var isInternallyFocused by remember {
        mutableStateOf(
            false,
        )
    }
    val isFocused = focus?.isFocused ?: isInternallyFocused
    val isError = controller.isError || controller.errorText != null
    val fillColor = if (isError) theme.color.dangerBackground else theme.color.grayscaleBackground
    val titleColor =
        when {
            isError -> theme.color.dangerDefault
            isFocused -> theme.color.primaryDefault
            else -> theme.color.grayscalePlacehold
        }
    val borderColor =
        when {
            isError -> theme.color.dangerDefault
            isFocused -> theme.color.primaryDefault
            else -> Color.Transparent
        }
    LaunchedEffect(
        isFocused,
    ) {
        if (isFocused && !isInternallyFocused && !isDisabled) requester.requestFocus()
    }
    Column(
        Modifier.onGloballyPositioned { coordinates ->
            if (focus != null && scrollState != null)
                scrollController?.updateItem(
                    focus.value as Any,
                    coordinates.positionInRoot().y,
                    scrollState,
                )
        },
    ) {
        Row(
            Modifier.fillMaxWidth()
                .background(
                    fillColor,
                    RoundedCornerShape(
                        theme.size.cardCornerRadius,
                    ),
                )
                .border(
                    theme.size.s1,
                    borderColor,
                    RoundedCornerShape(
                        theme.size.cardCornerRadius,
                    ),
                )
                .clickable(
                    enabled = !isDisabled,
                ) {
                    requester.requestFocus()
                }
                .padding(
                    theme.size.s10,
                ),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (leading != null) {
                Spacer(
                    Modifier.width(
                        theme.size.s16,
                    ),
                )
                leading()
            }
            Column(
                Modifier.weight(
                    1f,
                ),
            ) {
                DText(
                    title,
                    font =
                        theme.typography.textSmall.copy(
                            fontSize = 10.sp,
                        ),
                    color = titleColor,
                )
                Spacer(
                    Modifier.height(
                        theme.size.s2,
                    ),
                )
                BasicTextField(
                    value = controller.text,
                    onValueChange = controller::setText,
                    enabled = !isDisabled,
                    modifier =
                        Modifier.fillMaxWidth()
                            .focusRequester(
                                requester,
                            )
                            .onFocusChanged {
                                isInternallyFocused = it.isFocused
                                if (focus != null) {
                                    if (it.isFocused) focus.state.value = focus.value
                                    else if (focus.isFocused) focus.state.value = null
                                }
                            }
                            .dAccessibility(
                                accessibilityElement,
                                accessibilityIdentifier,
                            ),
                    textStyle =
                        theme.typography.textSmall.copy(
                            color =
                                theme.color.grayscaleHeader,
                        ),
                    cursorBrush =
                        SolidColor(
                            borderColor,
                        ),
                    singleLine = mode.lineLimit.last == 1,
                    minLines = mode.lineLimit.first,
                    maxLines = mode.lineLimit.last,
                    keyboardOptions =
                        KeyboardOptions(
                            capitalization =
                                autocapitalization,
                            keyboardType = keyboardType,
                            imeAction = mode.submitLabel,
                        ),
                    keyboardActions =
                        KeyboardActions(
                            onAny = { onSubmit() },
                        ),
                    decorationBox = { field ->
                        Box {
                            if (controller.text.isEmpty())
                                DText(
                                    placeholder,
                                    font =
                                        theme.typography
                                            .textSmall,
                                    color =
                                        theme.color
                                            .grayscalePlacehold,
                                )
                            field()
                        }
                    },
                )
            }
            if (trailing != null) {
                Spacer(
                    Modifier.width(
                        theme.size.s16,
                    ),
                )
                trailing()
            }
        }
        controller.errorText
            ?.takeIf { it.isNotEmpty() }
            ?.let {
                DText(
                    it,
                    font = theme.typography.textXSmall,
                    color = theme.color.dangerDefault,
                    modifier =
                        Modifier.padding(
                            top = theme.size.s4,
                            start = theme.size.s8,
                            end = theme.size.s8,
                        ),
                )
            }
    }
}

@Composable
fun DTextField(
    controller: DTextFieldController,
    title: String,
    placeholder: String,
    mode: DTextFieldModeInterface =
        DTextFieldSingleLineMode(),
    keyboardType: KeyboardType = KeyboardType.Text,
    autocapitalization: KeyboardCapitalization =
        KeyboardCapitalization.Sentences,
    leading: (@Composable () -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
    onSubmit: () -> Unit = {},
    isDisabled: Boolean = false,
    accessibilityElement: DAccessibilityChildBehavior? =
        null,
    accessibilityIdentifier: String? = null,
) {
    DTextField<Boolean>(
        controller = controller,
        title = title,
        placeholder = placeholder,
        focus = null,
        mode = mode,
        keyboardType = keyboardType,
        autocapitalization = autocapitalization,
        leading = leading,
        trailing = trailing,
        onSubmit = onSubmit,
        isDisabled = isDisabled,
        accessibilityElement = accessibilityElement,
        accessibilityIdentifier = accessibilityIdentifier,
    )
}
