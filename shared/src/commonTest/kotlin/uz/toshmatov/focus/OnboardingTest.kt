package uz.toshmatov.focus

import uz.toshmatov.focus.core.localization.AppLanguage
import uz.toshmatov.focus.core.localization.getOnboardingStrings
import uz.toshmatov.focus.feature.onboarding.OnboardingPageCount
import uz.toshmatov.focus.feature.onboarding.OnboardingProgress
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class OnboardingTest {

    @Test
    fun primaryButtonAdvancesUntilLastPageThenFinishes() {
        var progress = OnboardingProgress()
        val visited = mutableListOf(progress.page)
        while (true) {
            assertEquals(!progress.isLast, progress.showSkip)
            progress = OnboardingProgress(page = progress.nextPage ?: break)
            visited += progress.page
        }
        assertEquals(listOf(0, 1, 2), visited)
        assertTrue(progress.isLast)
        assertNull(progress.nextPage)
    }

    @Test
    fun everyLanguageHasTextForEveryPage() {
        for (language in AppLanguage.entries) {
            val strings = getOnboardingStrings(language)
            assertEquals(OnboardingPageCount, strings.titles.size)
            assertEquals(OnboardingPageCount, strings.bodies.size)
            assertFalse((strings.titles + strings.bodies + strings.skip + strings.next + strings.start).any { it.isBlank() })
        }
    }
}
