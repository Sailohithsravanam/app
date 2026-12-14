package com.example.data

import android.util.Log
import com.example.security.SecurityUtils
import com.example.service.BackendClient
import com.example.service.GeminiClient
import com.example.service.LoginRequest
import com.example.service.ProfileUpdateRequest
import com.example.service.RegisterRequest
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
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

    @Volatile
    private var lastSyncVersion: Long = -1L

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
            syncAllData(force = true)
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
                syncAllData(force = true)
                true
            } catch (e: Exception) {
                Log.e("FinoraaxRepository", "Error updating profile settings: ${e.localizedMessage}")
                false
            }
        }
    }

    // --- TRANSACTIONS ---
    val allTransactions: Flow<List<TransactionEntity>> = dao.getAllTransactionsFlow()
    suspend fun getAllTransactionsSync(): List<TransactionEntity> = dao.getAllTransactionsSync()
    
    suspend fun addTransaction(transaction: TransactionEntity): Long {
        val id = dao.insertTransaction(transaction)
        scope.launch {
            var synced = false
            syncMutex.withLock {
                try {
                    val header = getAuthHeader() ?: return@withLock
                    backendApi.addTransaction(header, transaction.copy(id = id))
                    synced = true
                } catch (e: Exception) {
                    Log.e("FinoraaxRepository", "Error syncing added transaction: ${e.localizedMessage}")
                }
            }
            if (synced) syncAllData(force = true)
        }
        return id
    }

    suspend fun deleteTransaction(id: Long) {
        dao.deleteTransactionById(id)
        scope.launch {
            var synced = false
            syncMutex.withLock {
                try {
                    val header = getAuthHeader() ?: return@withLock
                    backendApi.deleteTransaction(header, id)
                    synced = true
                } catch (e: Exception) {
                    Log.e("FinoraaxRepository", "Error syncing deleted transaction: ${e.localizedMessage}")
                }
            }
            if (synced) syncAllData(force = true)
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
        scope.launch {
            var synced = false
            syncMutex.withLock {
                try {
                    val header = getAuthHeader() ?: return@withLock
                    backendApi.addBudget(header, budget)
                    synced = true
                } catch (e: Exception) {
                    Log.e("FinoraaxRepository", "Error syncing budget addition: ${e.localizedMessage}")
                }
            }
            if (synced) syncAllData(force = true)
        }
    }

    suspend fun updateBudgetSpent(id: Int, spent: Double) {
        dao.updateBudgetSpent(id, spent)
        scope.launch {
            var synced = false
            syncMutex.withLock {
                try {
                    val header = getAuthHeader() ?: return@withLock
                    backendApi.updateBudget(header, id, mapOf("spentAmount" to spent))
                    synced = true
                } catch (e: Exception) {
                    Log.e("FinoraaxRepository", "Error syncing updated budget spent: ${e.localizedMessage}")
                }
            }
            if (synced) syncAllData(force = true)
        }
    }

    // --- SAVINGS GOALS ---
    val allSavingsGoals: Flow<List<SavingsGoalEntity>> = dao.getAllSavingsGoalsFlow()
    
    suspend fun addSavingsGoal(goal: SavingsGoalEntity) {
        dao.insertSavingsGoal(goal)
        scope.launch {
            var synced = false
            syncMutex.withLock {
                try {
                    val header = getAuthHeader() ?: return@withLock
                    backendApi.addSavingsGoal(header, goal)
                    synced = true
                } catch (e: Exception) {
                    Log.e("FinoraaxRepository", "Error syncing savings goal addition: ${e.localizedMessage}")
                }
            }
            if (synced) syncAllData(force = true)
        }
    }

    suspend fun updateSavingsGoalProgress(id: Int, currentAmount: Double) {
        dao.updateSavingsGoalProgress(id, currentAmount)
        scope.launch {
            var synced = false
            syncMutex.withLock {
                try {
                    val header = getAuthHeader() ?: return@withLock
                    backendApi.updateSavingsGoal(header, id, mapOf("currentAmount" to currentAmount))
                    synced = true
                } catch (e: Exception) {
                    Log.e("FinoraaxRepository", "Error syncing savings goal progress: ${e.localizedMessage}")
                }
            }
            if (synced) syncAllData(force = true)
        }
    }

    suspend fun deleteSavingsGoal(id: Int) {
        dao.deleteSavingsGoalById(id)
        scope.launch {
            var synced = false
            syncMutex.withLock {
                try {
                    val header = getAuthHeader() ?: return@withLock
                    backendApi.deleteSavingsGoal(header, id)
                    synced = true
                } catch (e: Exception) {
                    Log.e("FinoraaxRepository", "Error syncing deleted savings goal: ${e.localizedMessage}")
                }
            }
            if (synced) syncAllData(force = true)
        }
    }

    // --- BILLS AND PAYMENTS ---
    val allBills: Flow<List<BillEntity>> = dao.getAllBillsFlow()
    
    suspend fun addBill(bill: BillEntity) {
        dao.insertBill(bill)
        scope.launch {
            var synced = false
            syncMutex.withLock {
                try {
                    val header = getAuthHeader() ?: return@withLock
                    backendApi.addBill(header, bill)
                    synced = true
                } catch (e: Exception) {
                    Log.e("FinoraaxRepository", "Error syncing bill addition: ${e.localizedMessage}")
                }
            }
            if (synced) syncAllData(force = true)
        }
    }

    suspend fun updateBillPaidStatus(id: Int, isPaid: Boolean) {
        dao.updateBillPaidStatus(id, isPaid)
        scope.launch {
            var synced = false
            syncMutex.withLock {
                try {
                    val header = getAuthHeader() ?: return@withLock
                    backendApi.updateBill(header, id, mapOf("isPaid" to isPaid))
                    synced = true
                } catch (e: Exception) {
                    Log.e("FinoraaxRepository", "Error syncing bill paid status: ${e.localizedMessage}")
                }
            }
            if (synced) syncAllData(force = true)
        }
    }

    suspend fun deleteBill(id: Int) {
        dao.deleteBillById(id)
        scope.launch {
            var synced = false
            syncMutex.withLock {
                try {
                    val header = getAuthHeader() ?: return@withLock
                    backendApi.deleteBill(header, id)
                    synced = true
                } catch (e: Exception) {
                    Log.e("FinoraaxRepository", "Error syncing deleted bill: ${e.localizedMessage}")
                }
            }
            if (synced) syncAllData(force = true)
        }
    }

    // --- SUBSCRIPTIONS (LEAK DETECTOR) ---
    val allSubscriptions: Flow<List<SubscriptionEntity>> = dao.getAllSubscriptionsFlow()
    
    suspend fun addSubscription(subscription: SubscriptionEntity) {
        dao.insertSubscription(subscription)
        scope.launch {
            var synced = false
            syncMutex.withLock {
                try {
                    val header = getAuthHeader() ?: return@withLock
                    backendApi.addSubscription(header, subscription)
                    synced = true
                } catch (e: Exception) {
                    Log.e("FinoraaxRepository", "Error syncing subscription addition: ${e.localizedMessage}")
                }
            }
            if (synced) syncAllData(force = true)
        }
    }

    suspend fun updateSubscriptionStatus(id: Int, isForgotten: Boolean, status: String) {
        dao.updateSubscriptionStatus(id, isForgotten, status)
        scope.launch {
            var synced = false
            syncMutex.withLock {
                try {
                    val header = getAuthHeader() ?: return@withLock
                    backendApi.updateSubscription(
                        header, 
                        id, 
                        mapOf("isForgotten" to isForgotten.toString(), "status" to status)
                    )
                    synced = true
                } catch (e: Exception) {
                    Log.e("FinoraaxRepository", "Error syncing subscription status update: ${e.localizedMessage}")
                }
            }
            if (synced) syncAllData(force = true)
        }
    }

    suspend fun deleteSubscription(id: Int) {
        dao.deleteSubscriptionById(id)
        scope.launch {
            var synced = false
            syncMutex.withLock {
                try {
                    val header = getAuthHeader() ?: return@withLock
                    backendApi.deleteSubscription(header, id)
                    synced = true
                } catch (e: Exception) {
                    Log.e("FinoraaxRepository", "Error syncing deleted subscription: ${e.localizedMessage}")
                }
            }
            if (synced) syncAllData(force = true)
        }
    }

    suspend fun getAllSubscriptionsSync(): List<SubscriptionEntity> = dao.getAllSubscriptionsSync()

    // --- INVESTMENTS ---
    val allInvestments: Flow<List<InvestmentEntity>> = dao.getAllInvestmentsFlow()
    
    suspend fun addInvestment(investment: InvestmentEntity) {
        dao.insertInvestment(investment)
        scope.launch {
            var synced = false
            syncMutex.withLock {
                try {
                    val header = getAuthHeader() ?: return@withLock
                    backendApi.addInvestment(header, investment)
                    synced = true
                } catch (e: Exception) {
                    Log.e("FinoraaxRepository", "Error syncing investment addition: ${e.localizedMessage}")
                }
            }
            if (synced) syncAllData(force = true)
        }
    }

    suspend fun updateInvestmentValue(id: Int, currentAmount: Double) {
        dao.updateInvestmentCurrentValue(id, currentAmount)
        scope.launch {
            var synced = false
            syncMutex.withLock {
                try {
                    val header = getAuthHeader() ?: return@withLock
                    backendApi.updateInvestment(header, id, mapOf("currentAmount" to currentAmount))
                    synced = true
                } catch (e: Exception) {
                    Log.e("FinoraaxRepository", "Error syncing investment value update: ${e.localizedMessage}")
                }
            }
            if (synced) syncAllData(force = true)
        }
    }

    suspend fun deleteInvestment(id: Int) {
        dao.deleteInvestmentById(id)
        scope.launch {
            var synced = false
            syncMutex.withLock {
                try {
                    val header = getAuthHeader() ?: return@withLock
                    backendApi.deleteInvestment(header, id)
                    synced = true
                } catch (e: Exception) {
                    Log.e("FinoraaxRepository", "Error syncing deleted investment: ${e.localizedMessage}")
                }
            }
            if (synced) syncAllData(force = true)
        }
    }

    // --- NOTIFICATIONS ---
    val allNotifications: Flow<List<NotificationEntity>> = dao.getAllNotificationsFlow()
    
    suspend fun addNotification(notification: NotificationEntity) {
        dao.insertNotification(notification)
        scope.launch {
            var synced = false
            syncMutex.withLock {
                try {
                    val header = getAuthHeader() ?: return@withLock
                    backendApi.addNotification(header, notification)
                    synced = true
                } catch (e: Exception) {
                    Log.e("FinoraaxRepository", "Error syncing notification: ${e.localizedMessage}")
                }
            }
            if (synced) syncAllData(force = true)
        }
    }

    suspend fun markNotificationAsRead(id: Long) {
        dao.markNotificationAsRead(id)
    }

    suspend fun clearNotifications() {
        dao.clearAllNotifications()
        scope.launch {
            var synced = false
            syncMutex.withLock {
                try {
                    val header = getAuthHeader() ?: return@withLock
                    backendApi.clearNotifications(header)
                    synced = true
                } catch (e: Exception) {
                    Log.e("FinoraaxRepository", "Error syncing cleared notifications: ${e.localizedMessage}")
                }
            }
            if (synced) syncAllData(force = true)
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
