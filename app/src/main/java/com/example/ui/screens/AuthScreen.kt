package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.automirrored.filled.Login
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Cake
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.security.AgeValidationResult
import com.example.ui.theme.LocalZippoColors
import com.example.ui.theme.ZippoAmber
import com.example.ui.theme.ZippoCoral
import com.example.ui.theme.ZippoMagenta
import com.example.ui.viewmodel.AuthAccountMode
import com.example.ui.viewmodel.AuthStep
import com.example.ui.viewmodel.AuthUiState
import com.example.ui.viewmodel.InfoSection

@Composable
fun AuthScreen(
    state: AuthUiState,
    onSelectMode: (AuthAccountMode) -> Unit,
    onBeginFlow: () -> Unit,
    onNameChange: (String) -> Unit,
    onBirthMonthChange: (String) -> Unit,
    onBirthDayChange: (String) -> Unit,
    onBirthYearChange: (String) -> Unit,
    onBirthDateMillisSelected: (Long) -> Unit,
    onEmailChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onConfirmPasswordChange: (String) -> Unit,
    onChallengeAnswerChange: (String) -> Unit,
    onRefreshChallenge: () -> Unit,
    onTermsCheckedChange: (Boolean) -> Unit,
    onAdvanceStep: () -> Unit,
    onBackStep: () -> Unit,
    onConfirmWithGoogle: () -> Unit,
    onOpenInfo: (InfoSection?) -> Unit,
    onSubmitTicket: (String, String, String, String) -> Boolean,
    onClearTicketStatus: () -> Unit
) {
    val zippoColors = LocalZippoColors.current

    if (state.currentStep != AuthStep.ACCOUNT_MODE && state.activeInfoSection == null) {
        BackHandler(onBack = onBackStep)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .windowInsetsPadding(WindowInsets.safeDrawing),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 560.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top Brand & Security Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(Brush.linearGradient(listOf(ZippoAmber, ZippoCoral, ZippoMagenta))),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Shield,
                            contentDescription = stringResource(R.string.cd_security_shield),
                            tint = Color.White,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = stringResource(R.string.app_name),
                            style = MaterialTheme.typography.displayLarge,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "Verified Security Gateway",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    IconButton(
                        onClick = { onOpenInfo(InfoSection.HELP_CENTER) },
                        modifier = Modifier.testTag("auth_open_help_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.HelpOutline,
                            contentDescription = stringResource(R.string.info_help_center_title)
                        )
                    }
                    IconButton(
                        onClick = { onOpenInfo(InfoSection.SUPPORT) },
                        modifier = Modifier.testTag("auth_open_support_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.SupportAgent,
                            contentDescription = stringResource(R.string.info_support_title)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Pipeline Stepper: Account > Name > Email > Password > Security Check > Google
            SecurityStepperBar(currentStep = state.currentStep)

            Spacer(modifier = Modifier.height(18.dp))

            // Step Card
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(22.dp),
                border = BorderStroke(1.dp, zippoColors.subtleDivider),
                modifier = Modifier.fillMaxWidth()
            ) {
                AnimatedContent(
                    targetState = state.currentStep,
                    label = "auth_step_transition"
                ) { step ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        when (step) {
                            AuthStep.ACCOUNT_MODE -> AccountModeStep(
                                selectedMode = state.accountMode,
                                onSelectMode = onSelectMode,
                                onContinue = onBeginFlow
                            )

                            AuthStep.NAME -> NameStep(
                                accountMode = state.accountMode,
                                fullName = state.fullName,
                                birthMonth = state.birthMonth,
                                birthDay = state.birthDay,
                                birthYear = state.birthYear,
                                ageValidation = state.ageValidation,
                                error = state.stepError,
                                onNameChange = onNameChange,
                                onBirthMonthChange = onBirthMonthChange,
                                onBirthDayChange = onBirthDayChange,
                                onBirthYearChange = onBirthYearChange,
                                onBirthDateMillisSelected = onBirthDateMillisSelected,
                                onBack = onBackStep,
                                onNext = onAdvanceStep
                            )

                            AuthStep.EMAIL -> EmailStep(
                                email = state.email,
                                error = state.stepError,
                                onEmailChange = onEmailChange,
                                onBack = onBackStep,
                                onNext = onAdvanceStep
                            )

                            AuthStep.PASSWORD -> PasswordStep(
                                accountMode = state.accountMode,
                                password = state.password,
                                confirmPassword = state.confirmPassword,
                                strength = state.passwordStrength,
                                error = state.stepError,
                                onPasswordChange = onPasswordChange,
                                onConfirmPasswordChange = onConfirmPasswordChange,
                                onBack = onBackStep,
                                onNext = onAdvanceStep
                            )

                            AuthStep.SECURITY_CHECK -> SecurityCheckStep(
                                state = state,
                                onAnswerChange = onChallengeAnswerChange,
                                onRefreshChallenge = onRefreshChallenge,
                                onTermsChecked = onTermsCheckedChange,
                                onOpenTerms = { onOpenInfo(InfoSection.TERMS) },
                                onOpenPrivacy = { onOpenInfo(InfoSection.PRIVACY) },
                                onBack = onBackStep,
                                onNext = onAdvanceStep
                            )

                            AuthStep.GOOGLE_CONFIRM -> GoogleConfirmStep(
                                state = state,
                                onBack = onBackStep,
                                onConfirmWithGoogle = onConfirmWithGoogle
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Footer Links: Support • Help Center • Terms • Privacy
            HorizontalDivider(thickness = 0.5.dp, color = zippoColors.subtleDivider)
            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                TextButton(
                    onClick = { onOpenInfo(InfoSection.SUPPORT) },
                    modifier = Modifier.testTag("auth_footer_support")
                ) {
                    Text(stringResource(R.string.info_tab_support), style = MaterialTheme.typography.labelMedium)
                }
                TextButton(
                    onClick = { onOpenInfo(InfoSection.HELP_CENTER) },
                    modifier = Modifier.testTag("auth_footer_help")
                ) {
                    Text(stringResource(R.string.info_tab_help), style = MaterialTheme.typography.labelMedium)
                }
                TextButton(
                    onClick = { onOpenInfo(InfoSection.TERMS) },
                    modifier = Modifier.testTag("auth_footer_terms")
                ) {
                    Text(stringResource(R.string.info_tab_terms), style = MaterialTheme.typography.labelMedium)
                }
                TextButton(
                    onClick = { onOpenInfo(InfoSection.PRIVACY) },
                    modifier = Modifier.testTag("auth_footer_privacy")
                ) {
                    Text(stringResource(R.string.info_tab_privacy), style = MaterialTheme.typography.labelMedium)
                }
            }
        }

        // Overlay for Support / Help Center / Terms / Privacy when triggered during Login
        state.activeInfoSection?.let { section ->
            SupportAndLegalOverlay(
                initialSection = section,
                userEmail = state.email,
                isSignedIn = false,
                tickets = state.supportTickets,
                isSubmittingTicket = state.isSubmittingTicket,
                ticketStatusMessage = state.ticketStatusMessage,
                onSelectSection = onOpenInfo,
                onSubmitTicket = onSubmitTicket,
                onClearTicketStatus = onClearTicketStatus,
                onClose = { onOpenInfo(null) }
            )
        }
    }
}

@Composable
private fun SecurityStepperBar(currentStep: AuthStep) {
    val steps = AuthStep.entries
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        LinearProgressIndicator(
            progress = { currentStep.stepNumber / steps.size.toFloat() },
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(4.dp)),
            color = MaterialTheme.colorScheme.primary,
            trackColor = MaterialTheme.colorScheme.surfaceVariant
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            steps.forEach { step ->
                val isDone = step.stepNumber < currentStep.stepNumber
                val isActive = step == currentStep
                Text(
                    text = step.shortLabel,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = if (isActive) FontWeight.Bold else FontWeight.Normal,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    color = when {
                        isActive -> MaterialTheme.colorScheme.primary
                        isDone -> MaterialTheme.colorScheme.secondary
                        else -> MaterialTheme.colorScheme.onSurfaceVariant
                    }
                )
            }
        }
    }
}

@Composable
private fun AccountModeStep(
    selectedMode: AuthAccountMode,
    onSelectMode: (AuthAccountMode) -> Unit,
    onContinue: () -> Unit
) {
    Text(
        text = "Welcome to Zippo",
        style = MaterialTheme.typography.headlineSmall,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onSurface
    )
    Text(
        text = "Choose how you want to enter. Every session completes strong security verification and Google confirmation.",
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )

    AccountOptionCard(
        title = "New User",
        subtitle = "Create a fresh Zippo account with strong passphrase security & Google confirmation.",
        icon = Icons.Filled.PersonAdd,
        selected = selectedMode == AuthAccountMode.NEW_USER,
        onClick = { onSelectMode(AuthAccountMode.NEW_USER) },
        testTag = "auth_mode_new_user"
    )

    AccountOptionCard(
        title = "Already Have an Account",
        subtitle = "Sign back into your Zippo profile by verifying your details and confirming with Google.",
        icon = Icons.AutoMirrored.Filled.Login,
        selected = selectedMode == AuthAccountMode.EXISTING_USER,
        onClick = { onSelectMode(AuthAccountMode.EXISTING_USER) },
        testTag = "auth_mode_existing_user"
    )

    Button(
        onClick = onContinue,
        shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = Color.White
        ),
        modifier = Modifier
            .fillMaxWidth()
            .height(50.dp)
            .testTag("auth_continue_mode_button")
    ) {
        Text("Start ${selectedMode.label} Verification")
        Spacer(modifier = Modifier.width(8.dp))
        Icon(imageVector = Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null)
    }
}

