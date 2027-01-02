package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.CloudUpload
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.example.data.AppContentConfig
import com.example.data.AppPricingConfig
import com.example.data.BroadcastNotificationEntity
import com.example.data.CloudSyncStatus
import com.example.data.DynamicResourceEntity
import com.example.data.ExpertConsultation
import com.example.data.ExpertRole
import com.example.data.ManagedServiceEntity
import com.example.data.ProfessionalProfileEntity
import com.example.data.ServiceApplication
import com.example.data.ServiceCategory
import com.example.data.UserAccount
import com.example.data.VerificationStatus
import com.example.data.VisitingCardEntity
import com.example.ui.components.AdminContentUploadTab
import com.example.ui.components.AdminExpertEditorDialog
import com.example.ui.components.AdminNotificationsTab
import com.example.ui.components.AdminTeamManagementTab
import com.example.ui.components.shareVisitingCardToWhatsApp
import com.example.ui.components.toVisitingCardData
import com.example.ui.components.Home3DIconKind
import com.example.ui.components.LuxuryDarkSummaryBanner
import com.example.ui.components.LuxuryFilterChip
import com.example.ui.components.LuxurySegmentTab
import com.example.ui.components.LuxurySegmentedBar
import com.example.ui.components.Service3DBadgeIcon
import com.example.ui.components.StatusPill
import com.example.ui.components.SubPageSkyHeroHeader
import com.example.ui.components.UploadedPhotoAvatar
import com.example.ui.components.formatInr
import com.example.ui.components.luxuryBounceClick
import com.example.ui.theme.LuxuryBackground
import com.example.ui.theme.LuxuryGold
import com.example.ui.theme.LuxuryGoldDeep
import com.example.ui.theme.LuxuryGoldLight
import com.example.ui.theme.LuxuryNavyPrimary
import com.example.ui.theme.LuxuryNavySecondary
import com.example.ui.theme.LuxuryRoyalBlue
import com.example.ui.theme.VakilCrimson
import com.example.ui.theme.VakilEmerald
import com.example.ui.theme.VakilGold
import com.example.ui.theme.VakilOnGold

