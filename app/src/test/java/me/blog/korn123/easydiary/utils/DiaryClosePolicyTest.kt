package me.blog.korn123.easydiary.utils

import me.blog.korn123.easydiary.domain.model.Location
import me.blog.korn123.easydiary.domain.model.PhotoUri
import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * Unit tests for what the diary editor does when the user backs out of it, with and without the
 * 'Save on close' setting.
 */
class DiaryClosePolicyTest {
    private val photo = PhotoUri("/storage/emulated/0/Android/data/me.blog.korn123.easydiary/files/Photos/aaaa", "image/jpeg")
    private val location = Location("Seoul", 37.5665, 126.9780)

    private fun decide(
        isSaveOnCloseEnabled: Boolean,
        title: String = "",
        contents: String = "",
        photoUris: List<PhotoUri> = emptyList(),
        location: Location? = null,
    ) = DiaryClosePolicy.decide(
        isSaveOnCloseEnabled,
        DiaryDraftSnapshot(title = title, contents = contents, photoUris = photoUris, location = location),
    )

    @Test
    fun `without save on close the editor always asks before leaving`() {
        assertEquals(DiaryCloseAction.CONFIRM, decide(false))
        assertEquals(DiaryCloseAction.CONFIRM, decide(false, title = "title", contents = "contents"))
        assertEquals(DiaryCloseAction.CONFIRM, decide(false, title = "title"))
    }

    @Test
    fun `with save on close an entry with contents is saved`() {
        assertEquals(DiaryCloseAction.SAVE, decide(true, contents = "contents"))
        assertEquals(DiaryCloseAction.SAVE, decide(true, title = "title", contents = "contents", photoUris = listOf(photo)))
    }

    @Test
    fun `with save on close whitespace contents are saved like the save button saves them`() {
        assertEquals(DiaryCloseAction.SAVE, decide(true, contents = " "))
    }

    @Test
    fun `with save on close an empty editor closes without asking`() {
        assertEquals(DiaryCloseAction.FINISH, decide(true))
        // A location alone is not written by the user, so there is nothing to lose either.
        assertEquals(DiaryCloseAction.FINISH, decide(true, location = location))
    }

    @Test
    fun `with save on close an entry that cannot be saved asks instead of losing the title or photos`() {
        assertEquals(DiaryCloseAction.CONFIRM, decide(true, title = "title"))
        assertEquals(DiaryCloseAction.CONFIRM, decide(true, photoUris = listOf(photo)))
    }

    private val loadedEntry =
        DiaryDraftSnapshot(title = "title", contents = "contents", photoUris = listOf(photo), location = location)

    @Test
    fun `with save on close an existing entry backed out of unchanged is not rewritten`() {
        assertEquals(DiaryCloseAction.FINISH, DiaryClosePolicy.decide(true, loadedEntry.copy(), loadedEntry))
    }

    @Test
    fun `with save on close any change to an existing entry is saved`() {
        assertEquals(DiaryCloseAction.SAVE, DiaryClosePolicy.decide(true, loadedEntry.copy(contents = "edited"), loadedEntry))
        assertEquals(DiaryCloseAction.SAVE, DiaryClosePolicy.decide(true, loadedEntry.copy(symbolSequence = 7), loadedEntry))
        assertEquals(DiaryCloseAction.SAVE, DiaryClosePolicy.decide(true, loadedEntry.copy(currentTimeMillis = 1L), loadedEntry))
        assertEquals(DiaryCloseAction.SAVE, DiaryClosePolicy.decide(true, loadedEntry.copy(photoUris = emptyList()), loadedEntry))
    }

    @Test
    fun `with save on close an existing entry whose contents were cleared asks before leaving`() {
        assertEquals(DiaryCloseAction.CONFIRM, DiaryClosePolicy.decide(true, loadedEntry.copy(contents = ""), loadedEntry))
    }

    @Test
    fun `without save on close an unchanged existing entry still asks, as it always did`() {
        assertEquals(DiaryCloseAction.CONFIRM, DiaryClosePolicy.decide(false, loadedEntry.copy(), loadedEntry))
    }
}
