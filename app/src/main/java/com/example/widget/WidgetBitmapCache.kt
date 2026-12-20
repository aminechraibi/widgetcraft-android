package com.example.widget

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.PorterDuff
import android.graphics.PorterDuffXfermode
import android.graphics.RectF
import android.net.Uri
import android.util.LruCache
import androidx.core.graphics.createBitmap
import com.example.R
import com.example.domain.model.WidgetSizePreset
import kotlin.math.max

/**
 * Memory-safe, downsampled bitmap cache for Glance RemoteViews.
 * Respects RemoteViews bitmap memory limits using RGB_565/ARGB_8888 budgeting and rounded corner baking.
 */
object WidgetBitmapCache {
    private const val MAX_CACHE_BYTES = 4 * 1024 * 1024 // 4 MB lightweight ceiling

    private val memoryCache = object : LruCache<String, Bitmap>(MAX_CACHE_BYTES) {
        override fun sizeOf(key: String, value: Bitmap): Int = value.byteCount
    }

    fun bundledDrawableRes(key: String?): Int? = when (key) {
        "coastal" -> R.drawable.img_widget_photo_sample_1797754727740
        "warm" -> R.drawable.img_widget_photo_warm_1797754745172
        "studio" -> R.drawable.img_studio_hero_1797754729080
        else -> null
    }

    fun decodeWidgetBackground(
        context: Context,
        bundledKey: String?,
        customUriString: String?,
        sizePreset: WidgetSizePreset,
        cornerRadiusDp: Int
    ): Bitmap? {
        val cacheKey = "${bundledKey.orEmpty()}|${customUriString.orEmpty()}|${sizePreset.name}|$cornerRadiusDp"
        memoryCache.get(cacheKey)?.let { if (!it.isRecycled) return it }

        val targetW = sizePreset.maxBitmapWidthPx.coerceAtMost(640)
        val targetH = sizePreset.maxBitmapHeightPx.coerceAtMost(640)

        val decoded = when {
            !customUriString.isNullOrBlank() -> decodeFromUri(context, Uri.parse(customUriString), targetW, targetH)
            else -> bundledDrawableRes(bundledKey)?.let { decodeFromResource(context, it, targetW, targetH) }
        } ?: return null

        val density = context.resources.displayMetrics.density
        val radiusPx = (cornerRadiusDp * density * (targetW.toFloat() / (sizePreset.previewWidthDp * density).coerceAtLeast(1f)))
            .coerceAtLeast(0f)

        val finalBitmap = if (radiusPx > 1f) {
            applyRoundedMaskAndCenterCrop(decoded, targetW, targetH, radiusPx).also {
                if (it !== decoded) decoded.recycle()
            }
        } else {
            decoded
        }

        memoryCache.put(cacheKey, finalBitmap)
        return finalBitmap
    }

    private fun decodeFromResource(context: Context, resId: Int, reqW: Int, reqH: Int): Bitmap? {
        return try {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeResource(context.resources, resId, bounds)
            val opts = BitmapFactory.Options().apply {
                inSampleSize = calculateInSampleSize(bounds, reqW, reqH)
                inPreferredConfig = Bitmap.Config.RGB_565
            }
            BitmapFactory.decodeResource(context.resources, resId, opts)
        } catch (_: OutOfMemoryError) {
            null
        } catch (_: Exception) {
            null
        }
    }

    private fun decodeFromUri(context: Context, uri: Uri, reqW: Int, reqH: Int): Bitmap? {
        return try {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            context.contentResolver.openInputStream(uri)?.use {
                BitmapFactory.decodeStream(it, null, bounds)
            }
            val opts = BitmapFactory.Options().apply {
                inSampleSize = calculateInSampleSize(bounds, reqW, reqH)
                inPreferredConfig = Bitmap.Config.RGB_565
            }
            context.contentResolver.openInputStream(uri)?.use {
                BitmapFactory.decodeStream(it, null, opts)
            }
        } catch (_: Exception) {
            null
        }
    }

    private fun applyRoundedMaskAndCenterCrop(
        src: Bitmap,
        targetW: Int,
        targetH: Int,
        radiusPx: Float
    ): Bitmap {
        val out = createBitmap(targetW, targetH, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(out)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        val rect = RectF(0f, 0f, targetW.toFloat(), targetH.toFloat())
        canvas.drawRoundRect(rect, radiusPx, radiusPx, paint)
        paint.xfermode = PorterDuffXfermode(PorterDuff.Mode.SRC_IN)

        val srcRatio = src.width.toFloat() / src.height.toFloat().coerceAtLeast(1f)
        val dstRatio = targetW.toFloat() / targetH.toFloat().coerceAtLeast(1f)
        val drawRect = if (srcRatio > dstRatio) {
            val scaledW = targetH * srcRatio
            val dx = (targetW - scaledW) / 2f
            RectF(dx, 0f, dx + scaledW, targetH.toFloat())
        } else {
            val scaledH = targetW / srcRatio
            val dy = (targetH - scaledH) / 2f
            RectF(0f, dy, targetW.toFloat(), dy + scaledH)
        }
        canvas.drawBitmap(src, null, drawRect, paint)
        return out
    }

    private fun calculateInSampleSize(options: BitmapFactory.Options, reqWidth: Int, reqHeight: Int): Int {
        val height = options.outHeight
        val width = options.outWidth
        var inSampleSize = 1
        if (height > reqHeight || width > reqWidth) {
            val halfHeight = max(1, height / 2)
            val halfWidth = max(1, width / 2)
            while ((halfHeight / inSampleSize) >= reqHeight && (halfWidth / inSampleSize) >= reqWidth) {
                inSampleSize *= 2
            }
        }
        return inSampleSize
    }

    fun clear() {
        memoryCache.evictAll()
    }
}
