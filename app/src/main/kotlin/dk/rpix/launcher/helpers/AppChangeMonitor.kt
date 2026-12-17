package dk.rpix.launcher.helpers

import android.content.Context
import android.content.pm.LauncherApps
import android.os.Handler
import android.os.Looper
import android.os.Process
import android.os.UserHandle

/**
 * Listens to app installs, updates and uninstalls for the whole process, so that the launcher
 * no longer has to rebuild its app list every time it returns to the home screen.
 *
 * Events arrive on the main thread. They go to [listener] when the home screen is alive; when it
 * is not, [fullRefreshNeeded] is set, and the next resume rebuilds the list once.
 */
object AppChangeMonitor {
    interface Listener {
        /** The launcher activities of these packages were added, changed or became unavailable, e.g. by an install, update or unmounted SD card. */
        fun onPackagesChanged(packageNames: Set<String>)

        /** These packages were uninstalled. */
        fun onPackageRemoved(packageName: String)
    }

    /**
     * True when the app list may be out of date and must be rebuilt in full: at process start,
     * after an event that arrived without a listener, and after icons are unhidden.
     */
    @Volatile
    var fullRefreshNeeded = true

    var listener: Listener? = null

    private var registered = false

    private val callback = object : LauncherApps.Callback() {
        override fun onPackageAdded(packageName: String, user: UserHandle) {
            changed(user, setOf(packageName))
        }

        override fun onPackageChanged(packageName: String, user: UserHandle) {
            changed(user, setOf(packageName))
        }

        override fun onPackageRemoved(packageName: String, user: UserHandle) {
            if (!isCurrentUser(user)) return
            AppIconCache.evict(packageName)
            listener?.onPackageRemoved(packageName) ?: run { fullRefreshNeeded = true }
        }

        override fun onPackagesAvailable(
            packageNames: Array<out String>,
            user: UserHandle,
            replacing: Boolean
        ) {
            changed(user, packageNames.toSet())
        }

        override fun onPackagesUnavailable(
            packageNames: Array<out String>,
            user: UserHandle,
            replacing: Boolean
        ) {
            // Apps on an unmounted SD card are only temporarily gone: they leave the app drawer,
            // but their home screen items are kept and shown as unavailable
            changed(user, packageNames.toSet())
        }
    }

    fun register(context: Context) {
        if (registered) return
        val launcherApps = context.applicationContext.getSystemService(LauncherApps::class.java)
        launcherApps.registerCallback(callback, Handler(Looper.getMainLooper()))
        registered = true
    }

    private fun changed(user: UserHandle, packageNames: Set<String>) {
        if (!isCurrentUser(user)) return
        // an update can bring a new icon
        packageNames.forEach { AppIconCache.evict(it) }
        listener?.onPackagesChanged(packageNames) ?: run { fullRefreshNeeded = true }
    }

    // Work profiles are not supported yet, see step 5.1 of the plan
    private fun isCurrentUser(user: UserHandle) = user == Process.myUserHandle()
}
