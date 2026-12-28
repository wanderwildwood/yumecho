package com.wanderwildwood.yumecho

import android.Manifest
import android.annotation.SuppressLint
import android.app.Activity
import android.content.Intent
import android.provider.Settings
import androidx.compose.runtime.DisposableEffect
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.view.KeyEvent
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mudita.mmd.ThemeMMD
import com.wanderwildwood.yumecho.dreams.Dreams
import com.wanderwildwood.yumecho.dreams.exportText
import com.wanderwildwood.yumecho.hearing.Speech
import com.wanderwildwood.yumecho.hearing.Transcriber
import com.wanderwildwood.yumecho.night.ArmService
import com.wanderwildwood.yumecho.notes.InNotes
import com.wanderwildwood.yumecho.cloud.DreamSync
import com.wanderwildwood.yumecho.cloud.HomeAccount
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalCursorBlinkEnabled
import com.wanderwildwood.yumecho.night.Night
import com.wanderwildwood.yumecho.ui.AboutDialog
import com.wanderwildwood.yumecho.ui.DreamScreen
import com.wanderwildwood.yumecho.ui.FilesCreateDocument
import com.wanderwildwood.yumecho.ui.LogScreen
import com.wanderwildwood.yumecho.ui.SettingsScreen
import com.wanderwildwood.yumecho.ui.houseTypography
import com.wanderwildwood.yumecho.ui.monochrome
import com.wanderwildwood.yumecho.ui.DarkSelection
import com.wanderwildwood.yumecho.ui.nightHeadingInFile
import com.wanderwildwood.yumecho.ui.timeAndLengthInFile
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import java.time.LocalDate
import com.wanderwildwood.yumecho.ui.ArmedScope

/** File writes that must finish even if the screen they were started from is gone. */
private val writes = CoroutineScope(SupervisorJob() + Dispatchers.IO)

/** Whether [KeepRunning] watches already: once for the life of the app, however often its window is made. */
private var keeping = false

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // The volume buttons set the sound this app plays, also while nothing is playing.
        volumeControlStream = android.media.AudioManager.STREAM_MUSIC
        Dreams.init(this)
        InNotes.init(this)
        DreamSync.init(this)
        Speech.init(this)
        if (!keeping) {
            keeping = true
            // While armed, the night's own service stands already.
            KeepRunning.whileBusy(this, MainScope(), combine(Transcriber.hearing, Night.state) { hearing, night -> hearing != null && night == Night.State.RESTING })
        }
        setContent {
            // A steady cursor: nothing on an e-ink screen should blink.
            CompositionLocalProvider(LocalCursorBlinkEnabled provides false) {
                ThemeMMD(colorScheme = monochrome, typography = houseTypography) { DarkSelection {
                    ArmedScope { DreamLog() }
                } }
            }
        }
    }

    /**
     * While armed and on screen, a volume key is the press, however the phone's keys are set:
     * on a Kompakt they move the ringer, which the system's own route to the app never sees.
     * Taken here, the key moves no volume and shows no slider.
     */
    // A false positive: this overrides android.app.Activity.dispatchKeyEvent, a public API; androidx.core only re-declares it.
    @SuppressLint("RestrictedApi")
    override fun dispatchKeyEvent(event: KeyEvent): Boolean {
        if (event.keyCode == KeyEvent.KEYCODE_VOLUME_UP || event.keyCode == KeyEvent.KEYCODE_VOLUME_DOWN) {
            if (Night.state.value != Night.State.RESTING) {
                if (event.action == KeyEvent.ACTION_DOWN && event.repeatCount == 0) ArmService.press(this)
                return true
            }
        }
        return super.dispatchKeyEvent(event)
    }

    /** Stops listening for Home's change notices; set while the app is on screen. */
    private var stopHome: (() -> Unit)? = null

    override fun onStart() {
        super.onStart()
        // Home says when its Nextcloud account changes (signed in, new password, signed out).
        stopHome = HomeAccount.observe(this) { DreamSync.homeChanged() }
    }

    override fun onStop() {
        stopHome?.invoke()
        stopHome = null
        super.onStop()
    }

    override fun onResume() {
        super.onResume()
        // Anything left unheard, because the phone was switched off or the app was stopped
        // partway, is picked up whenever the app is opened.
        Dreams.refresh()
        // Also asks Home again, when its Nextcloud account is the one in use.
        DreamSync.syncNow()
        Transcriber.catchUp(this)
    }
}