@Composable
fun AdminPanelScreen(
    pricingConfig: AppPricingConfig,
    contentConfig: AppContentConfig = AppContentConfig(),
    dynamicResources: List<DynamicResourceEntity> = emptyList(),
    managedServices: List<ManagedServiceEntity>,
    professionals: List<ProfessionalProfileEntity>,
    applications: List<ServiceApplication>,
    consultations: List<ExpertConsultation>,
    visitingCards: List<VisitingCardEntity> = emptyList(),
    broadcastNotifications: List<BroadcastNotificationEntity> = emptyList(),
    isBusy: Boolean,
    onUpdatePricingConfig: (
        audioFee: Long,
        videoFee: Long,
        rentApiUrl: String,
        courtsApiUrl: String,
        courtsApiKey: String,
        esahayakStampApiKey: String,
        razorpayKeyId: String,
        razorpayPaymentLinkUrl: String
    ) -> Unit,
    onUpdateService: (
        id: String,
        title: String,
        startPrice: Long,
        stdPrice: Long,
        turnaround: String,
        isActive: Boolean,
        requiredDocsCsv: String
    ) -> Unit,
    onAddService: (
        title: String,
        subtitle: String,
        cat: ServiceCategory,
        startPrice: Long,
        stdPrice: Long,
        govtNote: String,
        turnaround: String,
        requiredDocsCsv: String
    ) -> Unit,
    onDeleteService: (String) -> Unit = {},
    onApproveProfessional: (String) -> Unit,
    onRejectProfessional: (String, String) -> Unit,
    onToggleTicketVerified: (String, Boolean) -> Unit = { _, _ -> },
    onToggleRecommended: (String, Boolean) -> Unit = { _, _ -> },
    onSaveExpertProfile: (
        id: String?,
        name: String,
        role: ExpertRole,
        credentials: String,
        licenseNumber: String,
        experienceYears: Int,
        practiceArea: String,
        languagesCsv: String,
        city: String,
        phone: String,
        email: String,
        chargesLabel: String,
        photoPath: String,
        nextAvailable: String,
        isRecommended: Boolean,
        isTicketVerified: Boolean,
        onDone: () -> Unit
    ) -> Unit = { _, _, _, _, _, _, _, _, _, _, _, _, _, _, _, _, _ -> },
    onDeleteExpertProfile: (String) -> Unit = {},
    onSaveContentConfig: (AppContentConfig) -> Unit = {},
    onSaveDynamicResource: (
        id: String?,
        resourceType: String,
        title: String,
        subtitle: String,
        badge: String,
        targetUrl: String,
        imagePath: String,
        highlighted: Boolean,
        onDone: () -> Unit
    ) -> Unit = { _, _, _, _, _, _, _, _, _ -> },
    onDeleteDynamicResource: (String) -> Unit = {},
    onAdvanceApplication: (ServiceApplication) -> Unit,
    onCancelApplication: (String) -> Unit = {},
    onDeleteApplication: (String) -> Unit = {},
    onCompleteConsultation: (String) -> Unit = {},
    onCancelConsultation: (String) -> Unit = {},
    onDeleteConsultation: (String) -> Unit = {},
    onOpenVisitingCardCreator: () -> Unit = {},
    onDeleteVisitingCard: (String) -> Unit = {},
    onSendBroadcastNotification: (
        title: String,
        message: String,
        audience: String,
        category: String,
        actionUrl: String,
        onDone: () -> Unit
    ) -> Unit = { _, _, _, _, _, _ -> },
    onDeleteBroadcastNotification: (String) -> Unit = {},
    onLogout: (() -> Unit)? = null,
    isMainAdmin: Boolean = false,
    adminAccounts: List<UserAccount> = emptyList(),
    onCreateCoAdmin: (
        name: String,
        password: String,
        email: String,
        phone: String,
        onError: (String) -> Unit,
        onSuccess: () -> Unit
    ) -> Unit = { _, _, _, _, _, _ -> },
    onDeleteCoAdmin: (String) -> Unit = {},
    cloudSyncStatus: CloudSyncStatus = CloudSyncStatus(),
    onConnectGoogleCloud: () -> Unit = {},
    onPushAllToCloud: () -> Unit = {}
) {
    var activeSegment by remember { mutableIntStateOf(0) }
    var editingService by remember { mutableStateOf<ManagedServiceEntity?>(null) }
    var deletingService by remember { mutableStateOf<ManagedServiceEntity?>(null) }
    var showAddServiceDialog by remember { mutableStateOf(false) }
    var editingExpert by remember { mutableStateOf<ProfessionalProfileEntity?>(null) }
    var showAddExpertDialog by remember { mutableStateOf(false) }
    var deletingExpert by remember { mutableStateOf<ProfessionalProfileEntity?>(null) }
    var proFilter by remember { mutableStateOf("ALL") }

    val pendingProsCount = professionals.count { it.verificationStatus == VerificationStatus.PENDING.key }
    val approvedProsCount = professionals.count { it.verificationStatus == VerificationStatus.APPROVED.key }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(LuxuryBackground)
            .testTag("admin_panel_screen")
    ) {
        // Unified Sky-Courthouse Admin Control Header with Crest + Advocate Sticker + Segmented Tabs
        val tabs = remember(isMainAdmin, pendingProsCount, applications.size, broadcastNotifications.size) {
            buildList {
                add(LuxurySegmentTab("Pricing", "admin_tab_0"))
                add(LuxurySegmentTab("Upload", "admin_tab_1"))
                add(LuxurySegmentTab("Verify ($pendingProsCount)", "admin_tab_2"))
                add(LuxurySegmentTab("Orders (${applications.size})", "admin_tab_3"))
                add(LuxurySegmentTab("Notify (${broadcastNotifications.size})", "admin_tab_4"))
                if (isMainAdmin) {
                    add(LuxurySegmentTab("Admins", "admin_tab_5"))
                }
            }
        }
        SubPageSkyHeroHeader(
            title = "Admin Desk",
            subtitle = "$pendingProsCount pending ADV/CA/CS • ${managedServices.size} services • ${applications.size} orders",
            badgeLabel = if (isMainAdmin) "MAIN ADMIN" else "CO-ADMIN",
            showAdvocateSticker = onLogout == null,
            trailingSlot = onLogout?.let { signOutAction ->
                {
                    IconButton(
                        onClick = signOutAction,
                        modifier = Modifier.testTag("admin_sign_out_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Logout,
                            contentDescription = "Sign Out Admin",
                            tint = LuxuryNavyPrimary
                        )
                    }
                }
            },
            bottomSlot = {
                LuxurySegmentedBar(
                    tabs = tabs,
                    selectedIndex = activeSegment.coerceIn(0, tabs.lastIndex),
                    onSelect = { activeSegment = it }
                )
            }
        )

        // Live Firebase Cloud Sync Status Banner (Admin APK <-> User APK)
        val isCloudLive = cloudSyncStatus.isConnected && cloudSyncStatus.isCloudAdmin
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = if (isCloudLive) VakilEmerald.copy(alpha = 0.11f) else Color(0xFFFFF7ED),
            border = BorderStroke(
                1.dp,
                if (isCloudLive) VakilEmerald.copy(alpha = 0.45f) else Color(0xFFF59E0B).copy(alpha = 0.55f)
            ),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp)
                .testTag("admin_cloud_sync_banner")
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = if (isCloudLive) Icons.Rounded.CloudDone else Icons.Rounded.CloudOff,
                    contentDescription = if (isCloudLive) "Live Cloud Sync Active" else "Cloud Sync Disconnected",
                    tint = if (isCloudLive) VakilEmerald else Color(0xFFD97706),
                    modifier = Modifier.size(22.dp)
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (isCloudLive) {
                            "LIVE CLOUD SYNC ACTIVE"
                        } else {
                            "Connect Google for Live User App Sync"
                        },
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (isCloudLive) Color(0xFF065F46) else Color(0xFF92400E)
                    )
                    Text(
                        text = if (isCloudLive) {
                            "Connected: ${cloudSyncStatus.firebaseEmail} • Edits update User APK instantly"
                        } else {
                            "Sign in with Main Admin Google email so all changes sync live to User APK"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isCloudLive) Color(0xFF047857) else Color(0xFFB45309)
                    )
                }
                if (isCloudLive) {
                    OutlinedButton(
                        onClick = onPushAllToCloud,
                        enabled = !isBusy,
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        border = BorderStroke(1.dp, VakilEmerald.copy(alpha = 0.5f)),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("admin_push_all_cloud_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CloudUpload,
                            contentDescription = "Push all changes to cloud",
                            tint = Color(0xFF065F46),
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Sync All",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF065F46)
                        )
                    }
                } else {
                    Button(
                        onClick = onConnectGoogleCloud,
                        enabled = !isBusy,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = LuxuryNavyPrimary,
                            contentColor = Color.White
                        ),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        modifier = Modifier
                            .height(48.dp)
                            .widthIn(min = 128.dp)
                            .testTag("admin_connect_google_cloud_button")
                    ) {
                        Text(
                            text = "Connect Google",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
            }
        }

        when (activeSegment.coerceIn(0, tabs.lastIndex)) {
            0 -> AdminPricingAndServicesTab(
                pricingConfig = pricingConfig,
                managedServices = managedServices,
                isBusy = isBusy,
                onSaveConfig = onUpdatePricingConfig,
                onEditService = { editingService = it },
                onRequestDeleteService = { deletingService = it },
                onOpenAddService = { showAddServiceDialog = true }
            )

            1 -> AdminContentUploadTab(
                contentConfig = contentConfig,
                dynamicResources = dynamicResources,
                isBusy = isBusy,
                onSaveContentConfig = onSaveContentConfig,
                onSaveDynamicResource = onSaveDynamicResource,
                onDeleteDynamicResource = onDeleteDynamicResource
            )

            2 -> AdminVerifyProfessionalsTab(
                professionals = professionals,
                selectedFilter = proFilter,
                approvedCount = approvedProsCount,
                pendingCount = pendingProsCount,
                onSelectFilter = { proFilter = it },
                onOpenAddExpert = {
                    editingExpert = null
                    showAddExpertDialog = true
                },
                onEditExpert = { pro ->
                    editingExpert = pro
                    showAddExpertDialog = true
                },
                onDeleteExpert = { pro -> deletingExpert = pro },
                onApprove = onApproveProfessional,
                onReject = onRejectProfessional,
                onToggleTicketVerified = onToggleTicketVerified,
                onToggleRecommended = onToggleRecommended
            )

            3 -> AdminOrdersOverviewTab(
                applications = applications,
                consultations = consultations,
                visitingCards = visitingCards,
                onAdvanceApplication = onAdvanceApplication,
                onCancelApplication = onCancelApplication,
                onDeleteApplication = onDeleteApplication,
                onCompleteConsultation = onCompleteConsultation,
                onCancelConsultation = onCancelConsultation,
                onDeleteConsultation = onDeleteConsultation,
                onOpenVisitingCardCreator = onOpenVisitingCardCreator,
                onDeleteVisitingCard = onDeleteVisitingCard
            )

            4 -> AdminNotificationsTab(
                notifications = broadcastNotifications,
                isBusy = isBusy,
                onSendNotification = onSendBroadcastNotification,
                onDeleteNotification = onDeleteBroadcastNotification
            )

            else -> if (isMainAdmin) {
                AdminTeamManagementTab(
                    adminAccounts = adminAccounts,
                    isBusy = isBusy,
                    onCreateCoAdmin = onCreateCoAdmin,
                    onDeleteCoAdmin = onDeleteCoAdmin
                )
            }
        }
    }

    editingService?.let { svc ->
        EditServicePricingDialog(
            service = svc,
            onDismiss = { editingService = null },
            onSave = { title, start, std, turnaround, active, docsCsv ->
                onUpdateService(svc.id, title, start, std, turnaround, active, docsCsv)
                editingService = null
            }
        )
    }

    deletingService?.let { svc ->
        AlertDialog(
            onDismissRequest = { deletingService = null },
            title = { Text("Remove Service?", fontWeight = FontWeight.Bold) },
            text = { Text("Delete '${svc.title}' from the User Panel services list?") },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteService(svc.id)
                        deletingService = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = VakilCrimson, contentColor = Color.White)
                ) {
                    Text("Delete", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { deletingService = null }) { Text("Cancel") }
            }
        )
    }

    if (showAddServiceDialog) {
        AddNewServiceDialog(
            onDismiss = { showAddServiceDialog = false },
            onAdd = { title, sub, cat, start, std, note, turnaround, docsCsv ->
                onAddService(title, sub, cat, start, std, note, turnaround, docsCsv)
                showAddServiceDialog = false
            }
        )
    }

    if (showAddExpertDialog) {
        AdminExpertEditorDialog(
            initial = editingExpert,
            isBusy = isBusy,
            onDismiss = {
                showAddExpertDialog = false
                editingExpert = null
            },
            onSave = { id, name, role, cred, lic, exp, area, langs, city, ph, email, charges, photo, nextAvail, rec, ticket ->
                onSaveExpertProfile(
                    id, name, role, cred, lic, exp, area, langs, city, ph, email, charges, photo, nextAvail, rec, ticket
                ) {
                    showAddExpertDialog = false
                    editingExpert = null
                }
            }
        )
    }

    deletingExpert?.let { pro ->
        AlertDialog(
            onDismissRequest = { deletingExpert = null },
            title = { Text("Remove Expert Profile?", fontWeight = FontWeight.Bold) },
            text = { Text("Remove '${pro.name}' from Consult & Home Recommended slider?") },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteExpertProfile(pro.id)
                        deletingExpert = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = VakilCrimson, contentColor = Color.White)
                ) {
                    Text("Delete", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { deletingExpert = null }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun AdminPricingAndServicesTab(
    pricingConfig: AppPricingConfig,
    managedServices: List<ManagedServiceEntity>,
    isBusy: Boolean,
    onSaveConfig: (Long, Long, String, String, String, String, String, String) -> Unit,
    onEditService: (ManagedServiceEntity) -> Unit,
    onRequestDeleteService: (ManagedServiceEntity) -> Unit,
    onOpenAddService: () -> Unit
) {
    var audioFeeText by remember(pricingConfig.updatedAtMillis) {
        mutableStateOf(pricingConfig.audioCallFeeInr.toString())
    }
    var videoFeeText by remember(pricingConfig.updatedAtMillis) {
        mutableStateOf(pricingConfig.videoCallFeeInr.toString())
    }
    var rentApiUrl by remember(pricingConfig.updatedAtMillis) {
        mutableStateOf(pricingConfig.rentAgreementApiBaseUrl)
    }
    var courtsApiUrl by remember(pricingConfig.updatedAtMillis) {
        mutableStateOf(pricingConfig.courtsApiBaseUrl)
    }
    var courtsApiKey by remember(pricingConfig.updatedAtMillis) {
        mutableStateOf(pricingConfig.courtsApiKey)
    }
    var esahayakStampApiKey by remember(pricingConfig.updatedAtMillis) {
        mutableStateOf(pricingConfig.esahayakStampApiKey)
    }
    var razorpayKeyId by remember(pricingConfig.updatedAtMillis) {
        mutableStateOf(pricingConfig.razorpayKeyId)
    }
    var razorpayLinkUrl by remember(pricingConfig.updatedAtMillis) {
        mutableStateOf(pricingConfig.razorpayPaymentLinkUrl)
    }
    var showSecretKeys by remember { mutableStateOf(false) }

    LazyColumn(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        // Owner Control Capabilities Overview
        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = LuxuryNavyPrimary,
                border = BorderStroke(1.dp, LuxuryGold.copy(alpha = 0.55f)),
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
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AdminPanelSettings,
                                contentDescription = null,
                                tint = VakilGold,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = "Owner Control Overview",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = VakilGold.copy(alpha = 0.22f)
                        ) {
                            Text(
                                text = "FULL ACCESS",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = LuxuryGoldLight,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                            )
                        }
                    }
                    Text(
                        text = "• Pricing Tab: Edit/add/remove live services, prices, required documents, Razorpay, E-Courts & e-Stamp APIs.\n• Upload Tab: Upload Home banners, Academy photos/titles, Courses, FIR Portals & Legal Portals.\n• Verify Tab: Add, edit & verify ADV / CA / CS profiles with photos & Home slider picks.\n• Orders Tab: Track client service filings & advance order stages.",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.86f)
                    )
                }
            }
        }

        // Call Fees + Rent Agreement API Card
        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = Color.White,
                shadowElevation = 4.dp,
                border = BorderStroke(1.dp, Color(0xFFDCE6F5)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Service3DBadgeIcon(
                            kind = Home3DIconKind.GST_CALCULATOR,
                            accent = LuxuryRoyalBlue,
                            modifier = Modifier.size(38.dp)
                        )
                        Column {
                            Text(
                                text = "Callback Fees, Razorpay & Live APIs",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = LuxuryNavyPrimary
                            )
                            Text(
                                text = "Direct connect is FREE • Configure Callback fees, Razorpay, Rent & Courts APIs",
                                style = MaterialTheme.typography.labelSmall,
                                color = LuxuryNavySecondary.copy(alpha = 0.72f)
                            )
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(
                            value = audioFeeText,
                            onValueChange = { audioFeeText = it.filter { ch -> ch.isDigit() }.take(5) },
                            label = { Text("Audio Callback (₹)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("admin_audio_fee_input")
                        )
                        OutlinedTextField(
                            value = videoFeeText,
                            onValueChange = { videoFeeText = it.filter { ch -> ch.isDigit() }.take(5) },
                            label = { Text("Video Callback (₹)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("admin_video_fee_input")
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "API Keys & Payment Credentials",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = LuxuryNavyPrimary
                        )
                        TextButton(
                            onClick = { showSecretKeys = !showSecretKeys },
                            modifier = Modifier.testTag("admin_toggle_keys_visibility")
                        ) {
                            Icon(
                                imageVector = if (showSecretKeys) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                contentDescription = if (showSecretKeys) "Hide API Keys" else "Show API Keys",
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (showSecretKeys) "Hide Keys" else "Reveal Keys",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    val keyVisualTransformation = if (showSecretKeys) {
                        VisualTransformation.None
                    } else {
                        PasswordVisualTransformation()
                    }

                    OutlinedTextField(
                        value = razorpayKeyId,
                        onValueChange = { razorpayKeyId = it.take(100) },
                        label = { Text("Razorpay Key ID (Live / Test)") },
                        placeholder = { Text("rzp_live_XXXXXXXXXXXXXX") },
                        visualTransformation = keyVisualTransformation,
                        trailingIcon = {
                            IconButton(onClick = { showSecretKeys = !showSecretKeys }) {
                                Icon(
                                    imageVector = if (showSecretKeys) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                    contentDescription = if (showSecretKeys) "Hide key" else "Show key"
                                )
                            }
                        },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("admin_razorpay_key_input")
                    )
                    OutlinedTextField(
                        value = razorpayLinkUrl,
                        onValueChange = { razorpayLinkUrl = it.take(240) },
                        label = { Text("Razorpay Payment Link / Checkout URL (HTTPS)") },
                        placeholder = { Text("https://rzp.io/l/vakeeldesk") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("admin_razorpay_link_input")
                    )
                    OutlinedTextField(
                        value = rentApiUrl,
                        onValueChange = { rentApiUrl = it.take(200) },
                        label = { Text("Rent Agreement API Base URL (HTTPS)") },
                        placeholder = { Text("https://api.yourdomain.com/v1/") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("admin_rent_api_url_input")
                    )
                    OutlinedTextField(
                        value = courtsApiUrl,
                        onValueChange = { courtsApiUrl = it.take(200) },
                        label = { Text("E-Courts API v17 Base URL (Optional override)") },
                        placeholder = { Text("https://apis.akshit.net/eciapi/17") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("admin_courts_api_url_input")
                    )
                    OutlinedTextField(
                        value = courtsApiKey,
                        onValueChange = { courtsApiKey = it.take(240) },
                        label = { Text("E-Courts API v17 Authorization Key") },
                        placeholder = { Text("Value for Authorization header") },
                        visualTransformation = keyVisualTransformation,
                        trailingIcon = {
                            IconButton(onClick = { showSecretKeys = !showSecretKeys }) {
                                Icon(
                                    imageVector = if (showSecretKeys) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                    contentDescription = if (showSecretKeys) "Hide key" else "Show key"
                                )
                            }
                        },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("admin_courts_api_key_input")
                    )
                    OutlinedTextField(
                        value = esahayakStampApiKey,
                        onValueChange = { esahayakStampApiKey = it.take(240) },
                        label = { Text("eSahayak Stamp API v2.1 Bearer Key") },
                        placeholder = { Text("sk_test_... (Sandbox) or sk_live_... (Live)") },
                        visualTransformation = keyVisualTransformation,
                        trailingIcon = {
                            IconButton(onClick = { showSecretKeys = !showSecretKeys }) {
                                Icon(
                                    imageVector = if (showSecretKeys) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                    contentDescription = if (showSecretKeys) "Hide key" else "Show key"
                                )
                            }
                        },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("admin_esahayak_stamp_key_input")
                    )
                    Button(
                        onClick = {
                            onSaveConfig(
                                audioFeeText.toLongOrNull() ?: 99L,
                                videoFeeText.toLongOrNull() ?: 499L,
                                rentApiUrl.trim(),
                                courtsApiUrl.trim(),
                                courtsApiKey.trim(),
                                esahayakStampApiKey.trim(),
                                razorpayKeyId.trim(),
                                razorpayLinkUrl.trim()
                            )
                        },
                        enabled = !isBusy,
                        colors = ButtonDefaults.buttonColors(containerColor = VakilGold, contentColor = VakilOnGold),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("admin_save_config_button")
                    ) {
                        Icon(Icons.Rounded.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Save Fees, Razorpay & API Config", fontWeight = FontWeight.ExtraBold)
                    }
                }
            }
        }

        // Services List Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        "Manage Services & Pricing",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = LuxuryNavyPrimary
                    )
                    Text(
                        "Tap Edit to update live prices instantly",
                        style = MaterialTheme.typography.labelSmall,
                        color = LuxuryNavySecondary.copy(alpha = 0.72f)
                    )
                }
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color.Transparent,
                    border = BorderStroke(1.dp, LuxuryGoldDeep.copy(alpha = 0.65f)),
                    modifier = Modifier
                        .luxuryBounceClick { onOpenAddService() }
                        .testTag("admin_add_service_button")
                ) {
                    Row(
                        modifier = Modifier
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(LuxuryGoldLight, LuxuryGold, Color(0xFFF5B700))
                                )
                            )
                            .padding(horizontal = 12.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, tint = VakilOnGold, modifier = Modifier.size(16.dp))
                        Text("Add New", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.ExtraBold, color = VakilOnGold)
                    }
                }
            }
        }

        items(managedServices, key = { it.id }) { svc ->
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = Color.White,
                shadowElevation = 2.dp,
                border = BorderStroke(1.dp, Color(0xFFDCE6F5)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(13.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                svc.title,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = LuxuryNavyPrimary
                            )
                            if (!svc.isActive) {
                                StatusPill(label = "HIDDEN", statusKey = "REJECTED")
                            }
                        }
                        Text(
                            text = "Start: ${formatInr(svc.startingPriceInr)} • Std: ${formatInr(svc.standardPriceInr)} • ${svc.turnaroundLabel}",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = LuxuryRoyalBlue
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = Color(0xFFF3F8FF),
                            border = BorderStroke(1.dp, LuxuryNavyPrimary.copy(alpha = 0.25f)),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .luxuryBounceClick { onEditService(svc) }
                                .testTag("admin_edit_svc_${svc.id}")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(Icons.Rounded.Edit, contentDescription = "Edit service", tint = LuxuryNavyPrimary, modifier = Modifier.size(14.dp))
                                Text("Edit", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = LuxuryNavyPrimary)
                            }
                        }
                        IconButton(
                            onClick = { onRequestDeleteService(svc) },
                            modifier = Modifier.testTag("admin_delete_svc_${svc.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Delete,
                                contentDescription = "Delete service",
                                tint = VakilCrimson,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }
        item { Spacer(modifier = Modifier.height(22.dp)) }
    }
}

@Composable
private fun AdminVerifyProfessionalsTab(
    professionals: List<ProfessionalProfileEntity>,
    selectedFilter: String,
    approvedCount: Int,
    pendingCount: Int,
    onSelectFilter: (String) -> Unit,
    onOpenAddExpert: () -> Unit,
    onEditExpert: (ProfessionalProfileEntity) -> Unit,
    onDeleteExpert: (ProfessionalProfileEntity) -> Unit,
    onApprove: (String) -> Unit,
    onReject: (String, String) -> Unit,
    onToggleTicketVerified: (String, Boolean) -> Unit,
    onToggleRecommended: (String, Boolean) -> Unit
) {
    val filtered = remember(professionals, selectedFilter) {
        if (selectedFilter == "ALL") professionals
        else professionals.filter { it.verificationStatus == selectedFilter }
    }

    LazyColumn(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Experts & Recommended Slider",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = LuxuryNavyPrimary
                    )
                    Text(
                        text = "Add ADV/CA/CS profiles with photo, charges & slider picks",
                        style = MaterialTheme.typography.labelSmall,
                        color = LuxuryNavySecondary.copy(alpha = 0.72f)
                    )
                }
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color.Transparent,
                    border = BorderStroke(1.dp, LuxuryGoldDeep.copy(alpha = 0.65f)),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .luxuryBounceClick { onOpenAddExpert() }
                        .testTag("admin_add_expert_button")
                ) {
                    Row(
                        modifier = Modifier
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(LuxuryGoldLight, LuxuryGold, Color(0xFFF5B700))
                                )
                            )
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, tint = VakilOnGold, modifier = Modifier.size(16.dp))
                        Text("Add Expert", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.ExtraBold, color = VakilOnGold)
                    }
                }
            }
        }

        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    LuxuryFilterChip(
                        selected = selectedFilter == "ALL",
                        onClick = { onSelectFilter("ALL") },
                        label = "All (${professionals.size})"
                    )
                }
                item {
                    LuxuryFilterChip(
                        selected = selectedFilter == "PENDING",
                        onClick = { onSelectFilter("PENDING") },
                        label = "Pending ($pendingCount)"
                    )
                }
                item {
                    LuxuryFilterChip(
                        selected = selectedFilter == "APPROVED",
                        onClick = { onSelectFilter("APPROVED") },
                        label = "Verified ($approvedCount)"
                    )
                }
                item {
                    LuxuryFilterChip(
                        selected = selectedFilter == "REJECTED",
                        onClick = { onSelectFilter("REJECTED") },
                        label = "Rejected"
                    )
                }
            }
        }

        if (filtered.isEmpty()) {
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = Color.White,
                    border = BorderStroke(1.dp, Color(0xFFDCE6F5)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "No ADV / CA / CS profiles in this filter.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = LuxuryNavySecondary.copy(alpha = 0.75f),
                        modifier = Modifier.padding(24.dp)
                    )
                }
            }
        } else {
            items(filtered, key = { it.id }) { pro ->
                val roleLabel = ExpertRole.fromKey(pro.role).label
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = Color.White,
                    shadowElevation = 3.dp,
                    border = BorderStroke(1.dp, Color(0xFFDCE6F5)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_pro_card_${pro.id}")
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                UploadedPhotoAvatar(
                                    photoPath = pro.photoPath,
                                    fallbackMonogram = pro.name.trim().take(2).uppercase().ifBlank { "VD" },
                                    contentDescription = pro.name,
                                    size = 46.dp,
                                    cornerRadius = 12.dp
                                )
                                Column {
                                    Text(
                                        pro.name,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = LuxuryNavyPrimary
                                    )
                                    Text(
                                        "$roleLabel • ${pro.experienceYears} yrs • ${pro.city}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = LuxuryNavySecondary.copy(alpha = 0.75f)
                                    )
                                }
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                StatusPill(
                                    label = VerificationStatus.fromKey(pro.verificationStatus).label,
                                    statusKey = pro.verificationStatus
                                )
                                IconButton(
                                    onClick = { onEditExpert(pro) },
                                    modifier = Modifier.testTag("admin_edit_pro_${pro.id}")
                                ) {
                                    Icon(Icons.Rounded.Edit, contentDescription = "Edit expert", tint = LuxuryNavyPrimary, modifier = Modifier.size(18.dp))
                                }
                                IconButton(
                                    onClick = { onDeleteExpert(pro) },
                                    modifier = Modifier.testTag("admin_delete_pro_${pro.id}")
                                ) {
                                    Icon(Icons.Rounded.Delete, contentDescription = "Delete expert", tint = VakilCrimson, modifier = Modifier.size(18.dp))
                                }
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Color(0xFFF6F9FF),
                            border = BorderStroke(1.dp, Color(0xFFE5ECF6)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Text(
                                    "Reg / License ID: ${pro.licenseNumber}",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = LuxuryNavyPrimary
                                )
                                Text("Credentials: ${pro.credentials}", style = MaterialTheme.typography.bodySmall)
                                Text("Practice: ${pro.practiceArea}", style = MaterialTheme.typography.bodySmall)
                                if (pro.chargesLabel.isNotBlank()) {
                                    Text(
                                        "Charges: ${pro.chargesLabel}",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = LuxuryRoyalBlue
                                    )
                                }
                                if (pro.phone.isNotBlank() || pro.email.isNotBlank()) {
                                    Text(
                                        "Contact: ${pro.phone} • ${pro.email}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = LuxuryNavySecondary.copy(alpha = 0.72f)
                                    )
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            if (pro.verificationStatus != VerificationStatus.APPROVED.key) {
                                Button(
                                    onClick = { onApprove(pro.id) },
                                    colors = ButtonDefaults.buttonColors(containerColor = VakilEmerald, contentColor = Color.White),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("admin_approve_${pro.id}")
                                ) {
                                    Icon(Icons.Rounded.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Verify & Approve", fontWeight = FontWeight.Bold)
                                }
                            }
                            if (pro.verificationStatus != VerificationStatus.REJECTED.key) {
                                OutlinedButton(
                                    onClick = { onReject(pro.id, "Credentials could not be verified.") },
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, VakilCrimson.copy(alpha = 0.6f)),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("admin_reject_${pro.id}")
                                ) {
                                    Icon(Icons.Rounded.Close, contentDescription = null, tint = VakilCrimson, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = if (pro.verificationStatus == VerificationStatus.APPROVED.key) "Revoke" else "Reject",
                                        color = VakilCrimson,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }

                        if (pro.verificationStatus == VerificationStatus.APPROVED.key) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (pro.isRecommended) Color(0xFFFFFBEB) else Color(0xFFF8FAFC),
                                border = BorderStroke(
                                    1.dp,
                                    if (pro.isRecommended) LuxuryGold.copy(alpha = 0.65f) else Color(0xFFE2E8F0)
                                ),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 6.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "Home Recommended Experts Slider",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = LuxuryNavyPrimary
                                        )
                                        Text(
                                            text = "Show in Home horizontal expert cards",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = LuxuryNavySecondary.copy(alpha = 0.72f)
                                        )
                                    }
                                    Switch(
                                        checked = pro.isRecommended,
                                        onCheckedChange = { checked -> onToggleRecommended(pro.id, checked) },
                                        modifier = Modifier.testTag("admin_recommended_toggle_${pro.id}")
                                    )
                                }
                            }

                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (pro.isTicketVerified) Color(0xFFECFDF5) else Color(0xFFF8FAFC),
                                border = BorderStroke(
                                    1.dp,
                                    if (pro.isTicketVerified) VakilEmerald.copy(alpha = 0.5f) else Color(0xFFE2E8F0)
                                ),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 6.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "Verified Ticket Advocate Spotlight",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = if (pro.isTicketVerified) Color(0xFF065F46) else LuxuryNavyPrimary
                                        )
                                        Text(
                                            text = "Feature on Traffic Challan & Ticket desk",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = LuxuryNavySecondary.copy(alpha = 0.72f)
                                        )
                                    }
                                    Switch(
                                        checked = pro.isTicketVerified,
                                        onCheckedChange = { checked -> onToggleTicketVerified(pro.id, checked) },
                                        modifier = Modifier.testTag("admin_ticket_toggle_${pro.id}")
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
        item { Spacer(modifier = Modifier.height(22.dp)) }
    }
}

