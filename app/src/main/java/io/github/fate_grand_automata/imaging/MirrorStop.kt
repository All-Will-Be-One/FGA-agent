package io.github.fate_grand_automata.imaging

/**
 * Stop the producer while its foreground service still owns the projection. The caller owns
 * the reader and its borrowed Mats separately and disposes them only after the run drains.
 */
internal class MirrorStop(
    private val captureLock: Any,
    private val wakeReader: () -> Unit,
    private val releaseMirror: () -> Unit,
) {
    @Volatile
    var requested = false
        private set

    private var released = false

    fun stop() {
        requested = true
        wakeReader()
        synchronized(captureLock) {
            if (!released) {
                releaseMirror()
                released = true
            }
        }
    }
}
