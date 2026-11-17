package com.example.practika.core.network

import okhttp3.HttpUrl

/** Educational media is fetched over HTTP(S); app assets are never a content source. */
fun resolveMediaUrl(baseUrl: HttpUrl, value: String?, allowHttp: Boolean): String? {
    if (value.isNullOrBlank()) return null
    if (value.startsWith("demo-assets/") || value.startsWith("file:") || value.startsWith("asset:") || value.startsWith("content:")) return null
    return baseUrl.resolve(value)?.takeIf { it.scheme == "https" || (allowHttp && it.scheme == "http") }?.toString()
}
