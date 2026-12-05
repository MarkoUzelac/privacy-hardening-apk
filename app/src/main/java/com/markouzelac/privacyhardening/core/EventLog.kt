package com.markouzelac.privacyhardening.core

import android.content.Context
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Local status log shown on the main screen. Stored only in the app's private storage,
 * capped at [MAX_LINES], never uploaded.
 */
object EventLog {
    private const val MAX_LINES = 400
    private var file: File? = null
    private val lines = ArrayDeque<String>()
    private val listeners = mutableSetOf<() -> Unit>()
    private val fmt = SimpleDateFormat("dd.MM. HH:mm:ss", Locale.ROOT)

    @Synchronized
    fun init(ctx: Context) {
        if (file != null) return
        val f = File(ctx.filesDir, "status.log")
        file = f
        if (f.exists()) runCatching { f.readLines().takeLast(MAX_LINES).forEach { lines.addLast(it) } }
    }

    fun add(msg: String) {
        synchronized(this) {
            val line = "${fmt.format(Date())}  $msg"
            lines.addLast(line)
            while (lines.size > MAX_LINES) lines.removeFirst()
            runCatching { file?.writeText(lines.joinToString("\n")) }
        }
        val ls = synchronized(this) { listeners.toList() }
        ls.forEach { runCatching { it() } }
    }

    @Synchronized fun snapshot(): List<String> = lines.toList()

    @Synchronized fun clear() {
        lines.clear()
        runCatching { file?.delete() }
    }

    @Synchronized fun addListener(l: () -> Unit) { listeners.add(l) }
    @Synchronized fun removeListener(l: () -> Unit) { listeners.remove(l) }
}
