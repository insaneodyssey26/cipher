package com.masum.cipher.core.domain

import com.masum.cipher.core.data.local.pref.UserPreferences
import com.masum.cipher.core.domain.model.TimePeriod
import com.masum.cipher.core.domain.model.TimeRange
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SessionManager @Inject constructor(
    private val userPreferences: UserPreferences
) {
    private var budgetStartDay: Int = userPreferences.getCachedBudgetStartDay()

    private val _selectedTimePeriod = MutableStateFlow(TimePeriod.THIS_MONTH)
    val selectedTimePeriod = _selectedTimePeriod.asStateFlow()

    private val _selectedTimeRange = MutableStateFlow(TimeRange.from(TimePeriod.THIS_MONTH, budgetStartDay = budgetStartDay))
    val selectedTimeRange = _selectedTimeRange.asStateFlow()

    fun setTimePeriod(period: TimePeriod, customStart: Long? = null, customEnd: Long? = null) {
        budgetStartDay = userPreferences.getCachedBudgetStartDay()
        _selectedTimePeriod.value = period
        _selectedTimeRange.value = TimeRange.from(period, customStart, customEnd, budgetStartDay = budgetStartDay)
    }

    fun setBudgetStartDay(day: Int) {
        val clamped = day.coerceIn(1, 31)
        if (budgetStartDay != clamped) {
            budgetStartDay = clamped
            refreshCurrentPeriodIfNeeded()
        }
    }

    fun refreshCurrentPeriodIfNeeded() {
        budgetStartDay = userPreferences.getCachedBudgetStartDay()
        val period = _selectedTimePeriod.value
        if (period != TimePeriod.CUSTOM) {
            val freshRange = TimeRange.from(period, budgetStartDay = budgetStartDay)
            if (_selectedTimeRange.value != freshRange) {
                _selectedTimeRange.value = freshRange
            }
        }
    }
}
