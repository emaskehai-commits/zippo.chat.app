package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.security.AuthSecurityManager
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class AuthSecurityManagerTest {
    private lateinit var context: Context
    private lateinit var securityManager: AuthSecurityManager

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        securityManager = AuthSecurityManager(context)
    }

    @Test
    fun `name and email validation enforce proper format`() {
        assertNull(securityManager.validateName("Alex Rivera"))
        assertNotNull(securityManager.validateName("A"))
        assertNotNull(securityManager.validateName("12345"))

        assertNull(securityManager.validateEmail("alex@zippo.social"))
        assertNotNull(securityManager.validateEmail("not-an-email"))
        assertNotNull(securityManager.validateEmail(""))
    }

    @Test
    fun `password assessment enforces strong 10 char mixed complexity`() {
        val weak = securityManager.assessPassword("abc123")
        assertFalse(weak.isAcceptable)

        val strong = securityManager.assessPassword("Zippo!2026#Safe")
        assertTrue(strong.isAcceptable)
        assertEquals(5, strong.score)
        assertEquals("Fortress", strong.label)
    }

    @Test
    fun `pbkdf2 verifier stores salted hash and verifies without plaintext`() {
        val email = "creator@zippo.social"
        val secret = "Zippo!2026#Safe"

        securityManager.savePassphraseVerifier(email, secret.toCharArray())
        assertTrue(securityManager.hasStoredPassphrase(email))
        assertTrue(securityManager.verifyPassphrase(email, secret.toCharArray()))
        assertFalse(securityManager.verifyPassphrase(email, "WrongPass!123".toCharArray()))
    }

    @Test
    fun `security challenge and firestore config are present`() {
        val challenge = securityManager.generateSecurityChallenge()
        assertTrue(challenge.prompt.isNotBlank())
        assertTrue(challenge.expectedAnswer.toIntOrNull() != null)
        assertTrue(challenge.sessionToken.startsWith("ZPP-"))

        val dbId = context.getString(R.string.firestore_database_id)
        assertTrue(dbId.isNotBlank())
    }

    @Test
    fun `age validation enforces strict 14 plus threshold and valid calendar dates`() {
        val referenceToday = java.util.Calendar.getInstance().apply {
            set(2026, java.util.Calendar.NOVEMBER, 30, 12, 0, 0)
            set(java.util.Calendar.MILLISECOND, 0)
        }

        // Exact 14th birthday -> allowed
        val exact14 = securityManager.validateBirthDate(2012, 11, 30, referenceToday)
        assertTrue(exact14.isValidDate)
        assertTrue(exact14.isEligible14Plus)
        assertEquals(14, exact14.ageYears)

        // Turns 14 tomorrow (Dec 1, 2012) -> still 13 -> rejected
        val still13 = securityManager.validateBirthDate(2012, 12, 1, referenceToday)
        assertTrue(still13.isValidDate)
        assertFalse(still13.isEligible14Plus)
        assertEquals(13, still13.ageYears)
        assertNotNull(still13.errorMessage)

        // Invalid calendar date (Feb 30) -> rejected
        val invalidDate = securityManager.validateBirthDate(2005, 2, 30, referenceToday)
        assertFalse(invalidDate.isValidDate)
        assertFalse(invalidDate.isEligible14Plus)
    }
}
