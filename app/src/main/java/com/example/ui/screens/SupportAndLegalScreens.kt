package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.remote.SupportTicketDoc
import com.example.ui.theme.LocalZippoColors
import com.example.ui.viewmodel.InfoSection

private data class HelpFaqItem(
    val id: String,
    val topic: String,
    val question: String,
    val answer: String
)

private val zippoHelpFaqs = listOf(
    HelpFaqItem(
        id = "sec_flow",
        topic = "Security",
        question = "How does Zippo's multi-step login verification work?",
        answer = "Every Zippo sign-in passes through Account Mode selection (New User or Already Have an Account), Full Name, Email verification, a strong 10+ character passphrase check, an interactive Human Security Check, and final confirmation with your Google account."
    ),
    HelpFaqItem(
        id = "google_confirm",
        topic = "Account",
        question = "Why must Google confirm my Zippo login?",
        answer = "Google Confirmation binds your Zippo profile to cryptographic Google Identity credentials so unauthorized third parties cannot impersonate your email or access your private cloud settings."
    ),
    HelpFaqItem(
        id = "uploads",
        topic = "Photos",
        question = "How do I upload photos seamlessly without storage permission prompts?",
        answer = "Open the Upload tab and tap Gallery to pick up to 10 photos using the Android Photo Picker, or tap Camera to capture a fresh frame. You can apply studio filters, pick aspect ratios (1:1, 4:5, 16:9), and publish to your Feed or Story."
    ),
    HelpFaqItem(
        id = "captions",
        topic = "Feed",
        question = "Can I add captions directly below photos in the feed?",
        answer = "Yes. Every photo card in the Home Feed and Post Detail view includes an 'Add a caption…' input box right under the image so you can append captions anytime."
    ),
    HelpFaqItem(
        id = "theme",
        topic = "Appearance",
        question = "Does Zippo support Dark Mode?",
        answer = "Yes. Tap the theme button in the Home top bar or use the Appearance selector (Auto, Dark, Light) on your User Profile screen."
    ),
    HelpFaqItem(
        id = "age_14",
        topic = "Eligibility",
        question = "Who can create and use a Zippo account?",
        answer = "Zippo is strictly for users aged 14 and older. During account setup, you must provide a valid date of birth confirming you are at least 14 years old before Google Confirmation can complete."
    ),
    HelpFaqItem(
        id = "verified_billing",
        topic = "Verification",
        question = "How do I get the blue Verified badge on Zippo?",
        answer = "Open Settings and activity or tap Get Verified on your Profile to subscribe to Zippo Verified through Google Play Billing. Once your subscription is active, your blue checkmark automatically appears on your Profile, Feed posts, and Reels."
    ),
    HelpFaqItem(
        id = "recovery",
        topic = "Security",
        question = "What if I forget my local security passphrase?",
        answer = "Your identity is anchored to your Google account. Confirming with Google on a new session allows you to register an updated strong security passphrase for that device."
    )
)

@Composable
fun SupportAndLegalOverlay(
    initialSection: InfoSection,
    userEmail: String,
    isSignedIn: Boolean,
    tickets: List<SupportTicketDoc>,
    isSubmittingTicket: Boolean,
    ticketStatusMessage: String?,
    onSelectSection: (InfoSection) -> Unit,
    onSubmitTicket: (category: String, subject: String, description: String, contactEmail: String) -> Boolean,
    onClearTicketStatus: () -> Unit,
    onClose: () -> Unit
) {
    BackHandler(onBack = onClose)
    val zippoColors = LocalZippoColors.current

    Surface(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .testTag("support_legal_overlay"),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp)
        ) {
            // Top Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onClose,
                    modifier = Modifier.testTag("support_legal_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = stringResource(R.string.cd_close)
                    )
                }
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = when (initialSection) {
                        InfoSection.SUPPORT -> stringResource(R.string.info_support_title)
                        InfoSection.HELP_CENTER -> stringResource(R.string.info_help_center_title)
                        InfoSection.TERMS -> stringResource(R.string.info_terms_title)
                        InfoSection.PRIVACY -> stringResource(R.string.info_privacy_title)
                    },
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = onClose) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = stringResource(R.string.cd_close)
                    )
                }
            }

            // Section Tabs
            val tabs = listOf(
                InfoSection.SUPPORT to stringResource(R.string.info_tab_support),
                InfoSection.HELP_CENTER to stringResource(R.string.info_tab_help),
                InfoSection.TERMS to stringResource(R.string.info_tab_terms),
                InfoSection.PRIVACY to stringResource(R.string.info_tab_privacy)
            )
            ScrollableTabRow(
                selectedTabIndex = tabs.indexOfFirst { it.first == initialSection }.coerceAtLeast(0),
                containerColor = MaterialTheme.colorScheme.background,
                contentColor = MaterialTheme.colorScheme.primary,
                edgePadding = 12.dp
            ) {
                tabs.forEach { (section, label) ->
                    Tab(
                        selected = initialSection == section,
                        onClick = { onSelectSection(section) },
                        text = { Text(label, style = MaterialTheme.typography.labelLarge) },
                        modifier = Modifier.testTag("info_tab_${section.name.lowercase()}")
                    )
                }
            }

            HorizontalDivider(thickness = 0.5.dp, color = zippoColors.subtleDivider)

            when (initialSection) {
                InfoSection.SUPPORT -> SupportContent(
                    defaultEmail = userEmail,
                    isSignedIn = isSignedIn,
                    tickets = tickets,
                    isSubmitting = isSubmittingTicket,
                    statusMessage = ticketStatusMessage,
                    onSubmitTicket = onSubmitTicket,
                    onClearStatus = onClearTicketStatus
                )

                InfoSection.HELP_CENTER -> HelpCenterContent(
                    onJumpToSupport = { onSelectSection(InfoSection.SUPPORT) }
                )

                InfoSection.TERMS -> TermsOfServiceContent()
                InfoSection.PRIVACY -> PrivacyPolicyContent()
            }
        }
    }
}

