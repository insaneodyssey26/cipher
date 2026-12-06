package com.masum.cipher.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.SheetValue
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.masum.cipher.R
import com.masum.cipher.core.util.AppFormatters
import com.masum.cipher.core.util.DateTimeUtils
import com.masum.cipher.core.util.performVibrate
import com.masum.cipher.ui.theme.DMSans
import com.masum.cipher.ui.theme.EmeraldIncome
import com.masum.cipher.ui.theme.RoseExpense
import compose.icons.LucideIcons
import compose.icons.lucideicons.Calendar
import compose.icons.lucideicons.ChevronRight
import compose.icons.lucideicons.FileText
import kotlinx.coroutines.launch
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdjustBalanceSheet(
    currentBalance: Double,
    currencySymbol: String,
    locale: Locale,
    isHapticsEnabled: Boolean,
    onDismiss: () -> Unit,
    onConfirmAdjustment: (merchant: String, amount: Double, isIncome: Boolean, timestamp: Long, note: String?) -> Unit
) {
    val view = LocalView.current
    val focusManager = LocalFocusManager.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val coroutineScope = rememberCoroutineScope()
    val accent = MaterialTheme.colorScheme.primary

    val defaultOpeningName = stringResource(R.string.adjust_balance_opening_name)
    val defaultEntryName = stringResource(R.string.adjust_balance_entry_name)

    var newBalanceInput by remember { mutableStateOf("") }
    var noteText by remember {
        mutableStateOf(
            if (currentBalance == 0.0) defaultOpeningName else defaultEntryName
        )
    }
    var selectedTimestamp by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var showDatePicker by remember { mutableStateOf(false) }

    val parsedNewBalance = newBalanceInput.replace(",", ".").toDoubleOrNull()
    val difference = parsedNewBalance?.let { it - currentBalance }
    val canSubmit = difference != null && kotlin.math.abs(difference) >= 0.01

    val closeWithAnimation: () -> Unit = {
        coroutineScope.launch {
            sheetState.hide()
        }.invokeOnCompletion {
            if (!sheetState.isVisible) {
                onDismiss()
            }
        }
    }

    CipherSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = stringResource(R.string.adjust_balance_title),
                        style = TextStyle(fontFamily = DMSans, fontWeight = FontWeight.SemiBold, fontSize = 20.sp, letterSpacing = (-0.4).sp),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "${stringResource(R.string.adjust_balance_current)}: ${AppFormatters.formatCurrency(currentBalance, currencySymbol, locale, decimals = 2)}",
                        style = TextStyle(fontFamily = DMSans, fontSize = 13.sp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                val activeDiff = difference?.takeIf { kotlin.math.abs(it) >= 0.01 }
                var lastNonZeroDiff by remember { mutableStateOf<Double?>(null) }
                if (activeDiff != null) {
                    lastNonZeroDiff = activeDiff
                }
                val displayDiff = activeDiff ?: lastNonZeroDiff
                val isIncome = (displayDiff ?: 0.0) > 0
                val diffColor by animateColorAsState(
                    targetValue = if (isIncome) EmeraldIncome else RoseExpense,
                    animationSpec = tween(200),
                    label = "deltaChipColor"
                )

                AnimatedVisibility(
                    visible = activeDiff != null,
                    enter = fadeIn(tween(180)) + scaleIn(initialScale = 0.92f, animationSpec = tween(180)),
                    exit = fadeOut(tween(120)) + scaleOut(targetScale = 0.92f, animationSpec = tween(120))
                ) {
                    val diffValue = displayDiff ?: 0.0
                    val formattedDiff = AppFormatters.formatCurrency(kotlin.math.abs(diffValue), currencySymbol, locale, decimals = 2)
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(diffColor.copy(alpha = 0.12f))
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = if (isIncome) "+$formattedDiff" else "-$formattedDiff",
                            style = TextStyle(
                                fontFamily = DMSans,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 12.5.sp,
                                fontFeatureSettings = "tnum"
                            ),
                            color = diffColor,
                            maxLines = 1
                        )
                    }
                }
            }

            Spacer(Modifier.height(18.dp))

            FormHeroAmount(
                value = newBalanceInput,
                onValueChange = { input ->
                    val clean = input.filter { it.isDigit() || it == '.' || it == ',' }
                    if (clean.count { it == '.' || it == ',' } <= 1) {
                        newBalanceInput = clean
                    }
                },
                currencySymbol = currencySymbol,
                accent = accent,
                placeholder = "0.00",
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() })
            )

            Spacer(Modifier.height(8.dp))

            val feedbackPair = difference?.let { diff ->
                val formattedDiff = AppFormatters.formatCurrency(kotlin.math.abs(diff), currencySymbol, locale, decimals = 2)
                when {
                    diff > 0.009 -> Pair(stringResource(R.string.adjust_balance_income_added, formattedDiff), EmeraldIncome)
                    diff < -0.009 -> Pair(stringResource(R.string.adjust_balance_expense_logged, formattedDiff), RoseExpense)
                    else -> Pair(stringResource(R.string.adjust_balance_no_change), MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }

            Text(
                text = feedbackPair?.first ?: stringResource(R.string.adjust_balance_subtitle),
                style = TextStyle(fontFamily = DMSans, fontWeight = FontWeight.Medium, fontSize = 12.5.sp),
                color = feedbackPair?.second ?: MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
            )

            Spacer(Modifier.height(24.dp))

            Column(
                modifier = Modifier.padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                FormGroup {
                    FormRow {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                imageVector = LucideIcons.FileText,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                            BasicTextField(
                                value = noteText,
                                onValueChange = { noteText = it },
                                textStyle = TextStyle(
                                    fontFamily = DMSans,
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 15.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                ),
                                cursorBrush = SolidColor(accent),
                                singleLine = true,
                                modifier = Modifier.weight(1f),
                                decorationBox = { innerTextField ->
                                    if (noteText.isEmpty()) {
                                        Text(
                                            text = stringResource(R.string.adjust_balance_note_label),
                                            style = TextStyle(
                                                fontFamily = DMSans,
                                                fontSize = 15.sp,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                                            )
                                        )
                                    }
                                    innerTextField()
                                }
                            )
                        }
                    }

                    FormHairline()

                    FormRow(onClick = {
                        view.performVibrate(isHapticsEnabled, isLongPress = false)
                        showDatePicker = true
                    }) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Icon(
                                    imageVector = LucideIcons.Calendar,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = AppFormatters.formatFullDate(selectedTimestamp, locale = locale),
                                    style = TextStyle(fontFamily = DMSans, fontWeight = FontWeight.Medium, fontSize = 15.sp),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            Icon(
                                imageVector = LucideIcons.ChevronRight,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }

            if (showDatePicker) {
                val datePickerState = rememberDatePickerState(
                    initialSelectedDateMillis = selectedTimestamp
                )
                DatePickerDialog(
                    onDismissRequest = { showDatePicker = false },
                    confirmButton = {
                        TextButton(
                            onClick = {
                                AppHaptics.tick()
                                datePickerState.selectedDateMillis?.let { pickedUtcMillis ->
                                    selectedTimestamp = DateTimeUtils.utcEpochMillisToLocalStartOfDay(pickedUtcMillis)
                                }
                                showDatePicker = false
                            }
                        ) {
                            Text(stringResource(R.string.action_select), fontWeight = FontWeight.Bold)
                        }
                    },
                    dismissButton = {
                        TextButton(
                            onClick = {
                                AppHaptics.tick()
                                showDatePicker = false
                            }
                        ) {
                            Text(stringResource(R.string.cancel))
                        }
                    }
                ) {
                    DatePicker(
                        state = datePickerState,
                        showModeToggle = false
                    )
                }
            }

            FormPrimaryButton(
                text = stringResource(R.string.adjust_balance_action_save),
                enabled = canSubmit,
                accent = accent,
                background = Color.Transparent,
                onClick = {
                    val diff = difference ?: return@FormPrimaryButton
                    if (kotlin.math.abs(diff) < 0.01) return@FormPrimaryButton

                    view.performVibrate(isHapticsEnabled, isLongPress = true)
                    val isIncome = diff > 0
                    val absAmount = kotlin.math.abs(diff)
                    val merchant = noteText.ifBlank {
                        if (isIncome) defaultOpeningName else defaultEntryName
                    }

                    onConfirmAdjustment(
                        merchant,
                        absAmount,
                        isIncome,
                        selectedTimestamp,
                        noteText.ifBlank { null }
                    )
                    closeWithAnimation()
                }
            )
        }
    }
}
