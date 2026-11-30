package mx.nexum.app

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import mx.nexum.app.financial.data.dto.ContributionPreviewResponse
import mx.nexum.app.financial.data.dto.GoalAllocationDto
import mx.nexum.app.financial.data.dto.GoalOleada2Dto
import mx.nexum.app.financial.ui.GoalsIntent
import mx.nexum.app.financial.ui.GoalsScreen
import mx.nexum.app.financial.ui.GoalsUiState
import mx.nexum.app.ui.theme.NexumTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class V606GoalContributionComposeTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun contributionDialogShowsSyntheticPreviewAndSendsEachIntentOnce() {
        val intents = mutableListOf<GoalsIntent>()

        composeTestRule.setContent {
            NexumTheme {
                GoalsScreen(
                    state = contributionState(canCommit = true),
                    onIntent = { intents.add(it) }
                )
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithText("Aportación a metas").assertIsDisplayed()
        composeTestRule.onNodeWithText("Vista previa E043").assertIsDisplayed()
        composeTestRule.onNodeWithText("• Meta Sintética: 100.00").assertIsDisplayed()
        composeTestRule.onNodeWithText("Confirmable: Sí").assertIsDisplayed()
        composeTestRule.onNodeWithText("Confirmar aportación").assertIsEnabled()

        composeTestRule.onNodeWithText("Previsualizar").performClick()
        composeTestRule.onNodeWithText("Confirmar aportación").performClick()
        composeTestRule.waitForIdle()

        assertEquals(1, intents.count { it == GoalsIntent.PreviewContribution })
        assertEquals(1, intents.count { it == GoalsIntent.ConfirmContribution })
    }

    @Test
    fun contributionDialogKeepsConfirmDisabledWhenPreviewCannotCommit() {
        val intents = mutableListOf<GoalsIntent>()

        composeTestRule.setContent {
            NexumTheme {
                GoalsScreen(
                    state = contributionState(canCommit = false),
                    onIntent = { intents.add(it) }
                )
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithText("Confirmable: No").assertIsDisplayed()
        composeTestRule.onNodeWithText("Confirmar aportación").assertIsNotEnabled()
        composeTestRule.onNodeWithText("Previsualizar").assertIsEnabled()

        assertEquals(0, intents.count { it == GoalsIntent.ConfirmContribution })
    }

    private fun contributionState(canCommit: Boolean) = GoalsUiState(
        goals = listOf(
            GoalOleada2Dto(
                id = "synthetic-goal-1",
                name = "Meta Sintética",
                targetAmount = "1000.00",
                savedAmount = "100.00",
                targetDate = "2026-12-31",
                status = "active",
                version = 1
            )
        ),
        showContributionDialog = true,
        contributionAmount = "100.00",
        contributionAllocations = mapOf("synthetic-goal-1" to "100.00"),
        contributionPreview = ContributionPreviewResponse(
            amount = "100.00",
            allocations = listOf(GoalAllocationDto("synthetic-goal-1", "100.00")),
            remaining = "0.00",
            canCommit = canCommit
        )
    )
}
