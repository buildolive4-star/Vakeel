package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Gavel
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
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
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AccountRole
import com.example.data.ExpertRole
import com.example.data.GoogleSignInHelper
import com.example.data.UserAccount
import com.example.ui.components.ContinueWithGoogleButton
import com.example.ui.components.GoogleAccountChooserSheet
import com.example.ui.components.HeroAtmosphericCanvas
import com.example.ui.components.VakilBrandLogo
import com.example.ui.components.rememberGlowPulse
import com.example.ui.components.rememberLuxuryMotionPhase
import com.example.ui.components.rememberReducedMotion
import com.example.ui.theme.FrauncesFontFamily
import com.example.ui.theme.LuxuryGold
import com.example.ui.theme.LuxuryGoldChampagne
import com.example.ui.theme.LuxuryNavyObsidian
import com.example.ui.theme.LuxuryNavyPrimary
import com.example.ui.theme.LuxuryNavyRoyal
import com.example.ui.theme.VakilGold
import com.example.ui.theme.VakilNavy
import com.example.ui.theme.VakilNavyDark
import com.example.ui.theme.VakilOnGold
import kotlinx.coroutines.launch

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AuthScreen(
    hasAdminAccount: Boolean,
    savedGoogleAccounts: List<UserAccount>,
    isBusy: Boolean,
    onLogin: (email: String, password: String, onError: (String) -> Unit) -> Unit,
    onGoogleSignIn: (
        fullName: String,
        email: String,
        role: AccountRole,
        phone: String,
        expertRole: ExpertRole,
        licenseNo: String,
        city: String,
        verifiedByGoogle: Boolean,
        onError: (String) -> Unit
    ) -> Unit,
    onRegisterClient: (name: String, email: String, phone: String, password: String, onError: (String) -> Unit) -> Unit,
    onRegisterProfessional: (
        name: String,
        email: String,
        phone: String,
        password: String,
        role: ExpertRole,
        licenseNo: String,
        credentials: String,
        expYears: Int,
        practiceArea: String,
        city: String,
        languages: String,
        onError: (String) -> Unit
    ) -> Unit,
    onClaimFirstAdmin: (name: String, email: String, phone: String, password: String, onError: (String) -> Unit) -> Unit,
    onContinueAsGuest: () -> Unit,
    panelMode: String = "COMBINED"
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val isAdminOnly = panelMode == "ADMIN"
    val isUserOnly = panelMode == "USER"

    // 0 = Login, 1 = Client Sign Up, 2 = ADV/CA/CS Register, 3 = Admin Portal
    var activeTab by remember(panelMode) { mutableIntStateOf(if (isAdminOnly) 3 else 0) }
    var isAdminSetupMode by remember { mutableStateOf(!hasAdminAccount) }
    var logoTapCount by remember { mutableIntStateOf(0) }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    var showPassword by remember { mutableStateOf(false) }
    var showGoogleChooser by remember { mutableStateOf(false) }
    var googleBusy by remember { mutableStateOf(false) }
    var googleFailureReason by remember { mutableStateOf<String?>(null) }
    var showAdvancedAuth by remember { mutableStateOf(false) }

    // Shared form fields
    var fullName by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    // Professional-only fields
    var selectedExpertRole by remember { mutableStateOf(ExpertRole.LAWYER) }
    var licenseNumber by remember { mutableStateOf("") }
    var credentials by remember { mutableStateOf("") }
    var experienceYears by remember { mutableStateOf("5") }
    var practiceArea by remember { mutableStateOf("") }
    var city by remember { mutableStateOf("Delhi NCR") }
    var languages by remember { mutableStateOf("English, Hindi") }

    val reducedMotion = rememberReducedMotion()
    val motionPhase by rememberLuxuryMotionPhase(reducedMotion)
    val glowPulse by rememberGlowPulse(reducedMotion)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(LuxuryNavyObsidian, LuxuryNavyPrimary, LuxuryNavyRoyal, MaterialTheme.colorScheme.background)
                )
            )
            .windowInsetsPadding(WindowInsets.safeDrawing),
        contentAlignment = Alignment.TopCenter
    ) {
        HeroAtmosphericCanvas(
            phase = motionPhase,
            pulse = glowPulse,
            modifier = Modifier
                .fillMaxWidth()
                .height(340.dp)
                .align(Alignment.TopCenter)
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 560.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp)
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Premium Brand Hero Header
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = if (!isUserOnly && !isAdminOnly) {
                            Modifier.clickable {
                                logoTapCount++
                                if (logoTapCount >= 5) {
                                    logoTapCount = 0
                                    activeTab = 3
                                    errorMsg = null
                                }
                            }
                        } else {
                            Modifier
                        }
                    ) {
                        VakilBrandLogo(lightOnDark = true)
                    }
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (isAdminOnly) {
                            VakilGold.copy(alpha = 0.22f)
                        } else {
                            Color(0xFF10B981).copy(alpha = 0.22f)
                        },
                        border = BorderStroke(
                            1.dp,
                            if (isAdminOnly) {
                                VakilGold.copy(alpha = 0.65f)
                            } else {
                                Color(0xFF34D399).copy(alpha = 0.55f)
                            }
                        )
                    ) {
                        Text(
                            text = if (isAdminOnly) "Admin Console" else "FREE Direct Connect",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (isAdminOnly) LuxuryGoldChampagne else Color(0xFF6EE7B7),
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = if (isAdminOnly) {
                                "VakeelDesk Admin Control Desk"
                            } else {
                                "India's Unified Legal, Tax & Court Desk"
                            },
                            style = MaterialTheme.typography.headlineMedium.copy(
                                fontFamily = FrauncesFontFamily
                            ),
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Text(
                            text = if (isAdminOnly) {
                                "Manage service pricing, API configurations, ADV / CA / CS verifications & order tracking."
                            } else {
                                "Court Marriage, Rent Agreements, Challan Settlement, 239+ CA/CS Filings & FREE Direct Expert Connect."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.88f)
                        )
                    }
                    Box(contentAlignment = Alignment.Center) {
                        Box(
                            modifier = Modifier
                                .size(106.dp)
                                .clip(androidx.compose.foundation.shape.CircleShape)
                                .background(
                                    Brush.radialGradient(
                                        listOf(
                                            LuxuryGoldChampagne.copy(alpha = 0.32f),
                                            Color.Transparent
                                        )
                                    )
                                )
                        )
                        Image(
                            painter = painterResource(id = R.drawable.img_vakeeldesk_advocate_sticker),
                            contentDescription = "VakeelDesk Advocate Couple",
                            contentScale = ContentScale.Fit,
                            alignment = Alignment.BottomCenter,
                            modifier = Modifier.size(118.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))
                // Translucent Trust Stats Pills
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AuthTrustBadge(Icons.Rounded.Star, "4.9★ Rated", Modifier.weight(1f))
                    AuthTrustBadge(Icons.Rounded.VerifiedUser, "11,512+ Adv", Modifier.weight(1f))
                    AuthTrustBadge(Icons.Rounded.Bolt, "239+ CA/CS", Modifier.weight(1f))
                }
            }

            if (!isAdminOnly) {
                // Flagship Google Sign-In Card
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = Color.White.copy(alpha = 0.13f),
                    border = BorderStroke(1.2.dp, LuxuryGoldChampagne.copy(alpha = 0.65f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "INSTANT ACCESS",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = VakilGold
                            )
                            Text(
                                text = if (GoogleSignInHelper.isLiveGoogleClientConfigured(context)) "Live Cloud Sync Ready" else "One-Tap Google Sign-In",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.8f)
                            )
                        }
                        ContinueWithGoogleButton(
                            isBusy = isBusy || googleBusy,
                            onClick = {
                                errorMsg = null
                                googleFailureReason = null
                                if (GoogleSignInHelper.isLiveGoogleClientConfigured(context)) {
                                    googleBusy = true
                                    scope.launch {
                                        val liveRes = GoogleSignInHelper.requestLiveGoogleSignIn(context)
                                        googleBusy = false
                                        liveRes.fold(
                                            onSuccess = { profile ->
                                                googleFailureReason = null
                                                onGoogleSignIn(
                                                    profile.displayName,
                                                    profile.email,
                                                    AccountRole.CLIENT,
                                                    "",
                                                    ExpertRole.LAWYER,
                                                    "",
                                                    "Delhi NCR",
                                                    true
                                                ) { errorMsg = it }
                                            },
                                            onFailure = { err ->
                                                if (err is androidx.credentials.exceptions.GetCredentialCancellationException) {
                                                    // User dismissed the picker — stay cleanly on login screen
                                                    return@fold
                                                }
                                                val reason = err.message?.takeIf { it.isNotBlank() }
                                                    ?: "Google Sign-In could not fetch your email."
                                                errorMsg = reason
                                                googleFailureReason = reason
                                                showGoogleChooser = true
                                            }
                                        )
                                    }
                                } else {
                                    googleFailureReason = "Google OAuth client ID is not configured in this build."
                                    showGoogleChooser = true
                                }
                            }
                        )
                    }
                }

                // Divider
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    HorizontalDivider(modifier = Modifier.weight(1f), color = Color.White.copy(alpha = 0.25f))
                    Text(
                        text = if (showAdvancedAuth) "EMAIL / PARTNER PORTAL" else "OR QUICK EMAIL LOGIN",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color.White.copy(alpha = 0.78f)
                    )
                    HorizontalDivider(modifier = Modifier.weight(1f), color = Color.White.copy(alpha = 0.25f))
                }

                if (showAdvancedAuth) {
                    // Role / Auth Mode Switcher
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color.White.copy(alpha = 0.14f))
                            .padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        listOf("Login", "Client", "ADV/CA/CS").forEachIndexed { idx, label ->
                            val selected = activeTab == idx
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (selected) VakilGold else Color.Transparent)
                                    .clickable {
                                        activeTab = idx
                                        errorMsg = null
                                    }
                                    .padding(vertical = 10.dp)
                                    .testTag("auth_tab_${label.lowercase().replace("/", "_")}"),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = if (selected) VakilOnGold else Color.White,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }

            val isQuickEmailMode = !isAdminOnly && activeTab != 3 && !showAdvancedAuth

            // Main Form Card
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(13.dp)
                ) {
                    val (title, subtitle) = when {
                        isQuickEmailMode -> "Quick Email Login" to "Enter just your email — go straight to Home"
                        activeTab == 0 -> "Sign In with Email" to "Access your Client or ADV / CA / CS account"
                        activeTab == 1 -> "Create Client Account (FREE)" to "FREE Registration • Direct Expert Connect is FREE"
                        activeTab == 2 -> "FREE ADV / CA / CS Registration" to "Zero Subscription • Submit Bar Council / ICAI / ICSI credentials"
                        else -> if (isAdminSetupMode) {
                            "Activate Main Admin" to "Set password once for consult.vakeeldesk@gmail.com or buildolive4@gmail.com"
                        } else {
                            "Admin & Co-Admin Sign In" to "Main Admin (Email) or Co-Admin (Name + Password)"
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(VakilNavy.copy(alpha = 0.10f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = when (activeTab) {
                                    2 -> Icons.Rounded.Gavel
                                    3 -> Icons.Rounded.AdminPanelSettings
                                    else -> Icons.Rounded.Person
                                },
                                contentDescription = null,
                                tint = VakilNavy
                            )
                        }
                        Column {
                            Text(text = title, style = MaterialTheme.typography.titleLarge)
                            Text(
                                text = subtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    if (activeTab == 3) {
                        if (GoogleSignInHelper.isLiveGoogleClientConfigured(context)) {
                            ContinueWithGoogleButton(
                                isBusy = isBusy || googleBusy,
                                badgeLabel = "Main Admin",
                                onClick = {
                                    errorMsg = null
                                    googleBusy = true
                                    scope.launch {
                                        val liveRes = GoogleSignInHelper.requestLiveGoogleSignIn(context)
                                        googleBusy = false
                                        liveRes.fold(
                                            onSuccess = { profile ->
                                                if (!com.example.data.AdminPolicy.isMainAdminEmail(profile.email)) {
                                                    errorMsg = "This Google account is not an authorized Main Admin."
                                                } else {
                                                    onGoogleSignIn(
                                                        profile.displayName,
                                                        profile.email,
                                                        AccountRole.ADMIN,
                                                        "",
                                                        ExpertRole.LAWYER,
                                                        "",
                                                        "Delhi NCR",
                                                        true
                                                    ) { errorMsg = it }
                                                }
                                            },
                                            onFailure = { err ->
                                                errorMsg = err.message ?: "Google Sign-In failed."
                                            }
                                        )
                                    }
                                }
                            )
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(VakilNavy.copy(alpha = 0.08f))
                                .padding(3.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            listOf(false to "Sign In", true to "Activate Main Admin").forEach { (setup, label) ->
                                val selected = isAdminSetupMode == setup
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(9.dp))
                                        .background(if (selected) VakilNavy else Color.Transparent)
                                        .clickable {
                                            isAdminSetupMode = setup
                                            errorMsg = null
                                        }
                                        .padding(vertical = 8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = if (selected) Color.White else VakilNavy
                                    )
                                }
                            }
                        }

                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            com.example.data.AdminPolicy.MAIN_ADMIN_EMAILS.forEach { adminEmail ->
                                FilterChip(
                                    selected = email.trim().equals(adminEmail, ignoreCase = true),
                                    onClick = {
                                        email = adminEmail
                                        errorMsg = null
                                    },
                                    label = { Text(adminEmail, style = MaterialTheme.typography.labelSmall) }
                                )
                            }
                        }
                    }

                    val showNameAndPhone = !isQuickEmailMode && (activeTab == 1 || activeTab == 2 || (activeTab == 3 && isAdminSetupMode))

                    AnimatedVisibility(visible = showNameAndPhone) {
                        OutlinedTextField(
                            value = fullName,
                            onValueChange = { fullName = it.take(100) },
                            label = { Text(if (activeTab == 3) "Display Name (Optional)" else "Full Name *") },
                            placeholder = {
                                Text(
                                    when (activeTab) {
                                        2 -> "e.g., Rahul Sharma"
                                        3 -> "e.g., VakeelDesk Main Admin"
                                        else -> "e.g., Priya Verma"
                                    }
                                )
                            },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("auth_name_input")
                        )
                    }

                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it.take(150) },
                        label = {
                            Text(
                                if (activeTab == 3 && !isAdminSetupMode) {
                                    "Email or Co-Admin Name *"
                                } else {
                                    "Email Address *"
                                }
                            )
                        },
                        placeholder = {
                            Text(
                                if (activeTab == 3 && !isAdminSetupMode) {
                                    "Main Admin email or Co-Admin name"
                                } else {
                                    "you@example.com"
                                }
                            )
                        },
                        keyboardOptions = KeyboardOptions(
                            keyboardType = if (activeTab == 3 && !isAdminSetupMode) KeyboardType.Text else KeyboardType.Email
                        ),
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("auth_email_input")
                    )

                    AnimatedVisibility(visible = showNameAndPhone) {
                        OutlinedTextField(
                            value = phone,
                            onValueChange = { raw -> phone = raw.filter { it.isDigit() || it == '+' || it == ' ' }.take(20) },
                            label = { Text(if (activeTab == 3) "Mobile Number (Optional)" else "Mobile Number *") },
                            placeholder = { Text("+91 98765 43210") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("auth_phone_input")
                        )
                    }

                    AnimatedVisibility(visible = !isQuickEmailMode && activeTab == 2) {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Text(text = "Select Professional Category *", style = MaterialTheme.typography.titleSmall)
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                ExpertRole.entries.forEach { role ->
                                    FilterChip(
                                        selected = selectedExpertRole == role,
                                        onClick = { selectedExpertRole = role },
                                        label = { Text(role.shortCode + " • " + role.label.substringBefore(" (")) }
                                    )
                                }
                            }

                            OutlinedTextField(
                                value = licenseNumber,
                                onValueChange = { licenseNumber = it.uppercase().take(40) },
                                label = { Text("Bar Council / ICAI / ICSI Reg. No. *") },
                                placeholder = { Text("e.g., D/4821/2018 or ICAI-512304") },
                                singleLine = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("auth_license_input")
                            )

                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                OutlinedTextField(
                                    value = experienceYears,
                                    onValueChange = { raw -> experienceYears = raw.filter { it.isDigit() }.take(2) },
                                    label = { Text("Exp (Yrs) *") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    singleLine = true,
                                    modifier = Modifier.weight(0.38f)
                                )
                                OutlinedTextField(
                                    value = city,
                                    onValueChange = { city = it.take(60) },
                                    label = { Text("City *") },
                                    singleLine = true,
                                    modifier = Modifier.weight(0.62f)
                                )
                            }

                            OutlinedTextField(
                                value = practiceArea,
                                onValueChange = { practiceArea = it.take(120) },
                                label = { Text("Practice Area / Specialization *") },
                                placeholder = { Text("e.g., Court Marriage, Challan, GST, Criminal Law") },
                                singleLine = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("auth_practice_input")
                            )

                            OutlinedTextField(
                                value = credentials,
                                onValueChange = { credentials = it.take(100) },
                                label = { Text("Degree & Council (Optional)") },
                                placeholder = { Text("e.g., LL.B, Bar Council of Delhi / FCA") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )

                            OutlinedTextField(
                                value = languages,
                                onValueChange = { languages = it.take(80) },
                                label = { Text("Languages Spoken") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }

                    AnimatedVisibility(visible = !isQuickEmailMode) {
                        OutlinedTextField(
                            value = password,
                            onValueChange = { password = it.take(64) },
                            label = { Text("Password *") },
                            placeholder = { Text("Minimum 6 characters") },
                            leadingIcon = { Icon(Icons.Rounded.Lock, contentDescription = null) },
                            trailingIcon = {
                                IconButton(onClick = { showPassword = !showPassword }) {
                                    Icon(
                                        imageVector = if (showPassword) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                        contentDescription = if (showPassword) "Hide password" else "Show password"
                                    )
                                }
                            },
                            visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("auth_password_input")
                        )
                    }

                    if (errorMsg != null) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.errorContainer,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = errorMsg ?: "",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }

                    Button(
                        onClick = {
                            errorMsg = null
                            if (isQuickEmailMode) {
                                val cleanEmail = email.trim().lowercase()
                                if (!cleanEmail.contains("@") || !cleanEmail.contains(".")) {
                                    errorMsg = "Please enter a valid email address."
                                } else {
                                    val derivedName = cleanEmail.substringBefore("@")
                                        .replace(".", " ")
                                        .replace("_", " ")
                                        .replace("-", " ")
                                        .split(" ")
                                        .filter { it.isNotBlank() }
                                        .joinToString(" ") { part ->
                                            part.replaceFirstChar { ch -> ch.uppercase() }
                                        }
                                        .ifBlank { "VakeelDesk User" }
                                    onGoogleSignIn(
                                        derivedName,
                                        cleanEmail,
                                        AccountRole.CLIENT,
                                        "",
                                        ExpertRole.LAWYER,
                                        "",
                                        "Delhi NCR",
                                        false
                                    ) { errorMsg = it }
                                }
                            } else {
                                when (activeTab) {
                                    0 -> onLogin(email, password) { errorMsg = it }
                                    1 -> onRegisterClient(fullName, email, phone, password) { errorMsg = it }
                                    2 -> onRegisterProfessional(
                                        fullName,
                                        email,
                                        phone,
                                        password,
                                        selectedExpertRole,
                                        licenseNumber,
                                        credentials,
                                        experienceYears.toIntOrNull() ?: 1,
                                        practiceArea,
                                        city,
                                        languages
                                    ) { errorMsg = it }
                                    else -> if (isAdminSetupMode) {
                                        onClaimFirstAdmin(fullName, email, phone, password) { errorMsg = it }
                                    } else {
                                        onLogin(email, password) { errorMsg = it }
                                    }
                                }
                            }
                        },
                        enabled = !isBusy,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = VakilGold,
                            contentColor = VakilOnGold
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .testTag("auth_submit_button")
                    ) {
                        if (isBusy) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(22.dp),
                                color = VakilOnGold,
                                strokeWidth = 2.dp
                            )
                        } else {
                            val btnLabel = when {
                                isQuickEmailMode -> "Continue to Home"
                                activeTab == 0 -> "Sign In"
                                activeTab == 1 -> "FREE Client Registration"
                                activeTab == 2 -> "Submit FREE ADV / CA / CS Registration"
                                else -> if (isAdminSetupMode) "Activate Main Admin" else "Sign In to Admin Panel"
                            }
                            Text(
                                text = btnLabel,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    if (!isAdminOnly && activeTab != 3) {
                        TextButton(
                            onClick = {
                                showAdvancedAuth = !showAdvancedAuth
                                activeTab = 0
                                errorMsg = null
                            },
                            modifier = Modifier
                                .align(Alignment.CenterHorizontally)
                                .testTag("auth_toggle_advanced")
                        ) {
                            Text(
                                text = if (showAdvancedAuth) {
                                    "< Back to Quick Email Login"
                                } else {
                                    "Password Login / Partner Registration >"
                                },
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = VakilNavy
                            )
                        }
                    }
                }
            }

            if (!isAdminOnly) {
                // Guest Preview Option
                TextButton(
                    onClick = onContinueAsGuest,
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .testTag("auth_guest_button")
                ) {
                    Text(
                        text = "Continue as Guest (Explore VakeelDesk) >",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                        textAlign = TextAlign.Center
                    )
                }
            }

            if (!isUserOnly && !isAdminOnly) {
                TextButton(
                    onClick = {
                        activeTab = if (activeTab == 3) 0 else 3
                        errorMsg = null
                    },
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .testTag("auth_admin_portal_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AdminPanelSettings,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.72f),
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (activeTab == 3) {
                            "Back to Client / Partner Login"
                        } else {
                            "Owner / Admin Portal >"
                        },
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.78f),
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }

    if (showGoogleChooser) {
        GoogleAccountChooserSheet(
            savedGoogleAccounts = savedGoogleAccounts,
            isBusy = isBusy,
            googleFailureReason = googleFailureReason,
            onDismiss = { showGoogleChooser = false },
            onSelectAccount = { gName, gEmail, role, gPhone, expRole, lic, gCity ->
                onGoogleSignIn(gName, gEmail, role, gPhone, expRole, lic, gCity, false) { err ->
                    errorMsg = err
                }
                showGoogleChooser = false
            }
        )
    }
}

@Composable
private fun AuthTrustBadge(
    icon: ImageVector,
    label: String,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = Color.White.copy(alpha = 0.11f),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.2f)),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(icon, contentDescription = null, tint = VakilGold, modifier = Modifier.size(14.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                maxLines = 1
            )
        }
    }
}
