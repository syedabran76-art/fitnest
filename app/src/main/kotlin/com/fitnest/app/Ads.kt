package com.fitnest.app

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.util.Log
import androidx.compose.foundation.layout.BoxWithConstraints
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
import com.google.android.gms.ads.AdListener
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback

private const val AD_TAG = "FitNestAds"

fun Context.findActivity(): Activity? {
    var context: Context = this
    while (context is ContextWrapper) {
        if (context is Activity) return context
        context = context.baseContext
    }
    return null
}

object AdManager {
    const val EXERCISES_PER_AD = 5
    const val END_GAP_MS = 3 * 60 * 1000L
    const val MID_GAP_MS = 60 * 1000L

    private var interstitial: InterstitialAd? = null
    private var loading = false
    private var lastShown = 0L

    fun load(context: Context) {
        if (!ConsentManager.canRequestAds) return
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
                    Log.d(AD_TAG, "Interstitial loaded")
                }

                override fun onAdFailedToLoad(error: LoadAdError) {
                    interstitial = null
                    loading = false
                    Log.e(
                        AD_TAG,
                        "Interstitial failed: ${error.code} - ${error.message}"
                    )
                }
            }
        )
    }

    fun showIfReady(
        activity: Activity,
        minGapMs: Long = END_GAP_MS,
        onDone: () -> Unit = {}
    ) {
        if (!ConsentManager.canRequestAds) {
            onDone()
            return
        }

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
                Log.e(AD_TAG, "Interstitial display failed: ${error.message}")
                interstitial = null
                load(activity)
                onDone()
            }
        }

        lastShown = now
        ad.show(activity)
    }
}

@Composable
fun BannerAd(modifier: Modifier = Modifier) {
    if (!ConsentManager.canRequestAds) return

    val context = LocalContext.current

    BoxWithConstraints(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center
    ) {
        val adWidth = maxWidth.value.toInt()

        if (adWidth <= 0) return@BoxWithConstraints

        val adSize = remember(context, adWidth) {
            AdSize.getCurrentOrientationAnchoredAdaptiveBannerAdSize(
                context,
                adWidth
            )
        }

        val adView = remember(context, adSize) {
            AdView(context).apply {
                setAdSize(adSize)
                adUnitId = context.getString(R.string.admob_banner_id)

                adListener = object : AdListener() {
                    override fun onAdLoaded() {
                        Log.d(AD_TAG, "Banner loaded: ${adSize.width}x${adSize.height}")
                    }

                    override fun onAdFailedToLoad(error: LoadAdError) {
                        Log.e(
                            AD_TAG,
                            "Banner failed: code=${error.code}, " +
                                "domain=${error.domain}, message=${error.message}"
                        )
                    }
                }

                loadAd(AdRequest.Builder().build())
            }
        }

        DisposableEffect(adView) {
            onDispose {
                adView.destroy()
            }
        }

        AndroidView(
            modifier = Modifier
                .fillMaxWidth()
                .height(adSize.height.dp),
            factory = { adView }
        )
    }
}

@Composable
fun InlineAd() {
    if (!ConsentManager.canRequestAds) return

    val context = LocalContext.current

    val adView = remember(context) {
        AdView(context).apply {
            setAdSize(AdSize.MEDIUM_RECTANGLE)
            adUnitId = context.getString(R.string.admob_banner_id)

            adListener = object : AdListener() {
                override fun onAdLoaded() {
                    Log.d(AD_TAG, "Inline ad loaded")
                }

                override fun onAdFailedToLoad(error: LoadAdError) {
                    Log.e(
                        AD_TAG,
                        "Inline ad failed: code=${error.code}, " +
                            "message=${error.message}"
                    )
                }
            }

            loadAd(AdRequest.Builder().build())
        }
    }

    DisposableEffect(adView) {
        onDispose {
            adView.destroy()
        }
    }

    Column(
        Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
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