@Composable
private fun AdminOrdersOverviewTab(
    applications: List<ServiceApplication>,
    consultations: List<ExpertConsultation>,
    visitingCards: List<VisitingCardEntity>,
    onAdvanceApplication: (ServiceApplication) -> Unit,
    onCancelApplication: (String) -> Unit,
    onDeleteApplication: (String) -> Unit,
    onCompleteConsultation: (String) -> Unit,
    onCancelConsultation: (String) -> Unit,
    onDeleteConsultation: (String) -> Unit,
    onOpenVisitingCardCreator: () -> Unit,
    onDeleteVisitingCard: (String) -> Unit
) {
    val context = androidx.compose.ui.platform.LocalContext.current

    LazyColumn(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            LuxuryDarkSummaryBanner {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceAround
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            "${applications.size}",
                            style = MaterialTheme.typography.headlineSmall,
                            color = LuxuryGold,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text("Service Orders", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.82f))
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            "${consultations.size}",
                            style = MaterialTheme.typography.headlineSmall,
                            color = LuxuryGold,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text("Booked Calls", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.82f))
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        val totalRev = applications.sumOf { it.amountInr } + consultations.sumOf { it.feeInr }
                        Text(
                            formatInr(totalRev),
                            style = MaterialTheme.typography.headlineSmall,
                            color = LuxuryGold,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text("Order Value", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.82f))
                    }
                }
            }
        }

        if (applications.isEmpty()) {
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = Color.White,
                    border = BorderStroke(1.dp, Color(0xFFDCE6F5)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "No client service orders yet. New Court Marriage, Rent Agreement, Challan, and filing requests will appear here.",
                        style = MaterialTheme.typography.bodySmall,
                        color = LuxuryNavySecondary.copy(alpha = 0.76f),
                        modifier = Modifier.padding(18.dp)
                    )
                }
            }
        } else {
            items(applications, key = { it.id }) { app ->
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = Color.White,
                    shadowElevation = 3.dp,
                    border = BorderStroke(1.dp, Color(0xFFDCE6F5)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                "${app.referenceCode} • ${app.serviceTitle}",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = LuxuryNavyPrimary,
                                modifier = Modifier.weight(1f)
                            )
                            StatusPill(label = app.status.replace('_', ' '), statusKey = app.status)
                        }
                        Text(
                            "${app.businessName} • ${app.phone} • ${formatInr(app.amountInr)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = LuxuryNavySecondary
                        )
                        if (!app.assignedAdvocateName.isNullOrBlank()) {
                            Text(
                                text = "Assigned Expert: ${app.assignedAdvocateName}",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = VakilEmerald
                            )
                        }
                        if (!app.notes.isNullOrBlank()) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Color(0xFFF6F9FF))
                                    .padding(8.dp)
                            ) {
                                Text(
                                    app.notes,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = LuxuryNavySecondary.copy(alpha = 0.78f)
                                )
                            }
                        }
                        HorizontalDivider(color = Color(0xFFE5ECF6), modifier = Modifier.padding(vertical = 2.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            if (app.status != "COMPLETED" && app.status != "CANCELLED") {
                                Button(
                                    onClick = { onAdvanceApplication(app) },
                                    colors = ButtonDefaults.buttonColors(containerColor = LuxuryNavyPrimary, contentColor = LuxuryGold),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                ) {
                                    Text("Advance", fontWeight = FontWeight.ExtraBold)
                                }
                                OutlinedButton(
                                    onClick = { onCancelApplication(app.id) },
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, VakilCrimson.copy(alpha = 0.55f)),
                                    modifier = Modifier.height(48.dp)
                                ) {
                                    Text("Cancel", color = VakilCrimson, fontWeight = FontWeight.Bold)
                                }
                            }
                            IconButton(
                                onClick = { onDeleteApplication(app.id) },
                                modifier = Modifier.size(48.dp)
                            ) {
                                Icon(Icons.Rounded.Delete, contentDescription = "Delete order ${app.referenceCode}", tint = VakilCrimson)
                            }
                        }
                    }
                }
            }
        }

        // Booked Consultations Control
        item {
            Text(
                text = "Booked Consultations (${consultations.size})",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.ExtraBold,
                color = LuxuryNavyPrimary,
                modifier = Modifier.padding(top = 6.dp)
            )
        }
        if (consultations.isEmpty()) {
            item {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color.White,
                    border = BorderStroke(1.dp, Color(0xFFDCE6F5)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "No booked audio/video calls yet.",
                        style = MaterialTheme.typography.bodySmall,
                        color = LuxuryNavySecondary.copy(alpha = 0.72f),
                        modifier = Modifier.padding(14.dp)
                    )
                }
            }
        } else {
            items(consultations, key = { "c_${it.id}" }) { c ->
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = Color.White,
                    border = BorderStroke(1.dp, Color(0xFFDCE6F5)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${c.expertName} • ${c.consultationMode}",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = LuxuryNavyPrimary,
                                modifier = Modifier.weight(1f)
                            )
                            StatusPill(label = c.status, statusKey = c.status)
                        }
                        Text(
                            text = "${c.scheduledDate} • ${c.scheduledSlot} • ${formatInr(c.feeInr)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = LuxuryNavySecondary
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            if (c.status == "SCHEDULED") {
                                Button(
                                    onClick = { onCompleteConsultation(c.id) },
                                    colors = ButtonDefaults.buttonColors(containerColor = VakilEmerald, contentColor = Color.White),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.weight(1f).height(48.dp)
                                ) {
                                    Text("Complete", fontWeight = FontWeight.Bold)
                                }
                                OutlinedButton(
                                    onClick = { onCancelConsultation(c.id) },
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.height(48.dp)
                                ) {
                                    Text("Cancel", color = VakilCrimson, fontWeight = FontWeight.Bold)
                                }
                            }
                            IconButton(
                                onClick = { onDeleteConsultation(c.id) },
                                modifier = Modifier.size(48.dp)
                            ) {
                                Icon(Icons.Rounded.Delete, contentDescription = "Delete consultation ${c.expertName}", tint = VakilCrimson)
                            }
                        }
                    }
                }
            }
        }

        // Partner Digital Visiting Cards Management
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Partner Visiting Cards (${visitingCards.size})",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = LuxuryNavyPrimary,
                    modifier = Modifier.weight(1f)
                )
                Button(
                    onClick = onOpenVisitingCardCreator,
                    colors = ButtonDefaults.buttonColors(containerColor = LuxuryNavyPrimary, contentColor = LuxuryGold),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("admin_open_visiting_cards_btn")
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Create Card", fontWeight = FontWeight.ExtraBold)
                }
            }
        }
        items(visitingCards, key = { "vc_${it.id}" }) { card ->
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = Color.White,
                border = BorderStroke(1.dp, LuxuryGold.copy(alpha = 0.55f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    UploadedPhotoAvatar(
                        photoPath = card.photoPath,
                        fallbackMonogram = card.fullName.take(2).uppercase().ifBlank { "VD" },
                        contentDescription = card.fullName,
                        size = 44.dp,
                        cornerRadius = 12.dp
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(card.fullName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = LuxuryNavyPrimary)
                        Text("${card.designation} • ${card.cityCourt}", style = MaterialTheme.typography.labelSmall, color = LuxuryNavySecondary.copy(alpha = 0.78f))
                    }
                    TextButton(
                        onClick = { shareVisitingCardToWhatsApp(context, card.toVisitingCardData()) },
                        modifier = Modifier.height(48.dp)
                    ) {
                        Text("WhatsApp", fontWeight = FontWeight.Bold, color = VakilEmerald)
                    }
                    IconButton(
                        onClick = { onDeleteVisitingCard(card.id) },
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(Icons.Rounded.Delete, contentDescription = "Delete card ${card.fullName}", tint = VakilCrimson)
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(22.dp)) }
    }
}

