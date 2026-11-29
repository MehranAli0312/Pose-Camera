package com.example.ads.internal

import android.os.SystemClock
import java.util.Collections
import java.util.IdentityHashMap
import java.util.concurrent.ConcurrentHashMap
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.async

internal class AdPool<T : Any>(
    private val scope: CoroutineScope,
    private val log: AdsLog,
    private val now: () -> Long = SystemClock::elapsedRealtime,
    private val destroyAd: (T) -> Unit,
) {

    private val available = HashMap<String, ArrayDeque<PooledAd<T>>>()

    private val inFlight = ConcurrentHashMap<String, Deferred<Unit>>()

    private val owners: MutableMap<T, PooledAd<T>> = Collections.synchronizedMap(IdentityHashMap())

    suspend fun acquire(key: String, load: suspend () -> T?): T? {
        take(key)?.let { return it }
        inFlight[key]?.let { running ->
            log.d("Ad pool $key: joining in-flight load")
            running.await()
            take(key)?.let { return it }
        }
        startOrJoin(key, load).await()
        return take(key)
    }

    fun prefetch(key: String, load: suspend () -> T?) {
        if (hasAvailable(key) || inFlight.containsKey(key)) return
        startOrJoin(key, load)
    }

    fun loadedAt(ad: T): Long? = owners[ad]?.loadedAt

    fun markImpressed(ad: T) {
        owners[ad]?.impressed = true
    }

    fun recycle(ad: T) {
        val pooled = owners[ad]
        if (pooled == null || pooled.impressed || !pooled.isFresh(now())) {
            destroy(ad)
            return
        }
        val kept = synchronized(available) {
            val queue = available.getOrPut(pooled.key) { ArrayDeque() }
            if (queue.size >= MAX_UNIMPRESSED_PER_KEY) {
                false
            } else {
                queue.addLast(pooled)
                true
            }
        }
        if (kept) log.d("Ad pool ${pooled.key}: unimpressed ad kept for reuse") else destroy(ad)
    }

    fun clear() {
        val pooled = synchronized(available) {
            available.values.flatten().also { available.clear() }
        }
        pooled.forEach { destroy(it.ad) }
        inFlight.values.forEach { it.cancel() }
        inFlight.clear()
    }

    private fun startOrJoin(key: String, load: suspend () -> T?): Deferred<Unit> {
        inFlight[key]?.let { return it }
        val loading = scope.async(start = CoroutineStart.LAZY) {
            val ad = runCatching { load() }.getOrNull() ?: return@async
            val pooled = PooledAd(key, ad, now())
            owners[ad] = pooled
            synchronized(available) { available.getOrPut(key) { ArrayDeque() }.addLast(pooled) }
        }
        val existing = inFlight.putIfAbsent(key, loading)
        if (existing != null) {
            loading.cancel()
            return existing
        }
        loading.invokeOnCompletion { inFlight.remove(key, loading) }
        loading.start()
        return loading
    }

    private fun hasAvailable(key: String): Boolean = synchronized(available) {
        available[key]?.any { it.isFresh(now()) } == true
    }

    private fun take(key: String): T? {
        while (true) {
            val pooled = synchronized(available) { available[key]?.removeFirstOrNull() } ?: return null
            if (pooled.isFresh(now())) {
                log.d("Ad pool $key: reusing unimpressed ad")
                return pooled.ad
            }
            destroy(pooled.ad)
        }
    }

    private fun destroy(ad: T) {
        owners.remove(ad)
        runCatching { destroyAd(ad) }
    }

    private class PooledAd<T>(val key: String, val ad: T, val loadedAt: Long) {
        @Volatile
        var impressed = false

        fun isFresh(now: Long): Boolean = now - loadedAt < POOLED_AD_TTL_MS
    }

    private companion object {
        const val MAX_UNIMPRESSED_PER_KEY = 2
        const val POOLED_AD_TTL_MS = 55L * 60L * 1000L
    }
}
