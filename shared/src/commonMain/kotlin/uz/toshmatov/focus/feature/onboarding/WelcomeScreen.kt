package uz.toshmatov.focus.feature.onboarding

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import uz.toshmatov.focus.core.design.components.CalmPrimaryButton
import uz.toshmatov.focus.core.design.components.CalmTextButton
import uz.toshmatov.focus.core.brand.GrowthAnimation
import uz.toshmatov.focus.core.brand.TomatreeMark
import uz.toshmatov.focus.core.brand.TomatreeWordmark
import uz.toshmatov.focus.core.localization.rememberBrandStrings
import uz.toshmatov.focus.core.localization.rememberOnboardingStrings

/**
 * First-run introduction: a brand greeting followed by three pages about pomodoro, habits and tasks.
 * [onFinish] fires from both Skip and the last page's button; the caller stores the "seen" flag.
 */
@Composable
fun WelcomeScreen(onFinish: () -> Unit) {
    val strings = rememberOnboardingStrings()
    val pagerState = rememberPagerState(pageCount = { OnboardingPageCount })
    val scope = rememberCoroutineScope()
    val progress = OnboardingProgress(page = pagerState.currentPage)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .safeDrawingPadding()
            .padding(horizontal = 24.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(modifier = Modifier.fillMaxWidth().height(40.dp), contentAlignment = Alignment.CenterEnd) {
            if (progress.showSkip) CalmTextButton(text = strings.skip, onClick = onFinish)
        }

        HorizontalPager(state = pagerState, modifier = Modifier.weight(1f).fillMaxWidth()) { page ->
            if (page == 0) {
                BrandGreetingPage()
            } else {
                // Page 0 is the brand greeting; the text pages follow it.
                val content = page - 1
                OnboardingPage(page = content, active = pagerState.settledPage == page, title = strings.titles[content], body = strings.bodies[content])
            }
        }

        PageDots(current = progress.page, count = progress.pageCount)
        Spacer(Modifier.height(24.dp))

        CalmPrimaryButton(
            text = if (progress.isLast) strings.start else strings.next,
            onClick = {
                val next = progress.nextPage
                if (next == null) onFinish() else scope.launch { pagerState.animateScrollToPage(next) }
            },
            modifier = Modifier.fillMaxWidth()
        )
    }
}

/** Brand welcome: the sprout grows out of the tomato once, then the wordmark and tagline sit under it. */
@Composable
private fun BrandGreetingPage() {
    val brand = rememberBrandStrings()
    Column(
        modifier = Modifier.fillMaxSize().padding(horizontal = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        TomatreeMark(size = 168.dp, animate = GrowthAnimation.Grow)
        Spacer(Modifier.height(20.dp))
        TomatreeWordmark(tagline = brand.tagline)
        Spacer(Modifier.height(16.dp))
        Text(
            text = brand.greetingBody,
            style = MaterialTheme.typography.bodyLarge.copy(lineHeight = 24.sp),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun OnboardingPage(page: Int, active: Boolean, title: String, body: String) {
    Column(
        modifier = Modifier.fillMaxSize().padding(horizontal = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        OnboardingArt(page = page, active = active)
        Spacer(Modifier.height(36.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.SemiBold),
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(14.dp))
        Text(
            text = body,
            style = MaterialTheme.typography.bodyLarge.copy(lineHeight = 24.sp),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun PageDots(current: Int, count: Int) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
        repeat(count) { index ->
            val selected = index == current
            val width by animateDpAsState(if (selected) 24.dp else 8.dp)
            val color by animateColorAsState(
                if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
            )
            Box(
                modifier = Modifier
                    .width(width)
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(color)
            )
        }
    }
}