@Composable
private fun AccountOptionCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = if (selected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
        border = BorderStroke(
            width = if (selected) 2.dp else 1.dp,
            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(
                        if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (selected) Color.White else MaterialTheme.colorScheme.onSurface
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (selected) {
                Icon(
                    imageVector = Icons.Filled.CheckCircle,
                    contentDescription = "Selected",
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@Composable
private fun NameStep(
    accountMode: AuthAccountMode,
    fullName: String,
    birthMonth: String,
    birthDay: String,
    birthYear: String,
    ageValidation: AgeValidationResult?,
    error: String?,
    onNameChange: (String) -> Unit,
    onBirthMonthChange: (String) -> Unit,
    onBirthDayChange: (String) -> Unit,
    onBirthYearChange: (String) -> Unit,
    onBirthDateMillisSelected: (Long) -> Unit,
    onBack: () -> Unit,
    onNext: () -> Unit
) {
    StepHeader(
        icon = Icons.Filled.Badge,
        badge = "${accountMode.label} • 14+ Only",
        title = "Step 1 of 5 • Name & Age (14+)",
        subtitle = "Enter your full name and date of birth. Zippo is strictly for users aged 14 and above."
    )

    OutlinedTextField(
        value = fullName,
        onValueChange = onNameChange,
        label = { Text("Full Name") },
        placeholder = { Text("e.g. Alex Rivera") },
        singleLine = true,
        isError = error != null && fullName.trim().length < 2,
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("auth_name_input")
    )

    BirthDateSection(
        birthMonth = birthMonth,
        birthDay = birthDay,
        birthYear = birthYear,
        ageValidation = ageValidation,
        onBirthMonthChange = onBirthMonthChange,
        onBirthDayChange = onBirthDayChange,
        onBirthYearChange = onBirthYearChange,
        onBirthDateMillisSelected = onBirthDateMillisSelected
    )

    ErrorBanner(error)

    StepNavRow(onBack = onBack, onNext = onNext, nextLabel = "Continue to Email", nextTag = "auth_next_to_email")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun BirthDateSection(
    birthMonth: String,
    birthDay: String,
    birthYear: String,
    ageValidation: AgeValidationResult?,
    onBirthMonthChange: (String) -> Unit,
    onBirthDayChange: (String) -> Unit,
    onBirthYearChange: (String) -> Unit,
    onBirthDateMillisSelected: (Long) -> Unit
) {
    var showDatePicker by remember { mutableStateOf(false) }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.Cake,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = "Date of Birth (14+ required)",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            TextButton(
                onClick = { showDatePicker = true },
                modifier = Modifier.testTag("auth_dob_picker_button")
            ) {
                Icon(
                    imageVector = Icons.Filled.CalendarMonth,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text("Pick Date")
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = birthMonth,
                onValueChange = onBirthMonthChange,
                label = { Text("MM") },
                placeholder = { Text("08") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Number,
                    imeAction = ImeAction.Next
                ),
                modifier = Modifier
                    .weight(1f)
                    .testTag("auth_dob_month_input")
            )
            OutlinedTextField(
                value = birthDay,
                onValueChange = onBirthDayChange,
                label = { Text("DD") },
                placeholder = { Text("15") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Number,
                    imeAction = ImeAction.Next
                ),
                modifier = Modifier
                    .weight(1f)
                    .testTag("auth_dob_day_input")
            )
            OutlinedTextField(
                value = birthYear,
                onValueChange = onBirthYearChange,
                label = { Text("YYYY") },
                placeholder = { Text("2006") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Number,
                    imeAction = ImeAction.Done
                ),
                modifier = Modifier
                    .weight(1.4f)
                    .testTag("auth_dob_year_input")
            )
        }

        if (ageValidation != null) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = if (ageValidation.isEligible14Plus) {
                    MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f)
                } else {
                    MaterialTheme.colorScheme.errorContainer
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("auth_age_status_chip")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = if (ageValidation.isEligible14Plus) {
                            Icons.Filled.CheckCircle
                        } else {
                            Icons.Filled.Shield
                        },
                        contentDescription = null,
                        tint = if (ageValidation.isEligible14Plus) {
                            MaterialTheme.colorScheme.onSecondaryContainer
                        } else {
                            MaterialTheme.colorScheme.onErrorContainer
                        },
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = if (ageValidation.isEligible14Plus) {
                            "Age ${ageValidation.ageYears} • Eligible for Zippo (14+)"
                        } else {
                            ageValidation.errorMessage ?: "Must be 14 years or older to use Zippo."
                        },
                        style = MaterialTheme.typography.labelMedium,
                        color = if (ageValidation.isEligible14Plus) {
                            MaterialTheme.colorScheme.onSecondaryContainer
                        } else {
                            MaterialTheme.colorScheme.onErrorContainer
                        }
                    )
                }
            }
        }
    }

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState(
            selectableDates = object : SelectableDates {
                override fun isSelectableDate(utcTimeMillis: Long): Boolean {
                    return utcTimeMillis <= System.currentTimeMillis()
                }
            }
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let(onBirthDateMillisSelected)
                        showDatePicker = false
                    }
                ) {
                    Text("Confirm")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Cancel")
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }
}

