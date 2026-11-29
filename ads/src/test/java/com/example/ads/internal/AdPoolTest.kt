package com.example.ads.internal

import com.example.ads.AdsConfig
import java.util.concurrent.atomic.AtomicInteger
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.async
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotSame
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test

class AdPoolTest {

    private class FakeAd(val id: Int)

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val log = AdsLog(AdsConfig(isDebugBuild = false))
    private val loads = AtomicInteger(0)
    private val destroyed = mutableListOf<FakeAd>()
    private var clock = 0L

    private val pool = AdPool<FakeAd>(scope, log, now = { clock }) { ad ->
        synchronized(destroyed) { destroyed += ad }
    }

    private fun loadNew(): FakeAd = FakeAd(loads.incrementAndGet())

    @Test
    fun `an unseen recycled ad is reused without another load`() = runBlocking {
        val first = pool.acquire(KEY) { loadNew() }!!
        pool.recycle(first)

        val second = pool.acquire(KEY) { loadNew() }

        assertSame(first, second)
        assertEquals(1, loads.get())
        assertTrue(destroyed.isEmpty())
    }

    @Test
    fun `an impressed ad is destroyed instead of pooled`() = runBlocking {
        val ad = pool.acquire(KEY) { loadNew() }!!
        pool.markImpressed(ad)
        pool.recycle(ad)

        val next = pool.acquire(KEY) { loadNew() }

        assertNotSame(ad, next)
        assertEquals(listOf(ad), destroyed)
        assertEquals(2, loads.get())
    }

    @Test
    fun `an expired ad is destroyed and replaced by a new load`() = runBlocking {
        val ad = pool.acquire(KEY) { loadNew() }!!
        pool.recycle(ad)
        clock += AD_LIFETIME_MS

        val next = pool.acquire(KEY) { loadNew() }

        assertNotSame(ad, next)
        assertEquals(listOf(ad), destroyed)
    }

    @Test
    fun `an acquisition joins a running prefetch instead of loading again`() = runBlocking {
        val release = CompletableDeferred<Unit>()
        pool.prefetch(KEY) { release.await(); loadNew() }

        val acquired = async { pool.acquire(KEY) { loadNew() } }
        release.complete(Unit)

        assertEquals(1, withTimeout(TIMEOUT_MS) { acquired.await() }?.id)
        assertEquals(1, loads.get())
    }

    @Test
    fun `two waiters never receive the same ad`() = runBlocking {
        val release = CompletableDeferred<Unit>()
        val first = async(Dispatchers.Default) { pool.acquire(KEY) { release.await(); loadNew() } }
        val second = async(Dispatchers.Default) { pool.acquire(KEY) { release.await(); loadNew() } }
        release.complete(Unit)

        val ads = withTimeout(TIMEOUT_MS) { listOf(first.await(), second.await()) }

        assertNotSame(ads[0], ads[1])
    }

    @Test
    fun `at most two unseen ads are kept per key`() = runBlocking {
        val ads = List(3) { index -> FakeAd(100 + index) }
        ads.forEach { ad -> pool.acquire(KEY) { ad } }

        ads.forEach(pool::recycle)

        assertEquals(listOf(ads.last()), destroyed)
    }

    @Test
    fun `a cancelled caller leaves the late result reusable`() = runBlocking {
        val started = CompletableDeferred<Unit>()
        val release = CompletableDeferred<Unit>()
        val caller = launch(Dispatchers.Default) {
            pool.acquire(KEY) { started.complete(Unit); release.await(); loadNew() }
        }
        withTimeout(TIMEOUT_MS) { started.await() }
        caller.cancelAndJoin()
        release.complete(Unit)

        val reused = withTimeout(TIMEOUT_MS) { pool.acquire(KEY) { null } }

        assertEquals(1, reused?.id)
        assertEquals(1, loads.get())
    }

    @Test
    fun `different compatibility keys never share an ad`() = runBlocking {
        val banner = pool.acquire(KEY) { loadNew() }!!
        pool.recycle(banner)

        val other = pool.acquire(OTHER_KEY) { loadNew() }

        assertNotSame(banner, other)
        assertEquals(2, loads.get())
    }

    @Test
    fun `load time is preserved for a reused ad`() = runBlocking {
        clock = LOADED_AT_MS
        val ad = pool.acquire(KEY) { loadNew() }!!
        pool.recycle(ad)
        clock += REUSED_LATER_MS

        val reused = pool.acquire(KEY) { loadNew() }!!

        assertEquals(LOADED_AT_MS, pool.loadedAt(reused))
    }

    private companion object {
        const val KEY = "unit:ADAPTIVE:360x50"
        const val OTHER_KEY = "unit:MEDIUM_RECTANGLE:300x250"
        const val AD_LIFETIME_MS = 55L * 60L * 1000L
        const val LOADED_AT_MS = 1_000L
        const val REUSED_LATER_MS = 60_000L
        const val TIMEOUT_MS = 5_000L
    }
}
