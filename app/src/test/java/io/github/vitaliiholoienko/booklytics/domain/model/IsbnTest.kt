package io.github.vitaliiholoienko.booklytics.domain.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class IsbnTest {

    @Test
    fun `valid isbn13 is kept, hyphens are removed`() {
        assertEquals("9780306406157", Isbn.normalize("978-0-306-40615-7"))
    }

    @Test
    fun `wrong check digit is rejected`() {
        assertNull(Isbn.normalize("9780306406158"))
    }

    @Test
    fun `ordinary product barcodes are not books`() {
        assertNull(Isbn.normalize("4006381333931"))
    }

    @Test
    fun `isbn10 is converted to isbn13`() {
        assertEquals("9780306406157", Isbn.normalize("0306406152"))
        assertEquals("9780804429573", Isbn.normalize("080442957X"))
    }

    @Test
    fun `garbage is rejected`() {
        assertNull(Isbn.normalize(""))
        assertNull(Isbn.normalize("hello world!!"))
    }
}
