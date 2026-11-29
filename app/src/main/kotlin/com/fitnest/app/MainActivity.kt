package com.fitnest.app

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import com.google.android.gms.ads.MobileAds

class MainActivity : ComponentActivity() {

    private val notifPermission =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val store = Store(applicationContext)

        setContent {
            FitNestApp(store) {
                if (Build.VERSION.SDK_INT >= 33) {
                    notifPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
                }
            }
        }

        ConsentManager.gatherConsent(this) {
            if (ConsentManager.canRequestAds) {
                MobileAds.initialize(this) {
                    AdManager.load(applicationContext)
                }
            }
        }
    }
}
