package com.willwalsh.blindscan.ui

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import com.willwalsh.blindscan.camera.CameraHolder

/** The camera picture. Hidden from the screen reader: everything it shows is spoken instead. */
@Composable
fun CameraPreview(holder: CameraHolder, modifier: Modifier = Modifier) {
    Box(modifier.background(Color.Black).clearAndSetSemantics { }) {
        AndroidView(
            factory = {
                (holder.previewView.parent as? android.view.ViewGroup)?.removeView(holder.previewView)
                holder.previewView
            },
            modifier = Modifier.fillMaxSize(),
        )
    }
}

/** Shows [content] once camera permission is granted; otherwise explains and asks. */
@Composable
fun CameraPermissionGate(content: @Composable () -> Unit) {
    val context = LocalContext.current
    fun has() = ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
    var granted by remember { mutableStateOf(has()) }
    // After "Don't allow" twice, Android stops asking: then the button opens BlindScan's app settings.
    var blocked by remember { mutableStateOf(false) }
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { ok ->
        granted = ok
        val activity = context as? android.app.Activity
        if (!ok && activity != null && !activity.shouldShowRequestPermissionRationale(Manifest.permission.CAMERA)) blocked = true
    }
    // Coming back from the app settings with the camera allowed.
    val owner = androidx.lifecycle.compose.LocalLifecycleOwner.current
    androidx.compose.runtime.DisposableEffect(owner) {
        val obs = androidx.lifecycle.LifecycleEventObserver { _, e ->
            if (e == androidx.lifecycle.Lifecycle.Event.ON_RESUME && !granted && has()) granted = true
        }
        owner.lifecycle.addObserver(obs)
        onDispose { owner.lifecycle.removeObserver(obs) }
    }
    if (granted) {
        content()
    } else {
        Column(Modifier.padding(16.dp)) {
            Text(
                "BlindScan needs the camera to read print. Pictures are read on your phone and never leave it, " +
                    "except a page you choose to ask BlindScan's online AI about.",
                fontSize = 20.sp,
                modifier = Modifier.padding(bottom = 16.dp),
            )
            if (blocked) {
                Text(
                    "The camera is turned off for BlindScan. Open app settings, choose Permissions, then Camera, and choose Allow.",
                    fontSize = 20.sp,
                    modifier = Modifier.padding(bottom = 16.dp),
                )
                BigButton("Open app settings", onClick = {
                    runCatching {
                        context.startActivity(
                            android.content.Intent(android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                                android.net.Uri.parse("package:${context.packageName}"))
                                .addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)
                        )
                    }
                })
            } else {
                BigButton("Allow camera", onClick = { launcher.launch(Manifest.permission.CAMERA) })
            }
        }
    }
}
