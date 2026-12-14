
package com.callmind.ai

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            MaterialTheme {
                var message by remember {
                    mutableStateOf("مساعدك الذكي جاهز")
                }

                val permissionLauncher =
                    rememberLauncherForActivityResult(
                        ActivityResultContracts.RequestMultiplePermissions()
                    ) {
                        message = "تم تحديث الصلاحيات"
                    }

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        "CallMind AI",
                        style = MaterialTheme.typography.headlineLarge
                    )

                    Spacer(Modifier.height(12.dp))
                    Text("مساعدك الذكي للمكالمات")
                    Spacer(Modifier.height(25.dp))
                    Text(message)
                    Spacer(Modifier.height(25.dp))

                    Button(onClick = {
                        permissionLauncher.launch(
                            arrayOf(
                                Manifest.permission.READ_PHONE_STATE,
                                Manifest.permission.READ_CONTACTS,
                                Manifest.permission.READ_CALENDAR
                            )
                        )
                    }) {
                        Text("منح الصلاحيات")
                    }

                    Spacer(Modifier.height(12.dp))

                    Button(onClick = {
                        if (!Settings.canDrawOverlays(this@MainActivity)) {
                            startActivity(
                                Intent(
                                    Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                                    Uri.parse("package:$packageName")
                                )
                            )
                        } else {
                            startService(
                                Intent(
                                    this@MainActivity,
                                    OverlayService::class.java
                                )
                            )
                            message = "المساعد العائم يعمل"
                        }
                    }) {
                        Text("تشغيل المساعد العائم")
                    }
                }
            }
        }
    }
}