@Composable
private fun EmailStep(
    email: String,
    error: String?,
    onEmailChange: (String) -> Unit,
    onBack: () -> Unit,
    onNext: () -> Unit
) {
    StepHeader(
        icon = Icons.Filled.Email,
        badge = "Identity Link",
        title = "Step 2 of 5 • Email Address",
        subtitle = "Enter your email address. In the final step, Google will confirm your account."
    )

    OutlinedTextField(
        value = email,
        onValueChange = onEmailChange,
        label = { Text("Email Address") },
        placeholder = { Text("you@gmail.com") },
        singleLine = true,
        isError = error != null,
        keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.Email,
            imeAction = ImeAction.Next
        ),
        keyboardActions = KeyboardActions(onNext = { onNext() }),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("auth_email_input")
    )

    ErrorBanner(error)

    StepNavRow(onBack = onBack, onNext = onNext, nextLabel = "Continue to Password", nextTag = "auth_next_to_password")
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PasswordStep(
    accountMode: AuthAccountMode,
    password: String,
    confirmPassword: String,
    strength: com.example.data.security.PasswordStrengthAssessment,
    error: String?,
    onPasswordChange: (String) -> Unit,
    onConfirmPasswordChange: (String) -> Unit,
    onBack: () -> Unit,
    onNext: () -> Unit
) {
    var showPassword by remember { mutableStateOf(false) }

    StepHeader(
        icon = Icons.Filled.Lock,
        badge = "PBKDF2-SHA256",
        title = "Step 3 of 5 • Strong Password",
        subtitle = if (accountMode == AuthAccountMode.NEW_USER) {
            "Create a high-entropy passphrase. Verified locally with 120,000-round salted PBKDF2 hashing."
        } else {
            "Enter your strong security passphrase to unlock your security check."
        }
    )

    OutlinedTextField(
        value = password,
        onValueChange = onPasswordChange,
        label = { Text("Security Password") },
        singleLine = true,
        isError = error != null,
        visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
        trailingIcon = {
            IconButton(onClick = { showPassword = !showPassword }) {
                Icon(
                    imageVector = if (showPassword) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                    contentDescription = if (showPassword) "Hide password" else "Show password"
                )
            }
        },
        keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.Password,
            imeAction = if (accountMode == AuthAccountMode.NEW_USER) ImeAction.Next else ImeAction.Done
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("auth_password_input")
    )

    // Strength Meter
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Password Strength",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = strength.label,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = if (strength.isAcceptable) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.primary
            )
        }
        LinearProgressIndicator(
            progress = { strength.score / 5f },
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(4.dp)),
            color = if (strength.isAcceptable) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.primary,
            trackColor = MaterialTheme.colorScheme.surfaceVariant
        )

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            PasswordRuleChip("10+ chars", strength.hasMinLength)
            PasswordRuleChip("Uppercase", strength.hasUppercase)
            PasswordRuleChip("Lowercase", strength.hasLowercase)
            PasswordRuleChip("Number", strength.hasDigit)
            PasswordRuleChip("Symbol", strength.hasSpecialChar)
        }
    }

    if (accountMode == AuthAccountMode.NEW_USER) {
        OutlinedTextField(
            value = confirmPassword,
            onValueChange = onConfirmPasswordChange,
            label = { Text("Confirm Password") },
            singleLine = true,
            isError = error != null,
            visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Password,
                imeAction = ImeAction.Done
            ),
            keyboardActions = KeyboardActions(onDone = { onNext() }),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("auth_confirm_password_input")
        )
    }

    ErrorBanner(error)

    StepNavRow(
        onBack = onBack,
        onNext = onNext,
        nextLabel = "Continue to Security Check",
        nextTag = "auth_next_to_security_check"
    )
}

