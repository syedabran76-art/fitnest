package com.fitnest.app

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback

fun Context.findActivity(): Activity? {
    var c: Context = this
    while (c is ContextWrapper) {
        if (c is Activity) return c
        c = c.baseContext
    }
    return null
}

/**
 * Interstitial ads. One is shown after a finished workout, at most once every 3 minutes.
 * Ad unit ids live in res/values/ads.xml.
 */
object AdManager {
    /** A full-screen ad appears after this many completed exercises. Set to 2 while testing. */
    const val EXERCISES_PER_AD = 5

    /** Minimum time between two full-screen ads. */
    const val END_GAP_MS = 3 * 60 * 1000L
    const val MID_GAP_MS = 60 * 1000L

    private var interstitial: InterstitialAd? = null
    private var loading = false
    private var lastShown = 0L

    fun load(context: Context) {
        if (interstitial != null || loading) return
        loading = true
        val app = context.applicationContext
        InterstitialAd.load(
            app,
            app.getString(R.string.admob_interstitial_id),
            AdRequest.Builder().build(),
            object : InterstitialAdLoadCallback() {
                override fun onAdLoaded(ad: InterstitialAd) {
                    interstitial = ad
                    loading = false
                }

                override fun onAdFailedToLoad(error: LoadAdError) {
                    interstitial = null
                    loading = false
                }
            }
        )
    }

    /** Shows an ad if one is ready and enough time has passed. [onDone] always runs afterwards. */
    fun showIfReady(
        activity: Activity,
        minGapMs: Long = END_GAP_MS,
        onDone: () -> Unit = {}
    ) {
        val ad = interstitial
        val now = System.currentTimeMillis()
        if (ad == null || now - lastShown < minGapMs) {
            load(activity)
            onDone()
            return
        }
        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdDismissedFullScreenContent() {
                interstitial = null
                load(activity)
                onDone()
            }

            override fun onAdFailedToShowFullScreenContent(error: AdError) {
                interstitial = null
                load(activity)
                onDone()
            }
        }
        lastShown = now
        ad.show(activity)
    }
}

/** A standard 320x50 banner, shown above the bottom navigation. */
@Composable
fun BannerAd(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val adView = remember {
        AdView(context).apply {
            setAdSize(AdSize.BANNER)
            adUnitId = context.getString(R.string.admob_banner_id)
            loadAd(AdRequest.Builder().build())
        }
    }
    DisposableEffect(adView) {
        onDispose { adView.destroy() }
    }
    AndroidView(
        modifier = modifier.fillMaxWidth().height(50.dp),
        factory = { adView }
    )
}

/** A larger 300x250 ad placed inside scrolling content, clearly labelled and spaced from buttons. */
@Composable
fun InlineAd() {
    val context = LocalContext.current
    val adView = remember {
        AdView(context).apply {
            setAdSize(AdSize.MEDIUM_RECTANGLE)
            adUnitId = context.getString(R.string.admob_banner_id)
            loadAd(AdRequest.Builder().build())
        }
    }
    DisposableEffect(adView) {
        onDispose { adView.destroy() }
    }
    Column(
        Modifier.fillMaxWidth().padding(vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            "Advertisement",
            fontSize = 11.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        AndroidView(
            modifier = Modifier.size(width = 300.dp, height = 250.dp),
            factory = { adView }
        )
    }
}
