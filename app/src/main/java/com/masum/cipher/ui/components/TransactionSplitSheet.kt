package com.masum.cipher.ui.components

import android.content.Intent
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.masum.cipher.R
import com.masum.cipher.core.domain.model.SplitMode
import com.masum.cipher.core.data.local.entity.CustomCategoryEntity
import com.masum.cipher.core.domain.model.AccountItem
import com.masum.cipher.core.domain.model.CategoryHelper
import com.masum.cipher.core.domain.model.SplitParticipant
import com.masum.cipher.core.util.SplitCalculator
import com.masum.cipher.core.util.performVibrate
import com.masum.cipher.ui.theme.DMSans
import com.masum.cipher.ui.theme.EmeraldIncome
import com.masum.cipher.ui.theme.RoseExpense
import compose.icons.LucideIcons
import compose.icons.lucideicons.ChevronDown
import compose.icons.lucideicons.ChevronRight
import compose.icons.lucideicons.FileText
import compose.icons.lucideicons.Plus
import compose.icons.lucideicons.Share2
import compose.icons.lucideicons.UserPlus
import compose.icons.lucideicons.Wallet
import compose.icons.lucideicons.X
import kotlinx.coroutines.launch
import java.util.Locale
import kotlin.math.abs

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransactionSplitSheet(
    expenseName: String,
    totalAmount: Double,
    currencySymbol: String,
    initialParticipants: List<SplitParticipant>,
    isHapticsEnabled: Boolean,
    suggestedParticipants: List<String> = emptyList(),
    accounts: List<AccountItem> = emptyList(),
    customCategories: List<CustomCategoryEntity> = emptyList(),
    isStandaloneAdd: Boolean = false,
    onDismiss: () -> Unit,
    onDraftChange: ((List<SplitParticipant>) -> Unit)? = null,
    onDraftStandaloneChange: ((String, String, List<SplitParticipant>) -> Unit)? = null,
    onSaveSplits: ((List<SplitParticipant>) -> Unit)? = null,
    onSaveNewSplitExpense: ((String, Double, List<SplitParticipant>, String, Long?, String?) -> Unit)? = null,
    onCreateCustomCategory: ((String, String, Long) -> Unit)? = null
) {
    val view = LocalView.current
    val context = LocalContext.current
    val density = LocalDensity.current
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val coroutineScope = rememberCoroutineScope()
    val accent = MaterialTheme.colorScheme.primary

    var standaloneExpenseName by remember { mutableStateOf(expenseName) }
    var standaloneNote by remember { mutableStateOf("") }
    var isNoteExpanded by remember { mutableStateOf(false) }
    val noteFocusRequester = remember { FocusRequester() }
    LaunchedEffect(isNoteExpanded) {
        if (isNoteExpanded) {
            noteFocusRequester.requestFocus()
        }
    }
    var selectedCategory by remember { mutableStateOf("OTHERS") }
    var selectedAccountId by remember(accounts) { mutableStateOf(accounts.firstOrNull()?.id) }
    var showAccountMenu by remember { mutableStateOf(false) }
    var showCategoryPicker by remember { mutableStateOf(false) }
    var showCreateCategorySheet by remember { mutableStateOf(false) }
    val selectedCategoryItem = remember(selectedCategory, customCategories) {
        CategoryHelper.resolveCategory(selectedCategory, customCategories)
    }
    var standaloneTotalStr by remember {
        mutableStateOf(
            if (totalAmount > 0) {
                if (totalAmount % 1.0 == 0.0) totalAmount.toLong().toString()
                else String.format(Locale.US, "%.2f", totalAmount)
            } else ""
        )
    }

    val currentEffectiveTotal = if (isStandaloneAdd) {
        standaloneTotalStr.toDoubleOrNull() ?: 0.0
    } else {
        totalAmount
    }

    var splitMode by remember { mutableStateOf(SplitMode.EQUAL) }
    var participants by remember {
        mutableStateOf(
            initialParticipants.ifEmpty {
                listOf(
                    SplitParticipant(
                        name = "You",
                        isCurrentUser = true,
                        amount = currentEffectiveTotal,
                        percentage = 100.0
                    )
                )
            }
        )
    }

    var exactInputs by remember {
        mutableStateOf(
            participants.associate { p ->
                p.id to if (p.amount == 0.0) "" else if (p.amount % 1.0 == 0.0) p.amount.toLong().toString() else String.format(Locale.US, "%.2f", p.amount)
            }
        )
    }

    var percentageInputs by remember {
        mutableStateOf(
            participants.associate { p ->
                p.id to if (p.percentage == 0.0) "" else if (p.percentage % 1.0 == 0.0) p.percentage.toLong().toString() else String.format(Locale.US, "%.1f", p.percentage)
            }
        )
    }

    fun syncInputMaps(currentList: List<SplitParticipant>) {
        exactInputs = currentList.associate { p ->
            p.id to if (p.amount == 0.0) "" else if (p.amount % 1.0 == 0.0) p.amount.toLong().toString() else String.format(Locale.US, "%.2f", p.amount)
        }
        percentageInputs = currentList.associate { p ->
            p.id to if (p.percentage == 0.0) "" else if (p.percentage % 1.0 == 0.0) p.percentage.toLong().toString() else String.format(Locale.US, "%.1f", p.percentage)
        }
    }

    var newPersonName by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    fun recalculateSplits(currentList: List<SplitParticipant>, mode: SplitMode, total: Double): List<SplitParticipant> {
        return when (mode) {
            SplitMode.EQUAL -> SplitCalculator.calculateEqualSplits(total, currentList)
            SplitMode.PERCENTAGE -> SplitCalculator.calculatePercentageSplits(total, currentList)
            SplitMode.EXACT -> currentList
        }
    }

    fun notifyDraftChanged(updatedList: List<SplitParticipant>) {
        onDraftChange?.invoke(updatedList)
        if (isStandaloneAdd) {
            onDraftStandaloneChange?.invoke(standaloneExpenseName, standaloneTotalStr, updatedList)
        }
    }

    fun addParticipantWithName(rawName: String) {
        val trimmed = rawName.trim()
        if (trimmed.isNotBlank()) {
            view.performVibrate(isHapticsEnabled)
            val updated = participants + SplitParticipant(name = trimmed)
            val recalculated = recalculateSplits(updated, splitMode, currentEffectiveTotal)
            participants = recalculated
            syncInputMaps(recalculated)
            newPersonName = ""
            errorMessage = null
            notifyDraftChanged(recalculated)
        }
    }

    val availableSuggestions = remember(suggestedParticipants, participants) {
        val currentNamesLower = participants.map { it.name.trim().lowercase(Locale.ROOT) }.toSet()
        suggestedParticipants.filter { suggestion ->
            val sLower = suggestion.trim().lowercase(Locale.ROOT)
            sLower.isNotBlank() && sLower != "you" && !currentNamesLower.contains(sLower)
        }
    }

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val closeWithAnimation: () -> Unit = {
        focusManager.clearFocus()
        keyboardController?.hide()
        coroutineScope.launch {
            sheetState.hide()
        }.invokeOnCompletion {
            if (!sheetState.isVisible) {
                onDismiss()
            }
        }
    }

    val scrollState = rememberScrollState()

    CipherSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        modifier = Modifier
            .statusBarsPadding()
            .padding(top = 12.dp),
        contentWindowInsets = { WindowInsets(0, 0, 0, 0) }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.navigationBars.union(WindowInsets.ime))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f, fill = false)
                    .verticalScroll(scrollState)
            ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    if (isStandaloneAdd) {
                        Text(
                            text = stringResource(R.string.split_title),
                            style = TextStyle(fontFamily = DMSans, fontWeight = FontWeight.SemiBold, fontSize = 20.sp, letterSpacing = (-0.4).sp),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    } else {
                        Text(
                            text = stringResource(R.string.split_title),
                            style = TextStyle(fontFamily = DMSans, fontWeight = FontWeight.Medium, fontSize = 12.sp),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "${expenseName.ifBlank { "Expense" }} • ${currencySymbol}${String.format(Locale.US, "%.2f", totalAmount)}",
                            style = TextStyle(fontFamily = DMSans, fontWeight = FontWeight.SemiBold, fontSize = 19.sp, letterSpacing = (-0.3).sp, fontFeatureSettings = "tnum"),
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (participants.size > 1 && currentEffectiveTotal > 0) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f))
                                .clickable {
                                    view.performVibrate(isHapticsEnabled)
                                    val currentExpenseTitle = if (isStandaloneAdd) standaloneExpenseName.ifBlank { "Expense" } else expenseName.ifBlank { "Expense" }
                                    val message = SplitCalculator.formatShareBreakdownMessage(
                                        expenseName = currentExpenseTitle,
                                        totalAmount = currentEffectiveTotal,
                                        currencySymbol = currencySymbol,
                                        participants = participants
                                    )
                                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                        type = "text/plain"
                                        putExtra(Intent.EXTRA_TEXT, message)
                                    }
                                    context.startActivity(Intent.createChooser(shareIntent, "Share Split Breakdown"))
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = LucideIcons.Share2,
                                contentDescription = stringResource(R.string.split_share_whatsapp),
                                tint = accent,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f))
                            .clickable {
                                view.performVibrate(isHapticsEnabled)
                                closeWithAnimation()
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = LucideIcons.X,
                            contentDescription = stringResource(R.string.action_close),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            if (isStandaloneAdd) {
                Spacer(Modifier.height(10.dp))

                FormHeroAmount(
                    value = standaloneTotalStr,
                    onValueChange = { inputStr ->
                        val sanitized = inputStr.filter { it.isDigit() || it == '.' }
                        if (sanitized.count { it == '.' } <= 1) {
                            standaloneTotalStr = sanitized
                            errorMessage = null
                            val parsed = sanitized.toDoubleOrNull() ?: 0.0
                            val recalculated = recalculateSplits(participants, splitMode, parsed)
                            participants = recalculated
                            syncInputMaps(recalculated)
                            onDraftStandaloneChange?.invoke(standaloneExpenseName, sanitized, recalculated)
                        }
                    },
                    currencySymbol = currencySymbol,
                    accent = accent,
                    placeholder = "0.00",
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = ImeAction.Next),
                    keyboardActions = KeyboardActions(onNext = { focusManager.clearFocus() })
                )

                Spacer(Modifier.height(16.dp))

                Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                    FormGroup {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                onClick = {
                                    view.performVibrate(isHapticsEnabled, isLongPress = false)
                                    focusManager.clearFocus()
                                    keyboardController?.hide()
                                    showCategoryPicker = true
                                },
                                shape = RoundedCornerShape(50),
                                color = selectedCategoryItem.color.copy(alpha = 0.14f)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = selectedCategoryItem.icon,
                                        contentDescription = null,
                                        tint = selectedCategoryItem.color,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = selectedCategoryItem.displayName,
                                        style = TextStyle(
                                            fontFamily = DMSans,
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 12.5.sp
                                        ),
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1
                                    )
                                    Icon(
                                        imageVector = LucideIcons.ChevronDown,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(13.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.width(12.dp))

                            BasicTextField(
                                value = standaloneExpenseName,
                                onValueChange = {
                                    standaloneExpenseName = it
                                    errorMessage = null
                                    onDraftStandaloneChange?.invoke(it, standaloneTotalStr, participants)
                                },
                                textStyle = TextStyle(
                                    fontFamily = DMSans,
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 15.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                ),
                                cursorBrush = SolidColor(accent),
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(
                                    capitalization = KeyboardCapitalization.Sentences,
                                    imeAction = ImeAction.Next
                                ),
                                modifier = Modifier.weight(1f),
                                decorationBox = { innerTextField ->
                                    if (standaloneExpenseName.isBlank()) {
                                        Text(
                                            text = "Expense description",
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
                        if (accounts.isNotEmpty()) {
                            val selectedAccount = accounts.find { it.id == selectedAccountId } ?: accounts.first()
                            FormHairline()
                            Box(modifier = Modifier.fillMaxWidth()) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            view.performVibrate(isHapticsEnabled, isLongPress = false)
                                            focusManager.clearFocus()
                                            keyboardController?.hide()
                                            showAccountMenu = true
                                        }
                                        .padding(horizontal = 16.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(28.dp)
                                            .clip(CircleShape)
                                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = LucideIcons.Wallet,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(15.dp)
                                        )
                                    }
                                    Text(
                                        text = selectedAccount.name,
                                        style = TextStyle(
                                            fontFamily = DMSans,
                                            fontSize = 15.sp,
                                            fontWeight = FontWeight.Medium
                                        ),
                                        color = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Icon(
                                        imageVector = LucideIcons.ChevronRight,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                                DropdownMenu(
                                    expanded = showAccountMenu,
                                    onDismissRequest = { showAccountMenu = false }
                                ) {
                                    accounts.forEach { acc ->
                                        DropdownMenuItem(
                                            text = {
                                                Text(
                                                    text = acc.name,
                                                    style = TextStyle(
                                                        fontFamily = DMSans,
                                                        fontWeight = if (acc.id == selectedAccountId) FontWeight.SemiBold else FontWeight.Normal,
                                                        fontSize = 14.sp
                                                    )
                                                )
                                            },
                                            onClick = {
                                                selectedAccountId = acc.id
                                                showAccountMenu = false
                                            }
                                        )
                                    }
                                }
                            }
                        }
                        FormHairline()
                        if (!isNoteExpanded && standaloneNote.isBlank()) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        view.performVibrate(isHapticsEnabled, isLongPress = false)
                                        isNoteExpanded = true
                                    }
                                    .padding(horizontal = 16.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = LucideIcons.FileText,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "Add note",
                                    style = TextStyle(
                                        fontFamily = DMSans,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Medium
                                    ),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                                )
                            }
                        } else {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = LucideIcons.FileText,
                                    contentDescription = null,
                                    tint = accent,
                                    modifier = Modifier.size(16.dp)
                                )
                                BasicTextField(
                                    value = standaloneNote,
                                    onValueChange = { standaloneNote = it },
                                    textStyle = TextStyle(
                                        fontFamily = DMSans,
                                        fontWeight = FontWeight.Normal,
                                        fontSize = 14.sp,
                                        color = MaterialTheme.colorScheme.onSurface
                                    ),
                                    cursorBrush = SolidColor(accent),
                                    maxLines = 3,
                                    keyboardOptions = KeyboardOptions(
                                        capitalization = KeyboardCapitalization.Sentences,
                                        imeAction = ImeAction.Done
                                    ),
                                    keyboardActions = KeyboardActions(
                                        onDone = { focusManager.clearFocus() }
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .focusRequester(noteFocusRequester),
                                    decorationBox = { innerTextField ->
                                        innerTextField()
                                    }
                                )
                                Icon(
                                    imageVector = LucideIcons.X,
                                    contentDescription = stringResource(R.string.action_cancel),
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                                    modifier = Modifier
                                        .size(16.dp)
                                        .clickable {
                                            view.performVibrate(isHapticsEnabled, isLongPress = false)
                                            standaloneNote = ""
                                            isNoteExpanded = false
                                            focusManager.clearFocus()
                                            keyboardController?.hide()
                                        }
                                )
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            Column(
                modifier = Modifier.padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                val modes = listOf(
                    SplitMode.EQUAL to stringResource(R.string.split_mode_equal),
                    SplitMode.EXACT to stringResource(R.string.split_mode_exact),
                    SplitMode.PERCENTAGE to stringResource(R.string.split_mode_percentage)
                )
                val selectedModeIndex = modes.indexOfFirst { it.first == splitMode }.coerceAtLeast(0)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    modes.forEach { [mode, label] ->
                        val isSelected = splitMode == mode
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(
                                    if (isSelected) accent.copy(alpha = 0.14f)
                                    else Color.Transparent
                                )
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null
                                ) {
                                    view.performVibrate(isHapticsEnabled)
                                    focusManager.clearFocus()
                                    keyboardController?.hide()
                                    splitMode = mode
                                    errorMessage = null
                                    val updated = recalculateSplits(participants, mode, currentEffectiveTotal)
                                    participants = updated
                                    syncInputMaps(updated)
                                    notifyDraftChanged(updated)
                                }
                                .padding(horizontal = 12.dp, vertical = 5.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                style = TextStyle(
                                    fontFamily = DMSans,
                                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                                    fontSize = 12.sp
                                ),
                                color = if (isSelected) accent else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                val dashedBorderColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .drawBehind {
                            val strokeWidth = 1.dp.toPx()
                            val radius = 18.dp.toPx()
                            drawRoundRect(
                                color = dashedBorderColor,
                                style = Stroke(
                                    width = strokeWidth,
                                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f)
                                ),
                                cornerRadius = CornerRadius(radius, radius)
                            )
                        }
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .animateContentSize(animationSpec = spring(dampingRatio = 0.85f, stiffness = 400f))
                    ) {
                        participants.forEachIndexed { index, participant ->
                            key(participant.id) {
                                AnimatedVisibility(
                                    visible = true,
                                    enter = fadeIn(animationSpec = tween(220)) + expandVertically(
                                        animationSpec = spring(dampingRatio = 0.82f, stiffness = 400f)
                                    ),
                                    exit = fadeOut(animationSpec = tween(180)) + shrinkVertically(
                                        animationSpec = spring(dampingRatio = 0.82f, stiffness = 400f)
                                    )
                                ) {
                                    Column(modifier = Modifier.fillMaxWidth()) {
                                        if (index > 0) {
                                            FormHairline()
                                        }

                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 16.dp, vertical = 12.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(34.dp)
                                                    .clip(CircleShape)
                                                    .background(
                                                        if (participant.isCurrentUser) accent.copy(alpha = 0.14f)
                                                        else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.07f)
                                                    ),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    text = participant.name.take(1).uppercase(Locale.ROOT),
                                                    style = TextStyle(fontFamily = DMSans, fontWeight = FontWeight.SemiBold, fontSize = 13.5.sp),
                                                    color = if (participant.isCurrentUser) accent else MaterialTheme.colorScheme.onSurface
                                                )
                                            }

                                            Column(
                                                modifier = Modifier.weight(1f),
                                                verticalArrangement = Arrangement.spacedBy(2.dp)
                                            ) {
                                                Text(
                                                    text = if (participant.isCurrentUser) stringResource(R.string.split_you) else participant.name,
                                                    style = TextStyle(
                                                        fontFamily = DMSans,
                                                        fontWeight = FontWeight.Medium,
                                                        fontSize = 14.5.sp
                                                    ),
                                                    color = MaterialTheme.colorScheme.onSurface,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )

                                                if (!participant.isCurrentUser) {
                                                    val pillBg by animateColorAsState(
                                                        targetValue = if (participant.isPaid) EmeraldIncome.copy(alpha = 0.12f)
                                                        else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.06f),
                                                        animationSpec = tween(180),
                                                        label = "paidPillBg"
                                                    )
                                                    Box(
                                                        modifier = Modifier
                                                            .clip(RoundedCornerShape(50))
                                                            .background(pillBg)
                                                            .clickable {
                                                                view.performVibrate(isHapticsEnabled)
                                                                val isNowPaid = !participant.isPaid
                                                                val updated = participants.mapIndexed { i, p ->
                                                                    if (i == index) p.copy(isPaid = isNowPaid) else p
                                                                }
                                                                participants = updated
                                                                notifyDraftChanged(updated)
                                                            }
                                                            .padding(horizontal = 8.dp, vertical = 2.dp)
                                                    ) {
                                                        Text(
                                                            text = if (participant.isPaid) stringResource(R.string.split_settled) else stringResource(R.string.split_pending),
                                                            style = TextStyle(
                                                                fontFamily = DMSans,
                                                                fontSize = 10.5.sp,
                                                                fontWeight = FontWeight.SemiBold
                                                            ),
                                                            color = if (participant.isPaid) EmeraldIncome else MaterialTheme.colorScheme.onSurfaceVariant
                                                        )
                                                    }
                                                }
                                            }

                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                when (splitMode) {
                                                    SplitMode.EQUAL -> {
                                                        AnimatedContent(
                                                            targetState = participant.amount,
                                                            transitionSpec = { fadeIn(tween(160)) togetherWith fadeOut(tween(120)) },
                                                            label = "equalAmountAnim"
                                                        ) { animatedAmount ->
                                                            Text(
                                                                text = "${currencySymbol}${String.format(Locale.US, "%.2f", animatedAmount)}",
                                                                style = TextStyle(
                                                                    fontFamily = DMSans,
                                                                    fontWeight = FontWeight.SemiBold,
                                                                    fontSize = 15.sp,
                                                                    fontFeatureSettings = "tnum"
                                                                ),
                                                                color = MaterialTheme.colorScheme.onSurface
                                                            )
                                                        }
                                                    }
                                                    SplitMode.EXACT -> {
                                                        BasicTextField(
                                                            value = exactInputs[participant.id] ?: "",
                                                            onValueChange = { str ->
                                                                val sanitized = str.filter { it.isDigit() || it == '.' }
                                                                exactInputs = exactInputs + (participant.id to sanitized)
                                                                val parsed = sanitized.toDoubleOrNull() ?: 0.0
                                                                val updated = participants.mapIndexed { i, p ->
                                                                    if (i == index) p.copy(
                                                                        amount = parsed,
                                                                        percentage = if (currentEffectiveTotal > 0) (parsed / currentEffectiveTotal) * 100.0 else 0.0
                                                                    ) else p
                                                                }
                                                                participants = updated
                                                                notifyDraftChanged(updated)
                                                            },
                                                            textStyle = TextStyle(
                                                                fontFamily = DMSans,
                                                                fontWeight = FontWeight.SemiBold,
                                                                fontSize = 14.sp,
                                                                textAlign = TextAlign.End,
                                                                fontFeatureSettings = "tnum",
                                                                color = MaterialTheme.colorScheme.onSurface
                                                            ),
                                                            cursorBrush = SolidColor(accent),
                                                            singleLine = true,
                                                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = ImeAction.Done),
                                                            keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus(); keyboardController?.hide() }),
                                                            decorationBox = { innerTextField ->
                                                                Row(
                                                                    modifier = Modifier
                                                                        .width(92.dp)
                                                                        .clip(RoundedCornerShape(10.dp))
                                                                        .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f))
                                                                        .padding(horizontal = 10.dp, vertical = 7.dp),
                                                                    verticalAlignment = Alignment.CenterVertically,
                                                                    horizontalArrangement = Arrangement.End
                                                                ) {
                                                                    Text(
                                                                        text = currencySymbol,
                                                                        style = TextStyle(fontFamily = DMSans, fontWeight = FontWeight.SemiBold, fontSize = 12.sp),
                                                                        color = accent
                                                                    )
                                                                    Spacer(Modifier.width(3.dp))
                                                                    Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterEnd) {
                                                                        if (exactInputs[participant.id].isNullOrBlank()) {
                                                                            Text(
                                                                                text = "0.00",
                                                                                style = TextStyle(fontFamily = DMSans, fontSize = 14.sp, fontFeatureSettings = "tnum"),
                                                                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
                                                                            )
                                                                        }
                                                                        innerTextField()
                                                                    }
                                                                }
                                                            }
                                                        )
                                                    }
                                                    SplitMode.PERCENTAGE -> {
                                                        BasicTextField(
                                                            value = percentageInputs[participant.id] ?: "",
                                                            onValueChange = { str ->
                                                                val sanitized = str.filter { it.isDigit() || it == '.' }
                                                                percentageInputs = percentageInputs + (participant.id to sanitized)
                                                                val parsedPct = sanitized.toDoubleOrNull() ?: 0.0
                                                                val parsedAmt = (currentEffectiveTotal * parsedPct) / 100.0
                                                                val updated = participants.mapIndexed { i, p ->
                                                                    if (i == index) p.copy(percentage = parsedPct, amount = parsedAmt)
                                                                    else p
                                                                }
                                                                participants = updated
                                                                notifyDraftChanged(updated)
                                                            },
                                                            textStyle = TextStyle(
                                                                fontFamily = DMSans,
                                                                fontWeight = FontWeight.SemiBold,
                                                                fontSize = 14.sp,
                                                                textAlign = TextAlign.End,
                                                                fontFeatureSettings = "tnum",
                                                                color = MaterialTheme.colorScheme.onSurface
                                                            ),
                                                            cursorBrush = SolidColor(accent),
                                                            singleLine = true,
                                                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = ImeAction.Done),
                                                            keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus(); keyboardController?.hide() }),
                                                            decorationBox = { innerTextField ->
                                                                Row(
                                                                    modifier = Modifier
                                                                        .width(76.dp)
                                                                        .clip(RoundedCornerShape(10.dp))
                                                                        .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f))
                                                                        .padding(horizontal = 10.dp, vertical = 7.dp),
                                                                    verticalAlignment = Alignment.CenterVertically,
                                                                    horizontalArrangement = Arrangement.End
                                                                ) {
                                                                    Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterEnd) {
                                                                        if (percentageInputs[participant.id].isNullOrBlank()) {
                                                                            Text(
                                                                                text = "0",
                                                                                style = TextStyle(fontFamily = DMSans, fontSize = 14.sp, fontFeatureSettings = "tnum"),
                                                                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
                                                                            )
                                                                        }
                                                                        innerTextField()
                                                                    }
                                                                    Spacer(Modifier.width(3.dp))
                                                                    Text(
                                                                        text = "%",
                                                                        style = TextStyle(fontFamily = DMSans, fontWeight = FontWeight.SemiBold, fontSize = 12.sp),
                                                                        color = accent
                                                                    )
                                                                }
                                                            }
                                                        )
                                                    }
                                                }

                                                if (!participant.isCurrentUser) {
                                                    IconButton(
                                                        onClick = {
                                                            view.performVibrate(isHapticsEnabled)
                                                            val updated = participants.filterIndexed { i, _ -> i != index }
                                                            val recalculated = recalculateSplits(updated, splitMode, currentEffectiveTotal)
                                                            participants = recalculated
                                                            syncInputMaps(recalculated)
                                                            notifyDraftChanged(updated)
                                                        },
                                                        modifier = Modifier.size(24.dp)
                                                    ) {
                                                        Icon(
                                                            imageVector = LucideIcons.X,
                                                            contentDescription = stringResource(R.string.action_delete),
                                                            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f),
                                                            modifier = Modifier.size(14.dp)
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(16.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f))
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = LucideIcons.UserPlus,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(16.dp)
                        )
                        BasicTextField(
                            value = newPersonName,
                            onValueChange = { newPersonName = it },
                            textStyle = TextStyle(
                                fontFamily = DMSans,
                                fontWeight = FontWeight.Medium,
                                fontSize = 14.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            ),
                            cursorBrush = SolidColor(accent),
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words, imeAction = ImeAction.Done),
                            keyboardActions = KeyboardActions(onDone = {
                                addParticipantWithName(newPersonName)
                                focusManager.clearFocus()
                            }),
                            modifier = Modifier.weight(1f),
                            decorationBox = { innerTextField ->
                                if (newPersonName.isBlank()) {
                                    Text(
                                        text = stringResource(R.string.split_person_name_hint),
                                        style = TextStyle(fontFamily = DMSans, fontSize = 14.sp),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                                    )
                                }
                                innerTextField()
                            }
                        )
                    }

                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(accent)
                            .clickable {
                                AppHaptics.tick()
                                addParticipantWithName(newPersonName)
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = LucideIcons.Plus,
                            contentDescription = stringResource(R.string.split_add_person),
                            tint = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                if (availableSuggestions.isNotEmpty()) {
                    LazyRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(
                            items = availableSuggestions,
                            key = { it },
                            contentType = { "suggestion_item" }
                        ) { name ->
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f))
                                    .clickable {
                                        AppHaptics.tick()
                                        addParticipantWithName(name)
                                    }
                                    .padding(horizontal = 12.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(
                                    imageVector = LucideIcons.Plus,
                                    contentDescription = null,
                                    tint = accent,
                                    modifier = Modifier.size(12.dp)
                                )
                                Text(
                                    text = name,
                                    style = TextStyle(
                                        fontFamily = DMSans,
                                        fontWeight = FontWeight.Medium,
                                        fontSize = 12.sp
                                    ),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }

                if (splitMode == SplitMode.EXACT) {
                    val currentSum = participants.sumOf { it.amount }
                    val remaining = currentEffectiveTotal - currentSum
                    val isBalanced = abs(remaining) < 0.01

                    AnimatedVisibility(visible = !isBalanced) {
                        val statusBg = if (remaining > 0) MaterialTheme.colorScheme.onSurface.copy(alpha = 0.04f)
                        else RoseExpense.copy(alpha = 0.08f)

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(statusBg)
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (remaining > 0) "${currencySymbol}${String.format(Locale.US, "%.2f", remaining)} left of ${currencySymbol}${String.format(Locale.US, "%.2f", currentEffectiveTotal)}"
                                else "Over by ${currencySymbol}${String.format(Locale.US, "%.2f", abs(remaining))}",
                                style = TextStyle(fontFamily = DMSans, fontWeight = FontWeight.Medium, fontSize = 12.5.sp, fontFeatureSettings = "tnum"),
                                color = if (remaining > 0) MaterialTheme.colorScheme.onSurfaceVariant else RoseExpense,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )

                            if (remaining > 0 && participants.isNotEmpty()) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(50))
                                        .background(accent.copy(alpha = 0.12f))
                                        .clickable {
                                            view.performVibrate(isHapticsEnabled)
                                            val perPersonExtra = remaining / participants.size
                                            val updated = participants.map { p ->
                                                val newAmt = p.amount + perPersonExtra
                                                p.copy(amount = newAmt, percentage = if (currentEffectiveTotal > 0) (newAmt / currentEffectiveTotal) * 100.0 else 0.0)
                                            }
                                            participants = updated
                                            syncInputMaps(updated)
                                            notifyDraftChanged(updated)
                                        }
                                        .padding(horizontal = 10.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = "Auto-balance",
                                        style = TextStyle(fontFamily = DMSans, fontWeight = FontWeight.SemiBold, fontSize = 11.5.sp),
                                        color = accent
                                    )
                                }
                            }
                        }
                    }
                } else if (splitMode == SplitMode.PERCENTAGE) {
                    val currentPctSum = participants.sumOf { it.percentage }
                    val pctRemaining = 100.0 - currentPctSum
                    val isPctBalanced = abs(pctRemaining) < 0.1

                    AnimatedVisibility(visible = !isPctBalanced) {
                        val statusBg = if (pctRemaining > 0) MaterialTheme.colorScheme.onSurface.copy(alpha = 0.04f)
                        else RoseExpense.copy(alpha = 0.08f)

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(statusBg)
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (pctRemaining > 0) "${String.format(Locale.US, "%.1f", pctRemaining)}% left of 100%"
                                else "Over by ${String.format(Locale.US, "%.1f", abs(pctRemaining))}%",
                                style = TextStyle(fontFamily = DMSans, fontWeight = FontWeight.Medium, fontSize = 12.5.sp, fontFeatureSettings = "tnum"),
                                color = if (pctRemaining > 0) MaterialTheme.colorScheme.onSurfaceVariant else RoseExpense,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )

                            if (pctRemaining > 0 && participants.isNotEmpty()) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(50))
                                        .background(accent.copy(alpha = 0.12f))
                                        .clickable {
                                            view.performVibrate(isHapticsEnabled)
                                            val perPersonExtraPct = pctRemaining / participants.size
                                            val updated = participants.map { p ->
                                                val newPct = p.percentage + perPersonExtraPct
                                                val newAmt = (currentEffectiveTotal * newPct) / 100.0
                                                p.copy(percentage = newPct, amount = newAmt)
                                            }
                                            participants = updated
                                            syncInputMaps(updated)
                                            notifyDraftChanged(updated)
                                        }
                                        .padding(horizontal = 10.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = "Auto-balance",
                                        style = TextStyle(fontFamily = DMSans, fontWeight = FontWeight.SemiBold, fontSize = 11.5.sp),
                                        color = accent
                                    )
                                }
                            }
                        }
                    }
                }

                if (errorMessage != null) {
                    Text(
                        text = errorMessage.orEmpty(),
                        style = TextStyle(fontFamily = DMSans, fontWeight = FontWeight.Medium, fontSize = 12.5.sp),
                        color = RoseExpense,
                        modifier = Modifier.padding(horizontal = 4.dp)
                    )
                }

                Spacer(Modifier.height(4.dp))
            }
            }

            val showClear = !isStandaloneAdd && (participants.size > 1 || initialParticipants.isNotEmpty())
            if (showClear) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f))
                            .clickable {
                                view.performVibrate(isHapticsEnabled)
                                val single = listOf(
                                    SplitParticipant(
                                        name = "You",
                                        isCurrentUser = true,
                                        amount = currentEffectiveTotal,
                                        percentage = 100.0
                                    )
                                )
                                participants = single
                                onSaveSplits?.invoke(emptyList())
                                closeWithAnimation()
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = stringResource(R.string.split_clear),
                            style = TextStyle(fontFamily = DMSans, fontWeight = FontWeight.SemiBold, fontSize = 15.sp),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    Box(
                        modifier = Modifier
                            .weight(1.5f)
                            .height(52.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(accent)
                            .clickable {
                                view.performVibrate(isHapticsEnabled, isLongPress = true)
                                when (splitMode) {
                                    SplitMode.EXACT -> {
                                        val sum = participants.sumOf { it.amount }
                                        if (abs(sum - currentEffectiveTotal) > 0.01) {
                                            errorMessage = "Total split amounts must equal ${currencySymbol}${String.format(Locale.US, "%.2f", currentEffectiveTotal)}"
                                            return@clickable
                                        }
                                    }
                                    SplitMode.PERCENTAGE -> {
                                        val sumPct = participants.sumOf { it.percentage }
                                        if (abs(sumPct - 100.0) > 0.1) {
                                            errorMessage = "Total split percentages must equal 100%"
                                            return@clickable
                                        }
                                    }
                                    SplitMode.EQUAL -> {
                                        participants = recalculateSplits(participants, SplitMode.EQUAL, currentEffectiveTotal)
                                    }
                                }
                                onSaveSplits?.invoke(participants)
                                closeWithAnimation()
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = stringResource(R.string.split_save),
                            style = TextStyle(fontFamily = DMSans, fontWeight = FontWeight.SemiBold, fontSize = 15.sp),
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                }
            } else {
                FormPrimaryButton(
                    text = stringResource(R.string.split_save),
                    enabled = true,
                    accent = accent,
                    background = Color.Transparent,
                    onClick = {
                        view.performVibrate(isHapticsEnabled, isLongPress = true)
                        if (isStandaloneAdd) {
                            val validTotal = standaloneTotalStr.toDoubleOrNull() ?: 0.0
                            if (validTotal <= 0.0) {
                                errorMessage = "Please enter a valid amount"
                                return@FormPrimaryButton
                            }
                            if (standaloneExpenseName.isBlank()) {
                                errorMessage = "Please enter an expense title"
                                return@FormPrimaryButton
                            }
                            if (participants.size < 2) {
                                errorMessage = "Add at least one person to split with"
                                return@FormPrimaryButton
                            }
                        }

                        when (splitMode) {
                            SplitMode.EXACT -> {
                                val sum = participants.sumOf { it.amount }
                                if (abs(sum - currentEffectiveTotal) > 0.01) {
                                    errorMessage = "Total split amounts must equal ${currencySymbol}${String.format(Locale.US, "%.2f", currentEffectiveTotal)}"
                                    return@FormPrimaryButton
                                }
                            }
                            SplitMode.PERCENTAGE -> {
                                val sumPct = participants.sumOf { it.percentage }
                                if (abs(sumPct - 100.0) > 0.1) {
                                    errorMessage = "Total split percentages must equal 100%"
                                    return@FormPrimaryButton
                                }
                            }
                            SplitMode.EQUAL -> {
                                participants = recalculateSplits(participants, SplitMode.EQUAL, currentEffectiveTotal)
                            }
                        }

                        if (isStandaloneAdd) {
                            val validTotal = standaloneTotalStr.toDoubleOrNull() ?: 0.0
                            onSaveNewSplitExpense?.invoke(
                                standaloneExpenseName,
                                validTotal,
                                participants,
                                selectedCategory,
                                selectedAccountId,
                                standaloneNote.trim().takeIf { it.isNotEmpty() }
                            )
                        } else {
                            onSaveSplits?.invoke(participants)
                        }
                        closeWithAnimation()
                    }
                )
            }
        }
    }

    if (showCategoryPicker) {
        CategoryPickerSheet(
            selectedCategory = selectedCategoryItem,
            customCategories = customCategories,
            isHapticsEnabled = isHapticsEnabled,
            onCategorySelected = { cat ->
                selectedCategory = cat.name
                showCategoryPicker = false
            },
            onCreateNewCategory = if (onCreateCustomCategory != null) {
                {
                    showCategoryPicker = false
                    showCreateCategorySheet = true
                }
            } else null,
            onDismiss = { showCategoryPicker = false }
        )
    }

    if (showCreateCategorySheet && onCreateCustomCategory != null) {
        CreateCustomCategorySheet(
            isHapticsEnabled = isHapticsEnabled,
            onSaveCategory = { name, iconName, colorHex ->
                onCreateCustomCategory(name, iconName, colorHex)
                selectedCategory = name
                showCreateCategorySheet = false
            },
            onDismiss = { showCreateCategorySheet = false }
        )
    }
}
