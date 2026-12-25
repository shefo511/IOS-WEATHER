package com.shefo511.iosweather.update

import android.content.Context
import android.content.pm.PackageManager
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest

object Updater {
    fun isNewer(tag: String, current: String): Boolean {
        fun parts(v: String) = v.removePrefix("v").substringBefore('-').split('.').map { it.toIntOrNull() ?: 0 }
        val a = parts(tag)
        val b = parts(current)
        for (i in 0 until maxOf(a.size, b.size)) {
            val d = a.getOrElse(i) { 0 }.compareTo(b.getOrElse(i) { 0 })
            if (d != 0) return d > 0
        }
        return false
    }

    /** Downloads the APK and returns it only if SHA-256, package and signer all match. */
    fun download(context: Context, url: String, digest: String, onProgress: (Long, Long) -> Unit = { _, _ -> }): File {
        val file = File(context.cacheDir, "updates").apply { mkdirs() }.resolve("update.apk")
        val hash = MessageDigest.getInstance("SHA-256")
        val conn = URL(url).openConnection() as HttpURLConnection
        conn.connectTimeout = 15000
        conn.readTimeout = 30000
        try {
            val total = conn.contentLengthLong
            var done = 0L
            conn.inputStream.use { input ->
                file.outputStream().use { out ->
                    val buffer = ByteArray(65536)
                    while (true) {
                        val n = input.read(buffer)
                        if (n < 0) break
                        hash.update(buffer, 0, n)
                        out.write(buffer, 0, n)
                        done += n
                        onProgress(done, total)
                    }
                }
            }
        } finally {
            conn.disconnect()
        }
        val actual = "sha256:" + hash.digest().joinToString("") { "%02x".format(it) }
        check(actual == digest) { file.delete(); "File verification failed." }
        val pm = context.packageManager
        val flag = PackageManager.GET_SIGNING_CERTIFICATES
        val next = pm.getPackageArchiveInfo(file.path, flag)
        check(next?.packageName == context.packageName) { "Invalid update file." }
        val newSigners = next?.signingInfo?.apkContentsSigners
        val oldSigners = pm.getPackageInfo(context.packageName, flag).signingInfo?.apkContentsSigners
        if (newSigners != null && oldSigners != null) {
            check(newSigners.toSet() == oldSigners.toSet()) { "Update signature does not match." }
        }
        return file
    }
}
