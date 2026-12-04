package mx.nexum.app.financial.ui

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import mx.nexum.app.auth.data.AuthResult
import mx.nexum.app.financial.data.dto.ContributionDto
import mx.nexum.app.financial.data.dto.ContributionPreviewResponse
import mx.nexum.app.financial.data.dto.CreateGoalOleada2Request
import mx.nexum.app.financial.data.dto.FinancialSummaryResponse
import mx.nexum.app.financial.data.dto.GoalAllocationDto
import mx.nexum.app.financial.data.dto.GoalDto
import mx.nexum.app.financial.data.dto.GoalOleada2Dto
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.time.Instant

@OptIn(ExperimentalCoroutinesApi::class)
class V611MultiGoalContributionTest {
    private val dispatcher = StandardTestDispatcher()

    @Before fun setUp() = Dispatchers.setMain(dispatcher)
    @After fun tearDown() = Dispatchers.resetMain()

    private fun goal(id: String) = GoalOleada2Dto(id, "Meta $id", "1000.00", "100.00", "MXN", "2027-12-31", "active", 1)

    private class Calls {
        val previews = mutableListOf<Pair<String, List<GoalAllocationDto>>>()
        val creates = mutableListOf<Triple<String, List<GoalAllocationDto>, String>>()
        var loads = 0
        var summaries = 0
        val details = mutableListOf<String>()
    }

    private fun ports(c: Calls, canCommit: Boolean = true) = GoalsViewModelPorts(
        loadGoals = { c.loads++; AuthResult.Success((1..13).map { goal("g$it") }) },
        createGoal = { _: CreateGoalOleada2Request, _: String? -> AuthResult.Success(goal("g1")) },
        previewContribution = { amount, _, allocations ->
            c.previews.add(amount to allocations)
            AuthResult.Success(ContributionPreviewResponse(amount, "MXN", allocations, "0.00", canCommit))
        },
        createContribution = { amount, _, allocations, at, key ->
            c.creates.add(Triple(amount, allocations, key.orEmpty()))
            AuthResult.Success(ContributionDto("c1", amount, "MXN", allocations, at, "confirmed", 1))
        },
        refreshGoalDetail = {
            c.details.add(it)
            AuthResult.Success(GoalDto(it, "x", 1000.0, 200.0, 100.0, null, "2027-12-31", "active", 20.0, 2))
        },
        refreshFinancialSummary = { c.summaries++; AuthResult.Success(FinancialSummaryResponse()) },
        now = { Instant.parse("2026-11-28T12:34:56Z") }
    )

    private fun vm(c: Calls) = GoalsViewModel(ports(c)).also { dispatcher.scheduler.advanceUntilIdle() }

    private fun GoalsViewModel.fill(vararg pairs: Pair<String, String>) {
        onIntent(GoalsIntent.OpenMultiContributionDialog)
        dispatcher.scheduler.advanceUntilIdle()
        pairs.forEachIndexed { i, (g, a) ->
            if (currentState.contributionRows.size <= i) onIntent(GoalsIntent.AddContributionRow)
            val id = currentState.contributionRows[i].rowId
            onIntent(GoalsIntent.SelectRowGoal(id, g))
            onIntent(GoalsIntent.UpdateRowAmount(id, a))
        }
        dispatcher.scheduler.advanceUntilIdle()
    }

    @Test
    fun dosMetasSumaExactaEnCentavosYUnSoloE044() = runTest {
        val c = Calls(); val v = vm(c)
        v.fill("g1" to "100.10", "g2" to "200")
        assertEquals("300.10", v.currentState.contributionAmount)
        v.onIntent(GoalsIntent.PreviewContribution); dispatcher.scheduler.advanceUntilIdle()
        assertEquals("300.10", c.previews.single().first)
        assertEquals(listOf(GoalAllocationDto("g1", "100.10"), GoalAllocationDto("g2", "200.00")), c.previews.single().second)
        assertTrue(v.currentState.canConfirmContribution)
        v.onIntent(GoalsIntent.ConfirmContribution); v.onIntent(GoalsIntent.ConfirmContribution)
        dispatcher.scheduler.advanceUntilIdle()
        assertEquals(1, c.creates.size)
        assertEquals("300.10", c.creates[0].first)
        assertEquals(2, c.creates[0].second.size)
        assertTrue(c.creates[0].third.isNotBlank())
        assertFalse(v.currentState.showContributionDialog)
        assertEquals(setOf("g1", "g2"), c.details.toSet())
        assertEquals(1, c.summaries)
    }

