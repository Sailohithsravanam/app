package com.example.data

import android.util.Log
import com.example.security.SecurityUtils
import com.example.service.BackendClient
import com.example.service.ChangePinRequest
import com.example.service.GeminiClient
import com.example.service.LoginRequest
import com.example.service.ProfileUpdateRequest
import com.example.service.RegisterRequest
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

class FinoraaxRepository(private val dao: FinoraaxDao) {

    private val backendApi = BackendClient.apiService
    private val scope = CoroutineScope(Dispatchers.IO)
    private val syncMutex = Mutex()
    private var deferredSyncJob: Job? = null

    @Volatile
    private var lastSyncVersion: Long = -1L

    private fun scheduleDeferredSync() {
        deferredSyncJob?.cancel()
        deferredSyncJob = scope.launch {
            delay(350)
            syncAllData(force = true)
        }
    }

    private fun launchSyncedWrite(label: String, remoteCall: suspend (String) -> Unit) {
        scope.launch {
            var synced = false
            syncMutex.withLock {
                try {
                    val header = getAuthHeader() ?: return@withLock
                    remoteCall(header)
                    synced = true
                } catch (e: Exception) {
                    Log.e("FinoraaxRepository", "Error syncing $label: ${e.localizedMessage}")
                }
            }
            if (synced) scheduleDeferredSync()
        }
    }

    private suspend fun getAuthHeader(): String? {
        val user = dao.getUserSync()
        val token = user?.sessionToken
        return if (token != null) "Bearer $token" else null
    }

