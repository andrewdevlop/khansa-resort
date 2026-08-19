package com.tera.hoteltv.data.remote

import com.tera.hoteltv.BuildConfig
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import okhttp3.Interceptor
import okhttp3.Response

/**
 * Holds the currently-configured backend base URL (set during the Setup Wizard, persisted in
 * DataStore). Retrofit is built once with a placeholder; [HostSelectionInterceptor] rewrites every
 * request to point at whatever host the technician configured — so changing the server needs no
 * app restart.
 */
object ApiHost {
    // Default points at the dev server via the Android emulator loopback (10.0.2.2 = host machine).
    @Volatile
    var baseUrl: String = BuildConfig.DEFAULT_BASE_URL

    fun normalized(): String = baseUrl.trim().let { if (it.endsWith("/")) it else "$it/" }
}

/** Rewrites each outgoing request's scheme/host/port/prefix to [ApiHost.baseUrl]. */
class HostSelectionInterceptor : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        val target = ApiHost.normalized().toHttpUrlOrNull() ?: return chain.proceed(request)
        // Combine the configured base path with the request's path segments.
        val newUrl = request.url.newBuilder()
            .scheme(target.scheme)
            .host(target.host)
            .port(target.port)
            .build()
        // Prepend the base path segments (e.g. /api) that the placeholder base lacks.
        val basePathSegments = target.pathSegments.filter { it.isNotEmpty() }
        val finalUrl = if (basePathSegments.isEmpty()) newUrl else {
            val b = newUrl.newBuilder()
            // rebuild path = basePath + originalPath
            val originalSegments = request.url.pathSegments.filter { it.isNotEmpty() }
            // clear then re-add
            for (i in newUrl.pathSegments.indices.reversed()) b.removePathSegment(i)
            (basePathSegments + originalSegments).forEach { b.addPathSegment(it) }
            b.build()
        }
        return chain.proceed(request.newBuilder().url(finalUrl).build())
    }
}
