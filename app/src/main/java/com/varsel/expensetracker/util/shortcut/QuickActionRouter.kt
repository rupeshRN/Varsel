package com.varsel.expensetracker.util.shortcut

import android.content.Context
import android.content.Intent
import com.varsel.expensetracker.MainActivity

/**
 * Supported quick-launch actions triggered from Android launcher app shortcuts
 * or the Home Screen Quick-Add Widget.
 */
enum class QuickLaunchAction(val intentAction: String) {
    ADD_EXPENSE("com.varsel.expensetracker.ACTION_ADD_EXPENSE"),
    ADD_INCOME("com.varsel.expensetracker.ACTION_ADD_INCOME"),
    IMPORT_STATEMENT("com.varsel.expensetracker.ACTION_IMPORT_STATEMENT");

    companion object {
        const val EXTRA_QUICK_ACTION = "com.varsel.expensetracker.EXTRA_QUICK_ACTION"

        fun fromIntentAction(action: String?): QuickLaunchAction? {
            if (action.isNullOrBlank()) return null
            return entries.firstOrNull { it.intentAction == action || it.name == action }
        }
    }
}

object QuickActionRouter {

    fun parseAction(intent: Intent?): QuickLaunchAction? {
        if (intent == null) return null
        return QuickLaunchAction.fromIntentAction(intent.action)
            ?: QuickLaunchAction.fromIntentAction(intent.getStringExtra(QuickLaunchAction.EXTRA_QUICK_ACTION))
    }

    fun buildLaunchIntent(context: Context, action: QuickLaunchAction? = null): Intent {
        return Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            if (action != null) {
                this.action = action.intentAction
                putExtra(QuickLaunchAction.EXTRA_QUICK_ACTION, action.name)
            }
        }
    }
}
