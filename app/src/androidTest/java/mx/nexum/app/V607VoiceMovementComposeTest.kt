package mx.nexum.app

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.hasSetTextAction
import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import mx.nexum.app.financial.data.dto.VoiceParseResponse
import mx.nexum.app.financial.ui.RegisterMovementIntent
import mx.nexum.app.financial.ui.RegisterMovementUiState
import mx.nexum.app.financial.ui.VoiceAssistantDialog
import mx.nexum.app.ui.theme.NexumTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class V607VoiceMovementComposeTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun manualVoiceTextProducesOneEditableDraftIntent() {
        val parsedTexts = mutableListOf<String>()
        val intents = mutableListOf<RegisterMovementIntent>()

        composeTestRule.setContent {
            NexumTheme {
                VoiceAssistantDialog(
                    state = RegisterMovementUiState(),
                    onDismiss = {},
                    onParseVoice = { text, callback ->
                        parsedTexts.add(text)
                        callback(syntheticParseResponse(), null)
                    },
                    onIntent = { intents.add(it) }
                )
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNode(hasSetTextAction()).performTextInput(SYNTHETIC_VOICE_TEXT)
        composeTestRule.onAllNodesWithText("Interpretar").assertCountEquals(1)
        composeTestRule.onNodeWithText("Interpretar").assertIsEnabled().performClick()
        composeTestRule.waitForIdle()

        assertEquals(listOf(SYNTHETIC_VOICE_TEXT), parsedTexts)
        val drafts = intents.filterIsInstance<RegisterMovementIntent.ApplyVoiceDraft>()
        assertEquals(1, drafts.size)
        assertEquals(SYNTHETIC_VOICE_TEXT, drafts.single().sourceText)
        assertEquals("expense", drafts.single().response.intent)
    }

    @Test
    fun emptyVoiceTextDoesNotCallParserOrEmitDraft() {
        val parsedTexts = mutableListOf<String>()
        val intents = mutableListOf<RegisterMovementIntent>()

        composeTestRule.setContent {
            NexumTheme {
                VoiceAssistantDialog(
                    state = RegisterMovementUiState(),
                    onDismiss = {},
                    onParseVoice = { text, callback ->
                        parsedTexts.add(text)
                        callback(syntheticParseResponse(), null)
                    },
                    onIntent = { intents.add(it) }
                )
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onAllNodesWithText("Interpretar").assertCountEquals(1)
        composeTestRule.onNodeWithText("Interpretar").performClick()
        composeTestRule.onNodeWithText("Error: Escribe el texto transcrito antes de interpretarlo.").assertIsDisplayed()

        assertEquals(emptyList<String>(), parsedTexts)
        assertEquals(0, intents.filterIsInstance<RegisterMovementIntent.ApplyVoiceDraft>().size)
    }

    private fun syntheticParseResponse() = VoiceParseResponse(
        intent = "expense",
        requiresConfirmation = true,
        parsedAmount = "100.00",
        currency = "MXN"
    )

    private companion object {
        const val SYNTHETIC_VOICE_TEXT = "gasté 100.00 en café"
    }
}
