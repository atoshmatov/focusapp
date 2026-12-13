package uz.toshmatov.focus.feature.onboarding

/** Position inside the onboarding pager; decides what the primary button says and does. */
data class OnboardingProgress(val page: Int = 0, val pageCount: Int = OnboardingPageCount) {
    val isLast: Boolean get() = page >= pageCount - 1

    /** Skip is pointless on the last page, where the primary button already finishes. */
    val showSkip: Boolean get() = !isLast

    /** Page the primary button leads to, or null when it finishes onboarding instead. */
    val nextPage: Int? get() = if (isLast) null else page + 1
}

const val OnboardingPageCount = 3
