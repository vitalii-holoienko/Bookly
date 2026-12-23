package io.github.vitaliiholoienko.booklytics.data.remote

import io.github.vitaliiholoienko.booklytics.data.remote.openlibrary.OlWorkDto
import kotlinx.serialization.json.Json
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
        // Open Library sometimes sends cover_i = -1 instead of leaving it out.
        assertNull(OlWorkDto("/works/OL1W", "T", coverId = -1).toBook().coverUrl)
        assertNull(OlWorkDto("/works/OL1W", "T").toBook().coverUrl)
    }

    @Test
    fun `dto parsing ignores unknown fields and survives nulls`() {
        // Same Json settings as createHttpClient(): proves that an API adding a field
        // or sending null for a defaulted field does not crash the app.
        val json = Json { ignoreUnknownKeys = true; coerceInputValues = true }
        val dto = json.decodeFromString(
            OlWorkDto.serializer(),
            """{"key":"/works/OL2W","title":"X","author_name":null,"brand_new_field":42}""",
        )
        assertEquals(emptyList<String>(), dto.authorNames)
    }
}
