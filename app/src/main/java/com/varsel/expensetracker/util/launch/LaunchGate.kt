package com.varsel.expensetracker.util.launch

enum class ChangeType(val label: String) {
    NEW("New"),
    IMPROVED("Improved"),
    FIXED("Fixed")
}

data class ChangelogItem(
    val type: ChangeType,
    val text: String
)

data class ChangelogRelease(
    val versionCode: Int,
    val versionName: String,
    val headline: String,
    val items: List<ChangelogItem>
)

object ChangelogCatalog {
    val allReleases: List<ChangelogRelease> = listOf(
        ChangelogRelease(
            versionCode = 10106,
            versionName = "1.1.6",
            headline = "Highlights in this update",
            items = listOf(
                ChangelogItem(
                    type = ChangeType.NEW,
                    text = "Built-in calculator keypad with % operator and live result right inside the = button"
                ),
                ChangelogItem(
                    type = ChangeType.NEW,
                    text = "Screen Privacy & Recents blur toggle in General Settings"
                ),
                ChangelogItem(
                    type = ChangeType.NEW,
                    text = "Launcher quick-add shortcuts and home screen spending widget"
                ),
                ChangelogItem(
                    type = ChangeType.IMPROVED,
                    text = "Smarter statement description cleanup"
                ),
                ChangelogItem(
                    type = ChangeType.IMPROVED,
                    text = "Monthly affordability & budget polish"
                )
            )
        )
    )

    fun unreadReleases(
        lastSeenVersionCode: Int,
        currentVersionCode: Int,
        releases: List<ChangelogRelease> = allReleases
    ): List<ChangelogRelease> {
        val sorted = releases.sortedByDescending { it.versionCode }
        val unread = sorted.filter {
            it.versionCode > lastSeenVersionCode && it.versionCode <= currentVersionCode
        }
        return if (unread.isNotEmpty()) unread else sorted.take(1)
    }
}

sealed interface LaunchGateDecision {
    data object ShowWelcome : LaunchGateDecision
    data class ShowChangelog(
        val releases: List<ChangelogRelease>,
        val isUpgradeFromLegacy: Boolean
    ) : LaunchGateDecision
    data object None : LaunchGateDecision
}

object LaunchGateEvaluator {
    fun evaluate(
        hasCompletedWelcome: Boolean,
        lastSeenVersionCode: Int,
        currentVersionCode: Int,
        hasExistingUserData: Boolean,
        releases: List<ChangelogRelease> = ChangelogCatalog.allReleases
    ): LaunchGateDecision {
        return when {
            !hasCompletedWelcome && lastSeenVersionCode == 0 -> {
                if (hasExistingUserData) {
                    val unread = ChangelogCatalog.unreadReleases(
                        lastSeenVersionCode = 0,
                        currentVersionCode = currentVersionCode,
                        releases = releases
                    )
                    if (unread.isNotEmpty()) {
                        LaunchGateDecision.ShowChangelog(
                            releases = unread,
                            isUpgradeFromLegacy = true
                        )
                    } else {
                        LaunchGateDecision.None
                    }
                } else {
                    LaunchGateDecision.ShowWelcome
                }
            }

            currentVersionCode > lastSeenVersionCode -> {
                val unread = ChangelogCatalog.unreadReleases(
                    lastSeenVersionCode = lastSeenVersionCode,
                    currentVersionCode = currentVersionCode,
                    releases = releases
                )
                if (unread.isNotEmpty()) {
                    LaunchGateDecision.ShowChangelog(
                        releases = unread,
                        isUpgradeFromLegacy = false
                    )
                } else {
                    LaunchGateDecision.None
                }
            }

            else -> LaunchGateDecision.None
        }
    }
}
