package com.acorn.gametools

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TuningGuideTest {
    private fun firstTrial(dimension: String, symptom: String): Trial =
        guide.single { it.title == dimension }.symptoms.single { it.title == symptom }.trials.first()

    @Test fun accelerationDistinguishesGearingFromTraction() {
        val sluggish = firstTrial("加速能力", "车轮没打滑，出弯却提速慢")
        assertEquals(Slider.GEAR, sluggish.slider)
        assertEquals(Direction.DOWN, sluggish.direction)
        assertEquals(Slider.REAR_GRIP, firstTrial("加速能力", "一给油车尾就滑，出弯提不起速").slider)
        assertEquals(Slider.TCS, firstTrial("加速能力", "直线起步空转，转速升了车速没跟上").slider)
    }

    @Test fun topSpeedUsesOppositeDirectionsDependingOnRevLimit() {
        val limited = firstTrial("极速", "最高挡早早顶到转速上限")
        val bogged = firstTrial("极速", "已经在最高挡，转速却一直拉不上去")
        assertEquals(Slider.GEAR, limited.slider)
        assertEquals(limited.slider, bogged.slider)
        assertEquals(Direction.UP, limited.direction)
        assertEquals(Direction.DOWN, bogged.direction)
    }

    @Test fun spinningExitOffersGearingChassisAndAwdAlternativesAfterTractionControl() {
        val trials = guide.single { it.title == "加速能力" }.symptoms
            .single { it.title == "一给油车尾就滑，出弯提不起速" }.trials
        assertEquals(listOf(Slider.REAR_GRIP, Slider.TCS), trials.take(2).map { it.slider })
        val alternatives = trials.drop(2).associate { it.slider to it.direction }
        assertEquals(Direction.UP, alternatives[Slider.GEAR])
        assertEquals(Direction.DOWN, alternatives[Slider.REAR_ARB])
        assertEquals(Direction.UP, alternatives[Slider.DIFF])
        assertEquals(Direction.DOWN, alternatives[Slider.REAR_COMP])
    }

    @Test fun eachSelectableDiagnosisHasDistinctRankedTrialsAndTestCriteria() {
        assertEquals(8, guide.map { it.title }.distinct().size)
        for (dimension in guide) {
            assertTrue(dimension.symptoms.isNotEmpty())
            assertEquals(dimension.symptoms.size, dimension.symptoms.map { it.title }.distinct().size)
            for (symptom in dimension.symptoms) {
                assertTrue(symptom.title, symptom.check.isNotBlank() && symptom.test.isNotBlank())
                assertTrue(symptom.trials.isNotEmpty())
                assertEquals(symptom.trials.size, symptom.trials.map { it.slider }.distinct().size)
                for (trial in symptom.trials) {
                    assertTrue(trial.reason.isNotBlank() && trial.watch.isNotBlank())
                    assertTrue(trial.slider.upEffect.isNotBlank() && trial.slider.downEffect.isNotBlank())
                    assertNotEquals(trial.slider.up, trial.slider.down)
                }
            }
        }
    }
}
