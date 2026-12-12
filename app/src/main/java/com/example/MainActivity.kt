package com.example

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.ZippoApp
import com.example.ui.screens.AgeVerificationGateScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.theme.ThemeMode
import com.example.ui.theme.ZippoTheme
import com.example.ui.viewmodel.AuthViewModel
import com.example.ui.viewmodel.ZippoViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val authViewModel: AuthViewModel = viewModel()
            val authUiState by authViewModel.uiState.collectAsStateWithLifecycle()
            val billingState by authViewModel.billingState.collectAsStateWithLifecycle()

            LaunchedEffect(Unit) {
                authViewModel.attemptAutoSignIn(this@MainActivity)
            }

            val currentUser = authUiState.currentUser
            if (currentUser == null) {
                LaunchedEffect(Unit) {
                    enableEdgeToEdge(
                        statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
                        navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
                    )
                }

                ZippoTheme(themeMode = ThemeMode.DARK) {
                    AuthScreen(
                        state = authUiState,
                        onSelectMode = authViewModel::selectAccountMode,
                        onBeginFlow = authViewModel::beginSelectedModeFlow,
                        onNameChange = authViewModel::updateFullName,
                        onBirthMonthChange = authViewModel::updateBirthMonth,
                        onBirthDayChange = authViewModel::updateBirthDay,
                        onBirthYearChange = authViewModel::updateBirthYear,
                        onBirthDateMillisSelected = authViewModel::setBirthDateFromPicker,
                        onEmailChange = authViewModel::updateEmail,
                        onPasswordChange = authViewModel::updatePassword,
                        onConfirmPasswordChange = authViewModel::updateConfirmPassword,
                        onChallengeAnswerChange = authViewModel::updateChallengeAnswer,
                        onRefreshChallenge = authViewModel::refreshSecurityChallenge,
                        onTermsCheckedChange = authViewModel::setTermsAccepted,
                        onAdvanceStep = authViewModel::advanceCurrentStep,
                        onBackStep = authViewModel::goBackStep,
                        onConfirmWithGoogle = { authViewModel.confirmWithGoogle(this@MainActivity) },
                        onOpenInfo = authViewModel::openInfoSection,
                        onSubmitTicket = authViewModel::submitSupportTicket,
                        onClearTicketStatus = authViewModel::clearTicketStatus
                    )
                }
            } else if (authUiState.isAccountDocLoaded && authUiState.needsPostLoginAgeGate) {
                LaunchedEffect(Unit) {
                    enableEdgeToEdge(
                        statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
                        navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
                    )
                }

                ZippoTheme(themeMode = ThemeMode.DARK) {
                    AgeVerificationGateScreen(
                        email = currentUser.email,
                        birthMonth = authUiState.birthMonth,
                        birthDay = authUiState.birthDay,
                        birthYear = authUiState.birthYear,
                        ageValidation = authUiState.ageValidation,
                        error = authUiState.stepError,
                        onBirthMonthChange = authViewModel::updateBirthMonth,
                        onBirthDayChange = authViewModel::updateBirthDay,
                        onBirthYearChange = authViewModel::updateBirthYear,
                        onBirthDateMillisSelected = authViewModel::setBirthDateFromPicker,
                        onConfirmAge = authViewModel::confirmPostLoginAgeGate,
                        onSignOut = { authViewModel.signOut(this@MainActivity) }
                    )
                }
            } else {
                key(currentUser.uid) {
                    val zippoViewModel: ZippoViewModel = viewModel(key = currentUser.uid)
                    val uiState by zippoViewModel.uiState.collectAsStateWithLifecycle()

                    val cloudDoc = authUiState.accountDoc
                    val effectiveVerified = billingState.hasActiveSubscription ||
                        (cloudDoc?.verifiedBadgeActive == true)

                    LaunchedEffect(
                        currentUser.uid,
                        cloudDoc?.displayName,
                        cloudDoc?.handle,
                        cloudDoc?.bio,
                        cloudDoc?.avatarKey
                    ) {
                        if (cloudDoc != null) {
                            zippoViewModel.syncAccountIdentity(
                                displayName = cloudDoc.displayName,
                                handle = cloudDoc.handle,
                                bio = cloudDoc.bio,
                                avatarKey = cloudDoc.avatarKey,
                                isVerified = effectiveVerified
                            )
                        }
                    }

                    LaunchedEffect(effectiveVerified) {
                        zippoViewModel.setOwnVerificationStatus(effectiveVerified)
                    }

                    val systemDark = isSystemInDarkTheme()
                    val isDark = when (uiState.themeMode) {
                        ThemeMode.SYSTEM -> systemDark
                        ThemeMode.DARK -> true
                        ThemeMode.LIGHT -> false
                    }

                    LaunchedEffect(isDark) {
                        if (isDark) {
                            enableEdgeToEdge(
                                statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
                                navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
                            )
                        } else {
                            enableEdgeToEdge(
                                statusBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
                                navigationBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
                            )
                        }
                    }

                    ZippoTheme(themeMode = uiState.themeMode) {
                        ZippoApp(
                            uiState = uiState,
                            viewModel = zippoViewModel,
                            authUiState = authUiState,
                            billingState = billingState,
                            authViewModel = authViewModel,
                            onSignOut = { authViewModel.signOut(this@MainActivity) }
                        )
                    }
                }
            }
        }
    }
}