@Composable
private fun PasswordRuleChip(label: String, satisfied: Boolean) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = if (satisfied) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surfaceVariant
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            if (satisfied) {
                Icon(
                    imageVector = Icons.Filled.Check,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSecondaryContainer,
                    modifier = Modifier.size(12.dp)
                )
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = if (satisfied) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun SecurityCheckStep(
    state: AuthUiState,
    onAnswerChange: (String) -> Unit,
    onRefreshChallenge: () -> Unit,
    onTermsChecked: (Boolean) -> Unit,
    onOpenTerms: () -> Unit,
    onOpenPrivacy: () -> Unit,
    onBack: () -> Unit,
    onNext: () -> Unit
) {
    val challenge = state.securityChallenge

    StepHeader(
        icon = Icons.Filled.Security,
        badge = challenge?.sessionToken ?: "ZPP-GUARD",
        title = "Step 4 of 5 • Security Check",
        subtitle = "Verify you are a legitimate human operator and confirm Zippo's legal & privacy safeguards."
    )

    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = challenge?.prompt ?: "Human Security Check",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )
                IconButton(
                    onClick = onRefreshChallenge,
                    modifier = Modifier.testTag("auth_refresh_challenge")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Refresh,
                        contentDescription = "New security challenge"
                    )
                }
            }

            OutlinedTextField(
                value = state.challengeAnswer,
                onValueChange = onAnswerChange,
                label = { Text("Enter Security Answer") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Number,
                    imeAction = ImeAction.Done
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("auth_security_answer_input")
            )
        }
    }

    // Terms & Privacy Acceptance Row
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable { onTermsChecked(!state.termsAccepted) }
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Checkbox(
            checked = state.termsAccepted,
            onCheckedChange = onTermsChecked,
            modifier = Modifier.testTag("auth_terms_checkbox")
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "I accept Zippo's Terms of Service & Privacy Policy",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "Read Terms",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier
                        .clickable(onClick = onOpenTerms)
                        .padding(vertical = 4.dp)
                        .testTag("auth_inline_terms_link")
                )
                Text(
                    text = "Read Privacy Policy",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier
                        .clickable(onClick = onOpenPrivacy)
                        .padding(vertical = 4.dp)
                        .testTag("auth_inline_privacy_link")
                )
            }
        }
    }

    ErrorBanner(state.stepError)

    StepNavRow(
        onBack = onBack,
        onNext = onNext,
        nextLabel = "Proceed to Google Confirm",
        nextTag = "auth_next_to_google"
    )
}

