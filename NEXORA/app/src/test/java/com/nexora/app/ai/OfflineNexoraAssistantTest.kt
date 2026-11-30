package com.nexora.app.ai

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class OfflineNexoraAssistantTest {
    private val assistant = OfflineNexoraAssistant()

    @Test
    fun reportsRemainingTasksFromProvidedSnapshot() {
        val reply = assistant.reply(
            "چند کار باقی مانده؟",
            AiWorkspaceSnapshot(
                listOf(
                    AiTaskRecord("Study", "18:00", completed = false),
                    AiTaskRecord("Read", "19:00", completed = true),
                    AiTaskRecord("Walk", "20:00", completed = false)
                )
            )
        )
        assertTrue(reply.text.contains("2"))
        assertEquals(ReplySource.LOCAL_RULE, reply.source)
    }

    @Test
    fun reportsEmptyStateWithoutInventingTasks() {
        val reply = assistant.reply("show my tasks", AiWorkspaceSnapshot())
        assertTrue(reply.text.contains("tasks yet", ignoreCase = true))
    }

    @Test
    fun blankMessageReturnsHelpfulPrompt() {
        val reply = assistant.reply("   ", AiWorkspaceSnapshot())
        assertTrue(reply.text.isNotBlank())
    }
}
