package io.github.vitaliiholoienko.booklytics.data.remote

import io.github.vitaliiholoienko.booklytics.data.remote.openlibrary.OlWorkDto
import io.github.vitaliiholoienko.booklytics.domain.model.Book
import io.github.vitaliiholoienko.booklytics.domain.model.SeriesBook
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonPrimitive
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class MappersTest {
    @Test
    fun `open library work maps id, cover and authors`() {
        val book = OlWorkDto(
            key = "/works/OL45804W",
            title = "Fantastic Mr Fox",
            authorNames = listOf("Roald Dahl"),
            coverId = 6498519,
        ).toBook()

        assertEquals("ol:OL45804W", book.id)
        assertEquals("https://covers.openlibrary.org/b/id/6498519-M.jpg", book.coverUrl)
        assertEquals(listOf("Roald Dahl"), book.authors)
    }

    @Test
    fun `open library work without cover has null coverUrl`() {
        assertNull(OlWorkDto("/works/OL1W", "T", coverId = -1).toBook().coverUrl)
        assertNull(OlWorkDto("/works/OL1W", "T").toBook().coverUrl)
    }

    @Test
    fun `dto parsing ignores unknown fields and survives nulls`() {
        val json = Json { ignoreUnknownKeys = true; coerceInputValues = true }
        val dto = json.decodeFromString(
            OlWorkDto.serializer(),
            """{"key":"/works/OL2W","title":"X","author_name":null,"brand_new_field":42}""",
        )
        assertEquals(emptyList<String>(), dto.authorNames)
    }

    @Test
    fun `description can be a string or a typed object`() {
        assertEquals("Plain", JsonPrimitive("Plain").toPlainText())
        val typed = Json.parseToJsonElement("""{"type":"/type/text","value":"See [Holmes](https://x) here\r\n----------\nSource: wiki"}""")
        assertEquals("See Holmes here", typed.toPlainText())
        assertNull(JsonPrimitive("   ").toPlainText())
    }

    @Test
    fun `noise subjects are removed and the rest is capitalised`() {
        val cleaned = listOf("Fiction", "Accessible book", "nyt:hardcover-fiction", "detective", "Detective", "Gothic").cleanSubjects()
        assertEquals(listOf("Detective", "Gothic"), cleaned)
    }

    @Test
    fun `series books are sorted by numeric position, unknown last`() {
        val books = listOf("10" to "c", null to "x", "2" to "b", "1" to "a").map { (pos, id) ->
            SeriesBook(Book(id, id, emptyList()), pos)
        }
        assertEquals(listOf("a", "b", "c", "x"), books.sortedBySeriesPosition().map { it.book.id })
    }

    @Test
    fun `series position is taken for the matching series key`() {
        val dto = OlWorkDto("/works/OL1W", "T", seriesKeys = listOf("other", "sh"), seriesPositions = listOf("9", "3"))
        assertEquals("3", dto.toSeriesBook("sh").position)
    }
}
