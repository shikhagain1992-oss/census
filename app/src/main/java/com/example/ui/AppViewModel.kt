package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppDatabase
import com.example.data.local.EnumerationBlockEntity
import com.example.data.local.HouseholdEntity
import com.example.data.local.HouseholdMemberEntity
import com.example.data.local.HouselessRecordEntity
import com.example.data.local.RevisionalLogEntity
import com.example.data.local.SelfEnumerationEntity
import com.example.data.local.SyncLogEntity
import com.example.data.local.TrainingAccountEntity
import com.example.data.repository.TrainingRepository
import com.example.data.sync.CloudSyncManager
import com.example.data.sync.CloudSyncResult
import com.example.ui.theme.AppBackgroundChoice
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID

@OptIn(ExperimentalCoroutinesApi::class)
class AppViewModel @JvmOverloads constructor(
    application: Application
) : AndroidViewModel(application) {

    private val database = AppDatabase.getInstance(application)
    val cloudSyncManager = CloudSyncManager(application)
    val repository = TrainingRepository(application, database.censusDao(), cloudSyncManager)

    private val _route = MutableStateFlow<AppRoute>(AppRoute.LoginRegister)
    val route: StateFlow<AppRoute> = _route.asStateFlow()

    private val _backStack = mutableListOf<AppRoute>()

    private val _currentAccount = MutableStateFlow<TrainingAccountEntity?>(null)
    val currentAccount: StateFlow<TrainingAccountEntity?> = _currentAccount.asStateFlow()

    private val _bgChoice = MutableStateFlow(AppBackgroundChoice.DEFAULT)
    val bgChoice: StateFlow<AppBackgroundChoice> = _bgChoice.asStateFlow()

    private val _pendingAuth = MutableStateFlow(PendingAuthState())
    val pendingAuth: StateFlow<PendingAuthState> = _pendingAuth.asStateFlow()

    private val _selectedEbId = MutableStateFlow("")
    val selectedEbId: StateFlow<String> = _selectedEbId.asStateFlow()

    private val _householdDraft = MutableStateFlow(HouseholdDraft())
    val householdDraft: StateFlow<HouseholdDraft> = _householdDraft.asStateFlow()

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    private val _isSyncing = MutableStateFlow(false)
    val isSyncing: StateFlow<Boolean> = _isSyncing.asStateFlow()

    private val _lastSyncResult = MutableStateFlow<CloudSyncResult?>(null)
    val lastSyncResult: StateFlow<CloudSyncResult?> = _lastSyncResult.asStateFlow()

    // Reactive per-user flows
    val ebs: StateFlow<List<EnumerationBlockEntity>> = _currentAccount
        .flatMapLatest { acc ->
            if (acc == null) flowOf(emptyList()) else repository.observeEbs(acc.userId)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val households: StateFlow<List<HouseholdEntity>> = _currentAccount
        .flatMapLatest { acc ->
            if (acc == null) flowOf(emptyList())
            else _selectedEbId.flatMapLatest { ebId ->
                if (ebId.isBlank()) flowOf(emptyList())
                else repository.observeHouseholds(ebId, acc.userId)
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allUserHouseholds: StateFlow<List<HouseholdEntity>> = _currentAccount
        .flatMapLatest { acc ->
            if (acc == null) flowOf(emptyList()) else repository.observeAllUserHouseholds(acc.userId)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allUserMembers: StateFlow<List<HouseholdMemberEntity>> = _currentAccount
        .flatMapLatest { acc ->
            if (acc == null) flowOf(emptyList()) else repository.observeAllUserMembers(acc.userId)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val selfEnumerations: StateFlow<List<SelfEnumerationEntity>> = _currentAccount
        .flatMapLatest { acc ->
            if (acc == null) flowOf(emptyList())
            else _selectedEbId.flatMapLatest { ebId ->
                if (ebId.isBlank()) flowOf(emptyList())
                else repository.observeSelfEnumerations(ebId, acc.userId)
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val houselessRecords: StateFlow<List<HouselessRecordEntity>> = _currentAccount
        .flatMapLatest { acc ->
            if (acc == null) flowOf(emptyList())
            else _selectedEbId.flatMapLatest { ebId ->
                if (ebId.isBlank()) flowOf(emptyList())
                else repository.observeHouseless(ebId, acc.userId)
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val revisionalLogs: StateFlow<List<RevisionalLogEntity>> = _currentAccount
        .flatMapLatest { acc ->
            if (acc == null) flowOf(emptyList())
            else _selectedEbId.flatMapLatest { ebId ->
                if (ebId.isBlank()) flowOf(emptyList())
                else repository.observeRevisionalLogs(ebId, acc.userId)
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val syncLogs: StateFlow<List<SyncLogEntity>> = _currentAccount
        .flatMapLatest { acc ->
            if (acc == null) flowOf(emptyList())
            else _selectedEbId.flatMapLatest { ebId ->
                if (ebId.isBlank()) flowOf(emptyList())
                else repository.observeSyncLogs(ebId, acc.userId)
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        viewModelScope.launch {
            val saved = repository.getLastSessionUser()
            if (saved != null) {
                _currentAccount.value = saved
                _bgChoice.value = AppBackgroundChoice.fromName(saved.bgTheme)
                if (saved.pinHash.isNotBlank()) {
                    _route.value = AppRoute.PinLogin
                }
            }
        }
        viewModelScope.launch {
            ebs.collect { list ->
                if (_selectedEbId.value.isBlank() && list.isNotEmpty()) {
                    _selectedEbId.value = list.first().ebId
                } else if (list.isNotEmpty() && list.none { it.ebId == _selectedEbId.value }) {
                    _selectedEbId.value = list.first().ebId
                }
            }
        }
    }

    fun showMessage(msg: String) {
        _toastMessage.value = msg
    }

    fun clearMessage() {
        _toastMessage.value = null
    }

    fun setBgChoice(choice: AppBackgroundChoice) {
        _bgChoice.value = choice
    }

    fun navigateTo(target: AppRoute, clearStack: Boolean = false) {
        if (clearStack) {
            _backStack.clear()
        } else if (_route.value != target) {
            _backStack.add(_route.value)
        }
        _route.value = target
    }

    fun navigateBack(): Boolean {
        return if (_backStack.isNotEmpty()) {
            _route.value = _backStack.removeAt(_backStack.lastIndex)
            true
        } else {
            when (_route.value) {
                AppRoute.EbDashboard -> {
                    _route.value = AppRoute.EbLocationHome
                    true
                }
                AppRoute.EbLocationHome, AppRoute.LoginRegister, AppRoute.PinLogin -> false
                else -> {
                    _route.value = if (_currentAccount.value != null) AppRoute.EbDashboard else AppRoute.LoginRegister
                    true
                }
            }
        }
    }

    fun goHome() {
        _backStack.clear()
        _route.value = if (_currentAccount.value != null) AppRoute.EbLocationHome else AppRoute.LoginRegister
    }

    // Auth flow actions (NO Google Sign-In!)
    fun startAuthFromLoginRegister(
        username: String,
        fullName: String,
        mobile: String,
        password: String,
        role: String,
        bgTheme: String,
        onError: (String) -> Unit
    ) {
        viewModelScope.launch {
            val clean = username.trim()
            if (clean.length < 4) {
                onError("ইউজার আইডি কমপক্ষে ৪ অক্ষরের দিন।")
                return@launch
            }
            val existing = repository.findAccountByUsername(clean)
            _bgChoice.value = AppBackgroundChoice.fromName(bgTheme)
            if (existing != null) {
                _pendingAuth.value = PendingAuthState(
                    username = existing.username,
                    fullName = existing.fullName,
                    mobile = existing.mobile,
                    passwordDraft = password,
                    role = existing.role,
                    bgTheme = bgTheme,
                    isNewAccount = false
                )
                navigateTo(AppRoute.OtpVerification)
            } else {
                if (password.length < 6) {
                    onError("নতুন ট্রেনিং অ্যাকাউন্টের জন্য কমপক্ষে ৬ অক্ষরের পাসওয়ার্ড দিন।")
                    return@launch
                }
                _pendingAuth.value = PendingAuthState(
                    username = clean,
                    fullName = fullName.trim().ifBlank { clean },
                    mobile = mobile.trim(),
                    passwordDraft = password,
                    role = role,
                    bgTheme = bgTheme,
                    isNewAccount = true
                )
                navigateTo(AppRoute.OtpVerification)
            }
        }
    }

    fun onOtpVerified() {
        val pending = _pendingAuth.value.copy(otpVerified = true)
        _pendingAuth.value = pending
        if (pending.isNewAccount) {
            navigateTo(AppRoute.LanguageSelection)
        } else {
            navigateTo(AppRoute.PasswordVerify)
        }
    }

    fun completeLanguageAndCreateAccount(language: String) {
        viewModelScope.launch {
            val p = _pendingAuth.value
            val result = repository.registerTrainingAccount(
                username = p.username,
                password = p.passwordDraft,
                fullName = p.fullName,
                mobile = p.mobile,
                role = p.role,
                bgTheme = p.bgTheme
            )
            result.onSuccess { created ->
                val locked = repository.lockLanguage(created, language)
                _currentAccount.value = locked
                repository.saveSession(locked.userId)
                navigateTo(AppRoute.SetPin, clearStack = true)
            }.onFailure { err ->
                showMessage(err.message ?: "অ্যাকাউন্ট তৈরি করা যায়নি।")
                navigateTo(AppRoute.LoginRegister, clearStack = true)
            }
        }
    }

    fun verifyLoginPassword(password: String, onError: (String) -> Unit) {
        viewModelScope.launch {
            val p = _pendingAuth.value
            val acc = repository.findAccountByUsername(p.username)
            if (acc == null) {
                onError("অ্যাকাউন্ট পাওয়া যায়নি।")
                return@launch
            }
            if (!repository.verifyPassword(acc, password)) {
                onError("ভুল পাসওয়ার্ড! পুনরায় চেষ্টা করুন।")
                return@launch
            }
            val updated = repository.updateProfile(
                acc, acc.fullName, acc.mobile, acc.role, p.bgTheme
            )
            _currentAccount.value = updated
            _bgChoice.value = AppBackgroundChoice.fromName(updated.bgTheme)
            repository.saveSession(updated.userId)
            when {
                updated.pinHash.isBlank() -> navigateTo(AppRoute.SetPin, clearStack = true)
                !updated.noticeAccepted -> navigateTo(AppRoute.ImportantNotice, clearStack = true)
                else -> navigateTo(AppRoute.EbLocationHome, clearStack = true)
            }
        }
    }

    fun saveUserPin(pin: String) {
        viewModelScope.launch {
            val acc = _currentAccount.value ?: return@launch
            val updated = repository.setPin(acc, pin)
            _currentAccount.value = updated
            if (!updated.noticeAccepted) {
                navigateTo(AppRoute.ImportantNotice, clearStack = true)
            } else {
                navigateTo(AppRoute.EbLocationHome, clearStack = true)
            }
        }
    }

    fun unlockWithPin(pin: String, onError: (String) -> Unit) {
        viewModelScope.launch {
            val acc = _currentAccount.value ?: return@launch
            if (!repository.verifyPin(acc, pin)) {
                onError("ভুল পিন! পুনরায় চেষ্টা করুন।")
                return@launch
            }
            if (!acc.noticeAccepted) {
                navigateTo(AppRoute.ImportantNotice, clearStack = true)
            } else {
                navigateTo(AppRoute.EbLocationHome, clearStack = true)
            }
        }
    }

    fun acceptImportantNotice() {
        viewModelScope.launch {
            val acc = _currentAccount.value ?: return@launch
            val updated = repository.acceptNotice(acc)
            _currentAccount.value = updated
            navigateTo(AppRoute.EbLocationHome, clearStack = true)
        }
    }

    fun logout() {
        viewModelScope.launch {
            repository.clearSession()
            _currentAccount.value = null
            _selectedEbId.value = ""
            _householdDraft.value = HouseholdDraft()
            navigateTo(AppRoute.LoginRegister, clearStack = true)
        }
    }

    fun switchAccountFromPinScreen() {
        viewModelScope.launch {
            repository.clearSession()
            _currentAccount.value = null
            navigateTo(AppRoute.LoginRegister, clearStack = true)
        }
    }

    fun updateProfileDetails(fullName: String, mobile: String, role: String, bgTheme: String) {
        viewModelScope.launch {
            val acc = _currentAccount.value ?: return@launch
            val updated = repository.updateProfile(acc, fullName, mobile, role, bgTheme)
            _currentAccount.value = updated
            _bgChoice.value = AppBackgroundChoice.fromName(updated.bgTheme)
            showMessage("প্রোফাইল সফলভাবে আপডেট হয়েছে।")
        }
    }

    fun changePassword(oldPass: String, newPass: String, onResult: (Boolean, String) -> Unit) {
        viewModelScope.launch {
            val acc = _currentAccount.value ?: return@launch
            if (!repository.verifyPassword(acc, oldPass)) {
                onResult(false, "বর্তমান পাসওয়ার্ড সঠিক নয়।")
                return@launch
            }
            if (newPass.length < 6) {
                onResult(false, "নতুন পাসওয়ার্ড কমপক্ষে ৬ অক্ষরের হতে হবে।")
                return@launch
            }
            val updated = repository.updatePassword(acc, newPass)
            _currentAccount.value = updated
            onResult(true, "পাসওয়ার্ড সফলভাবে পরিবর্তন হয়েছে।")
        }
    }

    // EB Actions
    fun selectEb(ebId: String) {
        _selectedEbId.value = ebId
        viewModelScope.launch { repository.saveSelectedEb(ebId) }
    }

    fun currentEb(): EnumerationBlockEntity? =
        ebs.value.firstOrNull { it.ebId == _selectedEbId.value }

    fun createOrUpdateEb(eb: EnumerationBlockEntity) {
        viewModelScope.launch {
            repository.upsertEb(eb)
            _selectedEbId.value = eb.ebId
            repository.saveSelectedEb(eb.ebId)
            showMessage("ট্রেনিং গণনা ব্লক সংরক্ষিত হয়েছে।")
        }
    }

    fun downloadEbMap(eb: EnumerationBlockEntity) {
        viewModelScope.launch {
            repository.markEbMapDownloaded(eb)
            showMessage("ট্রেনিং EB মানচিত্র অফলাইনে সংরক্ষিত হয়েছে।")
        }
    }

    fun completeEb(signature: String) {
        viewModelScope.launch {
            val eb = currentEb() ?: return@launch
            repository.markEbComplete(eb, signature)
            showMessage("গণনা ব্লকটি সম্পূর্ণ হিসেবে চিহ্নিত করা হয়েছে।")
            navigateTo(AppRoute.EbDashboard, clearStack = true)
        }
    }

    // Household Workflow
    fun startNewHouseholdDraft() {
        _householdDraft.value = HouseholdDraft()
        navigateTo(AppRoute.CensusHouseEntry)
    }

    fun editExistingHouseholdDraft(hh: HouseholdEntity) {
        _householdDraft.value = HouseholdDraft(
            existingHouseholdId = hh.householdId,
            buildingNumber = hh.buildingNumber,
            localAuthorityBuildingNo = hh.localAuthorityBuildingNo,
            censusHouseNumber = hh.censusHouseNumber,
            lineNumber = hh.lineNumber,
            householdNumber = hh.householdNumber,
            isNewBuilding = hh.isNewBuilding,
            isNewCensusHouse = hh.isNewCensusHouse,
            isNewHousehold = hh.isNewHousehold,
            hloActualUse = hh.hloActualUse,
            hloMemberCount = hh.hloMemberCount,
            hloHeadName = hh.hloHeadName,
            presentUse = hh.presentUse,
            institutionalDetails = hh.institutionalDetails,
            currentMemberCount = hh.currentMemberCount.coerceAtLeast(1),
            hamletLocality = hh.hamletLocality,
            hasSelfEnumerated = hh.hasSelfEnumerated,
            seId = hh.seId
        )
        navigateTo(AppRoute.CensusHouseEntry)
    }

    fun updateHouseholdDraft(transform: (HouseholdDraft) -> HouseholdDraft) {
        _householdDraft.value = transform(_householdDraft.value)
    }

    suspend fun getNextNewCensusHouseNo(): String {
        val acc = _currentAccount.value ?: return "9001"
        val ebId = _selectedEbId.value
        if (ebId.isBlank()) return "9001"
        return repository.nextNewCensusHouseNumber(ebId, acc.userId)
    }

    fun refreshSelectedEb() {
        viewModelScope.launch {
            val acc = _currentAccount.value ?: return@launch
            val eb = currentEb() ?: return@launch
            val existingSe = selfEnumerations.value
            if (existingSe.isEmpty()) {
                // Seed one clearly-labeled local training SE record so trainees can practice Manual p.56/p.63 SE verification offline
                val sampleSe = SelfEnumerationEntity(
                    seId = "P2027TR0001",
                    ebId = eb.ebId,
                    ownerUserId = acc.userId,
                    buildingNumber = "001",
                    censusHouseNumber = "0001",
                    headName = "প্রশিক্ষণ SE পরিবার (নমুনা)",
                    memberCount = 3,
                    verified = false,
                    remarks = "অফলাইন ট্রেনিং অনুশীলনের নমুনা SE রেকর্ড"
                )
                repository.upsertSelfEnumeration(sampleSe)
                showMessage("রিফ্রেশ সম্পন্ন: ১টি ট্রেনিং নমুনা SE আইডি (P2027TR0001) ডাউনলোড হয়েছে।")
            } else {
                showMessage("তালিকা রিফ্রেশ হয়েছে (${existingSe.size}টি SE আইডি সংরক্ষিত)।")
            }
        }
    }

    fun confirmMatchedSelfEnumeration(seId: String) {
        viewModelScope.launch {
            val acc = _currentAccount.value ?: return@launch
            val ebId = _selectedEbId.value
            if (ebId.isBlank()) return@launch
            val normalized = seId.trim().uppercase()
            val seExisting = repository.getSelfEnumeration(normalized, acc.userId)
            val draft = _householdDraft.value
            val existingHh = draft.existingHouseholdId?.let { repository.getHousehold(it, acc.userId) }
            val entity = (existingHh ?: HouseholdEntity(
                householdId = UUID.randomUUID().toString(),
                ebId = ebId,
                ownerUserId = acc.userId,
                buildingNumber = draft.buildingNumber.ifBlank { seExisting?.buildingNumber.orEmpty() },
                censusHouseNumber = draft.censusHouseNumber.ifBlank { seExisting?.censusHouseNumber.orEmpty() },
                lineNumber = draft.lineNumber,
                householdNumber = draft.householdNumber.ifBlank { "001" }
            )).copy(
                buildingNumber = draft.buildingNumber.ifBlank { seExisting?.buildingNumber.orEmpty() },
                localAuthorityBuildingNo = draft.localAuthorityBuildingNo,
                censusHouseNumber = draft.censusHouseNumber.ifBlank { seExisting?.censusHouseNumber.orEmpty() },
                lineNumber = draft.lineNumber,
                householdNumber = draft.householdNumber.ifBlank { "001" },
                hloHeadName = draft.hloHeadName.ifBlank { seExisting?.headName.orEmpty() },
                hloMemberCount = if (draft.hloMemberCount > 0) draft.hloMemberCount else (seExisting?.memberCount ?: 0),
                presentUse = draft.presentUse,
                currentMemberCount = seExisting?.memberCount ?: draft.currentMemberCount,
                hamletLocality = draft.hamletLocality,
                hasSelfEnumerated = true,
                seId = normalized,
                status = HouseholdEntity.STATUS_COMPLETE
            )
            repository.upsertHousehold(entity)
            if (seExisting != null) {
                repository.upsertSelfEnumeration(seExisting.copy(verified = true))
            }
            showMessage("SE আইডি ($normalized) যাচাই ও সাবমিট সম্পন্ন হয়েছে।")
            navigateTo(AppRoute.EbDashboard, clearStack = true)
        }
    }

    fun saveNonResidentialOrVacantHousehold(draft: HouseholdDraft) {
        viewModelScope.launch {
            val acc = _currentAccount.value ?: return@launch
            val ebId = _selectedEbId.value
            if (ebId.isBlank()) return@launch
            val hhId = draft.existingHouseholdId ?: UUID.randomUUID().toString()
            // Clean up any orphan members if an occupied household was converted to vacant/non-residential
            if (draft.existingHouseholdId != null) {
                val oldMembers = repository.getMembersOnce(hhId, acc.userId)
                for (m in oldMembers) {
                    repository.deleteMemberHard(m, ebId)
                }
            }
            val entity = HouseholdEntity(
                householdId = hhId,
                ebId = ebId,
                ownerUserId = acc.userId,
                buildingNumber = draft.buildingNumber,
                localAuthorityBuildingNo = draft.localAuthorityBuildingNo,
                censusHouseNumber = draft.censusHouseNumber,
                lineNumber = draft.lineNumber,
                householdNumber = draft.householdNumber.ifBlank { "000" },
                isNewBuilding = draft.isNewBuilding,
                isNewCensusHouse = draft.isNewCensusHouse,
                isNewHousehold = draft.isNewHousehold,
                hloActualUse = draft.hloActualUse,
                hloMemberCount = draft.hloMemberCount,
                hloHeadName = draft.hloHeadName,
                presentUse = draft.presentUse,
                institutionalDetails = draft.institutionalDetails,
                householdTypeCode = "1",
                currentMemberCount = 0,
                hamletLocality = draft.hamletLocality,
                status = HouseholdEntity.STATUS_COMPLETE
            )
            repository.upsertHousehold(entity)
            showMessage("সেন্সাস গৃহ (${draft.presentUse}) সংরক্ষিত হয়েছে।")
            navigateTo(AppRoute.EbDashboard, clearStack = true)
        }
    }

    fun proceedFromSelfEnumeration(hasSe: Boolean, seId: String) {
        viewModelScope.launch {
            val acc = _currentAccount.value ?: return@launch
            val ebId = _selectedEbId.value
            if (ebId.isBlank()) return@launch
            val draft = _householdDraft.value.copy(hasSelfEnumerated = hasSe, seId = seId.trim().uppercase())
            _householdDraft.value = draft

            val existing = draft.existingHouseholdId?.let { repository.getHousehold(it, acc.userId) }
            val typeCode = if (draft.presentUse == "প্রাতিষ্ঠানিক") "2" else "1"
            val entity = (existing ?: HouseholdEntity(
                householdId = UUID.randomUUID().toString(),
                ebId = ebId,
                ownerUserId = acc.userId,
                buildingNumber = draft.buildingNumber,
                censusHouseNumber = draft.censusHouseNumber,
                lineNumber = draft.lineNumber,
                householdNumber = draft.householdNumber
            )).copy(
                buildingNumber = draft.buildingNumber,
                localAuthorityBuildingNo = draft.localAuthorityBuildingNo,
                censusHouseNumber = draft.censusHouseNumber,
                lineNumber = draft.lineNumber,
                householdNumber = draft.householdNumber,
                isNewBuilding = draft.isNewBuilding,
                isNewCensusHouse = draft.isNewCensusHouse,
                isNewHousehold = draft.isNewHousehold,
                hloActualUse = draft.hloActualUse,
                hloMemberCount = draft.hloMemberCount,
                hloHeadName = draft.hloHeadName,
                presentUse = draft.presentUse,
                institutionalDetails = draft.institutionalDetails,
                householdTypeCode = typeCode,
                currentMemberCount = draft.currentMemberCount,
                hamletLocality = draft.hamletLocality,
                hasSelfEnumerated = hasSe,
                seId = if (hasSe) seId.trim().uppercase() else ""
            )
            repository.upsertHousehold(entity)
            if (hasSe && seId.isNotBlank()) {
                val seExisting = repository.getSelfEnumeration(seId, acc.userId)
                if (seExisting != null) {
                    repository.upsertSelfEnumeration(seExisting.copy(verified = true))
                }
            }
            val existingMembers = allUserMembers.value.filter {
                it.householdId == entity.householdId && !it.isDeletedInRevisional
            }
            if (existingMembers.isEmpty()) {
                // Exact PE Manual p.63 -> p.64 flow: new household starts at Q1-Q6 (Serial #1: Head)
                navigateTo(AppRoute.MemberBasicQ1To6(entity.householdId, null, initialSerial = 1))
            } else {
                navigateTo(AppRoute.MemberList(entity.householdId))
            }
        }
    }

    fun deleteHousehold(household: HouseholdEntity) {
        viewModelScope.launch {
            repository.deleteHousehold(household.householdId, household.ebId, household.ownerUserId)
            showMessage("পরিবার মুছে ফেলা হয়েছে।")
        }
    }

    private suspend fun syncHouseholdStatusAfterMemberChange(householdId: String, userId: String) {
        val hh = repository.getHousehold(householdId, userId) ?: return
        val activeMembers = repository.getMembersOnce(householdId, userId).filter { !it.isDeletedInRevisional }
        val nextStatus = when {
            activeMembers.isEmpty() || activeMembers.any { !it.isComplete } -> HouseholdEntity.STATUS_INCOMPLETE
            hh.status == HouseholdEntity.STATUS_SYNCED || hh.status == HouseholdEntity.STATUS_VERIFIED -> HouseholdEntity.STATUS_COMPLETE
            else -> hh.status
        }
        val nextCount = if (activeMembers.size > hh.currentMemberCount) activeMembers.size else hh.currentMemberCount
        if (nextStatus != hh.status || nextCount != hh.currentMemberCount) {
            repository.upsertHousehold(hh.copy(status = nextStatus, currentMemberCount = nextCount))
        }
    }

    // Members
    fun saveMember(member: HouseholdMemberEntity, afterSave: () -> Unit) {
        viewModelScope.launch {
            val ebId = _selectedEbId.value
            repository.upsertMember(member, ebId)
            syncHouseholdStatusAfterMemberChange(member.householdId, member.ownerUserId)
            afterSave()
        }
    }

    fun deleteMember(member: HouseholdMemberEntity) {
        viewModelScope.launch {
            repository.deleteMemberHard(member, _selectedEbId.value)
            syncHouseholdStatusAfterMemberChange(member.householdId, member.ownerUserId)
            showMessage("সদস্য মুছে ফেলা হয়েছে।")
        }
    }

    fun markMemberDeceased(member: HouseholdMemberEntity, reason: String, note: String) {
        viewModelScope.launch {
            repository.markMemberDeceasedRevisional(member, _selectedEbId.value, reason, note)
            showMessage("রিভিশনাল রাউন্ডে মৃত্যু নথিভুক্ত হয়েছে (অন্যান্য ক্রমিক সংখ্যা অপরিবর্তিত)।")
        }
    }

    // Signatures
    fun saveRespondentSignature(
        householdId: String,
        respondentName: String,
        respondentSerial: Int,
        isWitness: Boolean,
        signature: String,
        unableNote: String
    ) {
        viewModelScope.launch {
            val acc = _currentAccount.value ?: return@launch
            val hh = repository.getHousehold(householdId, acc.userId) ?: return@launch
            repository.upsertHousehold(
                hh.copy(
                    respondentName = respondentName,
                    respondentSerialNo = respondentSerial,
                    respondentIsWitness = isWitness,
                    respondentSignature = signature,
                    respondentSignatureNote = unableNote
                )
            )
            navigateTo(AppRoute.EnumeratorSignature(householdId))
        }
    }

    fun saveEnumeratorSignatureAndComplete(householdId: String, signature: String) {
        viewModelScope.launch {
            val acc = _currentAccount.value ?: return@launch
            val hh = repository.getHousehold(householdId, acc.userId) ?: return@launch
            repository.upsertHousehold(
                hh.copy(
                    enumeratorSignature = signature,
                    status = HouseholdEntity.STATUS_COMPLETE
                )
            )
            showMessage("পরিবারের গণনা সম্পূর্ণ এবং সংরক্ষিত হয়েছে।")
            navigateTo(AppRoute.EbDashboard, clearStack = true)
        }
    }

    // Houseless
    fun saveHouseless(record: HouselessRecordEntity) {
        viewModelScope.launch {
            repository.upsertHouseless(record)
            showMessage("গৃহহীন পরিবারের তথ্য সংরক্ষিত হয়েছে।")
        }
    }

    fun deleteHouseless(record: HouselessRecordEntity) {
        viewModelScope.launch {
            repository.deleteHouseless(record.recordId, record.ownerUserId)
            showMessage("গৃহহীন রেকর্ড মুছে ফেলা হয়েছে।")
        }
    }

    // Revisional log
    fun addRevisionalLog(eventType: String, reason: String, note: String, householdId: String = "") {
        viewModelScope.launch {
            val acc = _currentAccount.value ?: return@launch
            val ebId = _selectedEbId.value
            if (ebId.isBlank()) return@launch
            repository.insertRevisionalLog(
                RevisionalLogEntity(
                    ebId = ebId,
                    ownerUserId = acc.userId,
                    householdId = householdId,
                    eventType = eventType,
                    reason = reason,
                    note = note
                )
            )
            showMessage("রিভিশনাল রাউন্ড লগ সংরক্ষিত হয়েছে।")
        }
    }

    // Supervisor verification
    fun verifyHouseholdAsSupervisor(household: HouseholdEntity, remark: String, signature: String) {
        viewModelScope.launch {
            repository.upsertHousehold(
                household.copy(
                    supervisorVerified = true,
                    supervisorRemark = remark,
                    supervisorSignature = signature,
                    status = HouseholdEntity.STATUS_VERIFIED
                )
            )
            showMessage("সুপারভাইজার যাচাই সম্পন্ন ও সংরক্ষিত হয়েছে।")
        }
    }

    // Sync
    fun triggerSync() {
        viewModelScope.launch {
            val acc = _currentAccount.value ?: return@launch
            val eb = currentEb() ?: return@launch
            _isSyncing.value = true
            val result = repository.syncCompletedHouseholds(eb, acc.userId)
            _lastSyncResult.value = result
            _isSyncing.value = false
            showMessage(result.message)
        }
    }
}