    // --- SYNCHRONIZATION SERVICE ---
    suspend fun loginRemote(email: String, pin: String): Result<UserEntity> = withContext(Dispatchers.IO) {
        try {
            val loginReq = LoginRequest(
                email = email.trim(),
                pinHash = SecurityUtils.hashPin(pin),
                altPinHashes = listOf(SecurityUtils.hashPinUniversal(pin), pin)
            )
            val resp = backendApi.login(loginReq)
            val localUser = UserEntity(
                id = "local_user",
                name = resp.name,
                email = resp.email,
                pinHash = SecurityUtils.hashPin(pin),
                biometricEnabled = true,
                privacyOnboarded = true,
                leakDetectorOnboarded = true,
                advisorOnboarded = true,
                sessionToken = resp.sessionToken,
                lastLoginTimestamp = System.currentTimeMillis()
            )
            syncMutex.withLock {
                dao.clearAllUsers()
                dao.clearUserScopedData()
                dao.insertUser(localUser)
                lastSyncVersion = -1L
            }
            scope.launch { syncAllData(force = true) }
            Result.success(localUser)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun loginAndSync() {
        val user = dao.getUserSync() ?: return
        scope.launch {
            try {
                val loginReq = LoginRequest(email = user.email, pinHash = user.pinHash)
                val resp = backendApi.login(loginReq)
                
                // Update local session token
                dao.insertUser(user.copy(sessionToken = resp.sessionToken))
                
                // Pull all records from server
                syncAllData(force = true)
            } catch (e: Exception) {
                Log.e("FinoraaxRepository", "Error logging in to backend: ${e.localizedMessage}")
                // Fallback: Attempt sync with existing token
                syncAllData(force = true)
            }
        }
    }

    suspend fun syncIfChanged() {
        syncAllData(force = false)
    }

    suspend fun syncAllData(force: Boolean = true) {
        val header = getAuthHeader() ?: return
        withContext(Dispatchers.IO) {
            syncMutex.withLock {
                try {
                    if (!force) {
                        val versionResp = try {
                            backendApi.getSyncVersion(header)
                        } catch (_: Exception) {
                            null
                        }
                        if (versionResp != null && versionResp.version == lastSyncVersion) {
                            return@withLock
                        }
                    }

                    val bundle = try {
                        backendApi.getSyncAll(header)
                    } catch (_: Exception) {
                        null
                    }

                    if (bundle != null) {
                        val localUser = dao.getUserSync()
                        val serverUser = bundle.profile
                        if (serverUser != null) {
                            val mergedUser = if (localUser != null) {
                                localUser.copy(
                                    name = serverUser.name,
                                    email = serverUser.email,
                                    biometricEnabled = serverUser.biometricEnabled,
                                    privacyOnboarded = serverUser.privacyOnboarded,
                                    leakDetectorOnboarded = serverUser.leakDetectorOnboarded,
                                    advisorOnboarded = serverUser.advisorOnboarded,
                                    sessionToken = localUser.sessionToken ?: serverUser.sessionToken
                                )
                            } else {
                                serverUser.copy(id = "local_user")
                            }
                            dao.insertUser(mergedUser)
                        }
                        dao.replaceAllSyncedData(
                            transactions = bundle.transactions,
                            budgets = bundle.budgets,
                            goals = bundle.savingsGoals,
                            bills = bundle.bills,
                            subscriptions = bundle.subscriptions,
                            investments = bundle.investments,
                            notifications = bundle.notifications
                        )
                        lastSyncVersion = bundle.syncVersion
                    } else {
                        // Fallback for servers without /api/sync/all
                        val serverUser = backendApi.getProfile(header)
                        val localUser = dao.getUserSync()
                        val mergedUser = if (localUser != null) {
                            localUser.copy(
                                name = serverUser.name,
                                email = serverUser.email,
                                biometricEnabled = serverUser.biometricEnabled,
                                privacyOnboarded = serverUser.privacyOnboarded,
                                leakDetectorOnboarded = serverUser.leakDetectorOnboarded,
                                advisorOnboarded = serverUser.advisorOnboarded,
                                sessionToken = localUser.sessionToken ?: serverUser.sessionToken
                            )
                        } else {
                            serverUser.copy(id = "local_user")
                        }
                        dao.insertUser(mergedUser)

                        val serverTxs = backendApi.getTransactions(header)
                        val serverBudgets = backendApi.getBudgets(header, "all")
                        val serverGoals = backendApi.getSavingsGoals(header)
                        val serverBills = backendApi.getBills(header)
                        val serverSubs = backendApi.getSubscriptions(header)
                        val serverInvestments = backendApi.getInvestments(header)
                        val serverNotifications = backendApi.getNotifications(header)

                        dao.replaceAllSyncedData(
                            transactions = serverTxs,
                            budgets = serverBudgets,
                            goals = serverGoals,
                            bills = serverBills,
                            subscriptions = serverSubs,
                            investments = serverInvestments,
                            notifications = serverNotifications
                        )
                    }

                    Log.d("FinoraaxRepository", "Bi-directional sync successfully completed with server!")
                } catch (e: Exception) {
                    Log.e("FinoraaxRepository", "Background data sync failed: ${e.localizedMessage}")
                }
            }
        }
    }

    // --- USER PROFILE ---
    val userFlow: Flow<UserEntity?> = dao.getUserFlow()

    suspend fun getUserSync(): UserEntity? {
        return dao.getUserSync()
    }

    suspend fun clearLocalSession(user: UserEntity) {
        val token = user.sessionToken
        dao.insertUser(user.copy(sessionToken = null))
        lastSyncVersion = -1L
        if (token != null) {
            scope.launch {
                try {
                    backendApi.logout("Bearer $token")
                } catch (_: Exception) {}
            }
        }
    }

    suspend fun saveUser(user: UserEntity, rawPin: String? = null) {
        dao.insertUser(user)
        scope.launch {
            try {
                val altHashes = if (rawPin != null) listOf(SecurityUtils.hashPinUniversal(rawPin), rawPin) else null
                val registerReq = RegisterRequest(
                    name = user.name,
                    email = user.email,
                    pinHash = user.pinHash,
                    altPinHashes = altHashes
                )
                val resp = backendApi.register(registerReq)
                
                // Save updated session token locally
                if (resp.sessionToken != user.sessionToken) {
                    dao.insertUser(user.copy(sessionToken = resp.sessionToken))
                }
                
                // Immediately trigger background data synchronization
                syncAllData(force = true)
            } catch (e: Exception) {
                Log.e("FinoraaxRepository", "Error registering user to server: ${e.localizedMessage}")
            }
        }
    }

    suspend fun updateProfileSettings(name: String? = null, biometricEnabled: Boolean? = null): Boolean {
        val current = dao.getUserSync() ?: return false
        val cleanName = name?.trim()?.takeIf { it.isNotEmpty() }
        val updated = current.copy(
            name = cleanName ?: current.name,
            biometricEnabled = biometricEnabled ?: current.biometricEnabled
        )
        dao.insertUser(updated)
        return withContext(Dispatchers.IO) {
            try {
                val header = getAuthHeader() ?: return@withContext false
                backendApi.updateProfile(
                    header,
                    ProfileUpdateRequest(
                        name = cleanName,
                        biometricEnabled = biometricEnabled
                    )
                )
                scheduleDeferredSync()
                true
            } catch (e: Exception) {
                Log.e("FinoraaxRepository", "Error updating profile settings: ${e.localizedMessage}")
                false
            }
        }
    }

    suspend fun changeVaultPin(currentPin: String, newPin: String): Result<String> = withContext(Dispatchers.IO) {
        val current = dao.getUserSync() ?: return@withContext Result.failure(Exception("No active profile loaded."))
        val curHash = SecurityUtils.hashPin(currentPin)
        val curUniversal = SecurityUtils.hashPinUniversal(currentPin)
        val newHash = SecurityUtils.hashPin(newPin)

        val header = getAuthHeader()
        if (header != null && !header.startsWith("Bearer token_pending_")) {
            return@withContext try {
                backendApi.changePin(
                    header,
                    ChangePinRequest(
                        currentPinHash = curHash,
                        altCurrentPinHashes = listOf(curUniversal, currentPin),
                        newPinHash = newHash
                    )
                )
                dao.insertUser(current.copy(pinHash = newHash))
                scheduleDeferredSync()
                Result.success("Vault PIN updated & synced across devices")
            } catch (e: retrofit2.HttpException) {
                if (e.code() == 400 || e.code() == 401) {
                    Result.failure(Exception("Current PIN is incorrect."))
                } else {
                    Result.failure(Exception("Could not update PIN right now (HTTP ${e.code()})."))
                }
            } catch (e: Exception) {
                if (curHash == current.pinHash) {
                    dao.insertUser(current.copy(pinHash = newHash))
                    Result.success("PIN updated locally (offline)")
                } else {
                    Result.failure(Exception("Current PIN is incorrect or server unreachable."))
                }
            }
        } else {
            if (current.pinHash.isNotEmpty() && curHash != current.pinHash) {
                return@withContext Result.failure(Exception("Current PIN is incorrect."))
            }
            dao.insertUser(current.copy(pinHash = newHash))
            Result.success("Vault PIN updated locally")
        }
    }

    // --- TRANSACTIONS ---
    val allTransactions: Flow<List<TransactionEntity>> = dao.getAllTransactionsFlow()
    suspend fun getAllTransactionsSync(): List<TransactionEntity> = dao.getAllTransactionsSync()
    
    suspend fun addTransaction(transaction: TransactionEntity): Long {
        val id = dao.insertTransaction(transaction)
        launchSyncedWrite("added transaction") { header ->
            backendApi.addTransaction(header, transaction.copy(id = id))
        }
        return id
    }

    suspend fun deleteTransaction(id: Long) {
        dao.deleteTransactionById(id)
        launchSyncedWrite("deleted transaction") { header ->
            backendApi.deleteTransaction(header, id)
        }
    }

    suspend fun resetTransactions() {
        dao.clearAllTransactionsByForce()
    }

    // --- BUDGETS ---
    fun getBudgets(monthYear: String): Flow<List<BudgetEntity>> = dao.getBudgetsFlow(monthYear)
    suspend fun getBudgetsSync(monthYear: String): List<BudgetEntity> = dao.getBudgetsSync(monthYear)
    
    suspend fun addBudget(budget: BudgetEntity) {
        dao.insertBudget(budget)
        launchSyncedWrite("budget addition") { header ->
            backendApi.addBudget(header, budget)
        }
    }

    suspend fun updateBudgetSpent(id: Int, spent: Double) {
        dao.updateBudgetSpent(id, spent)
        launchSyncedWrite("updated budget spent") { header ->
            backendApi.updateBudget(header, id, mapOf("spentAmount" to spent))
        }
    }

    // --- SAVINGS GOALS ---
    val allSavingsGoals: Flow<List<SavingsGoalEntity>> = dao.getAllSavingsGoalsFlow()
    
    suspend fun addSavingsGoal(goal: SavingsGoalEntity) {
        dao.insertSavingsGoal(goal)
        launchSyncedWrite("savings goal addition") { header ->
            backendApi.addSavingsGoal(header, goal)
        }
    }

    suspend fun updateSavingsGoalProgress(id: Int, currentAmount: Double) {
        dao.updateSavingsGoalProgress(id, currentAmount)
        launchSyncedWrite("savings goal progress") { header ->
            backendApi.updateSavingsGoal(header, id, mapOf("currentAmount" to currentAmount))
        }
    }

    suspend fun deleteSavingsGoal(id: Int) {
        dao.deleteSavingsGoalById(id)
        launchSyncedWrite("deleted savings goal") { header ->
            backendApi.deleteSavingsGoal(header, id)
        }
    }

    // --- BILLS AND PAYMENTS ---
    val allBills: Flow<List<BillEntity>> = dao.getAllBillsFlow()
    
    suspend fun addBill(bill: BillEntity) {
        dao.insertBill(bill)
        launchSyncedWrite("bill addition") { header ->
            backendApi.addBill(header, bill)
        }
    }

    suspend fun updateBillPaidStatus(id: Int, isPaid: Boolean) {
        dao.updateBillPaidStatus(id, isPaid)
        launchSyncedWrite("bill paid status") { header ->
            backendApi.updateBill(header, id, mapOf("isPaid" to isPaid))
        }
    }

    suspend fun deleteBill(id: Int) {
        dao.deleteBillById(id)
        launchSyncedWrite("deleted bill") { header ->
            backendApi.deleteBill(header, id)
        }
    }

    // --- SUBSCRIPTIONS (LEAK DETECTOR) ---
    val allSubscriptions: Flow<List<SubscriptionEntity>> = dao.getAllSubscriptionsFlow()
    
    suspend fun addSubscription(subscription: SubscriptionEntity) {
        dao.insertSubscription(subscription)
        launchSyncedWrite("subscription addition") { header ->
            backendApi.addSubscription(header, subscription)
        }
    }

    suspend fun updateSubscriptionStatus(id: Int, isForgotten: Boolean, status: String) {
        dao.updateSubscriptionStatus(id, isForgotten, status)
        launchSyncedWrite("subscription status update") { header ->
            backendApi.updateSubscription(
                header,
                id,
                mapOf("isForgotten" to isForgotten.toString(), "status" to status)
            )
        }
    }

    suspend fun deleteSubscription(id: Int) {
        dao.deleteSubscriptionById(id)
        launchSyncedWrite("deleted subscription") { header ->
            backendApi.deleteSubscription(header, id)
        }
    }

    suspend fun getAllSubscriptionsSync(): List<SubscriptionEntity> = dao.getAllSubscriptionsSync()

    // --- INVESTMENTS ---
    val allInvestments: Flow<List<InvestmentEntity>> = dao.getAllInvestmentsFlow()
    
    suspend fun addInvestment(investment: InvestmentEntity) {
        dao.insertInvestment(investment)
        launchSyncedWrite("investment addition") { header ->
            backendApi.addInvestment(header, investment)
        }
    }

    suspend fun updateInvestmentValue(id: Int, currentAmount: Double) {
        dao.updateInvestmentCurrentValue(id, currentAmount)
        launchSyncedWrite("investment value update") { header ->
            backendApi.updateInvestment(header, id, mapOf("currentAmount" to currentAmount))
        }
    }

    suspend fun deleteInvestment(id: Int) {
        dao.deleteInvestmentById(id)
        launchSyncedWrite("deleted investment") { header ->
            backendApi.deleteInvestment(header, id)
        }
    }

    // --- NOTIFICATIONS ---
    val allNotifications: Flow<List<NotificationEntity>> = dao.getAllNotificationsFlow()
    
    suspend fun addNotification(notification: NotificationEntity) {
        dao.insertNotification(notification)
        launchSyncedWrite("notification") { header ->
            backendApi.addNotification(header, notification)
        }
    }

    suspend fun markNotificationAsRead(id: Long) {
        dao.markNotificationAsRead(id)
    }

    suspend fun clearNotifications() {
        dao.clearAllNotifications()
        launchSyncedWrite("cleared notifications") { header ->
            backendApi.clearNotifications(header)
        }
    }

    // --- INSIGHTS ---
    val allInsights: Flow<List<FinancialInsightEntity>> = dao.getAllInsightsFlow()
    
    suspend fun addInsight(insight: FinancialInsightEntity) {
        dao.insertInsight(insight)
    }

    suspend fun clearInsights() {
        dao.clearAllInsights()
    }

    // --- GEMINI DIRECT ADVICE LAYER ---
    suspend fun getFinancialAdvice(prompt: String, systemPrompt: String? = null): String {
        return GeminiClient.generateAdvice(prompt, systemPrompt)
    }

    // --- CHATBOT & ADVISOR ENDPOINTS (CHATGPT OVER BACKEND) ---
    suspend fun getChatHistory(): List<ChatMessage> {
        val header = getAuthHeader() ?: return emptyList()
        return try {
            backendApi.getChatHistory(header)
        } catch (e: Exception) {
            Log.e("FinoraaxRepository", "Error loading chat history: ${e.localizedMessage}")
            emptyList()
        }
    }

    suspend fun clearChatHistory(): Boolean {
        val header = getAuthHeader() ?: return true
        return try {
            backendApi.clearChatHistory(header).status == "success"
        } catch (e: Exception) {
            Log.e("FinoraaxRepository", "Error clearing chat history: ${e.localizedMessage}")
            false
        }
    }

    suspend fun getChatSuggestions(): List<String> {
        val header = getAuthHeader() ?: return emptyList()
        return try {
            backendApi.getChatSuggestions(header)
        } catch (e: Exception) {
            Log.e("FinoraaxRepository", "Error fetching chat suggestions: ${e.localizedMessage}")
            emptyList()
        }
    }

    fun streamChatReply(prompt: String): Flow<String> = flow {
        val header = getAuthHeader()
        if (header != null) {
            var emittedAny = false
            try {
                val responseBody = backendApi.streamMessage(header, ChatRequest(prompt))
                responseBody.byteStream().bufferedReader().use { reader ->
                    val buffer = CharArray(512)
                    var bytesRead: Int
                    while (reader.read(buffer).also { bytesRead = it } != -1) {
                        if (bytesRead > 0) {
                            emittedAny = true
                            emit(String(buffer, 0, bytesRead))
                        }
                    }
                }
            } catch (e: Exception) {
                Log.e("FinoraaxRepository", "Error streaming chat: ${e.localizedMessage}")
            }

            if (!emittedAny) {
                try {
                    val replyResp = backendApi.sendMessage(header, ChatRequest(prompt))
                    if (replyResp.reply.isNotBlank()) {
                        emit(replyResp.reply)
                        return@flow
                    }
                } catch (e: Exception) {
                    Log.e("FinoraaxRepository", "Fallback /api/chat failed: ${e.localizedMessage}")
                }
            } else {
                return@flow
            }
        }

        // Offline/unauthenticated local fallback
        val fallback = GeminiClient.generateAdvice(prompt, null)
        emit(fallback)
    }.flowOn(Dispatchers.IO)
}
