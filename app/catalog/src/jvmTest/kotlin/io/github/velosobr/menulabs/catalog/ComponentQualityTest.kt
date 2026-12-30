package io.github.velosobr.menulabs.catalog

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PixelMap
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.isRoot
import androidx.compose.ui.test.onLast
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runDesktopComposeUiTest
import androidx.compose.ui.text.TextLayoutResult
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.DynamicTest
import org.junit.jupiter.api.DynamicTest.dynamicTest
import org.junit.jupiter.api.TestFactory

private const val MINIMUM_CONTRAST = 4.5
private const val MINIMUM_TOUCH = 48
private const val LARGE_FONT = 2f
private const val PHONE_WIDTH = 360
private const val COMPUTER_WIDTH = 1280

@OptIn(ExperimentalTestApi::class)
class ComponentQualityTest {

    @TestFactory
    fun `texts have enough contrast`(): List<DynamicTest> = listOf(false, true).flatMap { isDark ->
        inEachSection("isDark=$isDark", isDark) {
            val pixels = onAllNodes(isRoot()).onLast().captureToImage().toPixelMap()
            texts().filter { !it.node.isDisabled }.mapNotNull { text ->
                val background = pixels.mostCommonColorIn(text.node.boundsInRoot)
                val contrast = contrast(text.layout.layoutInput.style.color.compositeOver(background), background)
                "\"${text.value}\" has a contrast of %.2f".format(contrast).takeIf { contrast < MINIMUM_CONTRAST }
            }
        }
    }

    @TestFactory
    fun `everything that can be touched is large enough`(): List<DynamicTest> = inEachSection("touch") {
        nodes(hasClickAction()).mapNotNull { node ->
            val size = node.layoutInfo.run { "$width x $height" }
            "\"${node.name}\" occupies $size".takeIf { minOf(node.layoutInfo.width, node.layoutInfo.height) < MINIMUM_TOUCH }
        }
    }

    @TestFactory
    fun `everything that can be touched has a name`(): List<DynamicTest> = inEachSection("name") {
        nodes(hasClickAction()).filter { it.name.isBlank() }.map { "nameless at ${it.boundsInRoot}" }
    }

    @TestFactory
    fun `no text is cut with a large font on a small phone`(): List<DynamicTest> = inEachSection("large font", fontScale = LARGE_FONT) {
        val texts = texts()
        texts.filter { it.isCut }.map { "\"${it.value}\" is cut" } +
            texts.filter { it.hasBrokenWord }.map { "\"${it.value}\" has a broken word" } +
            texts.filterNot { it.isEditable }.let { labels -> labels.flatMapIndexed { index, text ->
                labels.drop(index + 1).filter { it.node.boundsInRoot.deflate(1f).overlaps(text.node.boundsInRoot) }.map { "\"${text.value}\" is under \"${it.value}\"" }
            } }
    }

    private fun inEachSection(
        name: String,
        isDark: Boolean = false,
        fontScale: Float = 1f,
        problems: ComposeUiTest.() -> List<String>,
    ): List<DynamicTest> = catalogSections.flatMap { section ->
        val widths = if (section.page == null) listOf(PHONE_WIDTH) else listOf(PHONE_WIDTH, COMPUTER_WIDTH)
        widths.map { width ->
            dynamicTest("${section.title}, $width dp, $name") {
                runDesktopComposeUiTest(width = width, height = 3000) {
                    setContent { CatalogTheme(isDark, fontScale) { Box(Modifier.fillMaxSize()) { section.show() } } }
                    val found = problems()
                    if (section.page != null) onNodeWithText("148").performClick()
                    assertEquals(emptyList<String>(), found + if (section.page == null) emptyList() else problems())
                }
            }
        }
    }
}

@Composable
private fun CatalogSection.show() {
    content()
    popup?.invoke {}
    page?.invoke {}
}

private class DrawnText(val node: SemanticsNode, val layout: TextLayoutResult) {
    val value = layout.layoutInput.text.text

    val isEditable = SemanticsProperties.EditableText in node.config

    private val canScrollSideways = generateSequence(node) { it.parent }.any { SemanticsProperties.HorizontalScrollAxisRange in it.config }

    val isCut: Boolean
        get() {
            val visible = node.boundsInRoot
            val isWidthVisible = canScrollSideways || visible.width >= node.size.width - 1
            val lines = 0 until layout.lineCount
            return layout.didOverflowHeight ||
                lines.any { layout.isLineEllipsized(it) || layout.getLineRight(it) - layout.getLineLeft(it) > layout.size.width + 1 } ||
                !isWidthVisible || visible.height < node.size.height - 1
        }

    val hasBrokenWord: Boolean
        get() = (0 until layout.lineCount - 1).any { line -> value[layout.getLineEnd(line) - 1].isLetterOrDigit() }
}

private val SemanticsNode.name: String
    get() = generateSequence(listOf(this)) { nodes -> nodes.flatMap { it.children }.ifEmpty { null } }.flatten().firstNotNullOfOrNull {
        it.config.getOrNull(SemanticsProperties.ContentDescription)?.first() ?: it.config.getOrNull(SemanticsProperties.Text)?.first()?.text
    }.orEmpty()

private val SemanticsNode.isDisabled: Boolean
    get() = generateSequence(this) { it.parent }.any { SemanticsProperties.Disabled in it.config }

@OptIn(ExperimentalTestApi::class)
private fun ComposeUiTest.nodes(matcher: SemanticsMatcher) = onAllNodes(matcher, useUnmergedTree = true).fetchSemanticsNodes()

@OptIn(ExperimentalTestApi::class)
private fun ComposeUiTest.texts(): List<DrawnText> =
    nodes(SemanticsMatcher.keyIsDefined(SemanticsActions.GetTextLayoutResult)).map { node ->
        val results = mutableListOf<TextLayoutResult>()
        node.config[SemanticsActions.GetTextLayoutResult].action?.invoke(results)
        DrawnText(node, results.single())
    }.filter { it.value.isNotBlank() && !it.node.boundsInRoot.isEmpty }

private fun PixelMap.mostCommonColorIn(bounds: Rect): Color {
    val rows = bounds.top.toInt().coerceAtLeast(0) until bounds.bottom.toInt().coerceAtMost(height)
    val columns = bounds.left.toInt().coerceAtLeast(0) until bounds.right.toInt().coerceAtMost(width)
    return rows.flatMap { y -> columns.map { x -> this[x, y] } }.groupingBy { it }.eachCount().maxBy { it.value }.key
}

private fun contrast(first: Color, second: Color): Double {
    val (dark, light) = listOf(first.luminance(), second.luminance()).sorted()
    return (light + 0.05) / (dark + 0.05)
}
