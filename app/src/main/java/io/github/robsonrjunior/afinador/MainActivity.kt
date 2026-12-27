package io.github.robsonrjunior.afinador

import android.Manifest
import android.annotation.SuppressLint
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import io.github.robsonrjunior.afinador.audio.listenToFrequencies
import io.github.robsonrjunior.afinador.tuning.Tuner
import io.github.robsonrjunior.afinador.tuning.Tuning
import io.github.robsonrjunior.afinador.ui.TunerScreen
import io.github.robsonrjunior.afinador.ui.theme.AfinadorTheme
import kotlinx.coroutines.CancellationException

class MainActivity : ComponentActivity() {
    private var hasPermission by mutableStateOf(false)
    private var permanentlyDenied by mutableStateOf(false)
    private var started by mutableStateOf(false)

    private val permissionRequest = registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        hasPermission = granted
        permanentlyDenied = !granted && !shouldShowRequestPermissionRationale(Manifest.permission.RECORD_AUDIO)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val barStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        enableEdgeToEdge(statusBarStyle = barStyle, navigationBarStyle = barStyle)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        setContent {
            AfinadorTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    val modifier = Modifier.padding(innerPadding)
                    if (hasPermission) {
                        LiveTuner(listening = started, modifier = modifier)
                    } else {
                        Notice(
                            title = "O afinador precisa ouvir o violão",
                            message = if (permanentlyDenied) {
                                "Libere o microfone nas configurações do app, em Permissões."
                            } else {
                                "O som é analisado só no seu celular. Nada é gravado nem enviado."
                            },
                            buttonText = if (permanentlyDenied) "Abrir configurações" else "Permitir microfone",
                            onClick = { if (permanentlyDenied) openSettings() else requestMicrophone() },
                            modifier = modifier,
                        )
                    }
                }
            }
        }
    }

    override fun onStart() {
        super.onStart()
        hasPermission = ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO) ==
            PackageManager.PERMISSION_GRANTED
        started = true
    }

    override fun onStop() {
        started = false
        super.onStop()
    }

    private fun requestMicrophone() = permissionRequest.launch(Manifest.permission.RECORD_AUDIO)

    private fun openSettings() {
        startActivity(
            Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts("package", packageName, null)),
        )
    }
}

@SuppressLint("MissingPermission")
@Composable
private fun LiveTuner(listening: Boolean, modifier: Modifier = Modifier) {
    val context = LocalContext.current.applicationContext
    var tuning by rememberSaveable { mutableStateOf(Tuning.STANDARD) }
    var lockedString by rememberSaveable { mutableStateOf<Int?>(null) }
    val tuner = remember { Tuner(tuning, lockedString) }
    var reading by remember { mutableStateOf(tuner.reading) }
    var failed by remember { mutableStateOf(false) }
    var attempt by remember { mutableIntStateOf(0) }

    LaunchedEffect(listening, attempt) {
        if (!listening) return@LaunchedEffect
        failed = false
        try {
            listenToFrequencies(context).collect { reading = tuner.process(it) }
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            failed = true
        }
    }

    if (failed) {
        Notice(
            title = "Não consegui usar o microfone",
            message = "Feche outros apps que estejam gravando e tente de novo.",
            buttonText = "Tentar de novo",
            onClick = { attempt++ },
            modifier = modifier,
        )
    } else {
        TunerScreen(
            reading = reading,
            tuning = tuning,
            lockedString = lockedString,
            onTuningChange = {
                tuning = it
                tuner.changeTuning(it)
                reading = tuner.reading
            },
            onLockString = {
                lockedString = it
                tuner.lockString(it)
                reading = tuner.reading
            },
            modifier = modifier,
        )
    }
}

@Composable
private fun Notice(
    title: String,
    message: String,
    buttonText: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(title, fontSize = 28.sp, lineHeight = 32.sp, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center)
        Text(message, fontSize = 17.sp, textAlign = TextAlign.Center)
        Button(onClick = onClick) { Text(buttonText, fontSize = 17.sp) }
    }
}
