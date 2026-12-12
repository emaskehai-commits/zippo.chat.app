package com.example.ui.viewmodel

import android.app.Activity
import android.app.Application
import android.content.Context
import android.util.Log
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import androidx.credentials.exceptions.NoCredentialException
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.R
import com.example.data.billing.BillingUiState
import com.example.data.billing.VerificationPlanOption
import com.example.data.billing.ZippoBillingManager
import com.example.data.remote.SupportTicketDoc
import com.example.data.remote.UserAccountDoc
import com.example.data.remote.ZippoCloudRepository
import com.example.data.security.AgeValidationResult
import com.example.data.security.AuthSecurityManager
import com.example.data.security.PasswordStrengthAssessment
import com.example.data.security.SecurityChallenge
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.util.Calendar
import java.util.TimeZone

enum class AuthAccountMode(val wireValue: String, val label: String) {
    NEW_USER("new_user", "New User"),
    EXISTING_USER("returning_user", "Already Have an Account")
}

enum class AuthStep(val stepNumber: Int, val shortLabel: String) {
    ACCOUNT_MODE(1, "Account"),
    NAME(2, "Name & 14+"),
    EMAIL(3, "Email"),
    PASSWORD(4, "Password"),
    SECURITY_CHECK(5, "Check"),
    GOOGLE_CONFIRM(6, "Google")
}

enum class InfoSection {
    SUPPORT,
    HELP_CENTER,
    TERMS,
    PRIVACY
}

data class AuthUiState(
    val currentUser: FirebaseUser? = FirebaseAuth.getInstance().currentUser,
    val accountDoc: UserAccountDoc? = null,
    val isAccountDocLoaded: Boolean = false,
    val supportTickets: List<SupportTicketDoc> = emptyList(),
    val accountMode: AuthAccountMode = AuthAccountMode.NEW_USER,
    val currentStep: AuthStep = AuthStep.ACCOUNT_MODE,
    val fullName: String = "",
    val birthMonth: String = "",
    val birthDay: String = "",
    val birthYear: String = "",
    val ageValidation: AgeValidationResult? = null,
    val needsPostLoginAgeGate: Boolean = false,
    val email: String = "",
    val password: String = "",
    val confirmPassword: String = "",
    val passwordStrength: PasswordStrengthAssessment = PasswordStrengthAssessment(
        hasMinLength = false,
        hasUppercase = false,
        hasLowercase = false,
        hasDigit = false,
        hasSpecialChar = false
    ),
    val securityChallenge: SecurityChallenge? = null,
    val challengeAnswer: String = "",
    val challengePassed: Boolean = false,
    val termsAccepted: Boolean = false,
    val stepError: String? = null,
    val googleError: String? = null,
    val isGoogleLoading: Boolean = false,
    val isSubmittingTicket: Boolean = false,
    val ticketStatusMessage: String? = null,
    val activeInfoSection: InfoSection? = null
)

class AuthViewModel(application: Application) : AndroidViewModel(application) {
    private val securityManager = AuthSecurityManager(application)
    private val cloudRepository = ZippoCloudRepository(application)
    private val firebaseAuth: FirebaseAuth = FirebaseAuth.getInstance()

    private val billingManager = ZippoBillingManager(application) { active, planId ->
        val uid = firebaseAuth.currentUser?.uid ?: return@ZippoBillingManager
        viewModelScope.launch {
            cloudRepository.updateVerificationSubscription(uid, active, planId)
        }
    }
    val billingState: StateFlow<BillingUiState> = billingManager.state

    private val _uiState = MutableStateFlow(
        AuthUiState(
            currentUser = firebaseAuth.currentUser,
            securityChallenge = securityManager.generateSecurityChallenge()
        )
    )
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    private var userDocJob: Job? = null
    private var ticketsJob: Job? = null
    private var autoSignInAttempted = false

    private val authStateListener = FirebaseAuth.AuthStateListener { auth ->
        val user = auth.currentUser
        _uiState.update { it.copy(currentUser = user) }
        bindUserStreams(user)
    }

