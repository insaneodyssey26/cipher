package com.masum.cipher.ui.components

import androidx.compose.foundation.Indication
import androidx.compose.foundation.clickable as foundationClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import com.masum.cipher.core.util.performVibrate

object AppHaptics {
    @Volatile
    var enabled: Boolean = true

    @Volatile
    private var viewRef: java.lang.ref.WeakReference<android.view.View>? = null

    var view: android.view.View?
        get() = viewRef?.get()
        set(value) {
            viewRef = value?.let { java.lang.ref.WeakReference(it) }
        }

    fun tick() {
        viewRef?.get()?.performVibrate(enabled)
    }
}

fun Modifier.clickable(
    enabled: Boolean = true,
    onClickLabel: String? = null,
    role: Role? = null,
    onClick: () -> Unit
): Modifier = this.foundationClickable(enabled = enabled, onClickLabel = onClickLabel, role = role) {
    AppHaptics.tick()
    onClick()
}

fun Modifier.clickable(
    interactionSource: MutableInteractionSource?,
    indication: Indication?,
    enabled: Boolean = true,
    onClickLabel: String? = null,
    role: Role? = null,
    onClick: () -> Unit
): Modifier = this.foundationClickable(
    interactionSource = interactionSource,
    indication = indication,
    enabled = enabled,
    onClickLabel = onClickLabel,
    role = role
) {
    AppHaptics.tick()
    onClick()
}
