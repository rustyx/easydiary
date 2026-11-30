package me.blog.korn123.easydiary.utils

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/**
 * Unit tests for mapping a double tap on the reading screen to the cursor of the editing screen.
 */
class DiaryEditCursorTest {
    private val contents = "First line\nSecond line"

    @Test
    fun `a tap on plain text puts the cursor at the tapped offset`() {
        assertEquals(
            DiaryEditCursor(DiaryEditField.CONTENTS, 13),
            DiaryEditCursor.at(DiaryEditField.CONTENTS, contents, contents, 13, isEncrypted = false),
        )
        assertEquals(
            DiaryEditCursor(DiaryEditField.TITLE, 0),
            DiaryEditCursor.at(DiaryEditField.TITLE, "Title", "Title", 0, isEncrypted = false),
        )
    }

    @Test
    fun `a tap past the last character puts the cursor at the end`() {
        assertEquals(
            DiaryEditCursor(DiaryEditField.CONTENTS, contents.length),
            DiaryEditCursor.at(DiaryEditField.CONTENTS, contents, contents, contents.length, isEncrypted = false),
        )
    }

    @Test
    fun `rendered markdown does not map onto the stored text`() {
        assertNull(DiaryEditCursor.at(DiaryEditField.CONTENTS, "Heading", "# Heading", 3, isEncrypted = false))
    }

    @Test
    fun `an encrypted entry does not map onto the decrypted text the editor shows`() {
        assertNull(DiaryEditCursor.at(DiaryEditField.CONTENTS, "cipher", "cipher", 2, isEncrypted = true))
    }

    @Test
    fun `an entry that is not loaded yet or an invalid offset gives no cursor`() {
        assertNull(DiaryEditCursor.at(DiaryEditField.CONTENTS, "", null, 0, isEncrypted = false))
        assertNull(DiaryEditCursor.at(DiaryEditField.CONTENTS, contents, contents, -1, isEncrypted = false))
        assertNull(DiaryEditCursor.at(DiaryEditField.CONTENTS, contents, contents, contents.length + 1, isEncrypted = false))
    }

    @Test
    fun `a tap below the entry puts the cursor at the end of the stored text, rendered or not`() {
        assertEquals(DiaryEditCursor(DiaryEditField.CONTENTS, contents.length), DiaryEditCursor.atEnd(DiaryEditField.CONTENTS, contents, false))
        assertEquals(DiaryEditCursor(DiaryEditField.CONTENTS, 13), DiaryEditCursor.atEnd(DiaryEditField.CONTENTS, "**bold** word", false))
        assertEquals(DiaryEditCursor(DiaryEditField.CONTENTS, 0), DiaryEditCursor.atEnd(DiaryEditField.CONTENTS, "", false))
    }

    @Test
    fun `a tap below an encrypted or unloaded entry gives no cursor`() {
        assertNull(DiaryEditCursor.atEnd(DiaryEditField.CONTENTS, contents, true))
        assertNull(DiaryEditCursor.atEnd(DiaryEditField.CONTENTS, null, false))
    }

    @Test
    fun `the offset is kept inside the text the editor loaded`() {
        assertEquals(5, DiaryEditCursor.clamp(5, 10))
        assertEquals(3, DiaryEditCursor.clamp(8, 3))
        assertEquals(0, DiaryEditCursor.clamp(-2, 3))
    }
}