    init {
        firebaseAuth.addAuthStateListener(authStateListener)
        bindUserStreams(firebaseAuth.currentUser)
        billingManager.startConnection()
    }

    override fun onCleared() {
        firebaseAuth.removeAuthStateListener(authStateListener)
        userDocJob?.cancel()
        ticketsJob?.cancel()
        billingManager.release()
        super.onCleared()
    }

    private fun bindUserStreams(user: FirebaseUser?) {
        userDocJob?.cancel()
        ticketsJob?.cancel()
        if (user == null) {
            _uiState.update {
                it.copy(
                    accountDoc = null,
                    isAccountDocLoaded = false,
                    needsPostLoginAgeGate = false,
                    supportTickets = emptyList()
                )
            }
            return
        }
        userDocJob = viewModelScope.launch {
            cloudRepository.observeUserAccount(user.uid).collectLatest { doc ->
                val isAgeConfirmed = (doc?.ageVerified == true) ||
                    securityManager.isUserAgeConfirmedLocally(user.uid)
                _uiState.update {
                    it.copy(
                        accountDoc = doc,
                        isAccountDocLoaded = true,
                        needsPostLoginAgeGate = !isAgeConfirmed
                    )
                }
            }
        }
        ticketsJob = viewModelScope.launch {
            cloudRepository.observeSupportTickets(user.uid).collectLatest { tickets ->
                _uiState.update { it.copy(supportTickets = tickets) }
            }
        }
    }

    fun selectAccountMode(mode: AuthAccountMode) {
        _uiState.update {
            it.copy(
                accountMode = mode,
                stepError = null,
                googleError = null,
                confirmPassword = ""
            )
        }
    }

    fun beginSelectedModeFlow() {
        _uiState.update {
            it.copy(
                currentStep = AuthStep.NAME,
                stepError = null,
                googleError = null
            )
        }
    }

    fun updateFullName(name: String) {
        _uiState.update { it.copy(fullName = name, stepError = null) }
    }

    fun updateBirthMonth(month: String) {
        val digits = month.filter { it.isDigit() }.take(2)
        updateBirthFields(digits, _uiState.value.birthDay, _uiState.value.birthYear)
    }

    fun updateBirthDay(day: String) {
        val digits = day.filter { it.isDigit() }.take(2)
        updateBirthFields(_uiState.value.birthMonth, digits, _uiState.value.birthYear)
    }

    fun updateBirthYear(year: String) {
        val digits = year.filter { it.isDigit() }.take(4)
        updateBirthFields(_uiState.value.birthMonth, _uiState.value.birthDay, digits)
    }

