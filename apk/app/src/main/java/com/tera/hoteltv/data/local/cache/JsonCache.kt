package com.tera.hoteltv.data.local.cache

import android.content.Context
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.File
import java.lang.reflect.Type
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Simple disk cache of the last successful backend responses (as JSON in filesDir). Lets the app
 * keep working offline after the guest device has synced once — everything except live TV.
 */
@Singleton
class JsonCache @Inject constructor(
    @ApplicationContext context: Context,
    private val moshi: Moshi,
) {
    private val dir = File(context.filesDir, "content-cache").apply { mkdirs() }
    private fun file(key: String) = File(dir, "$key.json")

    fun <T> saveList(key: String, elementType: Type, value: List<T>) {
        runCatching {
            val type = Types.newParameterizedType(List::class.java, elementType)
            file(key).writeText(moshi.adapter<List<T>>(type).toJson(value))
        }
    }

    fun <T> readList(key: String, elementType: Type): List<T>? = runCatching {
        val f = file(key)
        if (!f.exists()) return null
        val type = Types.newParameterizedType(List::class.java, elementType)
        moshi.adapter<List<T>>(type).fromJson(f.readText())
    }.getOrNull()

    fun <T> saveObject(key: String, clazz: Class<T>, value: T) {
        runCatching { file(key).writeText(moshi.adapter(clazz).toJson(value)) }
    }

    fun <T> readObject(key: String, clazz: Class<T>): T? = runCatching {
        val f = file(key)
        if (!f.exists()) null else moshi.adapter(clazz).fromJson(f.readText())
    }.getOrNull()
}
