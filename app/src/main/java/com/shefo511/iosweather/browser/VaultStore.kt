package com.shefo511.iosweather.browser

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.os.Environment
import android.util.Base64
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

/**
 * Hidden folder in shared storage that survives uninstall.
 * History is only scrambled (not encrypted) so it is not readable at a glance.
 */
object VaultStore {
    private val KEY = "iosweather".toByteArray()

    fun hasAccess(c: Context) =
        if (Build.VERSION.SDK_INT >= 30) Environment.isExternalStorageManager()
        else c.checkSelfPermission(Manifest.permission.WRITE_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED

    @Suppress("DEPRECATION")
    private fun dir() = File(Environment.getExternalStorageDirectory(), ".iosweather").apply {
        mkdirs()
        runCatching { File(this, ".nomedia").createNewFile() }
    }

    private fun xor(b: ByteArray) = ByteArray(b.size) { (b[it].toInt() xor KEY[it % KEY.size].toInt()).toByte() }

    /** Media keeps its bytes; only the extension hides it. */
    fun media(id: String) = File(dir(), "files").apply { mkdirs() }.resolve("$id.dat")

    fun thumb(url: String) = File(dir(), "thumbs").apply { mkdirs() }.resolve(Integer.toHexString(url.hashCode()) + ".dat")

    fun read(name: String): JSONArray {
        val file = File(dir(), name)
        if (!file.exists()) return JSONArray()
        return runCatching { JSONArray(String(xor(Base64.decode(file.readText(), Base64.DEFAULT)))) }
            .getOrElse {
                file.copyTo(File(dir(), "$name.bad"), overwrite = true)
                JSONArray()
            }
    }

    @Synchronized fun write(name: String, data: JSONArray) {
        val tmp = File(dir(), "$name.tmp")
        tmp.writeText(Base64.encodeToString(xor(data.toString().toByteArray()), Base64.NO_WRAP))
        tmp.renameTo(File(dir(), name))
    }

    fun list(name: String): MutableList<JSONObject> =
        read(name).let { a -> MutableList(a.length()) { a.getJSONObject(it) } }

    fun save(name: String, items: List<JSONObject>) = write(name, JSONArray(items))
}
