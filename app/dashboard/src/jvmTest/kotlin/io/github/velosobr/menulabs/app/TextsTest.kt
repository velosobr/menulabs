package io.github.velosobr.menulabs.app

import java.io.File
import javax.xml.parsers.DocumentBuilderFactory
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.w3c.dom.Element

private const val DEFAULT_LANGUAGE = "values"
private val literal = Regex(""""((?:[^"\\]|\\.)*)"""")
private val variable = Regex("""\$\{[^}]*\}|\$\w+""")
private val placeholder = Regex("""%\d+\$[a-z]""")
private val currencies = setOf("BRL", "R$")

class TextsTest {

    @Test
    fun `no text is written in the code`() {
        val files = File("src/commonMain/kotlin").walk()
            .filter { it.extension == "kt" && !it.name.endsWith("Previews.kt") }
            .filterNot { file -> file.toPath().any { it.toString() in setOf("data", "domain") } }
            .toList()
        val found = files.flatMap { file ->
            file.readLines().withIndex()
                .filterNot { (_, line) -> line.trimStart().startsWith("*") || line.trimStart().startsWith("/") }
                .flatMap { (index, line) -> textsIn(line).map { "${file.name}:${index + 1} $it" } }
        }

        assertTrue(files.size > 20)
        assertEquals(emptyList<String>(), found)
    }

    @Test
    fun `every language has all the texts`() {
        val folders = File("src/commonMain/composeResources").listFiles { file -> file.name.startsWith(DEFAULT_LANGUAGE) }.orEmpty()
        val languages = folders.associate { it.name to it.resolve("strings.xml").readText() }

        val problems = languages.flatMap { (language, texts) -> differences(languages.getValue(DEFAULT_LANGUAGE), texts).map { "$language: $it" } }

        assertEquals(emptyList<String>(), problems)
    }

    @Test
    fun `finds a text in the code, and ignores what is not one`() {
        assertEquals(listOf("Aceitar"), textsIn("""ActionButton("Aceitar", onClick)"""))
        assertEquals(listOf("Pedido "), textsIn("""Text("Pedido ${'$'}number")"""))
        assertEquals(emptyList<String>(), textsIn("""val count = "${'$'}{value.length}/${'$'}limit""""))
        assertEquals(emptyList<String>(), textsIn("""if (currency == "BRL") "R$" else currency"""))
    }

    @Test
    fun `finds what is missing in a language`() {
        val portuguese = """<resources><string name="a">Oi</string><string name="b">há %1${'$'}d min</string></resources>"""

        assertEquals(emptyList<String>(), differences(portuguese, portuguese))
        assertEquals(
            listOf("b has other values", "a is missing", "c does not exist in Portuguese"),
            differences(portuguese, """<resources><string name="b">%1${'$'}s ago</string><string name="c">Hi</string></resources>"""),
        )
    }

    private fun textsIn(line: String): List<String> = literal.findAll(line)
        .map { it.groupValues[1] }
        .filter { it !in currencies }
        .map { it.replace(variable, "") }
        .filter { text -> text.any(Char::isLetter) }
        .toList()

    private fun differences(portuguese: String, other: String): List<String> {
        val expected = textsOf(portuguese)
        val actual = textsOf(other)
        val changed = expected.filterKeys { it in actual }
            .filter { (name, text) -> valuesIn(text) != valuesIn(actual.getValue(name)) }
        return changed.keys.map { "$it has other values" } +
            (expected.keys - actual.keys).map { "$it is missing" } +
            (actual.keys - expected.keys).map { "$it does not exist in Portuguese" }
    }

    private fun valuesIn(text: String) = placeholder.findAll(text).map { it.value }.sorted().toList()

    private fun textsOf(xml: String): Map<String, String> {
        val nodes = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(xml.byteInputStream()).documentElement.childNodes
        return (0 until nodes.length).map(nodes::item).filterIsInstance<Element>().associate { it.getAttribute("name") to it.textContent }
    }
}
