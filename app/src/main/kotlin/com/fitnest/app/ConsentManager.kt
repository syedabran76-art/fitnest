package com.fitnest.app

import android.app.Activity
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.google.android.ump.ConsentInformation
import com.google.android.ump.ConsentRequestParameters
import com.google.android.ump.UserMessagingPlatform

object ConsentManager {

    var canRequestAds by mutableStateOf(false)
        private set

    var privacyOptionsRequired by mutableStateOf(false)
        private set

    fun gatherConsent(activity: Activity, onComplete: () -> Unit) {
        val info = UserMessagingPlatform.getConsentInformation(activity)
        val params = ConsentRequestParameters.Builder().build()

        info.requestConsentInfoUpdate(
            activity,
            params,
            {
                privacyOptionsRequired =
                    info.privacyOptionsRequirementStatus ==
                    ConsentInformation.PrivacyOptionsRequirementStatus.REQUIRED

                UserMessagingPlatform.loadAndShowConsentFormIfRequired(activity) {
                    canRequestAds = info.canRequestAds()
                    onComplete()
                }
            },
            {
                canRequestAds = info.canRequestAds()
                onComplete()
            }
        )
    }

    fun showPrivacyOptions(
        activity: Activity,
        onComplete: () -> Unit = {}
    ) {
        UserMessagingPlatform.showPrivacyOptionsForm(activity) {
            val info = UserMessagingPlatform.getConsentInformation(activity)
            canRequestAds = info.canRequestAds()
            onComplete()
        }
    }
}
