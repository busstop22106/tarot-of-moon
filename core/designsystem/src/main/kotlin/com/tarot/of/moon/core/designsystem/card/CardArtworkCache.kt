package com.tarot.of.moon.core.designsystem.card

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.LruCache
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object CardArtworkCache {
    private val cache = object : LruCache<String, ImageBitmap>(48) {}

    fun get(cacheKey: String): ImageBitmap? = cache.get(cacheKey)

    fun decodeSync(context: Context, assetPath: String, sampleSize: Int = 1): ImageBitmap? {
        val cacheKey = "$assetPath#$sampleSize"
        cache.get(cacheKey)?.let { return it }
        return runCatching {
            val opts = BitmapFactory.Options().apply {
                inSampleSize = sampleSize
                inPreferredConfig = Bitmap.Config.ARGB_8888
            }
            context.assets.open(assetPath).use { stream ->
                BitmapFactory.decodeStream(stream, null, opts)?.asImageBitmap()
            }
        }.getOrNull()?.also { bmp ->
            cache.put(cacheKey, bmp)
        }
    }

    suspend fun load(context: Context, assetPath: String, sampleSize: Int = 1): ImageBitmap? {
        val cacheKey = "$assetPath#$sampleSize"
        cache.get(cacheKey)?.let { return it }
        return withContext(Dispatchers.IO) {
            decodeSync(context, assetPath, sampleSize)
        }
    }
}

@Composable
fun rememberCardArtwork(assetPath: String, sampleSize: Int = 1): State<ImageBitmap?> {
    val context = LocalContext.current.applicationContext
    val cacheKey = "$assetPath#$sampleSize"
    val preloaded = remember(cacheKey) {
        if (assetPath.startsWith("cards/card_back")) {
            CardArtworkCache.decodeSync(context, assetPath, sampleSize)
        } else {
            CardArtworkCache.get(cacheKey)
        }
    }
    return produceState(initialValue = preloaded, key1 = cacheKey) {
        value = preloaded ?: CardArtworkCache.load(context, assetPath, sampleSize)
    }
}
