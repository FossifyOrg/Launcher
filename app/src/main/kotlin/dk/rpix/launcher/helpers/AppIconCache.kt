package dk.rpix.launcher.helpers

import android.app.ActivityManager
import android.content.ComponentCallbacks2
import android.content.Context
import android.content.pm.LauncherApps
import android.content.res.Configuration
import android.graphics.Bitmap
import android.os.Handler
import android.os.Looper
import android.os.Process
import android.util.LruCache
import androidx.core.graphics.drawable.toBitmap
import java.util.concurrent.Executors

/**
 * App icons, loaded at the size they are drawn and kept in a cache bounded by bytes.
 *
 * Before, every app kept a bitmap at the icon's full size (often 108dp) for as long as the
 * process lived, and the home screen loaded its icons again on every refresh.
 */
object AppIconCache {
    private var cache: LruCache<String, Bitmap>? = null
    private val executor = Executors.newFixedThreadPool(2)
    private val mainHandler = Handler(Looper.getMainLooper())

    private fun cache(context: Context): LruCache<String, Bitmap> {
        cache?.let { return it }
        synchronized(this) {
            cache?.let { return it }
            val appContext = context.applicationContext
            val memoryClass = appContext.getSystemService(ActivityManager::class.java).memoryClass
            // an eighth of the app's heap, like other launchers use for icons
            val maxBytes = memoryClass * 1024 * 1024 / 8
            val newCache = object : LruCache<String, Bitmap>(maxBytes) {
                override fun sizeOf(key: String, value: Bitmap) = value.allocationByteCount
            }

            appContext.registerComponentCallbacks(object : ComponentCallbacks2 {
                override fun onTrimMemory(level: Int) {
                    @Suppress("DEPRECATION")
                    when {
                        level >= ComponentCallbacks2.TRIM_MEMORY_MODERATE -> newCache.evictAll()
                        level >= ComponentCallbacks2.TRIM_MEMORY_BACKGROUND ->
                            newCache.trimToSize(newCache.maxSize() / 2)
                    }
                }

                // the icon shape, theme or density can change with the configuration
                override fun onConfigurationChanged(newConfig: Configuration) = newCache.evictAll()

                @Deprecated("Deprecated in Java")
                override fun onLowMemory() = newCache.evictAll()
            })

            cache = newCache
            return newCache
        }
    }

    private fun key(packageName: String, activityName: String, sizePx: Int) =
        "$packageName/$activityName@$sizePx"

    fun getCached(context: Context, packageName: String, activityName: String, sizePx: Int): Bitmap? =
        cache(context).get(key(packageName, activityName, sizePx))

    /** Loads the icon on the calling thread, which must not be the main thread. */
    fun load(context: Context, packageName: String, activityName: String, sizePx: Int): Bitmap? {
        val key = key(packageName, activityName, sizePx)
        cache(context).get(key)?.let { return it }

        val bitmap = try {
            val launcherApps = context.getSystemService(LauncherApps::class.java)
            val activities = launcherApps.getActivityList(packageName, Process.myUserHandle())
            val info = activities.firstOrNull { it.componentName.className == activityName }
                ?: activities.firstOrNull()
                ?: return null
            info.getBadgedIcon(0).toBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
        } catch (_: Exception) {
            return null
        }

        cache(context).put(key, bitmap)
        return bitmap
    }

    /** Loads the icon in the background and passes it to [callback] on the main thread. */
    fun loadAsync(
        context: Context,
        packageName: String,
        activityName: String,
        sizePx: Int,
        callback: (Bitmap?) -> Unit
    ) {
        val appContext = context.applicationContext
        executor.execute {
            val bitmap = load(appContext, packageName, activityName, sizePx)
            mainHandler.post { callback(bitmap) }
        }
    }

    /** Forgets the icons of a package, e.g. after it was updated with a new icon. */
    fun evict(packageName: String) {
        val cache = cache ?: return
        val prefix = "$packageName/"
        cache.snapshot().keys.filter { it.startsWith(prefix) }.forEach { cache.remove(it) }
    }
}