@Composable
private fun GoogleConfirmStep(
    state: AuthUiState,
    onBack: () -> Unit,
    onConfirmWithGoogle: () -> Unit
) {
    StepHeader(
        icon = Icons.Filled.VerifiedUser,
        badge = "Final Step",
        title = "Step 5 of 5 • Google Must Confirm",
        subtitle = "Confirm your identity with Google to authorize your Zippo session and bind your cloud profile."
    )

    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            SummaryCheckRow("Mode", state.accountMode.label)
            SummaryCheckRow("Name", state.fullName.trim())
            SummaryCheckRow("Age Eligibility", "${state.ageValidation?.ageYears ?: "14+"} yrs • 14+ Verified")
            SummaryCheckRow("Email", state.email.trim())
            SummaryCheckRow("Password", "${state.passwordStrength.label} (PBKDF2 Verified)")
            SummaryCheckRow("Security Check", "Challenge Passed • Terms Accepted")
        }
    }

    ErrorBanner(state.googleError)

    Button(
        onClick = onConfirmWithGoogle,
        enabled = !state.isGoogleLoading,
        shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = Color.White
        ),
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp)
            .testTag("auth_google_confirm_button")
    ) {
        if (state.isGoogleLoading) {
            CircularProgressIndicator(
                modifier = Modifier.size(20.dp),
                color = Color.White,
                strokeWidth = 2.dp
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text("Confirming with Google…")
        } else {
            Icon(imageVector = Icons.Filled.VerifiedUser, contentDescription = null)
            Spacer(modifier = Modifier.width(10.dp))
            Text("Confirm with Google to Enter Zippo", fontWeight = FontWeight.Bold)
        }
    }

    OutlinedButton(
        onClick = onBack,
        enabled = !state.isGoogleLoading,
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .testTag("auth_step_back_button")
    ) {
        Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.width(8.dp))
        Text("Back to Security Check")
    }
}

