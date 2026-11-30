package me.blog.korn123.easydiary.utils

/** The editor field a double tap on the reading screen puts the cursor in. */
enum class DiaryEditField {
    TITLE,
    CONTENTS,
}

/**
 * Where the editor puts the cursor when the user double taps a diary on the reading screen.
 *
 * [offset] is a character offset into the stored text of [field], which is what the editor shows.
 */
data class DiaryEditCursor(
    val field: DiaryEditField,
    val offset: Int,
) {
    companion object {
        /**
         * The cursor for a tap at [displayedOffset] of [displayedText], or null when the tapped position does not
         * map onto the editor.
         *
         * The reading screen shows the stored text as is, unless it renders it (Markdown) or shows it encrypted; then
         * a position in what is displayed says nothing about a position in what the editor shows, so the editor just
         * opens at the scroll position the reading screen had.
         */
        fun at(
            field: DiaryEditField,
            displayedText: String,
            storedText: String?,
            displayedOffset: Int,
            isEncrypted: Boolean,
        ): DiaryEditCursor? =
            when {
                isEncrypted -> null
                storedText == null || displayedText != storedText -> null
                displayedOffset !in 0..storedText.length -> null
                else -> DiaryEditCursor(field, displayedOffset)
            }

        /**
         * The cursor at the end of [storedText], for a double tap below the entry: whatever the reading screen
         * renders, the end of the stored text is where writing continues. None for an encrypted entry, whose
         * decrypted length the reading screen does not know, or one that is not loaded yet.
         */
        fun atEnd(
            field: DiaryEditField,
            storedText: String?,
            isEncrypted: Boolean,
        ): DiaryEditCursor? =
            when {
                isEncrypted || storedText == null -> null
                else -> DiaryEditCursor(field, storedText.length)
            }

        /** Keeps [offset] inside a text of [length], in case the entry changed after the reading screen showed it. */
        fun clamp(
            offset: Int,
            length: Int,
        ): Int = offset.coerceIn(0, length)
    }
}