    @Test
    fun noConfirmaSinVistaPreviaYInvalidaAlEditar() = runTest {
        val c = Calls(); val v = vm(c)
        v.fill("g1" to "50", "g2" to "25.5")
        v.onIntent(GoalsIntent.ConfirmContribution); dispatcher.scheduler.advanceUntilIdle()
        assertTrue(c.creates.isEmpty())
        v.onIntent(GoalsIntent.PreviewContribution); dispatcher.scheduler.advanceUntilIdle()
        assertNotNull(v.currentState.contributionPreview)
        v.onIntent(GoalsIntent.UpdateRowAmount(v.currentState.contributionRows[1].rowId, "30"))
        assertNull(v.currentState.contributionPreview)
        assertFalse(v.currentState.canConfirmContribution)
        v.onIntent(GoalsIntent.PreviewContribution); dispatcher.scheduler.advanceUntilIdle()
        v.onIntent(GoalsIntent.RemoveContributionRow(v.currentState.contributionRows[1].rowId))
        assertNull(v.currentState.contributionPreview)
        assertEquals("50.00", v.currentState.contributionAmount)
    }

    @Test
    fun noPermiteMetasDuplicadasNiMasDeDoce() = runTest {
        val c = Calls(); val v = vm(c)
        v.fill("g1" to "10", "g2" to "10")
        val second = v.currentState.contributionRows[1].rowId
        v.onIntent(GoalsIntent.SelectRowGoal(second, "g1"))
        assertEquals("g2", v.currentState.contributionRows[1].goalId)
        repeat(20) { v.onIntent(GoalsIntent.AddContributionRow) }
        assertEquals(12, v.currentState.contributionRows.size)
        v.fill(*(1..12).map { "g$it" to "1" }.toTypedArray())
        assertEquals("12.00", v.currentState.contributionAmount)
        v.onIntent(GoalsIntent.PreviewContribution); dispatcher.scheduler.advanceUntilIdle()
        assertEquals(12, c.previews.single().second.size)
    }

    @Test
    fun filaIncompletaOImporteCeroImpidenPrevisualizar() = runTest {
        val c = Calls(); val v = vm(c)
        v.fill("g1" to "10", "g2" to "")
        v.onIntent(GoalsIntent.PreviewContribution); dispatcher.scheduler.advanceUntilIdle()
        assertTrue(c.previews.isEmpty())
        assertNotNull(v.currentState.contributionValidationError)
        v.onIntent(GoalsIntent.UpdateRowAmount(v.currentState.contributionRows[1].rowId, "0"))
        v.onIntent(GoalsIntent.PreviewContribution); dispatcher.scheduler.advanceUntilIdle()
        assertTrue(c.previews.isEmpty())
    }

    @Test
    fun aportacionIndividualConservaFormularioSimple() = runTest {
        val c = Calls(); val v = vm(c)
        v.onIntent(GoalsIntent.OpenContributionDialog("g3")); dispatcher.scheduler.advanceUntilIdle()
        assertFalse(v.currentState.multiContribution)
        v.onIntent(GoalsIntent.UpdateContributionAmount("500"))
        v.onIntent(GoalsIntent.PreviewContribution); dispatcher.scheduler.advanceUntilIdle()
        assertEquals(listOf(GoalAllocationDto("g3", "500.00")), c.previews.single().second)
        v.onIntent(GoalsIntent.ConfirmContribution); dispatcher.scheduler.advanceUntilIdle()
        assertEquals(1, c.creates.size)
    }
}
