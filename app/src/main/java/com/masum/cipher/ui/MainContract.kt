package com.masum.cipher.ui

import androidx.compose.runtime.Immutable
import com.masum.cipher.core.data.local.entity.CustomCategoryEntity
import com.masum.cipher.core.data.local.entity.TransactionEntity
import com.masum.cipher.core.data.local.pref.AccentColor
import com.masum.cipher.core.data.local.pref.AppTheme
import com.masum.cipher.core.data.local.pref.UserSettings
import com.masum.cipher.core.domain.model.AccountItem
import com.masum.cipher.core.domain.model.SplitParticipant
import com.masum.cipher.core.mvi.UiEffect
import com.masum.cipher.core.mvi.UiIntent
import com.masum.cipher.core.mvi.UiState

class MainContract {
    sealed class Intent : UiIntent {
        object CheckAuthentication : Intent()
        object OnAppStop : Intent()
        data class SetOnboardingCompleted(val completed: Boolean) : Intent()
        object Authenticate : Intent()
        data class AddTransaction(val transaction: TransactionEntity, val splits: List<SplitParticipant> = emptyList()) : Intent()
        data class SaveTrackedApps(val apps: Set<String>) : Intent()
        data class SaveAccentColor(val color: AccentColor) : Intent()
        data class SaveTheme(val theme: AppTheme) : Intent()
        data class SaveLanguage(val languageCode: String) : Intent()
        data class SaveCurrency(val currencyCode: String, val currencySymbol: String) : Intent()
        data class UpdateDraftTransaction(val transaction: TransactionEntity?) : Intent()
        data class SetNavBarCompressed(val compressed: Boolean) : Intent()
        data class CreateCustomCategory(val name: String, val iconName: String, val colorHex: Long) : Intent()
    }

    @Immutable
    data class State(
        val settings: UserSettings? = null,
        val isAuthenticated: Boolean = false,
        val isOnboardingRequired: Boolean = false,
        val draftTransaction: TransactionEntity? = null,
        val customCategories: List<CustomCategoryEntity> = emptyList(),
        val accounts: List<AccountItem> = emptyList()
    ) : UiState

    sealed class Effect : UiEffect {
        object TriggerBiometricPrompt : Effect()
    }
}
