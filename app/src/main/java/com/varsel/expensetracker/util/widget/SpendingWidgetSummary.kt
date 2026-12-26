package com.varsel.expensetracker.util.widget

import android.content.Context
import com.varsel.expensetracker.data.local.entity.TransactionEntity
import com.varsel.expensetracker.domain.model.TransactionRole
import com.varsel.expensetracker.domain.model.TransactionType
import com.varsel.expensetracker.util.CurrencyFormatter
import java.time.Instant
import java.time.ZoneId

data class SpendingWidgetSnapshot(
    val monthSpend: Double = 0.0,
    val todaySpend: Double = 0.0,
    val hideBalance: Boolean = false,
    val updatedAtMillis: Long = 0L
)

/**
 * Pure calculator computing current-month and today's expense totals for the
 * Home Screen Quick-Add Widget. Transfers and income entries are excluded so
 * figures stay consistent with real spending.
 */
object SpendingWidgetCalculator {

    const val MASKED_AMOUNT = "₹ •••••"
    const val MASKED_TODAY = "•••••"

    fun calculate(
        transactions: List<TransactionEntity>,
        nowMillis: Long = System.currentTimeMillis(),
        zoneId: ZoneId = ZoneId.systemDefault()
    ): Pair<Double, Double> {
        val today = Instant.ofEpochMilli(nowMillis).atZone(zoneId).toLocalDate()
        var monthSpend = 0.0
        var todaySpend = 0.0

        for (tx in transactions) {
            if (tx.amount <= 0.0) continue
            if (!tx.type.equals(TransactionType.EXPENSE.name, ignoreCase = true)) continue
            if (isTransfer(tx)) continue

            val txDate = Instant.ofEpochMilli(tx.dateTimestamp).atZone(zoneId).toLocalDate()
            if (txDate.year == today.year && txDate.month == today.month) {
                monthSpend += tx.amount
                if (txDate == today) {
                    todaySpend += tx.amount
                }
            }
        }
        return monthSpend to todaySpend
    }

    fun formatMonthAmount(amount: Double, hideBalance: Boolean): String {
        return if (hideBalance) MASKED_AMOUNT else CurrencyFormatter.formatWhole(amount)
    }

    fun formatTodayLabel(amount: Double, hideBalance: Boolean): String {
        return if (hideBalance) MASKED_TODAY else "${CurrencyFormatter.formatWhole(amount)} spent"
    }

    private fun isTransfer(tx: TransactionEntity): Boolean {
        return tx.role == TransactionRole.TRANSFER_IN.name ||
            tx.role == TransactionRole.TRANSFER_OUT.name ||
            tx.transferLinkId != null ||
            tx.category.equals("Transfer", ignoreCase = true)
    }
}

/**
 * Lightweight SharedPreferences cache allowing the native Home Screen AppWidget to
 * redraw instantly without opening or decrypting the Room/SQLCipher database.
 */
object WidgetSnapshotStore {

    private const val PREFS_NAME = "spending_widget_snapshot"
    private const val KEY_MONTH_SPEND = "month_spend"
    private const val KEY_TODAY_SPEND = "today_spend"
    private const val KEY_HIDE_BALANCE = "hide_balance"
    private const val KEY_UPDATED_AT = "updated_at"

    fun save(
        context: Context,
        monthSpend: Double,
        todaySpend: Double,
        hideBalance: Boolean,
        updatedAtMillis: Long = System.currentTimeMillis()
    ) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putLong(KEY_MONTH_SPEND, java.lang.Double.doubleToRawLongBits(monthSpend))
            .putLong(KEY_TODAY_SPEND, java.lang.Double.doubleToRawLongBits(todaySpend))
            .putBoolean(KEY_HIDE_BALANCE, hideBalance)
            .putLong(KEY_UPDATED_AT, updatedAtMillis)
            .apply()
    }

    fun load(context: Context): SpendingWidgetSnapshot {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val monthBits = prefs.getLong(KEY_MONTH_SPEND, java.lang.Double.doubleToRawLongBits(0.0))
        val todayBits = prefs.getLong(KEY_TODAY_SPEND, java.lang.Double.doubleToRawLongBits(0.0))
        return SpendingWidgetSnapshot(
            monthSpend = java.lang.Double.longBitsToDouble(monthBits),
            todaySpend = java.lang.Double.longBitsToDouble(todayBits),
            hideBalance = prefs.getBoolean(KEY_HIDE_BALANCE, false),
            updatedAtMillis = prefs.getLong(KEY_UPDATED_AT, 0L)
        )
    }
}
