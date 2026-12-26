package com.varsel.expensetracker.util.widget

import com.varsel.expensetracker.data.local.entity.TransactionEntity
import com.varsel.expensetracker.domain.model.TransactionRole
import com.varsel.expensetracker.domain.model.TransactionType
import com.varsel.expensetracker.util.shortcut.QuickLaunchAction
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate
import java.time.ZoneId

class SpendingWidgetCalculatorTest {

    private val zone = ZoneId.of("Asia/Kolkata")

    private fun millis(date: LocalDate): Long =
        date.atStartOfDay(zone).plusHours(10).toInstant().toEpochMilli()

    @Test
    fun `calculates month and today spend excluding income transfers and prior months`() {
        val today = LocalDate.of(2026, 12, 25)
        val sameMonth = LocalDate.of(2026, 12, 5)
        val prevMonth = LocalDate.of(2026, 11, 30)

        val transactions = listOf(
            // Today expense
            TransactionEntity(
                amount = 650.0,
                type = TransactionType.EXPENSE.name,
                description = "Groceries",
                category = "Food",
                dateTimestamp = millis(today)
            ),
            // Earlier this month expense
            TransactionEntity(
                amount = 1850.0,
                type = TransactionType.EXPENSE.name,
                description = "Internet",
                category = "Utilities",
                dateTimestamp = millis(sameMonth)
            ),
            // Income (excluded)
            TransactionEntity(
                amount = 50000.0,
                type = TransactionType.INCOME.name,
                description = "Salary",
                category = "Salary",
                dateTimestamp = millis(today)
            ),
            // Transfer by role (excluded)
            TransactionEntity(
                amount = 5000.0,
                type = TransactionType.EXPENSE.name,
                description = "Self transfer",
                category = "Transfer",
                dateTimestamp = millis(today),
                role = TransactionRole.TRANSFER_OUT.name,
                transferLinkId = "xfer-1"
            ),
            // Previous month (excluded)
            TransactionEntity(
                amount = 999.0,
                type = TransactionType.EXPENSE.name,
                description = "Old expense",
                category = "Food",
                dateTimestamp = millis(prevMonth)
            )
        )

        val (monthSpend, todaySpend) = SpendingWidgetCalculator.calculate(
            transactions = transactions,
            nowMillis = millis(today),
            zoneId = zone
        )

        assertEquals(2500.0, monthSpend, 0.001)
        assertEquals(650.0, todaySpend, 0.001)
    }

    @Test
    fun `masks amounts when hideBalance is enabled`() {
        assertEquals(
            SpendingWidgetCalculator.MASKED_AMOUNT,
            SpendingWidgetCalculator.formatMonthAmount(24580.0, hideBalance = true)
        )
        assertEquals(
            SpendingWidgetCalculator.MASKED_TODAY,
            SpendingWidgetCalculator.formatTodayLabel(650.0, hideBalance = true)
        )
        assertEquals(
            "₹650 spent",
            SpendingWidgetCalculator.formatTodayLabel(650.0, hideBalance = false)
        )
    }

    @Test
    fun `quick launch actions resolve from both action string and enum name`() {
        assertEquals(
            QuickLaunchAction.ADD_EXPENSE,
            QuickLaunchAction.fromIntentAction("com.varsel.expensetracker.ACTION_ADD_EXPENSE")
        )
        assertEquals(
            QuickLaunchAction.ADD_INCOME,
            QuickLaunchAction.fromIntentAction("ADD_INCOME")
        )
        assertEquals(
            QuickLaunchAction.IMPORT_STATEMENT,
            QuickLaunchAction.fromIntentAction("com.varsel.expensetracker.ACTION_IMPORT_STATEMENT")
        )
        assertEquals(null, QuickLaunchAction.fromIntentAction("UNKNOWN"))
    }
}
