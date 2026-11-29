package me.blog.korn123.easydiary.utils

/** What the diary editor does when the user backs out of it (system back or the toolbar up arrow). */
enum class DiaryCloseAction {
    /** Save the entry exactly as the save button does, then leave. */
    SAVE,

    /** Leave right away: the editor holds nothing that could be lost, or nothing the stored entry lacks. */
    FINISH,

    /** Ask before leaving without saving, the editor's original behavior. */
    CONFIRM,
}

/**
 * Decides how the diary editor closes when the user backs out of it.
 *
 * With the 'Save on close' setting off the editor keeps asking before it leaves without saving. With it on,
 * backing out is the save action, so an edit is never lost to a stray back gesture. The save needs contents,
 * like the save button: an editor holding only a title or photos cannot be saved, so it falls back to asking
 * instead of leaving silently, and an editor with nothing written in it just closes.
 *
 * An existing entry backed out of unchanged closes without saving, so merely opening it in the editor never
 * rewrites the stored row: the editor rebuilds the entry from its own fields, and a re-save can drop what it
 * does not carry. Anything that differs from the loaded entry, including a restored draft, is saved.
 */
object DiaryClosePolicy {
    /**
     * @param snapshot the editor state now.
     * @param loadedEntry the editor state right after an existing entry was loaded, or null for a new entry.
     */
    fun decide(
        isSaveOnCloseEnabled: Boolean,
        snapshot: DiaryDraftSnapshot,
        loadedEntry: DiaryDraftSnapshot? = null,
    ): DiaryCloseAction =
        when {
            isSaveOnCloseEnabled.not() -> DiaryCloseAction.CONFIRM
            snapshot.isSameEditableStateAs(loadedEntry) -> DiaryCloseAction.FINISH
            snapshot.contents.isNotEmpty() -> DiaryCloseAction.SAVE
            snapshot.isWritable.not() -> DiaryCloseAction.FINISH
            else -> DiaryCloseAction.CONFIRM
        }
}
