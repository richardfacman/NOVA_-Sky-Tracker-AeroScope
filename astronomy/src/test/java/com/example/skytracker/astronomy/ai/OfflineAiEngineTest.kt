package com.example.skytracker.astronomy.ai

import com.example.skytracker.astronomy.core.Observer
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class OfflineAiEngineTest {

    private val dhaka = Observer(23.8103, 90.4125)

    @Test
    fun testOfflineReplyForSiriusQuestion() {
        val reply = OfflineAiEngine.generateOfflineReply("Why is Sirius bright?", dhaka)

        assertNotNull(reply)
        assertTrue("Concise answer must explain Sirius brightness", reply.conciseAnswer.contains("brightest star"))
        assertTrue("Sources must list Meeus and BSC5", reply.sources.contains("Yale BSC5 Catalog"))
    }

    @Test
    fun testOfflineReplyForStargazingQuestion() {
        val reply = OfflineAiEngine.generateOfflineReply("Why can't I see stars?", dhaka)

        assertNotNull(reply)
        assertTrue("Answer must mention light pollution or clouds", reply.conciseAnswer.contains("light pollution"))
    }
}
