package com.dpadwarrior.betterkeynav.shizuku

import android.content.ComponentName
import android.content.Context
import android.content.ServiceConnection
import android.content.pm.PackageManager
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.os.RemoteException
import android.util.Log
import java.util.concurrent.Executors
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import rikka.shizuku.Shizuku

/**
 * [CONNECTING]: Shizuku is running and has granted permission, but the key service process
 * isn't connected (yet). [READY]: keys can actually be injected.
 */
enum class ShizukuState { UNAVAILABLE, NEEDS_PERMISSION, CONNECTING, READY }

/**
 * Shizuku reuses a running user service whose tag and version match, and only replaces it (calling
 * destroy() on the old one) when the version differs. Deriving the version from the install time
 * means every install or update - including same-versionCode debug reinstalls - gets a service
 * process running the new code instead of the previous APK's.
 */
private fun serviceVersion(context: Context): Int {
    val installedAt = context.packageManager.getPackageInfo(context.packageName, 0).lastUpdateTime
    return (installedAt xor (installedAt ushr 32)).toInt()
}

/**
 * Emulates real dpad key presses via Shizuku instead of accessibility-tree focus search, so
 * remapped keys work even in apps/screens that don't expose a proper accessibility focus tree
 * (custom-drawn UIs, games, etc). The actual `input keyevent` call happens in [DpadKeyService],
 * a separate process Shizuku starts with shell/root privileges - our own app process never
 * holds android.permission.INJECT_EVENTS.
 */
class ShizukuKeyInjector(private val context: Context) {

    private val requestCode = 5721

    private val _state = MutableStateFlow(ShizukuState.UNAVAILABLE)

    /**
     * [ShizukuState.READY] only once the key service process is actually connected - not merely
     * when Shizuku has granted permission. Starting that process takes ~0.5s, and if it never
     * starts (e.g. Shizuku 13.6.0 on Android 16) the state stays [ShizukuState.CONNECTING] so the
     * settings screen can say so, instead of keys silently vanishing into a service that isn't
     * there.
     */
    val state: StateFlow<ShizukuState> = _state

    // Written on the main thread, read from the injection thread.
    @Volatile
    private var service: IDpadKeyService? = null
    private var bindRequested = false

    private val mainHandler = Handler(Looper.getMainLooper())
    private val rebindRunnable = Runnable { refreshState() }

    // The injected event is dispatched with WAIT_FOR_FINISH semantics (Instrumentation.
    // sendKeyDownUpSync), so the binder call blocks until the target window has handled it.
    // The caller is BetterKeyNavAccessibilityService.onKeyEvent, which runs on the process main
    // thread - and when the focused window belongs to this same app (e.g. our own settings
    // screen), that target window IS the main thread. Calling synchronously there deadlocks:
    // the main thread waits for an event it can only handle after it stops waiting -> ANR.
    // Running the call on a dedicated single thread keeps ordering while freeing the main
    // thread to receive the injected event.
    private val injectionExecutor = Executors.newSingleThreadExecutor { runnable ->
        Thread(runnable, "dpad-key-injection").apply { isDaemon = true }
    }

    private val userServiceArgs = Shizuku.UserServiceArgs(
        ComponentName(context.packageName, DpadKeyService::class.java.name)
    )
        .daemon(false)
        .tag("dpad_key_service")
        .processNameSuffix("dpad_key_service")
        .debuggable(false)
        .version(serviceVersion(context))

    private val serviceConnection = object : ServiceConnection {
        override fun onServiceConnected(name: ComponentName?, binder: IBinder?) {
            onMain {
                service = if (binder != null && binder.pingBinder()) {
                    IDpadKeyService.Stub.asInterface(binder)
                } else {
                    null
                }
                Log.d("BetterKeyNav", "Shizuku key service connected: ${service != null}")
                refreshState()
            }
        }

        override fun onServiceDisconnected(name: ComponentName?) {
            onMain { onServiceLost() }
        }
    }

    private val binderReceivedListener = Shizuku.OnBinderReceivedListener { onMain { refreshState() } }
    private val binderDeadListener = Shizuku.OnBinderDeadListener {
        onMain {
            service = null
            bindRequested = false
            refreshState()
        }
    }
    private val permissionResultListener = Shizuku.OnRequestPermissionResultListener { code, _ ->
        if (code == requestCode) onMain { refreshState() }
    }

    init {
        Shizuku.addBinderReceivedListenerSticky(binderReceivedListener)
        Shizuku.addBinderDeadListener(binderDeadListener)
        Shizuku.addRequestPermissionResultListener(permissionResultListener)
        onMain { refreshState() }
    }

    fun requestPermission() {
        if (!Shizuku.pingBinder()) return
        Shizuku.requestPermission(requestCode)
    }

    /**
     * Queues [keyCode] for injection. Returns false, without queueing anything, when the key
     * service isn't connected - callers decide what an undeliverable key means.
     */
    fun sendKeyEvent(keyCode: Int): Boolean {
        val currentService = service ?: return false
        injectionExecutor.execute {
            try {
                currentService.sendKeyEvent(keyCode)
            } catch (e: RemoteException) {
                Log.w("BetterKeyNav", "Failed to send key event via Shizuku", e)
                onMain { if (service === currentService) onServiceLost() }
            }
        }
        return true
    }

    // The service process died or was replaced. Rebind after a pause rather than immediately,
    // so a service that crashes on start can't spin up processes in a tight loop.
    private fun onServiceLost() {
        service = null
        bindRequested = false
        refreshState(bind = false)
        mainHandler.removeCallbacks(rebindRunnable)
        mainHandler.postDelayed(rebindRunnable, REBIND_DELAY_MS)
    }

    private fun refreshState(bind: Boolean = true) {
        if (!Shizuku.pingBinder()) {
            _state.value = ShizukuState.UNAVAILABLE
            unbindService()
            return
        }
        if (Shizuku.checkSelfPermission() != PackageManager.PERMISSION_GRANTED) {
            _state.value = ShizukuState.NEEDS_PERMISSION
            unbindService()
            return
        }
        if (service != null) {
            _state.value = ShizukuState.READY
            return
        }
        _state.value = ShizukuState.CONNECTING
        if (bind && !bindRequested) {
            bindRequested = true
            Shizuku.bindUserService(userServiceArgs, serviceConnection)
        }
    }

    private fun unbindService() {
        if (!bindRequested && service == null) return
        Shizuku.unbindUserService(userServiceArgs, serviceConnection, true)
        service = null
        bindRequested = false
    }

    private fun onMain(block: () -> Unit) {
        if (Looper.myLooper() == Looper.getMainLooper()) block() else mainHandler.post(block)
    }

    private companion object {
        const val REBIND_DELAY_MS = 2_000L
    }
}
