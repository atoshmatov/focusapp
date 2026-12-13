package uz.toshmatov.focus.domain.usecase

import kotlinx.datetime.LocalDate
import kotlinx.datetime.minus
import kotlinx.datetime.DatePeriod
import uz.toshmatov.focus.domain.model.UserPreferences

/** Streak lengths that get a congratulation. */
val STREAK_MILESTONES = listOf(3, 7, 30)

/** What the dashboard celebrates. Each kind shows at most once per day / milestone (see [CelebrationPlanner]). */
sealed interface Celebration {
    /** Confetti: the daily goal ring just filled. */
    data object GoalReached : Celebration
    /** Confetti: the streak hit [days] (one of [STREAK_MILESTONES]). */
    data class StreakMilestone(val days: Int) : Celebration
    /** Message only, no confetti: a shield forgave a missed day. */
    data object ShieldSaved : Celebration
}

/** Pure rules deciding what to celebrate now, and what to remember so it never repeats. */
object CelebrationPlanner {
    /** A forgiven day older than this is history, not news. */
    private const val SHIELD_NEWS_DAYS = 2

    fun next(
        today: LocalDate,
        todayMinutes: Int,
        goalMinutes: Int,
        shield: ShieldState,
        prefs: UserPreferences
    ): Celebration? {
        val saved = shield.spentDays.maxOrNull()
        if (saved != null && saved >= today.minus(DatePeriod(days = SHIELD_NEWS_DAYS)) &&
            saved.toString() > (prefs.shieldNoticeSeenThrough ?: "")
        ) return Celebration.ShieldSaved
        if (shield.focusedToday && shield.streak in STREAK_MILESTONES &&
            prefs.milestoneCelebrated != milestoneKey(shield.streak, today)
        ) return Celebration.StreakMilestone(shield.streak)
        if (goalMinutes > 0 && todayMinutes >= goalMinutes && prefs.goalCelebratedDate != today.toString()) {
            return Celebration.GoalReached
        }
        return null
    }

    /** Preferences with [celebration] recorded as shown. */
    fun markShown(celebration: Celebration, today: LocalDate, shield: ShieldState, prefs: UserPreferences): UserPreferences =
        when (celebration) {
            Celebration.GoalReached -> prefs.copy(goalCelebratedDate = today.toString())
            is Celebration.StreakMilestone -> prefs.copy(milestoneCelebrated = milestoneKey(celebration.days, today))
            Celebration.ShieldSaved -> prefs.copy(shieldNoticeSeenThrough = shield.spentDays.maxOrNull()?.toString())
        }

    private fun milestoneKey(days: Int, today: LocalDate) = "$days@$today"
}
