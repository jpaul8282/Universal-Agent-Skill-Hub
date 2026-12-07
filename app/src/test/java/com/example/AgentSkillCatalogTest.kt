package com.example

import com.example.data.model.WorkflowStage
import com.example.data.skills.AgentSkillCatalog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AgentSkillCatalogTest {
    @Test
    fun allSkillsCoverAllFourWorkflowStagesAndNineRepos() {
        assertEquals(12, AgentSkillCatalog.allSkills.size)
        assertEquals(9, AgentSkillCatalog.allRepos.size)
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
                "anthropic_finance",
                "aws_boss_orch",
                "cloudflare_edge"
            )
        )
        assertEquals(4, workflow.coveredStageCount)
        assertEquals(100, workflow.readinessPct)
        assertEquals(4, workflow.syncedSkills.size)
        assertTrue(workflow.estimatedLatencyMs in 6..45)
    }
}