@Composable
private fun DreamLog() {
    val context = LocalContext.current
    val night by Night.state.collectAsStateWithLifecycle()
    val dreams by Dreams.list.collectAsStateWithLifecycle()
    val hearing by Transcriber.hearing.collectAsStateWithLifecycle()
    var open by remember { mutableStateOf<String?>(null) }
    var aboutOpen by remember { mutableStateOf(false) }
    var settingsOpen by remember { mutableStateOf(false) }
    var micAllowed by remember {
        mutableStateOf(context.checkSelfPermission(Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED)
    }

    // Null until the file has been saved once, then whether it was written.
    var exported by remember { mutableStateOf<Boolean?>(null) }
    val export = rememberLauncherForActivityResult(FilesCreateDocument("text/markdown")) { uri: Uri? ->
        if (uri != null) {
            val text = exportText(
                dreams = Dreams.list.value,
                title = context.getString(R.string.app_name),
                nightHeading = { nightHeadingInFile(context, it) },
                dreamHeading = { timeAndLengthInFile(context, it) },
                notHeard = context.getString(R.string.dream_waiting),
            )
            // On a scope that outlives the screen: a write cut off halfway leaves a file that
            // looks whole and is missing its last nights.
            writes.launch {
                val ok = runCatching {
                    context.contentResolver.openOutputStream(uri, "wt")!!.bufferedWriter().use { it.write(text) }
                }.isSuccess
                // A failed write must not leave a cut-off file behind, so "nothing was saved" is true.
                if (!ok) runCatching { android.provider.DocumentsContract.deleteDocument(context.contentResolver, uri) }
                exported = ok
            }
        }
    }

    // Once the phone stops asking (two refusals), a press of the button does nothing at all, so the
    // button becomes the way to the app's settings instead.
    var micRefused by remember { mutableStateOf(false) }
    val ask = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        micAllowed = granted
        micRefused = !granted && !(context as Activity).shouldShowRequestPermissionRationale(Manifest.permission.RECORD_AUDIO)
        if (granted) ArmService.arm(context)
    }

    // Granted in Settings while the app was away: the screen takes it up on return.
    val lifecycle = androidx.lifecycle.compose.LocalLifecycleOwner.current.lifecycle
    DisposableEffect(lifecycle) {
        val watcher = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                val now = context.checkSelfPermission(Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
                micAllowed = now
                if (now) micRefused = false
            }
        }
        lifecycle.addObserver(watcher)
        onDispose { lifecycle.removeObserver(watcher) }
    }

    val dream = dreams.firstOrNull { it.stamp == open }
    if (settingsOpen) {
        BackHandler { settingsOpen = false }
        SettingsScreen(onBack = { settingsOpen = false }, onAbout = { aboutOpen = true })
    } else if (dream != null) {
        BackHandler { open = null }
        DreamScreen(
            dream = dream,
            hearing = hearing,
            onClose = { open = null },
            onDelete = {
                Dreams.delete(dream)
                open = null
            },
        )
    } else {
        LogScreen(
            night = night,
            dreams = dreams,
            hearing = hearing,
            micAllowed = micAllowed,
            micRefused = micRefused,
            onArm = {
                if (micAllowed) {
                    ArmService.arm(context)
                } else if (micRefused) {
                    context.startActivity(
                        Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:" + context.packageName)),
                    )
                } else {
                    ask.launch(Manifest.permission.RECORD_AUDIO)
                }
            },
            onDisarm = { ArmService.disarm(context) },
            onOpen = { open = it.stamp },
            onSettings = { settingsOpen = true },
            exported = exported,
            // A phone with nothing that can save a file says so, rather than the app stopping.
            onExport = {
                if (runCatching { export.launch("dreams-${LocalDate.now()}.md") }.isFailure) exported = false
            },
        )
    }

    if (aboutOpen) AboutDialog(onDismiss = { aboutOpen = false })
}
