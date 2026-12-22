package com.novavpn.data

import android.content.Context
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.novavpn.R
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Verifies that google-services.json is wired into the built app.
 * Runs on a device/emulator; no network calls are made.
 */
@RunWith(AndroidJUnit4::class)
class FirebaseConfigurationTest {

    private val context: Context = InstrumentationRegistry.getInstrumentation().targetContext

    @Test
    fun firebaseAppAndServicesInitialize() {
        assertNotNull(FirebaseApp.initializeApp(context))
        assertNotNull(FirebaseAuth.getInstance())
        assertNotNull(FirebaseFirestore.getInstance())
    }

    @Test
    fun googleSignInWebClientIsAvailable() {
        val webClientId = context.getString(R.string.default_web_client_id)
        assertTrue(webClientId.endsWith(".apps.googleusercontent.com"))
    }
}
