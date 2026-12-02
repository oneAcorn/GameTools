package com.acorn.gametools

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import org.junit.Rule
import org.junit.Test

class GuideNavigationTest {
    @get:Rule
    val screen = createAndroidComposeRule<MainActivity>()

    @Test fun accelerationBranchesKeepDifferentPrioritiesAndRestoreSelection() {
        fun choose(text: String) = screen.onNodeWithText(text).performScrollTo().performClick()
        fun see(text: String) = screen.onNodeWithText(text).performScrollTo().assertIsDisplayed()

        choose("加速能力")
        choose("一给油车尾就滑，出弯提不起速")
        see("Tire Grip Rear")
        choose("牵引力控制")
        see("Traction Control")
        see("调低 · 减弱")
        screen.activityRule.scenario.recreate()
        see("Traction Control")
        choose("备选 5")
        see("Susp Comp Rear")

        screen.onNodeWithText("‹  返回症状").performClick()
        choose("车轮没打滑，出弯却提速慢")
        see("Gearbox")
        see("回到同一路段验证")
        screen.runOnUiThread { screen.activity.onBackPressedDispatcher.onBackPressed() }
        screen.onNodeWithText("‹  返回维度").performClick()
        choose("颠簸适应性")
        choose("过完一个坎，车尾还上下弹好几下")
        see("Susp Reb Rear")
    }
}
