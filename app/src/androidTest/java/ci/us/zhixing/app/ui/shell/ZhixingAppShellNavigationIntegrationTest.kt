package ci.us.zhixing.app.ui.shell

import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertContentDescriptionEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onChildren
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextInputSelection
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performImeAction
import androidx.test.ext.junit.runners.AndroidJUnit4
import ci.us.zhixing.app.MainActivity
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue

@RunWith(AndroidJUnit4::class)
class ZhixingAppShellNavigationIntegrationTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun allFourRootTabsRemainSelectableInTheirOriginalOrder() {
        composeRule.onAllNodes(hasTabRole()).assertCountEquals(4)

        composeRule.onNode(tab("计算")).assertIsSelected()
        composeRule.onNode(tab("知行 AI")).performClick()
        composeRule.onNode(tab("知行 AI")).assertIsSelected()
        composeRule.onNodeWithText("让计算与理解连在一起").assertIsDisplayed()

        composeRule.onNode(tab("工具")).performClick()
        composeRule.onNode(tab("工具")).assertIsSelected()
        composeRule.onNodeWithText("常用工具独立呈现，计算逻辑在本地完成。").assertIsDisplayed()

        composeRule.onNode(tab("我的")).performClick()
        composeRule.onNode(tab("我的")).assertIsSelected()
        composeRule.onNodeWithText("本地空间 · 无需登录").assertIsDisplayed()