@Composable
private fun EditServicePricingDialog(
    service: ManagedServiceEntity,
    onDismiss: () -> Unit,
    onSave: (title: String, startPrice: Long, stdPrice: Long, turnaround: String, isActive: Boolean, requiredDocsCsv: String) -> Unit
) {
    var title by remember { mutableStateOf(service.title) }
    var startPrice by remember { mutableStateOf(service.startingPriceInr.toString()) }
    var stdPrice by remember { mutableStateOf(service.standardPriceInr.toString()) }
    var turnaround by remember { mutableStateOf(service.turnaroundLabel) }
    var requiredDocsText by remember {
        mutableStateOf(service.requiredDocsCsv.replace("|", "\n"))
    }
    var isActive by remember { mutableStateOf(service.isActive) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Update Service, Price & Docs", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it.take(120) },
                    label = { Text("Service Title") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = startPrice,
                        onValueChange = { startPrice = it.filter { ch -> ch.isDigit() }.take(7) },
                        label = { Text("Starter (₹)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = stdPrice,
                        onValueChange = { stdPrice = it.filter { ch -> ch.isDigit() }.take(7) },
                        label = { Text("Standard (₹)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                OutlinedTextField(
                    value = turnaround,
                    onValueChange = { turnaround = it.take(40) },
                    label = { Text("Turnaround Time") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = requiredDocsText,
                    onValueChange = { requiredDocsText = it.take(400) },
                    label = { Text("Required Documents (one per line)") },
                    placeholder = { Text("PAN & Aadhaar\nAddress Proof\nPassport Photo") },
                    minLines = 2,
                    maxLines = 4,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Visible to Clients", style = MaterialTheme.typography.bodyMedium)
                    Switch(checked = isActive, onCheckedChange = { isActive = it })
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val normalizedDocs = requiredDocsText
                        .split("\n", "|", ",")
                        .map { it.trim() }
                        .filter { it.isNotEmpty() }
                        .joinToString("|")
                    onSave(
                        title,
                        startPrice.toLongOrNull() ?: service.startingPriceInr,
                        stdPrice.toLongOrNull() ?: service.standardPriceInr,
                        turnaround,
                        isActive,
                        normalizedDocs
                    )
                },
                colors = ButtonDefaults.buttonColors(containerColor = VakilGold, contentColor = VakilOnGold)
            ) {
                Text("Save", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AddNewServiceDialog(
    onDismiss: () -> Unit,
    onAdd: (String, String, ServiceCategory, Long, Long, String, String, String) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var subtitle by remember { mutableStateOf("") }
    var category by remember { mutableStateOf(ServiceCategory.COURT_PERSONAL) }
    var startPrice by remember { mutableStateOf("999") }
    var stdPrice by remember { mutableStateOf("1999") }
    var govtNote by remember { mutableStateOf("Fixed professional fee") }
    var turnaround by remember { mutableStateOf("2–3 Days") }
    var requiredDocsText by remember { mutableStateOf("PAN & Aadhaar\nAddress Proof\nSupporting Affidavit") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add New Legal / CA Service", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it.take(120) },
                    label = { Text("Service Title *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = subtitle,
                    onValueChange = { subtitle = it.take(200) },
                    label = { Text("Short Description") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    ServiceCategory.entries.forEach { cat ->
                        FilterChip(selected = category == cat, onClick = { category = cat }, label = { Text(cat.shortLabel) })
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = startPrice,
                        onValueChange = { startPrice = it.filter { ch -> ch.isDigit() }.take(7) },
                        label = { Text("Starter (₹)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = stdPrice,
                        onValueChange = { stdPrice = it.filter { ch -> ch.isDigit() }.take(7) },
                        label = { Text("Standard (₹)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                OutlinedTextField(
                    value = turnaround,
                    onValueChange = { turnaround = it.take(40) },
                    label = { Text("Turnaround") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = requiredDocsText,
                    onValueChange = { requiredDocsText = it.take(400) },
                    label = { Text("Required Documents (one per line)") },
                    minLines = 2,
                    maxLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (title.trim().isNotEmpty()) {
                        val normalizedDocs = requiredDocsText
                            .split("\n", "|", ",")
                            .map { it.trim() }
                            .filter { it.isNotEmpty() }
                            .joinToString("|")
                        onAdd(
                            title.trim(),
                            subtitle.trim(),
                            category,
                            startPrice.toLongOrNull() ?: 999L,
                            stdPrice.toLongOrNull() ?: 1999L,
                            govtNote,
                            turnaround,
                            normalizedDocs
                        )
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = VakilGold, contentColor = VakilOnGold)
            ) {
                Text("Publish", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