    fun setBirthDateFromPicker(utcMillis: Long) {
        val cal = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
            timeInMillis = utcMillis
        }
        val month = (cal.get(Calendar.MONTH) + 1).toString()
        val day = cal.get(Calendar.DAY_OF_MONTH).toString()
        val year = cal.get(Calendar.YEAR).toString()
        updateBirthFields(month, day, year)
    }

    private fun updateBirthFields(month: String, day: String, year: String) {
        val m = month.toIntOrNull()
        val d = day.toIntOrNull()
        val y = year.toIntOrNull()
        val assessment = if (m != null && d != null && year.length == 4 && y != null) {
            securityManager.validateBirthDate(y, m, d)
        } else {
            null
        }
        _uiState.update {
            it.copy(
                birthMonth = month,
                birthDay = day,
                birthYear = year,
                ageValidation = assessment,
                stepError = null
            )
        }
    }

    fun confirmPostLoginAgeGate() {
        val state = _uiState.value
        val user = firebaseAuth.currentUser ?: return
        val result = securityManager.validateBirthDate(
            year = state.birthYear.toIntOrNull(),
            monthOneBased = state.birthMonth.toIntOrNull(),
            dayOfMonth = state.birthDay.toIntOrNull()
        )
        if (!result.isEligible14Plus) {
            _uiState.update {
                it.copy(
                    ageValidation = result,
                    stepError = result.errorMessage
                )
            }
            return
        }
        val validYear = state.birthYear.toIntOrNull() ?: 2000
        securityManager.saveUserAgeConfirmedLocally(user.uid, validYear)
        _uiState.update {
            it.copy(
                ageValidation = result,
                needsPostLoginAgeGate = false,
                stepError = null
            )
        }
        viewModelScope.launch {
            cloudRepository.updateAgeVerification(user.uid, validYear)
        }
    }

    fun updateEmail(email: String) {
        _uiState.update { it.copy(email = email, stepError = null) }
    }

    fun updatePassword(password: String) {
        _uiState.update {
            it.copy(
                password = password,
                passwordStrength = securityManager.assessPassword(password),
                stepError = null
            )
        }
    }

    fun updateConfirmPassword(confirm: String) {
        _uiState.update { it.copy(confirmPassword = confirm, stepError = null) }
    }

    fun updateChallengeAnswer(answer: String) {
        _uiState.update { it.copy(challengeAnswer = answer, stepError = null) }
    }

    fun refreshSecurityChallenge() {
        _uiState.update {
            it.copy(
                securityChallenge = securityManager.generateSecurityChallenge(),
                challengeAnswer = "",
                challengePassed = false,
                stepError = null
            )
        }
    }

    fun setTermsAccepted(accepted: Boolean) {
        _uiState.update { it.copy(termsAccepted = accepted, stepError = null) }
    }

    fun openInfoSection(section: InfoSection?) {
        _uiState.update { it.copy(activeInfoSection = section, ticketStatusMessage = null) }
    }

    fun clearTicketStatus() {
        _uiState.update { it.copy(ticketStatusMessage = null) }
    }

    fun goBackStep() {
        _uiState.update { state ->
            val previous = when (state.currentStep) {
                AuthStep.ACCOUNT_MODE -> AuthStep.ACCOUNT_MODE
                AuthStep.NAME -> AuthStep.ACCOUNT_MODE
                AuthStep.EMAIL -> AuthStep.NAME
                AuthStep.PASSWORD -> AuthStep.EMAIL
                AuthStep.SECURITY_CHECK -> AuthStep.PASSWORD
                AuthStep.GOOGLE_CONFIRM -> AuthStep.SECURITY_CHECK
            }
            state.copy(
                currentStep = previous,
                stepError = null,
                googleError = null
            )
        }
    }

    fun advanceCurrentStep() {
        val state = _uiState.value
        when (state.currentStep) {
            AuthStep.ACCOUNT_MODE -> {
                _uiState.update { it.copy(currentStep = AuthStep.NAME, stepError = null) }
            }

            AuthStep.NAME -> {
                val nameError = securityManager.validateName(state.fullName)
                if (nameError != null) {
                    _uiState.update { it.copy(stepError = nameError) }
                    return
                }
                val ageCheck = securityManager.validateBirthDate(
                    year = state.birthYear.toIntOrNull(),
                    monthOneBased = state.birthMonth.toIntOrNull(),
                    dayOfMonth = state.birthDay.toIntOrNull()
                )
                if (!ageCheck.isEligible14Plus) {
                    _uiState.update {
                        it.copy(
                            ageValidation = ageCheck,
                            stepError = ageCheck.errorMessage
                        )
                    }
                    return
                }
                _uiState.update {
                    it.copy(
                        ageValidation = ageCheck,
                        currentStep = AuthStep.EMAIL,
                        stepError = null
                    )
                }
            }

            AuthStep.EMAIL -> {
                val error = securityManager.validateEmail(state.email)
                if (error != null) {
                    _uiState.update { it.copy(stepError = error) }
                } else {
                    _uiState.update {
                        it.copy(
                            currentStep = AuthStep.PASSWORD,
                            stepError = null
                        )
                    }
                }
            }

            AuthStep.PASSWORD -> {
                val strength = securityManager.assessPassword(state.password)
                if (!strength.isAcceptable) {
                    _uiState.update {
                        it.copy(
                            stepError = "Use at least 10 characters with uppercase, lowercase, number, and symbol."
                        )
                    }
                    return
                }
                if (state.accountMode == AuthAccountMode.NEW_USER) {
                    if (state.password != state.confirmPassword) {
                        _uiState.update { it.copy(stepError = "Passwords do not match.") }
                        return
                    }
                } else if (securityManager.hasStoredPassphrase(state.email)) {
                    val matches = securityManager.verifyPassphrase(
                        state.email,
                        state.password.toCharArray()
                    )
                    if (!matches) {
                        _uiState.update {
                            it.copy(stepError = "Security password does not match your saved vault for this email.")
                        }
                        return
                    }
                }

                _uiState.update {
                    it.copy(
                        currentStep = AuthStep.SECURITY_CHECK,
                        securityChallenge = it.securityChallenge ?: securityManager.generateSecurityChallenge(),
                        stepError = null
                    )
                }
            }

            AuthStep.SECURITY_CHECK -> {
                val challenge = state.securityChallenge ?: securityManager.generateSecurityChallenge()
                if (state.challengeAnswer.trim() != challenge.expectedAnswer) {
                    _uiState.update {
                        it.copy(
                            securityChallenge = securityManager.generateSecurityChallenge(),
                            challengeAnswer = "",
                            challengePassed = false,
                            stepError = "Security verification answer was incorrect. A fresh challenge has been issued."
                        )
                    }
                    return
                }
                if (!state.termsAccepted) {
                    _uiState.update {
                        it.copy(
                            challengePassed = true,
                            stepError = "Please review and accept the Terms of Service & Privacy Policy to continue."
                        )
                    }
                    return
                }

                _uiState.update {
                    it.copy(
                        challengePassed = true,
                        currentStep = AuthStep.GOOGLE_CONFIRM,
                        stepError = null,
                        googleError = null
                    )
                }
            }

            AuthStep.GOOGLE_CONFIRM -> Unit
        }
    }

    fun attemptAutoSignIn(activityContext: Context) {
        if (autoSignInAttempted || firebaseAuth.currentUser != null) return
        autoSignInAttempted = true

        viewModelScope.launch {
            try {
                val credentialManager = CredentialManager.create(activityContext)
                val googleIdOption = GetGoogleIdOption.Builder()
                    .setFilterByAuthorizedAccounts(true)
                    .setServerClientId(activityContext.getString(R.string.default_web_client_id))
                    .setAutoSelectEnabled(true)
                    .setNonce(securityManager.generateNonce())
                    .build()

                val request = GetCredentialRequest.Builder()
                    .addCredentialOption(googleIdOption)
                    .build()

                val result = credentialManager.getCredential(activityContext, request)
                val credential = result.credential
                if (credential is CustomCredential &&
                    credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
                ) {
                    val googleCred = GoogleIdTokenCredential.createFrom(credential.data)
                    val firebaseCred = GoogleAuthProvider.getCredential(googleCred.idToken, null)
                    val authResult = firebaseAuth.signInWithCredential(firebaseCred).await()
                    authResult.user?.let { user ->
                        val savedBirthYear = securityManager.getSavedBirthYearLocally(user.uid)
                        if (savedBirthYear != null) {
                            cloudRepository.upsertUserAccountAfterGoogleConfirm(
                                uid = user.uid,
                                displayName = user.displayName ?: "Zippo Creator",
                                email = user.email.orEmpty(),
                                accountMode = AuthAccountMode.EXISTING_USER.wireValue,
                                birthYear = savedBirthYear,
                                verifiedBadgeActive = billingState.value.hasActiveSubscription,
                                verificationPlan = billingState.value.activePlanId
                            )
                        }
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: NoCredentialException) {
                Log.d("Auth", "No pre-authorized Google account for silent auto sign-in.")
            } catch (e: GetCredentialCancellationException) {
                Log.w("Auth", "Silent Google sign-in cancelled", e)
            } catch (e: Exception) {
                Log.w("Auth", "Silent auto sign-in skipped", e)
            }
        }
    }

    fun confirmWithGoogle(activityContext: Context) {
        val state = _uiState.value
        if (state.isGoogleLoading) return
        val ageCheck = securityManager.validateBirthDate(
            year = state.birthYear.toIntOrNull(),
            monthOneBased = state.birthMonth.toIntOrNull(),
            dayOfMonth = state.birthDay.toIntOrNull()
        )
        if (!ageCheck.isEligible14Plus) {
            _uiState.update {
                it.copy(
                    currentStep = AuthStep.NAME,
                    stepError = ageCheck.errorMessage
                )
            }
            return
        }
        if (!state.challengePassed || !state.termsAccepted) {
            _uiState.update {
                it.copy(
                    currentStep = AuthStep.SECURITY_CHECK,
                    stepError = "Complete the Security Check and accept Terms & Privacy before Google confirmation."
                )
            }
            return
        }

        _uiState.update { it.copy(isGoogleLoading = true, googleError = null) }

        viewModelScope.launch {
            try {
                val credentialManager = CredentialManager.create(activityContext)
                val signInWithGoogleOption = GetSignInWithGoogleOption.Builder(
                    activityContext.getString(R.string.default_web_client_id)
                )
                    .setNonce(securityManager.generateNonce())
                    .build()

                val request = GetCredentialRequest.Builder()
                    .addCredentialOption(signInWithGoogleOption)
                    .build()

                val result = credentialManager.getCredential(activityContext, request)
                val credential = result.credential

                if (credential is CustomCredential &&
                    credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
                ) {
                    val googleCred = GoogleIdTokenCredential.createFrom(credential.data)
                    val firebaseCred = GoogleAuthProvider.getCredential(googleCred.idToken, null)
                    val authResult = firebaseAuth.signInWithCredential(firebaseCred).await()
                    val firebaseUser = authResult.user
                        ?: throw IllegalStateException("Google authentication succeeded without a user record.")

                    val verifiedEmail = firebaseUser.email?.trim()?.takeIf { it.isNotEmpty() }
                        ?: state.email.trim()
                    val verifiedName = state.fullName.trim().ifBlank {
                        firebaseUser.displayName ?: "Zippo Creator"
                    }
                    val verifiedBirthYear = state.birthYear.toIntOrNull() ?: 2000

                    securityManager.saveUserAgeConfirmedLocally(firebaseUser.uid, verifiedBirthYear)

                    if (state.password.isNotEmpty()) {
                        securityManager.savePassphraseVerifier(
                            email = verifiedEmail,
                            password = state.password.toCharArray()
                        )
                        if (state.email.isNotBlank() && !state.email.equals(verifiedEmail, ignoreCase = true)) {
                            securityManager.savePassphraseVerifier(
                                email = state.email,
                                password = state.password.toCharArray()
                            )
                        }
                    }

                    cloudRepository.upsertUserAccountAfterGoogleConfirm(
                        uid = firebaseUser.uid,
                        displayName = verifiedName,
                        email = verifiedEmail,
                        accountMode = state.accountMode.wireValue,
                        birthYear = verifiedBirthYear,
                        verifiedBadgeActive = billingState.value.hasActiveSubscription,
                        verificationPlan = billingState.value.activePlanId
                    )

                    _uiState.update {
                        it.copy(
                            isGoogleLoading = false,
                            googleError = null,
                            needsPostLoginAgeGate = false,
                            password = "",
                            confirmPassword = "",
                            challengeAnswer = ""
                        )
                    }
                } else {
                    _uiState.update {
                        it.copy(
                            isGoogleLoading = false,
                            googleError = "Unexpected credential type returned. Please choose your Google account."
                        )
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: GetCredentialCancellationException) {
                Log.w("Auth", "Google sign-in cancelled by user", e)
                _uiState.update {
                    it.copy(
                        isGoogleLoading = false,
                        googleError = "Google confirmation was cancelled. Tap below when ready to confirm."
                    )
                }
            } catch (e: NoCredentialException) {
                Log.w("Auth", "No Google credentials available on device", e)
                _uiState.update {
                    it.copy(
                        isGoogleLoading = false,
                        googleError = "No Google account found on this device. Add a Google account in system Settings to confirm."
                    )
                }
            } catch (e: GetCredentialException) {
                Log.e("Auth", "CredentialManager failed", e)
                _uiState.update {
                    it.copy(
                        isGoogleLoading = false,
                        googleError = "Google verification could not complete: ${e.message ?: "Please try again."}"
                    )
                }
            } catch (e: Exception) {
                Log.e("Auth", "Google confirmation error", e)
                _uiState.update {
                    it.copy(
                        isGoogleLoading = false,
                        googleError = e.message ?: "Unable to confirm with Google right now."
                    )
                }
            }
        }
    }

    fun launchVerificationPurchase(activity: Activity, plan: VerificationPlanOption) {
        billingManager.launchSubscriptionCheckout(
            activity = activity,
            plan = plan,
            obfuscatedUid = firebaseAuth.currentUser?.uid
        )
    }

    fun refreshBillingPurchases() {
        billingManager.refreshCatalogAndPurchases()
    }

    fun clearBillingStatus() {
        billingManager.clearStatusMessage()
    }

    fun submitSupportTicket(
        category: String,
        subject: String,
        description: String,
        contactEmail: String
    ): Boolean {
        val user = firebaseAuth.currentUser
        val cleanSubject = subject.trim()
        val cleanDescription = description.trim()
        val cleanEmail = contactEmail.trim()

        if (cleanSubject.length < 3) {
            _uiState.update { it.copy(ticketStatusMessage = "Please enter a brief subject (at least 3 characters).") }
            return false
        }
        if (cleanDescription.length < 10) {
            _uiState.update { it.copy(ticketStatusMessage = "Please describe the issue (at least 10 characters).") }
            return false
        }
        val emailErr = securityManager.validateEmail(cleanEmail)
        if (emailErr != null) {
            _uiState.update { it.copy(ticketStatusMessage = emailErr) }
            return false
        }

        if (user == null) {
            _uiState.update {
                it.copy(
                    ticketStatusMessage = "Support request logged locally. Complete Google Sign-In to sync ticket tracking to your Zippo account (or email support@zippo.social)."
                )
            }
            return true
        }

        _uiState.update { it.copy(isSubmittingTicket = true, ticketStatusMessage = null) }
        viewModelScope.launch {
            val result = cloudRepository.submitSupportTicket(
                uid = user.uid,
                category = category,
                subject = cleanSubject,
                description = cleanDescription,
                contactEmail = cleanEmail
            )
            _uiState.update {
                it.copy(
                    isSubmittingTicket = false,
                    ticketStatusMessage = if (result.isSuccess) {
                        "Support ticket submitted securely. Our team will respond to $cleanEmail."
                    } else {
                        "Could not send ticket right now. Please try again."
                    }
                )
            }
        }
        return true
    }

    fun syncProfileToCloud(displayName: String, handle: String, bio: String, avatarKey: String) {
        val user = firebaseAuth.currentUser ?: return
        viewModelScope.launch {
            cloudRepository.syncProfileMetadata(
                uid = user.uid,
                displayName = displayName,
                handle = handle,
                bio = bio,
                avatarKey = avatarKey
            )
        }
    }

    fun signOut(context: Context) {
        viewModelScope.launch {
            withContext(NonCancellable) {
                try {
                    CredentialManager.create(context).clearCredentialState(ClearCredentialStateRequest())
                } catch (e: Exception) {
                    Log.w("Auth", "Could not clear credential manager state cleanly", e)
                }
                firebaseAuth.signOut()
                _uiState.value = AuthUiState(
                    currentUser = null,
                    securityChallenge = securityManager.generateSecurityChallenge()
                )
            }
        }
    }
}
