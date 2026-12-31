package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.local.HouseholdEntity
import com.example.ui.AppRoute
import com.example.ui.AppViewModel
import com.example.ui.screens.AboutScreen
import com.example.ui.screens.CensusDrawerContent
import com.example.ui.screens.CensusHouseEntryScreen
import com.example.ui.screens.ChangePasswordScreen
import com.example.ui.screens.DeviceCheckScreen
import com.example.ui.screens.DownloadEbMapScreen
import com.example.ui.screens.EbDashboardScreen
import com.example.ui.screens.EbLocationHomeScreen
import com.example.ui.screens.EbSummaryScreen
import com.example.ui.screens.EnumeratorSignatureScreen
import com.example.ui.screens.HelpScreen
import com.example.ui.screens.HouseholdListUpdateScreen
import com.example.ui.screens.HouselessScreen
import com.example.ui.screens.ImportantNoticeScreen
import com.example.ui.screens.KeyboardLanguageScreen
import com.example.ui.screens.LanguageSelectionScreen
import com.example.ui.screens.LoginRegisterScreen
import com.example.ui.screens.LogoutConfirmDialog
import com.example.ui.screens.MarkCompleteScreen
import com.example.ui.screens.MemberBasicQ1To6Screen
import com.example.ui.screens.MemberListScreen
import com.example.ui.screens.MemberSummaryScreen
import com.example.ui.screens.OtpVerificationScreen
import com.example.ui.screens.PasswordVerifyScreen
import com.example.ui.screens.PinLoginScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.QuestionFormScreen
import com.example.ui.screens.RemainingWorkSummaryScreen
import com.example.ui.screens.RespondentSignatureScreen
import com.example.ui.screens.RevisionalRoundScreen
import com.example.ui.screens.SelfEnumerationScreen
import com.example.ui.screens.SetPinScreen
import com.example.ui.screens.SupervisorModuleScreen
import com.example.ui.screens.SyncScreen
import androidx.compose.runtime.CompositionLocalProvider
import com.example.ui.i18n.AppLang
import com.example.ui.i18n.LocalAppLanguage
import com.example.ui.theme.CensusTrainingTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    private val viewModel: AppViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CensusPeTrainingApp(viewModel)
        }
    }
}

