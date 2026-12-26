package com.varsel.expensetracker.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.widget.RemoteViews
import com.varsel.expensetracker.R
import com.varsel.expensetracker.util.shortcut.QuickActionRouter
import com.varsel.expensetracker.util.shortcut.QuickLaunchAction
import com.varsel.expensetracker.util.widget.SpendingWidgetCalculator
import com.varsel.expensetracker.util.widget.WidgetSnapshotStore

/**
 * Native Material You Home Screen Widget displaying monthly & today's spending
 * alongside one-tap `+ Expense` and `+ Income` actions.
 *
 * Reads strictly from [WidgetSnapshotStore] so launcher redraws stay instant and
 * never touch the encrypted database directly. Automatically masks figures when
 * Hide Balance is enabled.
 */
class SpendingWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        val snapshot = WidgetSnapshotStore.load(context)
        for (appWidgetId in appWidgetIds) {
            updateSingleWidget(context, appWidgetManager, appWidgetId, snapshot)
        }
    }

    companion object {

        fun updateAll(context: Context) {
            val appWidgetManager = AppWidgetManager.getInstance(context)
            val componentName = ComponentName(context, SpendingWidgetProvider::class.java)
            val ids = appWidgetManager.getAppWidgetIds(componentName)
            if (ids.isEmpty()) return
            val snapshot = WidgetSnapshotStore.load(context)
            for (appWidgetId in ids) {
                updateSingleWidget(context, appWidgetManager, appWidgetId, snapshot)
            }
        }

        private fun updateSingleWidget(
            context: Context,
            appWidgetManager: AppWidgetManager,
            appWidgetId: Int,
            snapshot: com.varsel.expensetracker.util.widget.SpendingWidgetSnapshot
        ) {
            val views = RemoteViews(context.packageName, R.layout.widget_spending_quick_add)

            views.setTextViewText(
                R.id.widget_month_amount,
                SpendingWidgetCalculator.formatMonthAmount(snapshot.monthSpend, snapshot.hideBalance)
            )
            views.setTextViewText(
                R.id.widget_today_amount,
                SpendingWidgetCalculator.formatTodayLabel(snapshot.todaySpend, snapshot.hideBalance)
            )

            val pendingFlags = PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE

            val openAppIntent = PendingIntent.getActivity(
                context,
                1001,
                QuickActionRouter.buildLaunchIntent(context, null),
                pendingFlags
            )
            val addExpenseIntent = PendingIntent.getActivity(
                context,
                1002,
                QuickActionRouter.buildLaunchIntent(context, QuickLaunchAction.ADD_EXPENSE),
                pendingFlags
            )
            val addIncomeIntent = PendingIntent.getActivity(
                context,
                1003,
                QuickActionRouter.buildLaunchIntent(context, QuickLaunchAction.ADD_INCOME),
                pendingFlags
            )

            views.setOnClickPendingIntent(R.id.widget_summary_container, openAppIntent)
            views.setOnClickPendingIntent(R.id.widget_btn_add_expense, addExpenseIntent)
            views.setOnClickPendingIntent(R.id.widget_btn_add_income, addIncomeIntent)

            appWidgetManager.updateAppWidget(appWidgetId, views)
        }
    }
}