@Composable
private fun SupportContent(
    defaultEmail: String,
    isSignedIn: Boolean,
    tickets: List<SupportTicketDoc>,
    isSubmitting: Boolean,
    statusMessage: String?,
    onSubmitTicket: (String, String, String, String) -> Boolean,
    onClearStatus: () -> Unit
) {
    val categories = listOf("Account & Security", "Photo Upload", "Privacy & Data", "Bug Report")
    var selectedCategory by remember { mutableStateOf(categories.first()) }
    var subject by remember { mutableStateOf("") }
    var contactEmail by remember(defaultEmail) { mutableStateOf(defaultEmail) }
    var description by remember { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("support_screen_content"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.SupportAgent,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Zippo Trust & Support Desk",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Text(
                        text = "Need help with login verification, Google confirmation, or photo uploads? Submit a ticket below or reach us directly.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(
                        modifier = Modifier.padding(top = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Outlined.Email,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "support@zippo.social",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Outlined.Shield,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "security@zippo.social",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Submit a Support Request",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        categories.forEach { cat ->
                            FilterChip(
                                selected = selectedCategory == cat,
                                onClick = { selectedCategory = cat },
                                label = { Text(cat) }
                            )
                        }
                    }

                    OutlinedTextField(
                        value = contactEmail,
                        onValueChange = {
                            contactEmail = it
                            onClearStatus()
                        },
                        label = { Text("Contact Email") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("support_email_input")
                    )

                    OutlinedTextField(
                        value = subject,
                        onValueChange = {
                            subject = it
                            onClearStatus()
                        },
                        label = { Text("Subject") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("support_subject_input")
                    )

                    OutlinedTextField(
                        value = description,
                        onValueChange = {
                            description = it
                            onClearStatus()
                        },
                        label = { Text("Describe your issue (min 10 chars)") },
                        minLines = 3,
                        maxLines = 6,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("support_description_input")
                    )

                    if (statusMessage != null) {
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = statusMessage,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }

                    Button(
                        onClick = {
                            val accepted = onSubmitTicket(selectedCategory, subject, description, contactEmail)
                            if (accepted) {
                                subject = ""
                                description = ""
                            }
                        },
                        enabled = !isSubmitting,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("support_submit_button")
                    ) {
                        if (isSubmitting) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                color = Color.White,
                                strokeWidth = 2.dp
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                        }
                        Text("Send Support Request")
                    }
                }
            }
        }

        if (isSignedIn) {
            item {
                Text(
                    text = "Your Recent Cloud Tickets",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
            if (tickets.isEmpty()) {
                item {
                    Text(
                        text = "No support tickets submitted under your account yet.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                items(tickets, key = { it.id }) { ticket ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = ticket.category,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Surface(
                                    color = MaterialTheme.colorScheme.secondaryContainer,
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text(
                                        text = ticket.status.uppercase(),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                    )
                                }
                            }
                            Text(
                                text = ticket.subject,
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = ticket.description,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HelpCenterContent(
    onJumpToSupport: () -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var expandedId by remember { mutableStateOf<String?>("sec_flow") }

    val filteredFaqs = remember(searchQuery) {
        val q = searchQuery.trim().lowercase()
        if (q.isEmpty()) zippoHelpFaqs
        else zippoHelpFaqs.filter {
            it.question.lowercase().contains(q) ||
                it.answer.lowercase().contains(q) ||
                it.topic.lowercase().contains(q)
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("help_center_screen_content"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Search security, Google confirm, uploads…") },
                leadingIcon = {
                    Icon(imageVector = Icons.Filled.Search, contentDescription = null)
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("help_center_search_input")
            )
        }

        items(filteredFaqs, key = { it.id }) { faq ->
            val isExpanded = expandedId == faq.id
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { expandedId = if (isExpanded) null else faq.id }
                    .testTag("help_faq_${faq.id}")
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = faq.topic.uppercase(),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = faq.question,
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Icon(
                            imageVector = if (isExpanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                            contentDescription = if (isExpanded) "Collapse" else "Expand",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    AnimatedVisibility(visible = isExpanded) {
                        Text(
                            text = faq.answer,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(top = 10.dp)
                        )
                    }
                }
            }
        }

        if (filteredFaqs.isEmpty()) {
            item {
                Text(
                    text = "No Help Center articles matched \"$searchQuery\".",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        item {
            OutlinedButton(
                onClick = onJumpToSupport,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("help_contact_support_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.HelpOutline,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Still need help? Contact Support")
            }
        }
    }
}

@Composable
private fun TermsOfServiceContent() {
    val sections = listOf(
        "1. Minimum Age Eligibility (14+)" to "You must be at least 14 years old to create an account or use Zippo. Misrepresenting your age is a violation of these Terms and will result in account suspension.",
        "2. Acceptance & Account Types" to "By choosing New User or Already Have an Account on Zippo, you agree to these Terms of Service (v2026.2). You must provide an accurate name, 14+ date of birth, and email address and complete both our security check and Google Identity confirmation.",
        "3. Strong Account Security" to "You are responsible for keeping your security passphrase confidential. Zippo verifies passphrases with salted PBKDF2-HMAC-SHA256 hashing and requires Google Sign-In confirmation to protect your account against unauthorized sessions.",
        "4. Zippo Verified Paid Subscription" to "Blue Verified Badges on Zippo require an active paid subscription purchased and managed through Google Play Billing. Subscriptions renew automatically unless cancelled through your Google Play Store account at least 24 hours prior to renewal.",
        "5. Photos, Captions & Community Conduct" to "You retain ownership of every photo, reel, story, and caption you upload to Zippo. Do not upload unlawful, abusive, infringing, or deceptive media.",
        "6. Platform Integrity & Termination" to "Automated scraping, bypassing human security checks, impersonating creators, or probing cloud permissions is strictly prohibited. Contact support@zippo.social for assistance."
    )

    LegalDocumentList(
        icon = Icons.Filled.Gavel,
        title = "Zippo Terms of Service",
        subtitle = "Effective Version 2026.2 • Minimum Age 14+",
        sections = sections,
        testTag = "terms_screen_content"
    )
}

@Composable
private fun PrivacyPolicyContent() {
    val sections = listOf(
        "1. Data We Collect" to "When you register or sign in, Zippo collects your Display Name, birth year for 14+ eligibility enforcement, verified Google Email, Handle, Profile Bio, subscription status, and any Support Tickets you choose to submit.",
        "2. Passphrase & Security Protection" to "Plaintext passwords are never stored, transmitted in logs, or exposed in plain form. Local security passphrase verification uses a unique 16-byte random salt and 120,000 iterations of PBKDF2-HMAC-SHA256.",
        "3. Google Identity Confirmation & Billing" to "Zippo uses Android Credential Manager and Firebase Authentication to confirm your Google account identity, and Google Play Billing to process optional Zippo Verified creator subscriptions securely without storing card details on Zippo servers.",
        "4. Minimal Permissions & Photo Picker" to "Zippo uses the zero-permission Android Photo Picker so you choose only the exact photos you want to share—without granting broad media library access.",
        "5. Privacy Controls & Your Rights" to "Manage account privacy, comment controls, and notification preferences anytime inside Settings and activity. Your cloud user record and support tickets are isolated by strict per-user access controls. Contact security@zippo.social."
    )

    LegalDocumentList(
        icon = Icons.Filled.Lock,
        title = "Zippo Privacy Policy",
        subtitle = "Zero-Trust User Data Protection • Version 2026.1",
        sections = sections,
        testTag = "privacy_screen_content"
    )
}

@Composable
private fun LegalDocumentList(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    sections: List<Pair<String, String>>,
    testTag: String
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag(testTag),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(16.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(28.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleMedium,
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
            }
        }

        items(sections) { (heading, body) ->
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(14.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = heading,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = body,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }

        item {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(vertical = 8.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.CheckCircle,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Protected by Google Confirmation & per-user Firestore isolation.",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