        composeRule.onNode(tab("计算")).performClick()
        composeRule.onNode(tab("计算")).assertIsSelected()
        composeRule.onNodeWithText("让计算回归清晰").assertIsDisplayed()
    }

    @Test
    fun calculatorControlsExposeClearTalkBackDescriptions() {
        composeRule.onNode(tab("计算")).performClick()

        composeRule.onNodeWithTag("calculator-expression-field")
            .assertContentDescriptionEquals("数学表达式输入框")
        composeRule.onNodeWithTag("calculator-key-backspace")
            .assertContentDescriptionEquals("退格，删除光标前的内容或当前选区")
        composeRule.onNodeWithTag("calculator-key-multiply")
            .assertContentDescriptionEquals("乘")
        composeRule.onNodeWithTag("calculator-key-ac")
            .assertContentDescriptionEquals("清空表达式")
        composeRule.onNodeWithTag("calculator-system-keyboard")
            .assertContentDescriptionEquals("打开系统键盘进行文本输入")
    }

    @Test
    fun calculatorSystemKeyboardButtonDescriptionTracksItsAction() {
        composeRule.onNode(tab("计算")).performClick()
        val keyboardButton = composeRule.onNodeWithTag("calculator-system-keyboard")

        keyboardButton.assertContentDescriptionEquals("打开系统键盘进行文本输入")
        keyboardButton.performClick()
        keyboardButton.assertContentDescriptionEquals("关闭系统键盘并返回应用内键盘")
        keyboardButton.performClick()
        keyboardButton.assertContentDescriptionEquals("打开系统键盘进行文本输入")
    }

    @Test
    fun calculatorKeypadHasAccessibleLabelsAndComfortableTargetsWithinTheViewport() {
        composeRule.onNode(tab("计算")).performClick()

        val density = composeRule.activity.resources.displayMetrics.density
        val minimumTargetPx = 48f * density
        val viewport = composeRule.onNodeWithTag("calculator-page-scroll-container")
            .fetchSemanticsNode().boundsInRoot

        val keyDescriptions = listOf(
            "ac" to "清空表达式",
            "parentheses" to "插入一对括号",
            "percent" to "百分号",
            "divide" to "除",
            "digit-7" to "数字 7",
            "digit-8" to "数字 8",
            "digit-9" to "数字 9",
            "multiply" to "乘",
            "digit-4" to "数字 4",
            "digit-5" to "数字 5",
            "digit-6" to "数字 6",
            "subtract" to "减",
            "digit-1" to "数字 1",
            "digit-2" to "数字 2",
            "digit-3" to "数字 3",
            "add" to "加",
            "digit-0" to "数字 0",
            "decimal" to "小数点",
            "power" to "乘方",
            "equals" to "计算",
        )

        keyDescriptions.forEach { (id, description) ->
            val key = composeRule.onNodeWithTag("calculator-key-$id")
            key.assertContentDescriptionEquals(description)
            val bounds = key.fetchSemanticsNode().boundsInRoot

            assertTrue("$id must be at least 48dp wide.", bounds.width >= minimumTargetPx)
            assertTrue("$id must be at least 48dp high.", bounds.height >= minimumTargetPx)
            assertTrue("$id must not overflow the page's left edge.", bounds.left >= viewport.left - 1f)
            assertTrue("$id must not overflow the page's right edge.", bounds.right <= viewport.right + 1f)
        }

        val expressionSurface = composeRule.onNodeWithTag("calculator-expression-surface")
            .fetchSemanticsNode().boundsInRoot
        listOf("calculator-system-keyboard", "calculator-key-backspace").forEach { tag ->
            val bounds = composeRule.onNodeWithTag(tag).fetchSemanticsNode().boundsInRoot
            assertTrue("$tag must fit inside the expression surface.", bounds.left >= expressionSurface.left - 1f)
            assertTrue("$tag must fit inside the expression surface.", bounds.right <= expressionSurface.right + 1f)
            assertTrue("$tag must retain a 48dp touch height.", bounds.height >= minimumTargetPx)
        }
    }

    @Test
    fun calculatorStandardKeypadCalculatesAndDisplaysTheResult() {
        composeRule.onNode(tab("计算")).performClick()
        composeRule.onNodeWithTag("calculator-page-scroll-container").assertIsDisplayed()

        composeRule.onNodeWithTag("calculator-key-digit-7").performClick()
        composeRule.onNodeWithTag("calculator-key-multiply").performClick()
        composeRule.onNodeWithTag("calculator-key-digit-8").performClick()
        composeRule.onNodeWithTag("calculator-key-equals").performClick()

        composeRule.onNodeWithText("计算结果").assertIsDisplayed()
        composeRule.onNodeWithTag("calculator-result-panel").assertIsDisplayed()
        composeRule.onNodeWithText("56").assertIsDisplayed()
    }

    @Test
    fun calculatorClearAndBackspaceKeepTheExpressionAndResultInSync() {
        composeRule.onNode(tab("计算")).performClick()

        composeRule.onNodeWithTag("calculator-key-digit-1").performClick()
        composeRule.onNodeWithTag("calculator-key-digit-2").performClick()
        composeRule.onNodeWithTag("calculator-key-backspace").performClick()
        composeRule.onNodeWithTag("calculator-key-digit-3").performClick()
        composeRule.onNodeWithTag("calculator-key-equals").performClick()
        composeRule.onNodeWithText("13").assertIsDisplayed()

        composeRule.onNodeWithTag("calculator-key-ac").performClick()
        composeRule.onNodeWithText("输入表达式后，结果会显示在这里").assertIsDisplayed()
    }

    @Test
    fun calculatorKeypadReplacesTheSelectedExpressionRange() {
        composeRule.onNode(tab("计算")).performClick()
        val field = composeRule.onNodeWithTag("calculator-expression-field")

        listOf("1", "2", "3", "4").forEach { digit ->
            composeRule.onNodeWithTag("calculator-key-digit-$digit").performClick()
        }
        field.performTextInputSelection(TextRange(1, 3))
        composeRule.onNodeWithTag("calculator-key-digit-9").performClick()

        field.assertTextEquals("194")
    }

    @Test
    fun calculatorKeypadReplacesAReverseSelectedExpressionRange() {
        composeRule.onNode(tab("计算")).performClick()
        val field = composeRule.onNodeWithTag("calculator-expression-field")

        listOf("1", "2", "3", "4").forEach { digit ->
            composeRule.onNodeWithTag("calculator-key-digit-$digit").performClick()
        }
        field.performTextInputSelection(TextRange(3, 1))
        composeRule.onNodeWithTag("calculator-key-digit-9").performClick()

        field.assertTextEquals("194")
    }

    @Test
    fun systemKeyboardIsAvailableOnlyAfterExplicitRequest() {
        composeRule.onNode(tab("计算")).performClick()
        val field = composeRule.onNodeWithTag("calculator-expression-field")

        composeRule.onNodeWithTag("calculator-system-keyboard").assertTextEquals("系统键盘")
        composeRule.onNodeWithTag("calculator-system-keyboard").performClick()
        field.performTextInput("12+3")
        field.assertTextEquals("12+3")

        composeRule.onNodeWithTag("calculator-system-keyboard").assertTextEquals("完成")
        composeRule.onNodeWithTag("calculator-system-keyboard").performClick()
        field.assertTextEquals("12+3")
    }

    @Test
    fun systemKeyboardImeDoneReturnsToTheAppKeyboardWithoutClearingInput() {
        composeRule.onNode(tab("计算")).performClick()
        val field = composeRule.onNodeWithTag("calculator-expression-field")
        val keyboardButton = composeRule.onNodeWithTag("calculator-system-keyboard")

        keyboardButton.performClick()
        field.performTextInput("12+3")
        field.performImeAction()

        keyboardButton.assertTextEquals("系统键盘")
        keyboardButton.assertContentDescriptionEquals("打开系统键盘进行文本输入")
        field.assertTextEquals("12+3")
    }

    @Test
    fun calculatorSingleLineEditorRetainsTheEntireLongExpression() {
        composeRule.onNode(tab("计算")).performClick()
        val field = composeRule.onNodeWithTag("calculator-expression-field")
        val digits = "12345678901234567890"

        digits.forEach { digit ->
            composeRule.onNodeWithTag("calculator-key-digit-$digit").performClick()
        }

        field.assertTextEquals(digits)
    }

    @Test
    fun calculatorShowsParserErrorInsteadOfTreatingIncompleteInputAsZero() {
        composeRule.onNode(tab("计算")).performClick()
        composeRule.onNodeWithTag("calculator-key-digit-2").performClick()
        composeRule.onNodeWithTag("calculator-key-add").performClick()
        composeRule.onNodeWithTag("calculator-key-equals").performClick()

        composeRule.onNodeWithText("暂时无法计算").assertIsDisplayed()
        composeRule.onNodeWithText("表达式不完整").assertIsDisplayed()
    }

    @Test
    fun androidBackClosesHistoryAndReturnsToTheMyRootTab() {
        composeRule.onNode(tab("我的")).performClick()
        composeRule.onNodeWithText("历史记录").performClick()
        composeRule.onNodeWithText("还没有计算记录").assertIsDisplayed()

        pressAndroidBack()

        composeRule.onNode(tab("我的")).assertIsSelected()
        composeRule.onNodeWithText("记录与外观").assertIsDisplayed()
        composeRule.onNodeWithText("材质设置").assertIsDisplayed()
    }

    @Test
    fun androidBackClosesUnitConverterAndReturnsToToolsRootTab() {
        composeRule.onNode(tab("工具")).performClick()
        composeRule.onNodeWithText("单位换算").performClick()
        composeRule.onNodeWithText("换算类别").assertIsDisplayed()

        pressAndroidBack()

        composeRule.onNode(tab("工具")).assertIsSelected()
        composeRule.onNodeWithText("常用工具独立呈现，计算逻辑在本地完成。").assertIsDisplayed()
        composeRule.onNodeWithText("单位换算").assertIsDisplayed()
    }

    @Test
    fun savedSecondaryRouteAndRootTabRestoreAfterActivityRecreation() {
        composeRule.onNode(tab("我的")).performClick()
        composeRule.onNodeWithText("材质设置").performClick()
        composeRule.onNodeWithText("实时液态玻璃").assertIsDisplayed()

        composeRule.activityRule.scenario.recreate()
        composeRule.waitUntil(timeoutMillis = 10_000) {
            composeRule.onAllNodes(hasText("实时液态玻璃")).fetchSemanticsNodes().isNotEmpty()
        }

        // The restored secondary route is still active. Back must restore the
        // previously selected MY root tab, not silently fall back to Calculator.
        pressAndroidBack()

        composeRule.onNode(tab("我的")).assertIsSelected()
        composeRule.onNodeWithText("记录与外观").assertIsDisplayed()
        composeRule.onNodeWithText("材质设置").assertIsDisplayed()
    }

    @Test
    fun toolsDirectoryUsesTheRigidPageScrollContainer() {
        composeRule.onNode(tab("工具")).performClick()
        composeRule.onNodeWithTag("tools-page-scroll-container").assertIsDisplayed()
        composeRule.onNodeWithText("单位换算").assertIsDisplayed()
    }

    @Test
    fun myPageUsesRigidPageScrollContainerAndKeepsActions() {
        composeRule.onNode(tab("我的")).performClick()
        composeRule.onNodeWithTag("my-page-scroll-container").assertIsDisplayed()
        composeRule.onNodeWithText("最近使用").assertIsDisplayed()
        composeRule.onNodeWithText("历史记录").assertIsDisplayed()
        composeRule.onNodeWithText("材质设置").assertIsDisplayed()
    }

    @Test
    fun historyPageUsesRigidPageScrollContainerAndKeepsEmptyState() {
        composeRule.onNode(tab("我的")).performClick()
        composeRule.onNodeWithText("历史记录").performClick()
        composeRule.onNodeWithTag("history-page-scroll-container").assertIsDisplayed()
        composeRule.onNodeWithText("还没有计算记录").assertIsDisplayed()
        composeRule.onNodeWithText("这里只展示本地计算记录，不会混入 AI 对话。").assertIsDisplayed()
    }

    @Test
    fun materialSettingsUsesRigidScrollingAndKeepsOpticalControls() {
        composeRule.onNode(tab("我的")).performClick()
        composeRule.onNodeWithText("材质设置").performClick()
        composeRule.onNodeWithTag("material-settings-page-scroll-container").assertIsDisplayed()
        composeRule.onNodeWithText("恢复默认").assertIsDisplayed()
        composeRule.onNodeWithText("透明程度").assertIsDisplayed()
    }

    @Test
    fun unitConverterUsesRigidPageScrollingAndKeepsConversionSections() {
        composeRule.onNode(tab("工具")).performClick()
        composeRule.onNodeWithText("单位换算").performClick()
        composeRule.onNodeWithTag("unit-converter-page-scroll-container").assertIsDisplayed()
        composeRule.onNodeWithText("换算类别").assertIsDisplayed()
        composeRule.onNodeWithText("输入数值").assertIsDisplayed()
        composeRule.onNodeWithText("换算结果").assertIsDisplayed()
    }

    @Test
    fun pageViewportAndDockAreDirectSiblingLayersInTheShellHost() {
        val host = composeRule.onNodeWithTag(
            "zhixing-shell-layer-host",
            useUnmergedTree = true,
        )
        val viewport = composeRule.onNodeWithTag(
            "zhixing-page-viewport",
            useUnmergedTree = true,
        ).fetchSemanticsNode()
        val dock = composeRule.onNodeWithTag(
            "zhixing-dock-overlay",
            useUnmergedTree = true,
        ).fetchSemanticsNode()

        val directChildIds = host.onChildren().fetchSemanticsNodes().map { it.id }

        assertEquals("Shell host should own exactly the page and Dock layers.", 2, directChildIds.size)
        assertTrue("Page viewport must be a direct Shell child.", viewport.id in directChildIds)
        assertTrue("Dock overlay must be a direct Shell child.", dock.id in directChildIds)
        assertEquals("Page viewport should occupy the full Shell host.", 
            host.fetchSemanticsNode().boundsInRoot,
            viewport.boundsInRoot,
        )
    }

    @Test
    fun longExpressionCanBeEditedAtBothHorizontalExtremes() {
        composeRule.onNode(tab("计算")).performClick()
        val field = composeRule.onNodeWithTag("calculator-expression-field")
        val expression = "12345678901234567890"

        expression.forEach { digit ->
            composeRule.onNodeWithTag("calculator-key-digit-$digit").performClick()
        }
        field.assertTextEquals(expression)

        // Move to the logical start of a long, horizontally overflowing expression.
        field.performTextInputSelection(TextRange(0, 0))
        composeRule.onNodeWithTag("calculator-key-digit-9").performClick()
        field.assertTextEquals("9$expression")

        // Move to the logical end and append without losing the existing expression.
        field.performTextInputSelection(TextRange(expression.length + 1, expression.length + 1))
        composeRule.onNodeWithTag("calculator-key-digit-8").performClick()
        field.assertTextEquals("9${expression}8")
    }

    @Test
    fun calculatorEmptyExpressionFieldUsesTheFullInputRowForTouchAndLayout() {
        composeRule.onNode(tab("计算")).performClick()

        val fieldBounds = composeRule.onNodeWithTag("calculator-expression-field")
            .fetchSemanticsNode().boundsInRoot
        val surfaceBounds = composeRule.onNodeWithTag("calculator-expression-surface")
            .fetchSemanticsNode().boundsInRoot
        val density = composeRule.activity.resources.displayMetrics.density

        assertTrue(
            "The empty editor should begin at the expression surface's inner leading edge.",
            fieldBounds.left <= surfaceBounds.left + 24f * density,
        )
        assertTrue(
            "The empty editor should retain nearly the full inner width.",
            fieldBounds.width >= surfaceBounds.width - 80f * density,
        )
    }

    private fun pressAndroidBack() {
        composeRule.runOnUiThread {
            composeRule.activity.onBackPressedDispatcher.onBackPressed()
        }
        composeRule.waitForIdle()
    }

    private fun hasTabRole() =
        SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Tab)

    private fun tab(label: String) =
        hasTabRole() and hasText(label, substring = true)
}
