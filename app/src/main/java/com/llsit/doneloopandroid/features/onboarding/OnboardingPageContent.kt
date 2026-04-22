package com.llsit.doneloopandroid.features.onboarding

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.llsit.doneloopandroid.ui.theme.Amber
import com.llsit.doneloopandroid.ui.theme.AmberDark
import com.llsit.doneloopandroid.ui.theme.Cream
import com.llsit.doneloopandroid.ui.theme.DarkSurface
import com.llsit.doneloopandroid.ui.theme.TextPrimary
import com.llsit.doneloopandroid.ui.theme.TextSecondary

@Composable
fun OnboardingPageContent(
    page: OnboardingPage,
    currentIndex: Int,
    totalPages: Int,
    onNext: () -> Unit,
    onSkip: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.weight(0.12f))

        // Illustration
        page.illustration()

        Spacer(Modifier.height(28.dp))

        // Badge
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = Amber
        ) {
            Text(
                text = page.badge,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 4.dp),
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                color = AmberDark
            )
        }

        Spacer(Modifier.height(14.dp))

        // Title
        Text(
            text = page.title,
            fontSize = 24.sp,
            fontWeight = FontWeight.Medium,
            color = TextPrimary,
            textAlign = TextAlign.Center,
            lineHeight = 30.sp
        )

        Spacer(Modifier.height(12.dp))

        // Subtitle
        Text(
            text = page.subtitle,
            fontSize = 14.sp,
            color = TextSecondary,
            textAlign = TextAlign.Center,
            lineHeight = 22.sp
        )

        Spacer(Modifier.weight(1f))

        // Dots
        PageDots(current = currentIndex, total = totalPages)

        Spacer(Modifier.height(16.dp))

        // CTA
        Button(
            onClick = onNext,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = DarkSurface,
                contentColor = Cream
            )
        ) {
            Text(
                text = if (currentIndex == 0) "Get started" else "Next",
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium
            )
        }

        Spacer(Modifier.height(8.dp))

        TextButton(
            onClick = onSkip,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = if (currentIndex == 0) "I'll do this later" else "Skip",
                fontSize = 13.sp,
                color = TextSecondary
            )
        }

        Spacer(Modifier.height(24.dp))
    }
}