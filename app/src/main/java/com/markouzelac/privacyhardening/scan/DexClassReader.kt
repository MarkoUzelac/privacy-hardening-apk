package com.markouzelac.privacyhardening.scan

import java.io.ByteArrayOutputStream
import java.io.File
import java.io.InputStream
import java.util.zip.ZipFile

/**
 * Reads the class/type names referenced by the DEX files inside an installed APK.
 *
 * This is the same idea Exodus Privacy uses to detect tracker SDKs: tracker libraries live under
 * well-known Java package names (e.g. com.google.firebase.analytics). We only read the DEX
 * "type_ids" table (names), never execute or modify anything. Installed APKs of normal apps are
 * world-readable on Android, so no permission is required.
 */
object DexClassReader {

    data class Result(val classNames: List<String>, val partial: Boolean)

    /** Hard cap per DEX file to keep memory bounded on low-end phones. */
    var maxDexBytes = 48L * 1024 * 1024

    fun readApk(apk: File, maxDexFiles: Int = 12): Result {
        val names = HashSet<String>()
        var partial = false
        ZipFile(apk).use { zip ->
            val entries = zip.entries().asSequence()
                .filter { it.name.matches(Regex("classes\\d*\\.dex")) }
                .sortedBy { it.name.length * 100 + (it.name.filter(Char::isDigit).toIntOrNull() ?: 0) }
                .toList()
            if (entries.size > maxDexFiles) partial = true
            for (e in entries.take(maxDexFiles)) {
                if (e.size > maxDexBytes) { partial = true; continue }
                val bytes = zip.getInputStream(e).use { readAll(it, maxDexBytes) } ?: run { partial = true; null } ?: continue
                try { names.addAll(typeNames(bytes)) } catch (_: Exception) { partial = true }
            }
        }
        return Result(names.toList(), partial)
    }

    private fun readAll(input: InputStream, cap: Long): ByteArray? {
        val out = ByteArrayOutputStream()
        val buf = ByteArray(64 * 1024)
        var total = 0L
        while (true) {
            val n = input.read(buf)
            if (n < 0) break
            total += n
            if (total > cap) return null
            out.write(buf, 0, n)
        }
        return out.toByteArray()
    }

    private fun u32(b: ByteArray, i: Int): Int =
        (b[i].toInt() and 0xFF) or ((b[i + 1].toInt() and 0xFF) shl 8) or
            ((b[i + 2].toInt() and 0xFF) shl 16) or ((b[i + 3].toInt() and 0xFF) shl 24)

    /** Returns dotted class names ("com.example.Foo") for every class type referenced by the DEX. */
    fun typeNames(dex: ByteArray): List<String> {
        require(dex.size >= 0x70) { "too small" }
        require(dex[0] == 'd'.code.toByte() && dex[1] == 'e'.code.toByte() && dex[2] == 'x'.code.toByte()) { "not a dex" }
        val stringIdsSize = u32(dex, 0x38)
        val stringIdsOff = u32(dex, 0x3C)
        val typeIdsSize = u32(dex, 0x40)
        val typeIdsOff = u32(dex, 0x44)
        require(stringIdsOff >= 0 && typeIdsOff >= 0 && typeIdsOff + 4L * typeIdsSize <= dex.size) { "bad header" }
        val out = ArrayList<String>(typeIdsSize)
        for (t in 0 until typeIdsSize) {
            val strIdx = u32(dex, typeIdsOff + 4 * t)
            if (strIdx < 0 || strIdx >= stringIdsSize) continue
            val dataOff = u32(dex, stringIdsOff + 4 * strIdx)
            if (dataOff <= 0 || dataOff >= dex.size) continue
            var p = dataOff
            // skip uleb128 utf16 length
            while (p < dex.size && (dex[p].toInt() and 0x80) != 0) p++
            p++
            if (p >= dex.size || dex[p] != 'L'.code.toByte()) continue // only class types
            val start = p + 1
            var end = start
            while (end < dex.size && dex[end] != 0.toByte() && dex[end] != ';'.code.toByte()) end++
            if (end >= dex.size || dex[end] != ';'.code.toByte()) continue
            out.add(String(dex, start, end - start, Charsets.UTF_8).replace('/', '.'))
        }
        return out
    }
}