@Composable
fun CensusPeTrainingApp(viewModel: AppViewModel) {
    val route by viewModel.route.collectAsStateWithLifecycle()
    val account by viewModel.currentAccount.collectAsStateWithLifecycle()
    val bgChoice by viewModel.bgChoice.collectAsStateWithLifecycle()
    val pendingAuth by viewModel.pendingAuth.collectAsStateWithLifecycle()
    val ebs by viewModel.ebs.collectAsStateWithLifecycle()
    val selectedEbId by viewModel.selectedEbId.collectAsStateWithLifecycle()
    val households by viewModel.households.collectAsStateWithLifecycle()
    val allUserHouseholds by viewModel.allUserHouseholds.collectAsStateWithLifecycle()
    val allUserMembers by viewModel.allUserMembers.collectAsStateWithLifecycle()
    val selfEnumerations by viewModel.selfEnumerations.collectAsStateWithLifecycle()
    val householdDraft by viewModel.householdDraft.collectAsStateWithLifecycle()
    val houselessRecords by viewModel.houselessRecords.collectAsStateWithLifecycle()
    val revisionalLogs by viewModel.revisionalLogs.collectAsStateWithLifecycle()
    val syncLogs by viewModel.syncLogs.collectAsStateWithLifecycle()
    val isSyncing by viewModel.isSyncing.collectAsStateWithLifecycle()
    val lastSyncResult by viewModel.lastSyncResult.collectAsStateWithLifecycle()
    val toastMessage by viewModel.toastMessage.collectAsStateWithLifecycle()

    val currentEb = remember(ebs, selectedEbId) {
        ebs.firstOrNull { it.ebId == selectedEbId } ?: ebs.firstOrNull()
    }
    val appLang = remember(account?.language) {
        AppLang.fromLabel(account?.language)
    }
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    var showLogoutDialog by remember { mutableStateOf(false) }

    val drawerEnabled = route == AppRoute.EbLocationHome || route == AppRoute.EbDashboard

    LaunchedEffect(toastMessage) {
        toastMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearMessage()
        }
    }

    CompositionLocalProvider(LocalAppLanguage provides appLang) {
    CensusTrainingTheme(backgroundChoice = bgChoice) {
        ModalNavigationDrawer(
            drawerState = drawerState,
            gesturesEnabled = drawerEnabled,
            drawerContent = {
                CensusDrawerContent(
                    account = account,
                    downloadedSeCount = selfEnumerations.size,
                    onNavigate = { target ->
                        scope.launch { drawerState.close() }
                        viewModel.navigateTo(target)
                    },
                    onLogoutClick = {
                        scope.launch { drawerState.close() }
                        showLogoutDialog = true
                    }
                )
            }
        ) {
            Scaffold(
                snackbarHost = { SnackbarHost(snackbarHostState) }
            ) { _ ->
                Box(modifier = Modifier.fillMaxSize()) {
                    when (val r = route) {
                        // Auth flow — starts directly from Login/Register (NO Splash Screen per user instruction)
                        AppRoute.LoginRegister -> LoginRegisterScreen(
                            currentBgChoice = bgChoice,
                            onBgChoiceChanged = { viewModel.setBgChoice(it) },
                            onSubmit = { username, fullName, mobile, password, role, theme, onErr ->
                                viewModel.startAuthFromLoginRegister(username, fullName, mobile, password, role, theme, onErr)
                            }
                        )
                        AppRoute.OtpVerification -> OtpVerificationScreen(
                            username = pendingAuth.username,
                            onBack = { viewModel.navigateBack() },
                            onVerified = { viewModel.onOtpVerified() }
                        )
                        AppRoute.LanguageSelection -> LanguageSelectionScreen(
                            onBack = { viewModel.navigateBack() },
                            onConfirmLanguage = { lang -> viewModel.completeLanguageAndCreateAccount(lang) }
                        )
                        AppRoute.PasswordVerify -> PasswordVerifyScreen(
                            languageBadge = account?.language ?: "বাংলা",
                            onCancel = { viewModel.navigateBack() },
                            onVerify = { pass, onErr -> viewModel.verifyLoginPassword(pass, onErr) }
                        )
                        AppRoute.SetPin -> SetPinScreen(
                            onCancel = { viewModel.logout() },
                            onSavePin = { pin -> viewModel.saveUserPin(pin) }
                        )
                        AppRoute.PinLogin -> PinLoginScreen(
                            username = account?.username.orEmpty(),
                            onUnlock = { pin, onErr -> viewModel.unlockWithPin(pin, onErr) },
                            onSwitchAccount = { viewModel.switchAccountFromPinScreen() }
                        )
                        AppRoute.ImportantNotice -> ImportantNoticeScreen(
                            onAccepted = { viewModel.acceptImportantNotice() }
                        )

                        // Home & EB Dashboard
                        AppRoute.EbLocationHome -> EbLocationHomeScreen(
                            account = account,
                            ebs = ebs,
                            selectedEb = currentEb,
                            onOpenMenu = { scope.launch { drawerState.open() } },
                            onRefresh = { viewModel.refreshSelectedEb() },
                            onSelectEb = { viewModel.selectEb(it) },
                            onCreateEb = { viewModel.createOrUpdateEb(it) },
                            onStartEnumeration = { viewModel.navigateTo(AppRoute.EbDashboard) }
                        )
                        AppRoute.EbDashboard -> EbDashboardScreen(
                            eb = currentEb,
                            onBack = { viewModel.navigateTo(AppRoute.EbLocationHome) },
                            onOpenMenu = { scope.launch { drawerState.open() } },
                            onNewHousehold = { viewModel.startNewHouseholdDraft() },
                            onNavigate = { target -> viewModel.navigateTo(target) }
                        )
                        AppRoute.HouseholdListUpdate -> HouseholdListUpdateScreen(
                            households = households,
                            members = allUserMembers,
                            onBack = { viewModel.navigateBack() },
                            onAddNew = { viewModel.startNewHouseholdDraft() },
                            onEditHousehold = { hh -> viewModel.editExistingHouseholdDraft(hh) },
                            onOpenMembers = { hhId -> viewModel.navigateTo(AppRoute.MemberList(hhId)) },
                            onDeleteHousehold = { hh -> viewModel.deleteHousehold(hh) }
                        )
                        AppRoute.EbSummary -> EbSummaryScreen(
                            eb = currentEb,
                            households = households,
                            members = allUserMembers,
                            houselessCount = houselessRecords.size,
                            onBack = { viewModel.navigateBack() }
                        )
                        AppRoute.RemainingWorkSummary -> RemainingWorkSummaryScreen(
                            households = households,
                            onBack = { viewModel.navigateBack() },
                            onOpenHousehold = { hhId -> viewModel.navigateTo(AppRoute.MemberList(hhId)) }
                        )
                        AppRoute.SyncScreen -> SyncScreen(
                            isCloudConfigured = viewModel.cloudSyncManager.isFirebaseConfigured(),
                            isSyncing = isSyncing,
                            pendingCount = households.count { it.status == HouseholdEntity.STATUS_COMPLETE },
                            lastResult = lastSyncResult,
                            logs = syncLogs,
                            onBack = { viewModel.navigateBack() },
                            onTriggerSync = { viewModel.triggerSync() }
                        )
                        AppRoute.MarkComplete -> MarkCompleteScreen(
                            eb = currentEb,
                            incompleteCount = households.count { it.status == HouseholdEntity.STATUS_INCOMPLETE },
                            onBack = { viewModel.navigateBack() },
                            onCompleteEb = { sig -> viewModel.completeEb(sig) }
                        )

                        // Enumeration Workflow
                        AppRoute.CensusHouseEntry -> CensusHouseEntryScreen(
                            eb = currentEb,
                            existingHouseholds = households,
                            draft = householdDraft,
                            onDraftChange = { transform -> viewModel.updateHouseholdDraft(transform) },
                            onGetNextNewCensusHouse = { viewModel.getNextNewCensusHouseNo() },
                            onBack = { viewModel.navigateBack() },
                            onSaveNonResidential = { d -> viewModel.saveNonResidentialOrVacantHousehold(d) },
                            onProceedToSelfEnum = { viewModel.navigateTo(AppRoute.SelfEnumeration) }
                        )
                        AppRoute.SelfEnumeration -> SelfEnumerationScreen(
                            draft = householdDraft,
                            seList = selfEnumerations,
                            onBack = { viewModel.navigateBack() },
                            onContinue = { hasSe, seId -> viewModel.proceedFromSelfEnumeration(hasSe, seId) },
                            onConfirmMatchedSe = { seId -> viewModel.confirmMatchedSelfEnumeration(seId) }
                        )
                        is AppRoute.MemberList -> {
                            val hh = households.firstOrNull { it.householdId == r.householdId }
                            val hhMembers = allUserMembers.filter { it.householdId == r.householdId }
                            MemberListScreen(
                                household = hh,
                                members = hhMembers,
                                onBack = { viewModel.navigateBack() },
                                onAddMember = { viewModel.navigateTo(AppRoute.MemberBasicQ1To6(r.householdId, null)) },
                                onEditBasic = { mId -> viewModel.navigateTo(AppRoute.MemberBasicQ1To6(r.householdId, mId)) },
                                onOpenQuestions = { mId -> viewModel.navigateTo(AppRoute.MemberQuestionsQ7To40(r.householdId, mId, 0)) },
                                onDeleteMember = { m -> viewModel.deleteMember(m) },
                                onOpenSummaryAndSign = { viewModel.navigateTo(AppRoute.RespondentSignature(r.householdId)) }
                            )
                        }
                        is AppRoute.MemberBasicQ1To6 -> {
                            val hh = households.firstOrNull { it.householdId == r.householdId }
                            val hhMembers = allUserMembers.filter { it.householdId == r.householdId }
                            val existing = r.memberId?.let { id -> hhMembers.firstOrNull { it.memberId == id } }
                            MemberBasicQ1To6Screen(
                                household = hh,
                                householdId = r.householdId,
                                ownerUserId = account?.userId.orEmpty(),
                                existingMember = existing,
                                allMembers = hhMembers,
                                initialSerial = r.initialSerial,
                                onBack = { viewModel.navigateBack() },
                                onHome = { viewModel.goHome() },
                                onSave = { member ->
                                    viewModel.saveMember(member) {
                                        viewModel.navigateTo(AppRoute.MemberQuestionsQ7To40(r.householdId, member.memberId, 0))
                                    }
                                },
                                onSaveAndReturnToList = { member ->
                                    viewModel.saveMember(member) {}
                                },
                                onProceedToList = {
                                    viewModel.navigateTo(AppRoute.MemberList(r.householdId))
                                },
                                onNotify = { msg -> viewModel.showMessage(msg) }
                            )
                        }
                        is AppRoute.MemberQuestionsQ7To40 -> {
                            val hh = households.firstOrNull { it.householdId == r.householdId }
                            val hhMembers = allUserMembers.filter { it.householdId == r.householdId }
                            val target = hhMembers.firstOrNull { it.memberId == r.memberId }
                            QuestionFormScreen(
                                household = hh,
                                initialMember = target,
                                allMembers = hhMembers,
                                initialStep = r.initialStep,
                                onBack = { viewModel.navigateBack() },
                                onHome = { viewModel.goHome() },
                                onSaveMember = { m, cb -> viewModel.saveMember(m, cb) },
                                onOpenSummary = { hhId, mId -> viewModel.navigateTo(AppRoute.MemberSummary(hhId, mId)) }
                            )
                        }
                        is AppRoute.MemberSummary -> {
                            val hh = households.firstOrNull { it.householdId == r.householdId }
                            val hhMembers = allUserMembers.filter { it.householdId == r.householdId }
                            val target = hhMembers.firstOrNull { it.memberId == r.memberId }
                            MemberSummaryScreen(
                                household = hh,
                                member = target,
                                allMembers = hhMembers,
                                onBack = { viewModel.navigateBack() },
                                onEditMember = { viewModel.navigateTo(AppRoute.MemberQuestionsQ7To40(r.householdId, r.memberId, 0)) },
                                onAddNextMember = { viewModel.navigateTo(AppRoute.MemberBasicQ1To6(r.householdId, null)) },
                                onOpenMemberList = { viewModel.navigateTo(AppRoute.MemberList(r.householdId)) },
                                onOpenIncompleteMember = { nextId -> viewModel.navigateTo(AppRoute.MemberQuestionsQ7To40(r.householdId, nextId, 0)) },
                                onProceedToSignature = { viewModel.navigateTo(AppRoute.RespondentSignature(r.householdId)) },
                                onSwitchMember = { targetId -> viewModel.navigateTo(AppRoute.MemberSummary(r.householdId, targetId)) }
                            )
                        }
                        is AppRoute.RespondentSignature -> {
                            val hh = households.firstOrNull { it.householdId == r.householdId }
                            val hhMembers = allUserMembers.filter { it.householdId == r.householdId }
                            RespondentSignatureScreen(
                                household = hh,
                                members = hhMembers,
                                onBack = { viewModel.navigateBack() },
                                onSave = { name, serial, isWitness, sig, note ->
                                    viewModel.saveRespondentSignature(r.householdId, name, serial, isWitness, sig, note)
                                }
                            )
                        }
                        is AppRoute.EnumeratorSignature -> {
                            val hh = households.firstOrNull { it.householdId == r.householdId }
                            EnumeratorSignatureScreen(
                                household = hh,
                                onBack = { viewModel.navigateBack() },
                                onComplete = { sig -> viewModel.saveEnumeratorSignatureAndComplete(r.householdId, sig) }
                            )
                        }

                        // Special Modules
                        AppRoute.Houseless -> HouselessScreen(
                            eb = currentEb,
                            ownerUserId = account?.userId.orEmpty(),
                            records = houselessRecords,
                            onBack = { viewModel.navigateBack() },
                            onSave = { viewModel.saveHouseless(it) },
                            onDelete = { viewModel.deleteHouseless(it) }
                        )
                        AppRoute.RevisionalRound -> RevisionalRoundScreen(
                            households = households,
                            allMembers = allUserMembers,
                            logs = revisionalLogs,
                            onBack = { viewModel.navigateBack() },
                            onAddNewHousehold = { viewModel.startNewHouseholdDraft() },
                            onOpenHouseholdMembers = { hhId -> viewModel.navigateTo(AppRoute.MemberList(hhId)) },
                            onMarkDeceased = { m, reason, note -> viewModel.markMemberDeceased(m, reason, note) },
                            onAddLog = { type, reason, note, hhId -> viewModel.addRevisionalLog(type, reason, note, hhId) }
                        )
                        AppRoute.SupervisorModule -> SupervisorModuleScreen(
                            eb = currentEb,
                            households = households,
                            allMembers = allUserMembers,
                            onBack = { viewModel.navigateBack() },
                            onVerifyHousehold = { hh, remark, sig -> viewModel.verifyHouseholdAsSupervisor(hh, remark, sig) }
                        )

                        // Navigation Drawer Screens
                        AppRoute.Profile -> ProfileScreen(
                            account = account,
                            totalEbs = ebs.size,
                            totalHouseholds = allUserHouseholds.size,
                            totalMembers = allUserMembers.count { !it.isDeletedInRevisional },
                            onBack = { viewModel.navigateBack() },
                            onSave = { name, mobile, role, theme ->
                                viewModel.updateProfileDetails(name, mobile, role, theme)
                            }
                        )
                        AppRoute.About -> AboutScreen(
                            isFirebaseConfigured = viewModel.cloudSyncManager.isFirebaseConfigured(),
                            onBack = { viewModel.navigateBack() }
                        )
                        AppRoute.ChangePassword -> ChangePasswordScreen(
                            onBack = { viewModel.navigateBack() },
                            onChangePassword = { oldP, newP, cb -> viewModel.changePassword(oldP, newP, cb) }
                        )
                        AppRoute.DownloadEbMap -> DownloadEbMapScreen(
                            eb = currentEb,
                            households = households,
                            onBack = { viewModel.navigateBack() },
                            onDownloadMap = { viewModel.downloadEbMap(it) }
                        )
                        AppRoute.DeviceCheck -> DeviceCheckScreen(onBack = { viewModel.navigateBack() })
                        AppRoute.Help -> HelpScreen(onBack = { viewModel.navigateBack() })
                        AppRoute.KeyboardLanguageGuide -> KeyboardLanguageScreen(onBack = { viewModel.navigateBack() })
                    }
                }
            }
        }
    }

    if (showLogoutDialog) {
        LogoutConfirmDialog(
            onDismiss = { showLogoutDialog = false },
            onConfirm = {
                showLogoutDialog = false
                viewModel.logout()
            }
        )
    }
    }
}
