package com.example

import com.example.data.model.WorkflowStage
import com.example.data.skills.AgentSkillCatalog
import com.example.data.skills.EcosystemExtensions
import com.example.data.wiki.KarpathyWikiEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AgentSkillCatalogTest {
    @Test
    fun allSkillsCoverAllFourWorkflowStagesAndExpandedRepos() {
        assertEquals(23, AgentSkillCatalog.allSkills.size)
        assertEquals(21, AgentSkillCatalog.allRepos.size)
        assertEquals(9, EcosystemExtensions.secondBrainLayers.size)
        assertTrue(EcosystemExtensions.hfModelPack.size >= 7)
        assertTrue(AgentSkillCatalog.skillById("aegis_identity_guard") != null)
        assertTrue(AgentSkillCatalog.byIds(listOf("aegis_security_grid")).isNotEmpty())
        WorkflowStage.entries.forEach { stage ->
            assertTrue(
                "Stage $stage should have at least 1 skill",
                AgentSkillCatalog.allSkills.any { it.workflowStage == stage }
            )
        }
    }

    @Test
    fun integratedWorkflowComputesReadinessAndLatency() {
        val workflow = AgentSkillCatalog.buildIntegratedWorkflow(
            botName = "Mach-3 Alpha Stack",
            activeSkillIds = listOf(
                "hf_finbert",
                "polymarket_evt",
                "anthropic_finance",
                "claude_mem",
                "google_skills",
                "cloudflare_edge"
            )
        )
        assertEquals(4, workflow.coveredStageCount)
        assertEquals(100, workflow.readinessPct)
        assertEquals(6, workflow.syncedSkills.size)
        assertTrue(workflow.estimatedLatencyMs in 6..45)
    }

    @Test
    fun karpathyWikiRulesAreUnderFortyLinesAndCleanlySeeded() {
        val lineCount = KarpathyWikiEngine.CLAUDE_MD_RULES.lines().size
        assertTrue("CLAUDE.md must stay under 40 lines, was $lineCount", lineCount < 40)

        val issues = KarpathyWikiEngine.lintWiki(KarpathyWikiEngine.seedWikiPages)
        assertTrue("Expected zero WARN issues in seed wiki, got: $issues", issues.none { it.severity == "WARN" })

        val hit = KarpathyWikiEngine.queryWiki("GPD tail probability", KarpathyWikiEngine.seedWikiPages)
        assertTrue(hit.usedPages.isNotEmpty())

        val miss = KarpathyWikiEngine.queryWiki("quantum pineapples on mars", KarpathyWikiEngine.seedWikiPages)
        assertTrue(miss.usedPages.isEmpty())
        assertTrue(miss.answer.contains("Stay honest", ignoreCase = true))
    }
}