@Composable
private fun SummaryCheckRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.End
        )
    }
}

@Composable
private fun StepHeader(
    icon: ImageVector,
    badge: String,
    title: String,
    subtitle: String
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp)
            )
            Surface(
                color = MaterialTheme.colorScheme.primaryContainer,
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(
                    text = badge,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                )
            }
        }
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun ErrorBanner(message: String?) {
    if (message == null) return
    Surface(
        color = MaterialTheme.colorScheme.errorContainer,
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("auth_error_banner")
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onErrorContainer,
            modifier = Modifier.padding(12.dp)
        )
    }
}

@Composable
private fun StepNavRow(
    onBack: () -> Unit,
    onNext: () -> Unit,
    nextLabel: String,
    nextTag: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        OutlinedButton(
            onClick = onBack,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .weight(0.38f)
                .height(48.dp)
                .testTag("auth_step_back_button")
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text("Back")
        }
        Button(
            onClick = onNext,
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = Color.White
            ),
            modifier = Modifier
                .weight(0.62f)
                .height(48.dp)
                .testTag(nextTag)
        ) {
            Text(nextLabel, maxLines = 1)
            Spacer(modifier = Modifier.width(6.dp))
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
fun AgeVerificationGateScreen(
    email: String?,
    birthMonth: String,
    birthDay: String,
    birthYear: String,
    ageValidation: AgeValidationResult?,
    error: String?,
    onBirthMonthChange: (String) -> Unit,
    onBirthDayChange: (String) -> Unit,
    onBirthYearChange: (String) -> Unit,
    onBirthDateMillisSelected: (Long) -> Unit,
    onConfirmAge: () -> Unit,
    onSignOut: () -> Unit
) {
    val zippoColors = LocalZippoColors.current
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .testTag("age_verification_gate_screen"),
        contentAlignment = Alignment.Center
    ) {
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(22.dp),
            border = BorderStroke(1.dp, zippoColors.subtleDivider),
            modifier = Modifier
                .widthIn(max = 520.dp)
                .padding(20.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                StepHeader(
                    icon = Icons.Filled.Cake,
                    badge = "14+ Age Policy",
                    title = stringResource(R.string.age_gate_title),
                    subtitle = "Confirm your date of birth to continue${email?.let { " as $it" } ?: ""}. Zippo is strictly for users aged 14 and above."
                )

                BirthDateSection(
                    birthMonth = birthMonth,
                    birthDay = birthDay,
                    birthYear = birthYear,
                    ageValidation = ageValidation,
                    onBirthMonthChange = onBirthMonthChange,
                    onBirthDayChange = onBirthDayChange,
                    onBirthYearChange = onBirthYearChange,
                    onBirthDateMillisSelected = onBirthDateMillisSelected
                )

                ErrorBanner(error)

                Button(
                    onClick = onConfirmAge,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("age_gate_confirm_button")
                ) {
                    Text("Verify Age (14+) & Enter Zippo", fontWeight = FontWeight.Bold)
                }

                OutlinedButton(
                    onClick = onSignOut,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("age_gate_sign_out_button")
                ) {
                    Text(stringResource(R.string.sign_out))
                }
            }
        }
    }
}
