package com.hyperflow.operator.data.network

import okhttp3.Interceptor
import okhttp3.Response

/**
 * Adds `Authorization: Bearer <token>` to every request, matching
 * api-server/src/middlewares/auth.ts's expected header. `tokenProvider` is a
 * lambda rather than a fixed string so the same OkHttpClient instance always
 * picks up the latest token even if it changes between requests (e.g. user
 * edits it in Settings without forcing a full app restart) — see
 * ApiClientProvider, which still rebuilds the client on baseUrl change since
 * Retrofit's base URL is immutable per-instance, but does NOT need to rebuild
 * just for a token change.
 */
class AuthInterceptor(private val tokenProvider: () -> String) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val token = tokenProvider()
        val original = chain.request()
        if (token.isBlank()) {
            return chain.proceed(original)
        }
        val authed = original.newBuilder()
            .header("Authorization", "Bearer $token")
            .build()
        return chain.proceed(authed)
    }
}
