package com.example.ui


import android.view.Gravity
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.cardview.widget.CardView
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.*
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.recyclerview.widget.RecyclerView
import com.example.data.*
import com.example.security.SecurityUtils
import com.example.service.CurrencyClient
import com.example.service.GeminiClient
import com.example.viewmodel.FinoraaxViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// ============================================================================
// 1. COLORS, TYPOGRAPHY & THEMES (CLEAN DAYLIGHT FINTECH THEME)
// ============================================================================

val DeepNavyBackground = Color(0xFFF8FAFC)
val RoyalBlueGradient = Color(0xFFF0FDF4)
val CyanPrimary = Color(0xFF2563EB)
val EmeraldAccent = Color(0xFF059669)
val SoftPurpleHighlight = Color(0xFF2563EB)
val GlassCardBackground = Color(0xDCFFFFFF)
val GlassCardBorder = Color(0xFFE2E8F0)
val ElevatedSurface = Color(0xD8F1F5F9)
val PrimaryInk = Color(0xFF0F172A)
val WhiteText = Color(0xFFFFFFFF)
val LightGrayText = Color(0xFF475569)
val SlateMutedText = Color(0xFF64748B)
val RubyRed = Color(0xFFE11D48)

val ObsidianBackground = DeepNavyBackground
val ObsidianCard = GlassCardBackground
val GoldPrimary = EmeraldAccent
val GoldSecondary = CyanPrimary
val WarmText = PrimaryInk
val MutedText = LightGrayText
val JadeGreen = EmeraldAccent

// Keep existing aliases for backwards compatibility
val SageGreen = EmeraldAccent
val SoftSage = Color(0xFFA7F3D0)
val SageBackground = DeepNavyBackground
val SageWhiteCard = Color(0xE8FFFFFF)
val YellowAccent = Color(0xFFF59E0B)
val AlertRed = RubyRed
val SagePrimaryText = PrimaryInk
val SageSecondaryText = LightGrayText

// Dark version alternatives kept as aliases for contrast compatibility
val DarkSageGreen = EmeraldAccent
val DarkSageBackground = DeepNavyBackground
val DarkSageCard = GlassCardBackground
val DarkSageText = PrimaryInk
val DarkSageTextSecondary = LightGrayText

// Set of Material typography styles
val Typography = Typography(
    bodyLarge = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 24.sp,
        letterSpacing = 0.5.sp,
    )
)

private val DarkColorScheme = lightColorScheme(
    primary = EmeraldAccent,
    onPrimary = WhiteText,
    secondary = CyanPrimary,
    onSecondary = WhiteText,
    background = DeepNavyBackground,
    onBackground = PrimaryInk,
    surface = GlassCardBackground,
    onSurface = PrimaryInk,
    error = RubyRed,
    onError = WhiteText,
    outline = GlassCardBorder
)

private val LightColorScheme = lightColorScheme(
    primary = EmeraldAccent,
    onPrimary = WhiteText,
    secondary = CyanPrimary,
    onSecondary = WhiteText,
    background = DeepNavyBackground,
    onBackground = PrimaryInk,
    surface = GlassCardBackground,
    onSurface = PrimaryInk,
    error = RubyRed,
    onError = WhiteText,
    outline = GlassCardBorder
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) {
        DarkColorScheme
    } else {
        LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}

// ============================================================================
// 2. RECYCLERVIEW ADAPTER FOR CHAT
// ============================================================================

class ChatAdapter(private var messages: List<ChatMessage> = emptyList()) :
    RecyclerView.Adapter<ChatAdapter.ChatViewHolder>() {

    @android.annotation.SuppressLint("NotifyDataSetChanged")
    fun updateMessages(newMessages: List<ChatMessage>) {
        messages = newMessages
        notifyDataSetChanged()
    }

    override fun getItemViewType(position: Int): Int {
        return if (messages[position].role == "user") 0 else 1
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ChatViewHolder {
        val context = parent.context
        
        // Root container
        val rootLayout = LinearLayout(context).apply {
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
            orientation = LinearLayout.VERTICAL
            val density = context.resources.displayMetrics.density
            val pad = (8 * density).toInt()
            setPadding(pad, pad, pad, pad)
        }

        // Card container for bubble
        val cardView = CardView(context).apply {
            radius = 16f * context.resources.displayMetrics.density
            useCompatPadding = true
            elevation = 2f * context.resources.displayMetrics.density
        }

        // Layout inside Card
        val bubbleLayout = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            val density = context.resources.displayMetrics.density
            val padHoriz = (12 * density).toInt()
            val padVert = (8 * density).toInt()
            setPadding(padHoriz, padVert, padHoriz, padVert)
        }

        // Message text
        val messageText = TextView(context).apply {
            textSize = 14f
            setTextColor(0xFF1B1B1B.toInt()) // Dark text
        }

        // Time text
        val timeText = TextView(context).apply {
            textSize = 10f
            setTextColor(0xFF757575.toInt()) // Muted text
            val density = context.resources.displayMetrics.density
            setPadding(0, (4 * density).toInt(), 0, 0)
        }

        bubbleLayout.addView(messageText)
        bubbleLayout.addView(timeText)
        cardView.addView(bubbleLayout)
        rootLayout.addView(cardView)

        return ChatViewHolder(rootLayout, cardView, messageText, timeText)
    }

    override fun onBindViewHolder(holder: ChatViewHolder, position: Int) {
        val msg = messages[position]
        holder.bind(msg)
    }

    override fun getItemCount(): Int = messages.size

    class ChatViewHolder(
        val rootView: LinearLayout,
        val cardView: CardView,
        val messageText: TextView,
        val timeText: TextView
    ) : RecyclerView.ViewHolder(rootView) {

        fun bind(message: ChatMessage) {
            messageText.text = message.content
            
            val sdf = SimpleDateFormat("hh:mm a", Locale.getDefault())
            timeText.text = sdf.format(Date(message.timestamp))

            val context = rootView.context
            val density = context.resources.displayMetrics.density
            
            // Align bubble depending on sender
            val params = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply {
                if (message.role == "user") {
                    gravity = Gravity.END
                    setMargins((64 * density).toInt(), 0, 0, 0)
                } else {
                    gravity = Gravity.START
                    setMargins(0, 0, (64 * density).toInt(), 0)
                }
            }
            cardView.layoutParams = params

            // Stylize bubble color
            if (message.role == "user") {
                cardView.setCardBackgroundColor(0xFF059669.toInt()) // Clean Emerald
                messageText.setTextColor(0xFFFFFFFF.toInt()) // Crisp White text
            } else {
                cardView.setCardBackgroundColor(0xFFF1F5F9.toInt()) // Light Elevated Surface
                messageText.setTextColor(0xFF0F172A.toInt()) // Dark Primary Ink text
            }
        }
    }
}

// ============================================================================
// 3. ONBOARDING & LOGIN SCREENS
// ============================================================================

@Composable
fun FinoraaxOnboardingContainer(
    user: UserEntity?,
    onOnboardCompleted: (name: String, email: String, pin: String) -> Unit,
    onLoginSuccess: () -> Unit,
    onRemoteLogin: ((email: String, pin: String, onSuccess: () -> Unit, onError: (String) -> Unit) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    var step by remember { mutableStateOf(0) } // Step 0: Splash, 1: Privacy Onboarding, 2: Leak Detector, 3: AI Advisor, 4: Login Screen, 5: Create Account (Register)
    
    // Auto-advance if already logged in / onboarded
    LaunchedEffect(user) {
        if (user != null && user.sessionToken != null) {
            onLoginSuccess()
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(SageBackground)
    ) {
        when (step) {
            0 -> SplashScreen { step = 1 }
            1 -> PrivacyOnboarding { step = 2 }
            2 -> LeakDetectorOnboarding { step = 3 }
            3 -> AdvisorOnboarding { step = 4 }
            4 -> VaultLoginScreen(
                user = user,
                onLoginSuccess = onLoginSuccess,
                onCreateAccountClick = { step = 5 },
                onRemoteLogin = onRemoteLogin
            )
            5 -> RegisterScreen(onOnboardCompleted = { name, email, pin ->
                onOnboardCompleted(name, email, pin)
            })
        }
    }
}

@Composable
fun SplashScreen(onNext: () -> Unit) {
    LaunchedEffect(Unit) {
        kotlinx.coroutines.delay(1800)
        onNext()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(SageGreen, ObsidianBackground)
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(96.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(SageWhiteCard),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Lock,
                    contentDescription = "Finoraax Logo",
                    tint = SageGreen,
                    modifier = Modifier.size(54.dp)
                )
            }
            Spacer(modifier = Modifier.height(24.dp))
            Text(
                text = "Finoraax",
                style = MaterialTheme.typography.headlineLarge,
                color = WhiteText,
                fontWeight = FontWeight.Bold,
                letterSpacing = 2.sp
            )
            Text(
                text = "Privacy-First Wealth Intelligence",
                style = MaterialTheme.typography.bodyMedium,
                color = SoftSage,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun PrivacyOnboarding(onNext: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.SpaceBetween,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(32.dp))
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                imageVector = Icons.Default.Lock,
                contentDescription = null,
                tint = SageGreen,
                modifier = Modifier.size(80.dp)
            )
            Spacer(modifier = Modifier.height(24.dp))
            Text(
                text = "100% Privacy First",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = SagePrimaryText,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "Traditional financial trackers sell your private logs and bank passwords. Finoraax is engineered with a secure, privacy-first infrastructure. Your transaction logs, budgets, and investments are processed with real-time online capability, with state-of-the-art encryption guarding your experience.",
                style = MaterialTheme.typography.bodyLarge,
                color = SageSecondaryText,
                textAlign = TextAlign.Center,
                lineHeight = 24.sp
            )
        }

        Button(
            onClick = onNext,
            colors = ButtonDefaults.buttonColors(containerColor = SageGreen),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .testTag("privacy_next_btn")
        ) {
            Text("I Value My Privacy", color = WhiteText, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
fun LeakDetectorOnboarding(onNext: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.SpaceBetween,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(32.dp))
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                imageVector = Icons.Default.Warning,
                contentDescription = null,
                tint = YellowAccent,
                modifier = Modifier.size(80.dp)
            )
            Spacer(modifier = Modifier.height(24.dp))
            Text(
                text = "Subscription Leak Detector",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = SagePrimaryText,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "Forgotten web services, gym plans, and expired trials cost the average person hundreds of dollars in automated leaks.\n\nFinoraax automatically reviews recurring bank charges with local processing, scores your subscription health, and prompts you to decommission toxic autopays immediately.",
                style = MaterialTheme.typography.bodyLarge,
                color = SageSecondaryText,
                textAlign = TextAlign.Center,
                lineHeight = 24.sp
            )
        }

        Button(
            onClick = onNext,
            colors = ButtonDefaults.buttonColors(containerColor = SageGreen),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .testTag("leak_next_btn")
        ) {
            Text("Resolve Sub Leaks", color = WhiteText, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
fun AdvisorOnboarding(onNext: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.SpaceBetween,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(32.dp))
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                imageVector = Icons.Default.Face,
                contentDescription = null,
                tint = SageGreen,
                modifier = Modifier.size(80.dp)
            )
            Spacer(modifier = Modifier.height(24.dp))
            Text(
                text = "Smart Financial Advisor",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = SagePrimaryText,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "Finoraax embeds a secure Gemini AI advisor that helps you navigate daily questions without logging out.\n\nFrom spending audits and custom emergency plans to micro-budget caps, receive premium coaching entirely tailored to your actual financial goals.",
                style = MaterialTheme.typography.bodyLarge,
                color = SageSecondaryText,
                textAlign = TextAlign.Center,
                lineHeight = 24.sp
            )
        }

        Button(
            onClick = onNext,
            colors = ButtonDefaults.buttonColors(containerColor = SageGreen),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .testTag("advisor_next_btn")
        ) {
            Text("Unlock Active AI Advisor", color = WhiteText, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegisterScreen(onOnboardCompleted: (name: String, email: String, pin: String) -> Unit) {
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var pin by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
            .verticalScroll(rememberScrollState())
            .imePadding(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Create Local Account",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = SagePrimaryText
        )
        Text(
            text = "Your details are encrypted on-device",
            style = MaterialTheme.typography.bodyMedium,
            color = SageSecondaryText
        )
        Spacer(modifier = Modifier.height(32.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = SageWhiteCard),
            shape = RoundedCornerShape(20.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Display Name") },
                    leadingIcon = { Icon(Icons.Default.Person, contentDescription = null) },
                    modifier = Modifier.fillMaxWidth().testTag("name_input"),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = SageGreen,
                        unfocusedBorderColor = SageSecondaryText.copy(alpha = 0.5f),
                        unfocusedContainerColor = SageBackground,
                        focusedContainerColor = SageWhiteCard
                    )
                )
                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Email Address") },
                    leadingIcon = { Icon(Icons.Default.Email, contentDescription = null) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    modifier = Modifier.fillMaxWidth().testTag("email_input"),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = SageGreen,
                        unfocusedBorderColor = SageSecondaryText.copy(alpha = 0.5f),
                        unfocusedContainerColor = SageBackground,
                        focusedContainerColor = SageWhiteCard
                    )
                )
                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(
                    value = pin,
                    onValueChange = { if (it.length <= 4) pin = it },
                    label = { Text("Security PIN (4 digits)") },
                    leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    visualTransformation = PasswordVisualTransformation(),
                    modifier = Modifier.fillMaxWidth().testTag("pin_input"),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = SageGreen,
                        unfocusedBorderColor = SageSecondaryText.copy(alpha = 0.5f),
                        unfocusedContainerColor = SageBackground,
                        focusedContainerColor = SageWhiteCard
                    )
                )
            }
        }

        if (errorMsg.isNotEmpty()) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = errorMsg, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
        }

        Spacer(modifier = Modifier.height(32.dp))

        Button(
            onClick = {
                if (name.isBlank() || email.isBlank() || pin.length != 4) {
                    errorMsg = "Please fill completely. PIN must be 4 digits."
                } else {
                    onOnboardCompleted(name, email, pin)
                }
            },
            colors = ButtonDefaults.buttonColors(containerColor = SageGreen),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .testTag("register_btn")
        ) {
            Text("Register Secure Vault", color = WhiteText, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VaultLoginScreen(
    user: UserEntity?,
    onLoginSuccess: () -> Unit,
    onCreateAccountClick: () -> Unit,
    onRemoteLogin: ((email: String, pin: String, onSuccess: () -> Unit, onError: (String) -> Unit) -> Unit)? = null
) {
    var email by remember { mutableStateOf("") }
    var pin by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf("") }
    var failedAttempts by remember { mutableStateOf(0) }
    var lockoutTimeLeft by remember { mutableStateOf(0) }
    var isSigningIn by remember { mutableStateOf(false) }

    LaunchedEffect(lockoutTimeLeft) {
        if (lockoutTimeLeft > 0) {
            kotlinx.coroutines.delay(1000)
            lockoutTimeLeft -= 1
        }
    }

    val displayedError = if (lockoutTimeLeft > 0) {
        "Too many failed attempts. Locked out for $lockoutTimeLeft seconds."
    } else {
        errorMsg
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
            .verticalScroll(rememberScrollState())
            .imePadding(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = Icons.Default.Lock,
            contentDescription = null,
            tint = SageGreen,
            modifier = Modifier.size(72.dp)
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "Decrypt Vault",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = SagePrimaryText
        )
        Text(
            text = if (user != null) "Unlock your encrypted local database" else "No active vault detected on this device",
            style = MaterialTheme.typography.bodyMedium,
            color = SageSecondaryText,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(32.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = SageWhiteCard),
            shape = RoundedCornerShape(20.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    enabled = lockoutTimeLeft == 0,
                    label = { Text("Email Address") },
                    leadingIcon = { Icon(Icons.Default.Email, contentDescription = null) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    modifier = Modifier.fillMaxWidth().testTag("login_email_input"),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = SageGreen,
                        unfocusedBorderColor = SageSecondaryText.copy(alpha = 0.5f),
                        unfocusedContainerColor = SageBackground,
                        focusedContainerColor = SageWhiteCard
                    )
                )
                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(
                    value = pin,
                    onValueChange = { if (it.length <= 4) pin = it },
                    enabled = lockoutTimeLeft == 0,
                    label = { Text("Security PIN (4 digits)") },
                    leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    visualTransformation = PasswordVisualTransformation(),
                    modifier = Modifier.fillMaxWidth().testTag("login_pin_input"),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = SageGreen,
                        unfocusedBorderColor = SageSecondaryText.copy(alpha = 0.5f),
                        unfocusedContainerColor = SageBackground,
                        focusedContainerColor = SageWhiteCard
                    )
                )
            }
        }

        if (displayedError.isNotEmpty()) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = displayedError, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
        }

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = {
                if (onRemoteLogin != null) {
                    if (email.isBlank() || pin.length < 4) {
                        errorMsg = "Enter a valid email and 4-digit PIN."
                    } else {
                        isSigningIn = true
                        errorMsg = ""
                        onRemoteLogin(
                            email.trim(),
                            pin,
                            {
                                isSigningIn = false
                                failedAttempts = 0
                                onLoginSuccess()
                            },
                            { err ->
                                isSigningIn = false
                                failedAttempts++
                                if (failedAttempts >= 5) {
                                    lockoutTimeLeft = 30
                                } else {
                                    errorMsg = "$err (${5 - failedAttempts} attempts remaining)"
                                }
                            }
                        )
                    }
                } else if (user == null) {
                    errorMsg = "No local vault exists. Please create an account first."
                } else if (email.trim().lowercase() != user.email.trim().lowercase()) {
                    errorMsg = "Incorrect email address."
                    failedAttempts++
                    if (failedAttempts >= 5) {
                        lockoutTimeLeft = 30
                    }
                } else if (SecurityUtils.hashPin(pin) != user.pinHash) {
                    failedAttempts++
                    if (failedAttempts >= 5) {
                        lockoutTimeLeft = 30
                    } else {
                        val attemptsLeft = 5 - failedAttempts
                        errorMsg = "Incorrect PIN. $attemptsLeft attempts remaining."
                    }
                } else {
                    errorMsg = ""
                    failedAttempts = 0
                    onLoginSuccess()
                }
            },
            enabled = lockoutTimeLeft == 0 && !isSigningIn,
            colors = ButtonDefaults.buttonColors(containerColor = SageGreen),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .testTag("login_submit_btn")
        ) {
            Text("Decrypt Vault", color = WhiteText, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
        }

        Spacer(modifier = Modifier.height(16.dp))

        TextButton(
            onClick = onCreateAccountClick,
            modifier = Modifier.testTag("go_to_create_account_btn")
        ) {
            Text("Don't have a vault? Create Account", color = SageGreen, fontWeight = FontWeight.Bold)
        }
    }
}

// ============================================================================
// 4. MAIN APP SCREEN & SUB-TABS
// ============================================================================

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun MainAppScreen(
    viewModel: FinoraaxViewModel,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Collect Room state triggers
    val user by viewModel.userState.collectAsState()
    val transactions by viewModel.transactionsState.collectAsState()
    val budgets by viewModel.budgetsState.collectAsState()
    val savingsGoals by viewModel.savingsGoalsState.collectAsState()
    val bills by viewModel.billsState.collectAsState()
    val subscriptions by viewModel.subscriptionsState.collectAsState()
    val investments by viewModel.investmentsState.collectAsState()
    val notifications by viewModel.notificationsState.collectAsState()
    val subHealthScore by viewModel.subHealthScoreState.collectAsState()
    val chatHistory by viewModel.chatHistory.collectAsState()
    val isAnalyzing by viewModel.isAnalyzing.collectAsState()
    val advisorAdvice by viewModel.advisorAdvice.collectAsState()

    var activeTab by remember { mutableStateOf(0) } // 0: Overview, 1: Ledger, 2: Budgets, 3: Calendar, 4: Leak Detector, 5: AI Advisor, 6: Wealth/Settings
    
    // Quick ADD states
    var showAddTxDialog by remember { mutableStateOf(false) }
    var showAddGoalDialog by remember { mutableStateOf(false) }

    // Soft ambient frosted canvas wrapping both top/bottom bars and content
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(SageBackground)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .blur(54.dp)
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(EmeraldAccent.copy(alpha = 0.16f), Color.Transparent),
                        center = Offset(size.width * 0.16f, size.height * 0.14f),
                        radius = size.width * 0.55f
                    ),
                    radius = size.width * 0.55f,
                    center = Offset(size.width * 0.16f, size.height * 0.14f)
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(CyanPrimary.copy(alpha = 0.13f), Color.Transparent),
                        center = Offset(size.width * 0.88f, size.height * 0.34f),
                        radius = size.width * 0.50f
                    ),
                    radius = size.width * 0.50f,
                    center = Offset(size.width * 0.88f, size.height * 0.34f)
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(EmeraldAccent.copy(alpha = 0.14f), Color.Transparent),
                        center = Offset(size.width * 0.30f, size.height * 0.94f),
                        radius = size.width * 0.52f
                    ),
                    radius = size.width * 0.52f,
                    center = Offset(size.width * 0.30f, size.height * 0.94f)
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(CyanPrimary.copy(alpha = 0.12f), Color.Transparent),
                        center = Offset(size.width * 0.82f, size.height * 0.95f),
                        radius = size.width * 0.45f
                    ),
                    radius = size.width * 0.45f,
                    center = Offset(size.width * 0.82f, size.height * 0.95f)
                )
            }
        }

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = Color.Transparent,
            topBar = {
            Column(modifier = Modifier.background(Color(0xEBFFFFFF))) {
                TopAppBar(
                    title = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Lock, contentDescription = null, tint = SageGreen, modifier = Modifier.size(22.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Finoraax", fontWeight = FontWeight.Bold, color = SagePrimaryText, letterSpacing = (-0.3).sp)
                        }
                    },
                    windowInsets = WindowInsets.statusBars,
                    actions = {
                        Box {
                            var showNotificationsMenu by remember { mutableStateOf(false) }
                            IconButton(onClick = { showNotificationsMenu = !showNotificationsMenu }) {
                                Box {
                                    Icon(Icons.Default.Notifications, contentDescription = "Alerts", tint = SageSecondaryText)
                                    val unread = notifications.size
                                    if (unread > 0) {
                                        Box(
                                            modifier = Modifier
                                                .size(8.dp)
                                                .align(Alignment.TopEnd)
                                                .background(AlertRed, CircleShape)
                                        )
                                    }
                                }
                            }
                            DropdownMenu(
                                expanded = showNotificationsMenu,
                                onDismissRequest = { showNotificationsMenu = false },
                                shape = RoundedCornerShape(16.dp),
                                containerColor = Color(0xECFFFFFF),
                                tonalElevation = 0.dp,
                                shadowElevation = 10.dp,
                                border = BorderStroke(1.dp, GlassCardBorder),
                                modifier = Modifier.width(280.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 6.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("Finance Protection Notifications", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = SagePrimaryText)
                                    Text(
                                        "Clear",
                                        color = AlertRed,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.clickable { viewModel.clearAllNotifications() }
                                    )
                                }
                                HorizontalDivider(color = GlassCardBorder)
                                if (notifications.isEmpty()) {
                                    DropdownMenuItem(
                                        text = { Text("No active fraud alerts or budget caps exceeded.", fontSize = 12.sp, color = SageSecondaryText) },
                                        onClick = {}
                                    )
                                } else {
                                    notifications.forEach { alert ->
                                        DropdownMenuItem(
                                            text = {
                                                Column {
                                                    Text(alert.title, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = SagePrimaryText)
                                                    Text(alert.message, fontSize = 11.sp, color = SageSecondaryText)
                                                }
                                            },
                                            onClick = {}
                                        )
                                    }
                                }
                            }
                        }
                        IconButton(onClick = onLogout) {
                            Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = "Log out local key", tint = SageSecondaryText)
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Color.Transparent,
                        titleContentColor = SagePrimaryText,
                        actionIconContentColor = SageSecondaryText
                    )
                )
                HorizontalDivider(color = GlassCardBorder)
            }
        },
        bottomBar = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .padding(horizontal = 12.dp, vertical = 10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(62.dp)
                        .shadow(
                            elevation = 16.dp,
                            shape = RoundedCornerShape(26.dp),
                            ambientColor = Color(0x240F172A),
                            spotColor = Color(0x22059669)
                        )
                        .clip(RoundedCornerShape(26.dp))
                        .border(
                            width = 1.dp,
                            brush = Brush.verticalGradient(
                                colors = listOf(Color(0xF5FFFFFF), Color(0x99CBD5E1))
                            ),
                            shape = RoundedCornerShape(26.dp)
                        )
                ) {
                    // Blurred translucent frosted-glass layer behind crisp nav icons/labels
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(
                                        Color(0xD8FFFFFF),
                                        Color(0xCCECFDF5),
                                        Color(0xCCF0F9FF)
                                    )
                                )
                            )
                            .blur(18.dp)
                    )

                    val items = listOf(
                        Triple("Overview", Icons.Default.Home, 0),
                        Triple("Ledger", Icons.AutoMirrored.Filled.List, 1),
                        Triple("Budgets", Icons.Default.Star, 2),
                        Triple("Calendar", Icons.Default.DateRange, 3),
                        Triple("Leak Audit", Icons.Default.Warning, 4),
                        Triple("Advisor", Icons.Default.Face, 5),
                        Triple("Vault", Icons.Default.Settings, 6)
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 6.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        items.forEach { (label, icon, index) ->
                            val isSelected = activeTab == index
                            val shortLabel = if (label == "Leak Audit") "Leaks" else label
                            val itemWeight by animateFloatAsState(
                                targetValue = if (isSelected) 1.85f else 1f,
                                animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                                label = "tabWeight_$index"
                            )
                            val pillColor by animateColorAsState(
                                targetValue = if (isSelected) EmeraldAccent.copy(alpha = 0.14f) else Color.Transparent,
                                label = "tabPill_$index"
                            )
                            val tintColor by animateColorAsState(
                                targetValue = if (isSelected) EmeraldAccent else SlateMutedText,
                                label = "tabTint_$index"
                            )

                            Box(
                                modifier = Modifier
                                    .weight(itemWeight)
                                    .fillMaxHeight()
                                    .clip(RoundedCornerShape(20.dp))
                                    .background(pillColor)
                                    .then(
                                        if (isSelected) {
                                            Modifier.border(
                                                1.dp,
                                                EmeraldAccent.copy(alpha = 0.28f),
                                                RoundedCornerShape(20.dp)
                                            )
                                        } else {
                                            Modifier
                                        }
                                    )
                                    .clickable(
                                        interactionSource = remember { MutableInteractionSource() },
                                        indication = null
                                    ) { activeTab = index }
                                    .testTag("tab_item_$label"),
                                contentAlignment = Alignment.Center
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center,
                                    modifier = Modifier.padding(horizontal = 6.dp)
                                ) {
                                    Icon(
                                        imageVector = icon,
                                        contentDescription = label,
                                        tint = tintColor,
                                        modifier = Modifier.size(if (isSelected) 18.dp else 20.dp)
                                    )
                                    AnimatedVisibility(
                                        visible = isSelected,
                                        enter = fadeIn() + expandHorizontally(),
                                        exit = fadeOut() + shrinkHorizontally()
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(
                                                text = shortLabel,
                                                color = EmeraldAccent,
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (activeTab) {
                0 -> OverviewTab(
                    viewModel = viewModel,
                    user = user,
                    transactions = transactions,
                    subHealthScore = subHealthScore,
                    savingsGoals = savingsGoals,
                    onAddTxClick = { showAddTxDialog = true },
                    onAddGoalClick = { showAddGoalDialog = true }
                )
                1 -> LedgerTab(
                    viewModel = viewModel,
                    transactions = transactions
                )
                2 -> BudgetsAndGoalsTab(
                    viewModel = viewModel,
                    budgets = budgets,
                    goals = savingsGoals,
                    onAddGoal = { showAddGoalDialog = true }
                )
                3 -> CashFlowCalendarTab(
                    viewModel = viewModel,
                    transactions = transactions,
                    bills = bills
                )
                4 -> SubscriptionLeakDetectorTab(
                    viewModel = viewModel,
                    subscriptions = subscriptions,
                    subHealthScore = subHealthScore
                )
                5 -> SmartFinancialAdvisorTab(
                    viewModel = viewModel,
                    chatHistory = chatHistory,
                    isAnalyzing = isAnalyzing,
                    advisorAdvice = advisorAdvice
                )
                6 -> InvestmentsAndSettingsTab(
                    viewModel = viewModel,
                    investments = investments,
                    user = user,
                    onLogout = onLogout
                )
            }

            // Quick add transactions modal
            if (showAddTxDialog) {
                AddTransactionDialog(
                    onDismiss = { showAddTxDialog = false },
                    onSave = { type, cat, amt, date, note ->
                        viewModel.addTransaction(type, cat, amt, date, note)
                        showAddTxDialog = false
                    }
                )
            }

            // Quick add Savings Goals modal
            if (showAddGoalDialog) {
                AddSavingsGoalDialog(
                    onDismiss = { showAddGoalDialog = false },
                    onSave = { name, target, current, date, isEmergency ->
                        viewModel.addSavingsGoal(name, target, current, date, isEmergency)
                        showAddGoalDialog = false
                    }
                )
            }
        }
        }
    }
}

// ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
// ANALYTICAL CHARTS (CASH FLOW, SPENDING DONUT, BUDGETS, LEAKS & PORTFOLIO)
// ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
private val AnalyticsChartPalette = listOf(
    Color(0xFF059669),
    Color(0xFF2563EB),
    Color(0xFFF59E0B),
    Color(0xFFE11D48),
    Color(0xFF8B5CF6),
    Color(0xFF0891B2)
)

@Composable
private fun AnalyticsHeaderRow(
    title: String,
    subtitle: String,
    badgeText: String,
    isDanger: Boolean = false
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = PrimaryInk)
            Text(subtitle, fontSize = 11.sp, color = LightGrayText)
        }
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(999.dp))
                .background((if (isDanger) RubyRed else EmeraldAccent).copy(alpha = 0.12f))
                .border(1.dp, (if (isDanger) RubyRed else EmeraldAccent).copy(alpha = 0.30f), RoundedCornerShape(999.dp))
                .padding(horizontal = 10.dp, vertical = 4.dp)
        ) {
            Text(
                text = badgeText,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = if (isDanger) RubyRed else EmeraldAccent
            )
        }
    }
}

@Composable
fun CashFlowTrendChartCard(transactions: List<TransactionEntity>) {
    val grouped = remember(transactions) {
        transactions
            .groupBy { it.date.take(10).ifBlank { "Recent" } }
            .toSortedMap()
            .entries
            .toList()
            .takeLast(7)
            .map { (date, list) ->
                Triple(
                    date,
                    list.filter { it.type == "INCOME" }.sumOf { it.amount },
                    list.filter { it.type == "EXPENSE" }.sumOf { it.amount }
                )
            }
    }
    val totalIn = transactions.filter { it.type == "INCOME" }.sumOf { it.amount }
    val totalOut = transactions.filter { it.type == "EXPENSE" }.sumOf { it.amount }
    val savingsRate = if (totalIn > 0) (((totalIn - totalOut) / totalIn) * 100).toInt() else 0

    Card(
        modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
        colors = CardDefaults.cardColors(containerColor = GlassCardBackground),
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, GlassCardBorder)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            AnalyticsHeaderRow(
                title = "Cash Flow Trend",
                subtitle = "Inflow vs outflow across recent dates",
                badgeText = "${if (savingsRate >= 0) "+" else ""}$savingsRate% Saved",
                isDanger = savingsRate < 0
            )
            if (grouped.isEmpty()) {
                Text("Log transactions to see cash flow curves.", fontSize = 12.sp, color = LightGrayText)
            } else {
                val maxVal = grouped.maxOf { maxOf(it.second, it.third) }.coerceAtLeast(100.0) * 1.15
                Canvas(modifier = Modifier.fillMaxWidth().height(132.dp)) {
                    val padH = 12.dp.toPx()
                    val padV = 12.dp.toPx()
                    val chartW = (size.width - padH * 2).coerceAtLeast(1f)
                    val chartH = (size.height - padV * 2).coerceAtLeast(1f)
                    val stepX = if (grouped.size > 1) chartW / (grouped.size - 1) else 0f

                    for (step in 1..3) {
                        val y = padV + chartH * (1f - step / 4f)
                        drawLine(
                            color = GlassCardBorder,
                            start = Offset(padH, y),
                            end = Offset(size.width - padH, y),
                            strokeWidth = 1.dp.toPx(),
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 8f))
                        )
                    }
                    drawLine(
                        color = SlateMutedText.copy(alpha = 0.35f),
                        start = Offset(padH, padV + chartH),
                        end = Offset(size.width - padH, padV + chartH),
                        strokeWidth = 1.dp.toPx()
                    )

                    val inPoints = grouped.mapIndexed { idx, (_, inc, _) ->
                        val x = if (grouped.size == 1) size.width / 2f else padH + idx * stepX
                        val y = padV + chartH - (inc / maxVal).toFloat() * chartH
                        Offset(x, y)
                    }
                    val outPoints = grouped.mapIndexed { idx, (_, _, out) ->
                        val x = if (grouped.size == 1) size.width / 2f else padH + idx * stepX
                        val y = padV + chartH - (out / maxVal).toFloat() * chartH
                        Offset(x, y)
                    }

                    if (inPoints.size > 1) {
                        val area = Path().apply {
                            moveTo(inPoints.first().x, padV + chartH)
                            inPoints.forEach { lineTo(it.x, it.y) }
                            lineTo(inPoints.last().x, padV + chartH)
                            close()
                        }
                        drawPath(
                            path = area,
                            brush = Brush.verticalGradient(
                                colors = listOf(EmeraldAccent.copy(alpha = 0.25f), Color.Transparent),
                                startY = padV,
                                endY = padV + chartH
                            )
                        )
                        val inLine = Path().apply {
                            inPoints.forEachIndexed { idx, pt ->
                                if (idx == 0) moveTo(pt.x, pt.y) else lineTo(pt.x, pt.y)
                            }
                        }
                        drawPath(
                            path = inLine,
                            color = EmeraldAccent,
                            style = Stroke(width = 2.6.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                        )
                        val outLine = Path().apply {
                            outPoints.forEachIndexed { idx, pt ->
                                if (idx == 0) moveTo(pt.x, pt.y) else lineTo(pt.x, pt.y)
                            }
                        }
                        drawPath(
                            path = outLine,
                            color = RubyRed,
                            style = Stroke(
                                width = 2.2.dp.toPx(),
                                cap = StrokeCap.Round,
                                join = StrokeJoin.Round,
                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 8f))
                            )
                        )
                    }

                    inPoints.forEach { pt ->
                        drawCircle(color = EmeraldAccent, radius = 4.dp.toPx(), center = pt)
                        drawCircle(color = Color.White, radius = 2.dp.toPx(), center = pt)
                    }
                    outPoints.forEach { pt ->
                        drawCircle(color = RubyRed, radius = 3.5.dp.toPx(), center = pt)
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    val firstDate = grouped.first().first.takeLast(5)
                    val lastDate = grouped.last().first.takeLast(5)
                    Text(firstDate, fontSize = 10.sp, color = SlateMutedText, fontWeight = FontWeight.SemiBold)
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(EmeraldAccent))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Inflow", fontSize = 10.sp, color = LightGrayText, fontWeight = FontWeight.SemiBold)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(RubyRed))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Outflow", fontSize = 10.sp, color = LightGrayText, fontWeight = FontWeight.SemiBold)
                        }
                    }
                    Text(lastDate, fontSize = 10.sp, color = SlateMutedText, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

@Composable
fun ExpenseCategoryDonutCard(transactions: List<TransactionEntity>) {
    val breakdown = remember(transactions) {
        val grouped = transactions
            .filter { it.type == "EXPENSE" }
            .groupBy { it.category.ifBlank { "Other" } }
            .mapValues { (_, list) -> list.sumOf { it.amount } }
            .entries
            .sortedByDescending { it.value }
        val top = grouped.take(4).map { it.key to it.value }.toMutableList()
        if (grouped.size > 4) {
            top.add("Other" to grouped.drop(4).sumOf { it.value })
        }
        top
    }
    val totalOutflow = breakdown.sumOf { it.second }

    Card(
        modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
        colors = CardDefaults.cardColors(containerColor = GlassCardBackground),
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, GlassCardBorder)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            AnalyticsHeaderRow(
                title = "Spending Breakdown",
                subtitle = "Expense distribution by category",
                badgeText = breakdown.firstOrNull()?.let { "Top: ${it.first}" } ?: "No Outflow"
            )
            if (totalOutflow <= 0.0) {
                Text("Expense categories chart will appear once expenses are added.", fontSize = 12.sp, color = LightGrayText)
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.size(112.dp)) {
                        Canvas(modifier = Modifier.size(96.dp)) {
                            val strokeW = 16.dp.toPx()
                            drawArc(
                                color = ElevatedSurface,
                                startAngle = 0f,
                                sweepAngle = 360f,
                                useCenter = false,
                                style = Stroke(strokeW)
                            )
                            var startAngle = -90f
                            val gap = if (breakdown.size > 1) 4f else 0f
                            breakdown.forEachIndexed { idx, (_, amt) ->
                                val sweep = ((amt / totalOutflow) * 360.0).toFloat()
                                val drawSweep = (sweep - gap).coerceAtLeast(2f)
                                drawArc(
                                    color = AnalyticsChartPalette[idx % AnalyticsChartPalette.size],
                                    startAngle = startAngle,
                                    sweepAngle = drawSweep,
                                    useCenter = false,
                                    style = Stroke(strokeW, cap = StrokeCap.Butt)
                                )
                                startAngle += sweep
                            }
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("OUTFLOW", fontSize = 8.sp, color = SlateMutedText, fontWeight = FontWeight.Bold)
                            Text(
                                text = if (totalOutflow >= 1000) "₹${"%.1f".format(totalOutflow / 1000)}k" else "₹${"%.0f".format(totalOutflow)}",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = PrimaryInk
                            )
                        }
                    }

                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        breakdown.forEachIndexed { idx, (cat, amt) ->
                            val pct = ((amt / totalOutflow) * 100).toInt()
                            val dotColor = AnalyticsChartPalette[idx % AnalyticsChartPalette.size]
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                    Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(dotColor))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(cat, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = PrimaryInk, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                                Text("₹${"%,.0f".format(amt)} ($pct%)", fontSize = 10.5.sp, color = LightGrayText, fontWeight = FontWeight.Medium)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun BudgetUtilizationChartCard(budgets: List<BudgetEntity>) {
    val totalLimit = budgets.sumOf { it.limitAmount }
    val totalSpent = budgets.sumOf { it.spentAmount }
    val overallPct = if (totalLimit > 0) ((totalSpent / totalLimit) * 100).toInt() else 0

    Card(
        modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
        colors = CardDefaults.cardColors(containerColor = GlassCardBackground),
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, GlassCardBorder)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            AnalyticsHeaderRow(
                title = "Budget Utilization Analysis",
                subtitle = "Spent vs limit comparison across categories",
                badgeText = "$overallPct% Used",
                isDanger = overallPct >= 100
            )
            if (budgets.isEmpty()) {
                Text("No budget caps active yet.", fontSize = 12.sp, color = LightGrayText)
            } else {
                val display = budgets.take(6)
                val maxVal = display.maxOf { maxOf(it.limitAmount, it.spentAmount) }.coerceAtLeast(100.0)
                Canvas(modifier = Modifier.fillMaxWidth().height(110.dp)) {
                    val slotW = size.width / display.size
                    val barW = (slotW * 0.28f).coerceIn(10.dp.toPx(), 20.dp.toPx())
                    val maxH = size.height - 8.dp.toPx()
                    display.forEachIndexed { idx, b ->
                        val center = slotW * idx + slotW / 2f
                        val limitH = (b.limitAmount / maxVal).toFloat() * maxH
                        val spentH = (b.spentAmount / maxVal).toFloat() * maxH
                        val spentColor = when {
                            b.spentAmount > b.limitAmount -> RubyRed
                            b.limitAmount > 0 && b.spentAmount / b.limitAmount >= 0.85 -> YellowAccent
                            else -> EmeraldAccent
                        }
                        drawRoundRect(
                            color = SlateMutedText.copy(alpha = 0.24f),
                            topLeft = Offset(center - barW - 2.dp.toPx(), size.height - limitH),
                            size = Size(barW, limitH),
                            cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
                        )
                        drawRoundRect(
                            color = spentColor,
                            topLeft = Offset(center + 2.dp.toPx(), size.height - spentH),
                            size = Size(barW, spentH),
                            cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
                        )
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                    display.forEach { b ->
                        Text(
                            text = b.category.take(7),
                            fontSize = 9.5.sp,
                            color = LightGrayText,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            modifier = Modifier.weight(1f),
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun SubscriptionBurnChartCard(subscriptions: List<SubscriptionEntity>) {
    fun monthlyCost(sub: SubscriptionEntity) =
        if (sub.billingCycle.equals("Yearly", true) || sub.billingCycle.equals("Annual", true)) sub.cost / 12.0 else sub.cost
    val active = subscriptions.filter { it.status == "Active" }
    val leaksMo = active.filter { it.isForgotten }.sumOf(::monthlyCost)
    val essentialMo = active.filter { !it.isForgotten }.sumOf(::monthlyCost)
    val totalMo = leaksMo + essentialMo

    Card(
        modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
        colors = CardDefaults.cardColors(containerColor = GlassCardBackground),
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, GlassCardBorder)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            AnalyticsHeaderRow(
                title = "Monthly Burn & Leak Split",
                subtitle = "Essential autopays vs forgotten leaks",
                badgeText = if (leaksMo > 0) "Save ₹${"%,.0f".format(leaksMo * 12)}/yr" else "₹0/yr leak",
                isDanger = leaksMo > 0
            )
            if (totalMo <= 0.0) {
                Text("No active subscriptions contributing to monthly burn.", fontSize = 12.sp, color = LightGrayText)
            } else {
                val essRatio = (essentialMo / totalMo).toFloat().coerceIn(0f, 1f)
                Row(
                    modifier = Modifier.fillMaxWidth().height(12.dp).clip(RoundedCornerShape(999.dp)).background(ElevatedSurface)
                ) {
                    if (essRatio > 0f) {
                        Box(modifier = Modifier.weight(essRatio).fillMaxHeight().background(EmeraldAccent))
                    }
                    if (1f - essRatio > 0.001f) {
                        Box(modifier = Modifier.weight(1f - essRatio).fillMaxHeight().background(RubyRed))
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Essential: ₹${"%,.0f".format(essentialMo)}/mo", fontSize = 11.sp, color = EmeraldAccent, fontWeight = FontWeight.Bold)
                    Text("Leaks: ₹${"%,.0f".format(leaksMo)}/mo", fontSize = 11.sp, color = RubyRed, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun PortfolioAllocationStrip(investments: List<InvestmentEntity>) {
    val total = investments.sumOf { it.currentAmount }
    if (investments.isEmpty() || total <= 0.0) return

    Column(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(10.dp)
                .clip(RoundedCornerShape(999.dp))
                .background(ElevatedSurface),
            horizontalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            investments.sortedByDescending { it.currentAmount }.forEachIndexed { idx, inv ->
                val share = (inv.currentAmount / total).toFloat().coerceAtLeast(0.02f)
                Box(
                    modifier = Modifier
                        .weight(share)
                        .fillMaxHeight()
                        .background(AnalyticsChartPalette[idx % AnalyticsChartPalette.size])
                )
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            investments.sortedByDescending { it.currentAmount }.forEachIndexed { idx, inv ->
                val pct = ((inv.currentAmount / total) * 100).toInt()
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(modifier = Modifier.size(7.dp).clip(CircleShape).background(AnalyticsChartPalette[idx % AnalyticsChartPalette.size]))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("${inv.name} $pct%", fontSize = 10.sp, color = LightGrayText, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

// ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
// TAB 0: OVERVIEW/DASHBOARD
// ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
@Composable
fun OverviewTab(
    viewModel: FinoraaxViewModel,
    user: UserEntity?,
    transactions: List<TransactionEntity>,
    subHealthScore: Int,
    savingsGoals: List<SavingsGoalEntity>,
    onAddTxClick: () -> Unit,
    onAddGoalClick: () -> Unit
) {
    val totalIncome = transactions.filter { it.type == "INCOME" }.sumOf { it.amount }
    val totalExpense = transactions.filter { it.type == "EXPENSE" }.sumOf { it.amount }
    val netBalance = totalIncome - totalExpense

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        // Clean Greeting Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    "Hi, ${user?.name ?: "User"}",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = PrimaryInk
                )
            }
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .background(EmeraldAccent.copy(alpha = 0.14f))
                    .border(1.dp, EmeraldAccent.copy(alpha = 0.3f), RoundedCornerShape(999.dp))
                    .padding(horizontal = 10.dp, vertical = 5.dp)
            ) {
                Text("VAULT ACTIVE", fontSize = 10.sp, color = EmeraldAccent, fontWeight = FontWeight.Bold, letterSpacing = 0.6.sp)
            }
        }

        // Clean Net Liquid Balance Hero Card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            shape = RoundedCornerShape(20.dp),
            border = BorderStroke(1.dp, EmeraldAccent.copy(alpha = 0.25f))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.linearGradient(
                            colors = listOf(GlassCardBackground, RoyalBlueGradient)
                        )
                    )
                    .padding(20.dp)
            ) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "NET LIQUID BALANCE",
                            fontSize = 11.sp,
                            color = LightGrayText,
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = 0.8.sp
                        )
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .background(ElevatedSurface)
                                .border(1.dp, GlassCardBorder, RoundedCornerShape(999.dp))
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text("INR", color = LightGrayText, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "₹${"%,.2f".format(netBalance)}",
                        fontSize = 32.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = PrimaryInk
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        "Total recorded inflow minus tracked outflow",
                        fontSize = 11.sp,
                        color = SlateMutedText
                    )
                }
            }
        }

        // Quick Stats row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Inflow Card
            Card(
                modifier = Modifier.weight(1f),
                colors = CardDefaults.cardColors(containerColor = GlassCardBackground),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, JadeGreen.copy(alpha = 0.28f))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Add, contentDescription = null, tint = JadeGreen, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Salary Inflow", fontSize = 11.sp, color = MutedText)
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text("₹${"%,.2f".format(totalIncome)}", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = JadeGreen)
                }
            }
            
            // Outflow Card
            Card(
                modifier = Modifier.weight(1f),
                colors = CardDefaults.cardColors(containerColor = GlassCardBackground),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, AlertRed.copy(alpha = 0.28f))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Warning, contentDescription = null, tint = AlertRed, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Active Outflow", fontSize = 11.sp, color = MutedText)
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text("₹${"%,.2f".format(totalExpense)}", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = AlertRed)
                }
            }
        }

        // App Health and Leak Indicators
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            colors = CardDefaults.cardColors(containerColor = ObsidianCard),
            shape = RoundedCornerShape(20.dp),
            border = BorderStroke(1.dp, GoldSecondary.copy(alpha = 0.15f)),
            onClick = {}
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Subscription Health Meter", fontWeight = FontWeight.Bold, color = WarmText, fontSize = 14.sp)
                    Text("Forgotten recurring plans reduce your score.", color = MutedText, fontSize = 11.sp)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = if (subHealthScore >= 80) "Optimal Health" else "Leaky Channels Detected", 
                        color = if (subHealthScore >= 80) JadeGreen else AlertRed, 
                        fontWeight = FontWeight.Bold, 
                        fontSize = 13.sp
                    )
                }
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.size(64.dp)
                ) {
                    Canvas(modifier = Modifier.size(54.dp)) {
                        val activeColor = if (subHealthScore >= 80) JadeGreen else GoldPrimary
                        // Background track arc
                        drawArc(
                            color = GoldSecondary.copy(alpha = 0.1f),
                            startAngle = 0f,
                            sweepAngle = 360f,
                            useCenter = false,
                            style = Stroke(6.dp.toPx(), cap = StrokeCap.Round)
                        )
                        // Glowing arc shadow
                        drawArc(
                            color = activeColor.copy(alpha = 0.25f),
                            startAngle = -90f,
                            sweepAngle = 3.6f * subHealthScore,
                            useCenter = false,
                            style = Stroke(10.dp.toPx(), cap = StrokeCap.Round)
                        )
                        // Solid inner progress arc
                        drawArc(
                            color = activeColor,
                            startAngle = -90f,
                            sweepAngle = 3.6f * subHealthScore,
                            useCenter = false,
                            style = Stroke(6.dp.toPx(), cap = StrokeCap.Round)
                        )
                    }
                    Text("$subHealthScore%", fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, color = WarmText)
                }
            }
        }

        // Analytics Graphs: Cash Flow Trend & Expense Distribution Donut
        CashFlowTrendChartCard(transactions = transactions)
        ExpenseCategoryDonutCard(transactions = transactions)

        // Creative Glassmorphism Emergency Fund Runway Widget
        val emergencyGoal = savingsGoals.find { it.isEmergencyFund } ?: SavingsGoalEntity(name = "Emergency Reserve Fund", targetAmount = 15000.0, currentAmount = 8400.0, isEmergencyFund = true)
        val target = emergencyGoal.targetAmount
        val current = emergencyGoal.currentAmount
        val progress = if (target > 0) (current / target).toFloat().coerceIn(0f, 1f) else 0f
        val monthlyOutflow = if (totalExpense > 0) totalExpense else 3000.0
        val runwayMonths = (current / monthlyOutflow)

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            colors = CardDefaults.cardColors(containerColor = GlassCardBackground),
            shape = RoundedCornerShape(24.dp),
            border = BorderStroke(1.dp, GlassCardBorder)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        // Radar status pill badge
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(20.dp))
                                .background(CyanPrimary.copy(alpha = 0.15f))
                                .border(1.dp, CyanPrimary.copy(alpha = 0.4f), RoundedCornerShape(20.dp))
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(7.dp)
                                        .clip(CircleShape)
                                        .background(EmeraldAccent)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "ACTIVE PROTECTION · ${(progress * 100).toInt()}% COVERED",
                                    color = CyanPrimary,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.5.sp
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Emergency Runway Reserve", fontWeight = FontWeight.Bold, color = PrimaryInk, fontSize = 16.sp)
                        Text("Liquidity cushion protecting against spending spikes", color = LightGrayText, fontSize = 11.sp)
                    }
                    IconButton(onClick = onAddGoalClick) {
                        Icon(Icons.Default.Add, contentDescription = "New Goal", tint = CyanPrimary, modifier = Modifier.size(24.dp))
                    }
                }
                
                Spacer(modifier = Modifier.height(16.dp))
                
                // Clean Runway Progress Bar
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(16.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(ElevatedSurface)
                        .border(1.dp, GlassCardBorder, RoundedCornerShape(8.dp))
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val width = size.width
                        val height = size.height
                        val progressWidth = width * progress
                        
                        // 1. Runway dashes down center
                        val dashWidth = 6.dp.toPx()
                        val dashGap = 5.dp.toPx()
                        var currentX = 0f
                        while (currentX < width) {
                            drawRect(
                                color = Color(0xFFCBD5E1),
                                topLeft = androidx.compose.ui.geometry.Offset(currentX, height / 2f - 1.dp.toPx()),
                                size = androidx.compose.ui.geometry.Size(dashWidth, 2.dp.toPx())
                            )
                            currentX += dashWidth + dashGap
                        }
                        
                        // 2. Emerald to Sky progress bar
                        if (progressWidth > 0f) {
                            drawRoundRect(
                                brush = Brush.horizontalGradient(
                                    colors = listOf(EmeraldAccent, CyanPrimary)
                                ),
                                size = androidx.compose.ui.geometry.Size(progressWidth, height),
                                cornerRadius = androidx.compose.ui.geometry.CornerRadius(8.dp.toPx(), 8.dp.toPx())
                            )
                            
                            // 3. Leading Orb Indicator at progress tip
                            drawCircle(
                                color = Color.White,
                                radius = 6.dp.toPx(),
                                center = androidx.compose.ui.geometry.Offset(progressWidth, height / 2f)
                            )
                            drawCircle(
                                color = EmeraldAccent,
                                radius = 4.dp.toPx(),
                                center = androidx.compose.ui.geometry.Offset(progressWidth, height / 2f)
                            )
                        }
                    }
                }
                
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("0M", fontSize = 10.sp, color = SlateMutedText, fontWeight = FontWeight.Bold)
                    Text("1 Month", fontSize = 10.sp, color = SlateMutedText, fontWeight = FontWeight.Bold)
                    Text("3 Months", fontSize = 10.sp, color = SlateMutedText, fontWeight = FontWeight.Bold)
                    Text("6 Months (Goal)", fontSize = 10.sp, color = SlateMutedText, fontWeight = FontWeight.Bold)
                }

                Spacer(modifier = Modifier.height(14.dp))

                // 3-Column Glass Micro-Metrics Grid
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Cushion Set Pill
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(ElevatedSurface)
                            .border(1.dp, GlassCardBorder, RoundedCornerShape(12.dp))
                            .padding(vertical = 10.dp, horizontal = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("CUSHION SET", fontSize = 9.sp, color = LightGrayText, fontWeight = FontWeight.SemiBold, letterSpacing = 0.5.sp)
                            Spacer(modifier = Modifier.height(2.dp))
                            Text("₹${"%,.0f".format(current)}", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = EmeraldAccent)
                        }
                    }
                    // Runway Pill
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(ElevatedSurface)
                            .border(1.dp, GlassCardBorder, RoundedCornerShape(12.dp))
                            .padding(vertical = 10.dp, horizontal = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("RUNWAY", fontSize = 9.sp, color = LightGrayText, fontWeight = FontWeight.SemiBold, letterSpacing = 0.5.sp)
                            Spacer(modifier = Modifier.height(2.dp))
                            Text("${"%.1f".format(runwayMonths)} Months", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = CyanPrimary)
                        }
                    }
                    // Goal Target Pill
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(ElevatedSurface)
                            .border(1.dp, GlassCardBorder, RoundedCornerShape(12.dp))
                            .padding(vertical = 10.dp, horizontal = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("GOAL TARGET", fontSize = 9.sp, color = LightGrayText, fontWeight = FontWeight.SemiBold, letterSpacing = 0.5.sp)
                            Spacer(modifier = Modifier.height(2.dp))
                            Text("₹${"%,.0f".format(target)}", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = PrimaryInk)
                        }
                    }
                }
            }
        }

        // Quick Actions Box
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            colors = CardDefaults.cardColors(containerColor = GlassCardBackground),
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, GlassCardBorder)
        ) {
            Row(
                modifier = Modifier.padding(12.dp).fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = onAddTxClick,
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldAccent, contentColor = WhiteText),
                    modifier = Modifier.weight(1f).height(44.dp).testTag("quick_add_expense_btn"),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Add Record", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
                Button(
                    onClick = onAddGoalClick,
                    colors = ButtonDefaults.buttonColors(containerColor = ElevatedSurface, contentColor = PrimaryInk),
                    border = BorderStroke(1.dp, GlassCardBorder),
                    modifier = Modifier.weight(1f).height(44.dp).testTag("quick_add_goal_btn"),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Favorite, contentDescription = null, modifier = Modifier.size(16.dp), tint = CyanPrimary)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Add Goal", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }

        // Recent Entries Ledger
        Text("Recent Ledger Records", fontWeight = FontWeight.Bold, color = SagePrimaryText, fontSize = 15.sp, modifier = Modifier.padding(vertical = 8.dp))
        
        if (transactions.isEmpty()) {
            Text("No transactions logged. Use ADD to post sample data.", fontSize = 13.sp, color = SageSecondaryText, modifier = Modifier.padding(vertical = 12.dp))
        } else {
            transactions.take(5).forEach { tx ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    colors = CardDefaults.cardColors(containerColor = SageWhiteCard),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(if (tx.type == "INCOME") SageGreen.copy(alpha = 0.15f) else AlertRed.copy(alpha = 0.2f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (tx.type == "INCOME") Icons.Default.Add else Icons.Default.Close,
                                    contentDescription = null,
                                    tint = if (tx.type == "INCOME") SageGreen else AlertRed,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(tx.note.take(24) + if(tx.note.length > 24) "..." else "", fontWeight = FontWeight.Bold, color = SagePrimaryText, fontSize = 13.sp)
                                Text("${tx.category} • ${tx.date}", fontSize = 11.sp, color = SageSecondaryText)
                            }
                        }
                        Text(
                            text = (if (tx.type == "INCOME") "+" else "-") + "₹${"%.2f".format(tx.amount)}",
                            fontWeight = FontWeight.Bold,
                            color = if (tx.type == "INCOME") JadeGreen else AlertRed,
                            fontSize = 14.sp
                        )
                    }
                }
            }
        }
    }
}

// ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
// TAB 1: TRANSACTIONS AND LEDGER IMPORTER
// ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
private fun resolveLedgerCategory(note: String, existingCategory: String): String {
    val resolved = com.example.viewmodel.inferLedgerCategory(note, existingCategory)
    return if (resolved == "Uncategorized") "Other" else resolved
}

private fun ledgerCategoryColor(category: String): Color = when (category) {
    "Salary", "Investment Returns", "Groceries" -> Color(0xFF059669)
    "Dining" -> Color(0xFFD97706)
    "Transport" -> Color(0xFF2563EB)
    "Utilities" -> Color(0xFF0891B2)
    "Entertainment" -> Color(0xFF7C3AED)
    "Shopping" -> Color(0xFFDB2777)
    "Health & Fitness" -> Color(0xFF0D9488)
    "Leaky Subscription" -> Color(0xFFE11D48)
    else -> Color(0xFF475569)
}

@Composable
fun LedgerTab(
    viewModel: FinoraaxViewModel,
    transactions: List<TransactionEntity>
) {
    var statementPasteText by remember { mutableStateOf("") }
    var importResultText by remember { mutableStateOf("") }
    var showImportBox by remember { mutableStateOf(false) }
    var selectedTypeFilter by remember { mutableStateOf("ALL") }
    var selectedCategoryFilter by remember { mutableStateOf("ALL") }

    val categorizedTransactions = remember(transactions) {
        transactions
            .map { tx -> tx to resolveLedgerCategory(tx.note, tx.category) }
            .sortedByDescending { (tx, _) -> tx.date }
    }
    val typeScoped = remember(categorizedTransactions, selectedTypeFilter) {
        categorizedTransactions.filter { (tx, _) -> selectedTypeFilter == "ALL" || tx.type == selectedTypeFilter }
    }
    val categorySummaries = remember(typeScoped) {
        typeScoped.groupBy { it.second }
            .map { (cat, list) -> Triple(cat, list.size, list.sumOf { it.first.amount }) }
            .sortedByDescending { it.third }
    }
    val effectiveCategory = remember(categorySummaries, selectedCategoryFilter) {
        if (selectedCategoryFilter != "ALL" && categorySummaries.none { it.first == selectedCategoryFilter }) "ALL"
        else selectedCategoryFilter
    }
    val visibleTransactions = remember(typeScoped, effectiveCategory) {
        if (effectiveCategory == "ALL") typeScoped else typeScoped.filter { it.second == effectiveCategory }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .imePadding()
    ) {
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 14.dp),
                colors = CardDefaults.cardColors(containerColor = GlassCardBackground),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, GlassCardBorder)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Bank Statement Importer", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = SagePrimaryText)
                        IconButton(onClick = { showImportBox = !showImportBox }) {
                            Icon(imageVector = if (showImportBox) Icons.Default.Close else Icons.Default.Add, contentDescription = null, tint = SageGreen)
                        }
                    }
                    Text("Paste bank statement text data (CSV rows format) to auto-categorize and import.", color = SageSecondaryText, fontSize = 11.sp)
                    
                    if (showImportBox) {
                        Spacer(modifier = Modifier.height(12.dp))
                        OutlinedTextField(
                            value = statementPasteText,
                            onValueChange = { statementPasteText = it },
                            label = { Text("Paste Statement Rows", fontSize = 11.sp) },
                            placeholder = {
                                Text(
                                    "WholeFoods Checkout, Groceries, 145.20, 2026-06-02\nTaco Bistro, Dining, 85.00\nSalary Paycheck, 4200.00",
                                    fontSize = 11.sp,
                                    color = SlateMutedText
                                )
                            },
                            minLines = 4,
                            maxLines = 7,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("statement_paste_input"),
                            shape = RoundedCornerShape(12.dp),
                            textStyle = LocalTextStyle.current.copy(fontSize = 12.sp, color = PrimaryInk),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = EmeraldAccent,
                                unfocusedBorderColor = GlassCardBorder,
                                unfocusedContainerColor = ElevatedSurface,
                                focusedContainerColor = Color(0xFFFFFFFF)
                            )
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Button(
                            onClick = {
                                if (statementPasteText.isBlank()) {
                                    importResultText = "Paste statement text rows before importing."
                                } else {
                                    val count = viewModel.importBankStatementText(statementPasteText)
                                    if (count > 0) {
                                        statementPasteText = ""
                                        importResultText = "Successfully imported $count record${if (count == 1) "" else "s"}!"
                                    } else {
                                        importResultText = "No valid transaction amounts found in pasted lines."
                                    }
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldAccent, contentColor = WhiteText),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(44.dp)
                                .testTag("import_statement_records_btn")
                        ) {
                            Text("Import Statement Records", color = WhiteText, fontWeight = FontWeight.Bold)
                        }

                        if (importResultText.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = importResultText, 
                                color = if (importResultText.contains("Successfully")) EmeraldAccent else RubyRed, 
                                fontWeight = FontWeight.SemiBold, 
                                fontSize = 11.sp, 
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Transaction Log History", fontWeight = FontWeight.Bold, color = PrimaryInk, fontSize = 16.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("ALL" to "All", "INCOME" to "Inflow", "EXPENSE" to "Outflow").forEach { (key, title) ->
                        val active = selectedTypeFilter == key
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .background(if (active) EmeraldAccent.copy(alpha = 0.14f) else ElevatedSurface)
                                .border(1.dp, if (active) EmeraldAccent.copy(alpha = 0.35f) else GlassCardBorder, RoundedCornerShape(999.dp))
                                .clickable { selectedTypeFilter = key }
                                .padding(horizontal = 10.dp, vertical = 5.dp)
                        ) {
                            Text(title, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = if (active) EmeraldAccent else LightGrayText)
                        }
                    }
                }
            }

            // Frosted Scrollable Category Filter Strip
            if (categorySummaries.isNotEmpty()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(bottom = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val allActive = effectiveCategory == "ALL"
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .background(if (allActive) EmeraldAccent else GlassCardBackground)
                            .border(1.dp, if (allActive) EmeraldAccent else GlassCardBorder, RoundedCornerShape(999.dp))
                            .clickable { selectedCategoryFilter = "ALL" }
                            .padding(horizontal = 12.dp, vertical = 7.dp)
                    ) {
                        Text(
                            text = "All Categories (${typeScoped.size})",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (allActive) WhiteText else PrimaryInk
                        )
                    }
                    categorySummaries.forEach { (cat, count, sum) ->
                        val active = effectiveCategory == cat
                        val tint = ledgerCategoryColor(cat)
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .background(if (active) tint.copy(alpha = 0.16f) else GlassCardBackground)
                                .border(1.dp, if (active) tint else GlassCardBorder, RoundedCornerShape(999.dp))
                                .clickable { selectedCategoryFilter = if (active) "ALL" else cat }
                                .padding(horizontal = 11.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(modifier = Modifier.size(7.dp).clip(CircleShape).background(tint))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "$cat ($count) · ₹${"%,.0f".format(sum)}",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (active) tint else PrimaryInk
                            )
                        }
                    }
                }
            }
        }

        if (visibleTransactions.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = GlassCardBackground),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, GlassCardBorder)
                ) {
                    Column(
                        modifier = Modifier.padding(32.dp).fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(Icons.Default.Info, contentDescription = null, tint = SoftSage, modifier = Modifier.size(48.dp))
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("No matching ledger records", fontWeight = FontWeight.Bold, color = PrimaryInk)
                        Text("Import statement rows above or adjust your category filter.", color = LightGrayText, textAlign = TextAlign.Center, fontSize = 12.sp)
                    }
                }
            }
        } else {
            items(visibleTransactions) { (tx, displayCategory) ->
                val catColor = ledgerCategoryColor(displayCategory)
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    colors = CardDefaults.cardColors(containerColor = GlassCardBackground),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, GlassCardBorder)
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(catColor.copy(alpha = 0.14f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (tx.type == "INCOME") Icons.Default.Add else Icons.Default.Close,
                                    contentDescription = null,
                                    tint = if (tx.type == "INCOME") EmeraldAccent else RubyRed,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(tx.note, fontWeight = FontWeight.Bold, color = PrimaryInk, fontSize = 13.sp)
                                Spacer(modifier = Modifier.height(4.dp))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(999.dp))
                                            .background(catColor.copy(alpha = 0.12f))
                                            .border(1.dp, catColor.copy(alpha = 0.25f), RoundedCornerShape(999.dp))
                                            .padding(horizontal = 8.dp, vertical = 2.dp)
                                    ) {
                                        Text(displayCategory, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = catColor)
                                    }
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(tx.date, fontSize = 11.sp, color = SlateMutedText)
                                    if (tx.isRecurring) {
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Icon(Icons.Default.Refresh, contentDescription = "Autopay", tint = EmeraldAccent, modifier = Modifier.size(10.dp))
                                    }
                                }
                            }
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = (if (tx.type == "INCOME") "+" else "-") + "₹${"%.2f".format(tx.amount)}",
                                fontWeight = FontWeight.Bold,
                                color = if (tx.type == "INCOME") EmeraldAccent else RubyRed,
                                fontSize = 14.sp
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            IconButton(onClick = { viewModel.deleteTransaction(tx.id) }, modifier = Modifier.size(24.dp)) {
                                Icon(Icons.Default.Delete, contentDescription = "Delete", tint = RubyRed.copy(alpha = 0.7f), modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}

// ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
// TAB 2: BUDGETS AND GOALS
// ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
@Composable
fun BudgetsAndGoalsTab(
    viewModel: FinoraaxViewModel,
    budgets: List<BudgetEntity>,
    goals: List<SavingsGoalEntity>,
    onAddGoal: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        // Budgeting section
        Text("June Budget Threshold Caps", fontWeight = FontWeight.Bold, color = SagePrimaryText, fontSize = 16.sp, modifier = Modifier.padding(bottom = 12.dp))
        BudgetUtilizationChartCard(budgets = budgets)
        
        if (budgets.isEmpty()) {
            Text("No active budget configurations. Add transaction items to test triggers.", color = SageSecondaryText, fontSize = 12.sp)
        } else {
            budgets.forEach { b ->
                val progress = if (b.limitAmount > 0) (b.spentAmount / b.limitAmount).toFloat().coerceIn(0f, 1.2f) else 0f
                val barProgress = progress.coerceAtMost(1f)
                val overspent = b.spentAmount > b.limitAmount

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 5.dp),
                    colors = CardDefaults.cardColors(containerColor = SageWhiteCard),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(b.category, fontWeight = FontWeight.Bold, color = SagePrimaryText, fontSize = 14.sp)
                            Text(
                                if(overspent) "Overspent!" else "₹${"%,.0f".format(b.spentAmount)} of ₹${"%,.0f".format(b.limitAmount)}",
                                color = if (overspent) AlertRed else SageGreen,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        LinearProgressIndicator(
                            progress = { barProgress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(4.dp)),
                            color = if (overspent) AlertRed else SageGreen,
                            trackColor = SoftSage.copy(alpha = 0.2f)
                        )
                        if (overspent) {
                            Text(
                                text = "Exceeds threshold cap by ₹${"%,.2f".format(b.spentAmount - b.limitAmount)} - Leakage warnings sent",
                                color = AlertRed,
                                fontSize = 10.sp,
                                modifier = Modifier.padding(top = 4.dp),
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Saving Goals section
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Savings Goals Portfolio", fontWeight = FontWeight.Bold, color = SagePrimaryText, fontSize = 16.sp)
            IconButton(onClick = onAddGoal) {
                Icon(Icons.Default.AddCircle, contentDescription = "New Goal", tint = SageGreen)
            }
        }

        if (goals.isEmpty()) {
            Text("No goals entered.", color = SageSecondaryText, fontSize = 12.sp)
        } else {
            goals.forEach { g ->
                val progress = if (g.targetAmount > 0) (g.currentAmount / g.targetAmount).toFloat().coerceIn(0f, 1f) else 0f
                var targetProgressVal by remember { mutableStateOf(g.currentAmount.toString()) }

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 5.dp),
                    colors = CardDefaults.cardColors(containerColor = SageWhiteCard),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = if (g.isEmergencyFund) Icons.Default.Lock else Icons.Default.Favorite,
                                    contentDescription = null,
                                    tint = if (g.isEmergencyFund) SageGreen else YellowAccent
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(g.name, fontWeight = FontWeight.Bold, color = SagePrimaryText, fontSize = 14.sp)
                            }
                            IconButton(onClick = { viewModel.deleteSavingsGoal(g.id) }) {
                                Icon(Icons.Default.Delete, contentDescription = "Delete", tint = AlertRed.copy(alpha = 0.5f), modifier = Modifier.size(16.dp))
                            }
                        }
                        
                        LinearProgressIndicator(
                            progress = { progress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(4.dp)),
                            color = SageGreen,
                            trackColor = SoftSage.copy(alpha = 0.2f)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                "₹${"%,.0f".format(g.currentAmount)} of ₹${"%,.0f".format(g.targetAmount)} (${(progress * 100).toInt()}%)",
                                color = SageSecondaryText,
                                fontSize = 12.sp
                            )
                            Text("Due ${g.targetDate}", fontSize = 11.sp, color = SageSecondaryText)
                        }

                        // Save update inline form
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedTextField(
                                value = targetProgressVal,
                                onValueChange = { targetProgressVal = it },
                                leadingIcon = { Text("₹", color = SageSecondaryText) },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.weight(1f).height(48.dp),
                                shape = RoundedCornerShape(8.dp),
                                textStyle = LocalTextStyle.current.copy(fontSize = 11.sp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Button(
                                onClick = {
                                    val amt = targetProgressVal.toDoubleOrNull() ?: g.currentAmount
                                    viewModel.updateSavingsGoal(g.id, amt)
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = SageWhiteCard),
                                border = BorderStroke(1.dp, SoftSage),
                                modifier = Modifier.height(44.dp),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text("Update Progress", color = SageGreen, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}

// ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
// TAB 3: VISUAL CASH FLOW CALENDAR
// ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
@Composable
fun CashFlowCalendarTab(
    viewModel: FinoraaxViewModel,
    transactions: List<TransactionEntity>,
    bills: List<BillEntity>
) {
    var selectedDay by remember { mutableStateOf(14) } // Default Day selected: June 14
    
    // Setup transactions associated to each day in June 2026
    val daysInMonth = 30
    
    // Quick helper to determine color of date cell
    fun getDayVisualType(day: Int): String {
        // Pad date string e.g. "2026-06-02"
        val dateStr = "2026-06-${day.toString().padStart(2, '0')}"
        val daysTx = transactions.filter { it.date == dateStr }
        val daysBills = bills.filter { it.dueDate == dateStr }
        
        return when {
            daysTx.any { it.type == "INCOME" } -> "INCOME" // Green day
            daysBills.isNotEmpty() -> "BILL" // Red day
            daysTx.any { it.type == "EXPENSE" && it.amount >= 100 } -> "HIGH_EXPENSE" // Yellow Day
            else -> "DEFAULT"
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Text("Encrypted Cash Flow Calendar", fontWeight = FontWeight.Bold, color = SagePrimaryText, fontSize = 16.sp)
        Text("Smart Heatmap: Green Inflow / Red Bills due / Yellow Spikes (>8,000 INR)", color = SageSecondaryText, fontSize = 11.sp, modifier = Modifier.padding(bottom = 12.dp))
        
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = SageWhiteCard),
            shape = RoundedCornerShape(20.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                // Month Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("June 2026", fontWeight = FontWeight.ExtraBold, fontSize = 18.sp, color = SageGreen)
                    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(modifier = Modifier.size(10.dp).background(SoftSage, CircleShape))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Inflow", fontSize = 10.sp, color = SageSecondaryText)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(modifier = Modifier.size(10.dp).background(AlertRed.copy(alpha = 0.3f), CircleShape))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Bill due", fontSize = 10.sp, color = SageSecondaryText)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(modifier = Modifier.size(10.dp).background(YellowAccent.copy(alpha = 0.5f), CircleShape))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Spike", fontSize = 10.sp, color = SageSecondaryText)
                        }
                    }
                }
                
                Spacer(modifier = Modifier.height(16.dp))

                // Days of week banner
                val dayHeaders = listOf("Mo", "Tu", "We", "Th", "Fr", "Sa", "Su")
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    dayHeaders.forEach {
                        Text(it, fontWeight = FontWeight.Bold, color = SageSecondaryText, fontSize = 12.sp, modifier = Modifier.weight(1f), textAlign = TextAlign.Center)
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))

                // Render Calendar blocks (June 2026 starts on Monday June 1)
                val totalWeeks = 5 // 30 days fits nicely
                var currentDayCount = 1

                for (w in 0 until totalWeeks) {
                    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                        for (d in 0 until 7) {
                            val activeDay = currentDayCount
                            if (activeDay <= daysInMonth) {
                                val type = getDayVisualType(activeDay)
                                val cellBgColor = when (type) {
                                    "INCOME" -> SoftSage.copy(alpha = 0.25f)
                                    "BILL" -> AlertRed.copy(alpha = 0.25f)
                                    "HIGH_EXPENSE" -> YellowAccent.copy(alpha = 0.4f)
                                    else -> Color.Transparent
                                }
                                val isSelected = selectedDay == activeDay

                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .aspectRatio(1f)
                                        .padding(3.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(cellBgColor)
                                        .border(
                                            width = if (isSelected) 2.dp else 0.dp,
                                            color = if (isSelected) SageGreen else Color.Transparent,
                                            shape = RoundedCornerShape(8.dp)
                                        )
                                        .clickable { selectedDay = activeDay }
                                        .testTag("calendar_day_$activeDay"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = activeDay.toString(),
                                        fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Normal,
                                        fontSize = 12.sp,
                                        color = SagePrimaryText
                                    )
                                }
                                currentDayCount++
                            } else {
                                Box(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Selected Day Forecast / Events Panel
        val targetDateStr = "2026-06-${selectedDay.toString().padStart(2, '0')}"
        val dayTransactions = transactions.filter { it.date == targetDateStr }
        val dayBills = bills.filter { it.dueDate == targetDateStr }

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = SageWhiteCard),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Events & Projections for Jun $selectedDay, 2026",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = SagePrimaryText
                )
                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

                if (dayTransactions.isEmpty() && dayBills.isEmpty()) {
                    Text("No visual records scheduled for this day. Secure cash flow stable.", fontSize = 12.sp, color = SageSecondaryText)
                } else {
                    dayTransactions.forEach { tx ->
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = if(tx.type == "INCOME") Icons.Default.Add else Icons.Default.Close,
                                    contentDescription = null,
                                    tint = if(tx.type == "INCOME") SageGreen else AlertRed,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(tx.note, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = SagePrimaryText)
                            }
                            Text(
                                text = (if(tx.type == "INCOME") "+" else "-") + "₹${"%.2f".format(tx.amount)}",
                                color = if(tx.type == "INCOME") SageGreen else AlertRed,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    dayBills.forEach { b ->
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.DateRange, contentDescription = null, tint = AlertRed, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Upcoming Bill: ${b.name}", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = AlertRed)
                            }
                            Button(
                                onClick = { viewModel.payBill(b.id) },
                                colors = ButtonDefaults.buttonColors(containerColor = if(b.isPaid) SoftSage else AlertRed),
                                modifier = Modifier.height(28.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                                shape = RoundedCornerShape(6.dp),
                                enabled = !b.isPaid
                            ) {
                                Text(if(b.isPaid) "Paid" else "Pay ₹${b.amount}", color = if(b.isPaid) SageGreen else WhiteText, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}

// ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
// TAB 4: SUBSCRIPTION LEAK DETECTOR Screen
// ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
@Composable
fun SubscriptionLeakDetectorTab(
    viewModel: FinoraaxViewModel,
    subscriptions: List<SubscriptionEntity>,
    subHealthScore: Int
) {
    val activeLeaks = subscriptions.filter { it.status == "Active" && it.isForgotten }
    val regularActive = subscriptions.filter { it.status == "Active" && !it.isForgotten }
    val cancelledPlans = subscriptions.filter { it.status == "Cancelled" }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        // Health score panel
        Card(
            modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
            colors = CardDefaults.cardColors(containerColor = SageWhiteCard),
            shape = RoundedCornerShape(20.dp)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("Subscription Health Meter", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = SagePrimaryText)
                Text("Proactively flags trials and gym passes with 0% checked usage.", color = SageSecondaryText, fontSize = 11.sp, textAlign = TextAlign.Center)
                Spacer(modifier = Modifier.height(16.dp))
                
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.size(100.dp)
                ) {
                    Canvas(modifier = Modifier.size(90.dp)) {
                        drawArc(
                            color = SoftSage,
                            startAngle = 0f,
                            sweepAngle = 360f,
                            useCenter = false,
                            style = Stroke(8.dp.toPx(), cap = StrokeCap.Round)
                        )
                        drawArc(
                            color = if (subHealthScore >= 80) SageGreen else AlertRed,
                            startAngle = -90f,
                            sweepAngle = 3.6f * subHealthScore,
                            useCenter = false,
                            style = Stroke(8.dp.toPx(), cap = StrokeCap.Round)
                        )
                    }
                    Text("$subHealthScore", fontSize = 28.sp, fontWeight = FontWeight.Black, color = SagePrimaryText)
                }
                
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = if(activeLeaks.isEmpty()) "Optimal Cash Flow Secured! Zero active leaks." else "Direct Leak Action Required!",
                    color = if(activeLeaks.isEmpty()) SageGreen else AlertRed,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
            }
        }

        SubscriptionBurnChartCard(subscriptions = subscriptions)

        // Segment 1: Leaking forgotten subscription items
        Text("Leaking Subscriptions Found (${activeLeaks.size})", fontWeight = FontWeight.Bold, color = AlertRed, fontSize = 15.sp, modifier = Modifier.padding(vertical = 8.dp))
        
        if (activeLeaks.isEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
                colors = CardDefaults.cardColors(containerColor = SoftSage.copy(alpha = 0.2f)),
                shape = RoundedCornerShape(12.dp)
            ) {
                Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.CheckCircle, contentDescription = null, tint = SageGreen)
                    Spacer(modifier = Modifier.width(12.dp))
                    Text("Superb job. Your recurrent autopays are fully utilized.", color = SagePrimaryText, fontSize = 12.sp)
                }
            }
        } else {
            activeLeaks.forEach { leak ->
                Card(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                    colors = CardDefaults.cardColors(containerColor = SageWhiteCard),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, AlertRed.copy(alpha = 0.3f))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(leak.name, fontWeight = FontWeight.Bold, color = SagePrimaryText, fontSize = 14.sp)
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Warning, contentDescription = null, tint = YellowAccent, modifier = Modifier.size(10.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(leak.leakReason, fontSize = 11.sp, color = AlertRed, fontWeight = FontWeight.SemiBold)
                                }
                            }
                            Text(
                                text = "₹${leak.cost}/${if(leak.billingCycle == "Monthly") "mo" else "yr"}",
                                fontWeight = FontWeight.ExtraBold,
                                color = AlertRed,
                                fontSize = 14.sp
                            )
                        }
                        
                        Text(
                            text = "Advisor Tip: " + leak.optimizationSuggestion, 
                            color = SageSecondaryText, 
                            fontSize = 11.sp, 
                            modifier = Modifier.padding(vertical = 8.dp)
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = { viewModel.cancelSubscription(leak.id) },
                                colors = ButtonDefaults.buttonColors(containerColor = AlertRed),
                                modifier = Modifier.weight(1f).height(38.dp),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text("Cancel Autopay", color = WhiteText, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                            Button(
                                onClick = { viewModel.keepSubscription(leak.id) },
                                colors = ButtonDefaults.buttonColors(containerColor = SageWhiteCard),
                                border = BorderStroke(1.dp, SoftSage),
                                modifier = Modifier.weight(1f).height(38.dp),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text("Acknowledge Plan", color = SageGreen, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        // Segment 2: Normal active active recurring plans
        Text("Active Managed Recurring Channels (${regularActive.size})", fontWeight = FontWeight.Bold, color = SagePrimaryText, fontSize = 14.sp, modifier = Modifier.padding(top = 16.dp, bottom = 8.dp))
        
        regularActive.forEach { sub ->
            Card(
                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                colors = CardDefaults.cardColors(containerColor = SageWhiteCard),
                shape = RoundedCornerShape(12.dp)
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(sub.name, fontWeight = FontWeight.Bold, color = SagePrimaryText, fontSize = 13.sp)
                        Text("Next renewal: ${sub.nextRenewalDate}", fontSize = 11.sp, color = SageSecondaryText)
                    }
                    Text(
                        text = "₹${sub.cost}/${if(sub.billingCycle == "Monthly") "mo" else "yr"}",
                        fontWeight = FontWeight.Bold,
                        color = SageGreen,
                        fontSize = 13.sp
                    )
                }
            }
        }

        // Segment 3: Cancelled / Clean plans
        if (cancelledPlans.isNotEmpty()) {
            Text("Decommissioned leaks (${cancelledPlans.size})", fontWeight = FontWeight.Bold, color = SageSecondaryText, fontSize = 14.sp, modifier = Modifier.padding(top = 16.dp, bottom = 8.dp))
            cancelledPlans.forEach { sub ->
                Card(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                    colors = CardDefaults.cardColors(containerColor = SageWhiteCard.copy(alpha = 0.6f)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(sub.name, fontWeight = FontWeight.Bold, color = SageSecondaryText, fontSize = 13.sp)
                            Text("Autodebit cancelled fully.", fontSize = 11.sp, color = SageGreen, fontWeight = FontWeight.Bold)
                        }
                        Text(
                            text = "Saved ₹${sub.cost}",
                            color = SageGreen,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

// ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
// TAB 5: SMART AI ADVISOR & CHATBOT
// ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
@Composable
fun TypingIndicator(modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition(label = "typing")
    val dot1Scale by transition.animateFloat(
        initialValue = 0.4f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = keyframes {
                durationMillis = 600
                0.4f at 0
                1.0f at 200
                0.4f at 400
            },
            repeatMode = RepeatMode.Restart
        ),
        label = "dot1"
    )
    val dot2Scale by transition.animateFloat(
        initialValue = 0.4f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = keyframes {
                durationMillis = 600
                0.4f at 150
                1.0f at 350
                0.4f at 550
            },
            repeatMode = RepeatMode.Restart
        ),
        label = "dot2"
    )
    val dot3Scale by transition.animateFloat(
        initialValue = 0.4f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = keyframes {
                durationMillis = 600
                0.4f at 300
                1.0f at 500
                0.4f at 600
            },
            repeatMode = RepeatMode.Restart
        ),
        label = "dot3"
    )

    Row(
        modifier = modifier.padding(horizontal = 8.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        listOf(dot1Scale, dot2Scale, dot3Scale).forEach { scale ->
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .graphicsLayer(scaleX = scale, scaleY = scale)
                    .clip(CircleShape)
                    .background(GoldPrimary)
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SmartFinancialAdvisorTab(
    viewModel: FinoraaxViewModel,
    chatHistory: List<Pair<String, Boolean>>,
    isAnalyzing: Boolean,
    advisorAdvice: String
) {
    var chatInputText by remember { mutableStateOf("") }
    var isAuditExpanded by remember { mutableStateOf(false) }
    var isInputFocused by remember { mutableStateOf(false) }

    val listState = rememberLazyListState()
    val focusManager = LocalFocusManager.current

    val user by viewModel.userState.collectAsState()
    val transactions by viewModel.transactionsState.collectAsState()
    val budgets by viewModel.budgetsState.collectAsState()
    val savingsGoals by viewModel.savingsGoalsState.collectAsState()
    val subscriptions by viewModel.subscriptionsState.collectAsState()
    val chatSuggestions by viewModel.chatSuggestions.collectAsState()
    val hasCloudSession = user?.sessionToken != null

    // Sync latest cloud chat history & prompts whenever user opens Advisor tab
    LaunchedEffect(hasCloudSession) {
        if (hasCloudSession) {
            viewModel.loadChatHistory()
            viewModel.loadChatSuggestions()
        }
    }

    // Auto-scroll smoothly on new messages, streaming tokens, or typing indicator
    val lastMessageLength = chatHistory.lastOrNull()?.first?.length ?: 0
    LaunchedEffect(chatHistory.size, lastMessageLength, isAnalyzing, isInputFocused) {
        val totalItems = chatHistory.size + if (isAnalyzing) 1 else 0
        if (totalItems > 0) {
            listState.animateScrollToItem(totalItems - 1)
        }
    }

    // Dismiss focus cleanly when IME closes
    val isKeyboardVisible = WindowInsets.isImeVisible
    LaunchedEffect(isKeyboardVisible) {
        if (!isKeyboardVisible) {
            focusManager.clearFocus()
        }
    }

    val dynamicShortcuts = remember(transactions, budgets, savingsGoals, subscriptions) {
        buildList {
            add(if (subscriptions.any { it.isForgotten && it.status == "Active" }) "Analyze my subscription leaks" else "Audit my subscriptions")
            add(if (budgets.any { it.spentAmount > it.limitAmount }) "Fix my overspent budgets" else "Summarize my monthly budgets")
            add(if (savingsGoals.any { it.isEmergencyFund }) "How can I grow my runway?" else "Help me set savings goals")
        }
    }

    val submitCurrentMessage = {
        val msg = chatInputText.trim()
        if (msg.isNotEmpty() && !isAnalyzing) {
            viewModel.sendMessageToAdvisor(msg)
            chatInputText = ""
            focusManager.clearFocus()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .imePadding()
            .padding(horizontal = 14.dp, vertical = 10.dp)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) {
                focusManager.clearFocus()
            }
    ) {
        // Compact Top Advisor Bar (title + live status + Audit toggle + Clear)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(EmeraldAccent.copy(alpha = 0.14f))
                        .border(1.dp, EmeraldAccent.copy(alpha = 0.28f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Face,
                        contentDescription = null,
                        tint = EmeraldAccent,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = "Finoraax AI Coach",
                        fontWeight = FontWeight.Bold,
                        color = PrimaryInk,
                        fontSize = 15.sp
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(if (hasCloudSession) EmeraldAccent else YellowAccent)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = if (hasCloudSession) "Cloud AI + Live Context" else "Offline Advisor Mode",
                            color = LightGrayText,
                            fontSize = 10.5.sp
                        )
                    }
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                // Compact Audit Toggle Pill
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(if (isAuditExpanded) EmeraldAccent.copy(alpha = 0.14f) else ElevatedSurface)
                        .border(
                            1.dp,
                            if (isAuditExpanded) EmeraldAccent.copy(alpha = 0.35f) else GlassCardBorder,
                            RoundedCornerShape(999.dp)
                        )
                        .clickable { isAuditExpanded = !isAuditExpanded }
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = if (isAuditExpanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                        contentDescription = "Toggle Audit",
                        tint = EmeraldAccent,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(3.dp))
                    Text(
                        text = "Audit",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = EmeraldAccent
                    )
                }

                IconButton(
                    onClick = { viewModel.clearChatHistory() },
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(ElevatedSurface)
                        .border(1.dp, GlassCardBorder, CircleShape)
                        .testTag("clear_chat_history_btn")
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Clear History",
                        tint = RubyRed.copy(alpha = 0.85f),
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }

        // Expandable Executive Financial Audit Drawer
        AnimatedVisibility(visible = isAuditExpanded) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 10.dp),
                colors = CardDefaults.cardColors(containerColor = GlassCardBackground),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, EmeraldAccent.copy(alpha = 0.32f))
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        "AUTONOMOUS PORTFOLIO AUDIT",
                        fontSize = 9.sp,
                        color = EmeraldAccent,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.8.sp
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = advisorAdvice,
                        color = PrimaryInk,
                        fontSize = 12.sp,
                        lineHeight = 18.sp
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Button(
                        onClick = { viewModel.generateExpertAdvice() },
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldAccent, contentColor = WhiteText),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth().height(38.dp).testTag("trigger_audit_btn"),
                        enabled = !isAnalyzing
                    ) {
                        Text(
                            text = if (isAnalyzing) "Analyzing live telemetry..." else "Generate Advisor Recommendation",
                            color = WhiteText,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 11.5.sp
                        )
                    }
                }
            }
        }

        // Frosted Glass Chat Workspace
        Card(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = GlassCardBackground),
            shape = RoundedCornerShape(20.dp),
            border = BorderStroke(1.dp, GlassCardBorder)
        ) {
            Column(modifier = Modifier.fillMaxSize().padding(12.dp)) {
                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(vertical = 4.dp)
                ) {
                    items(chatHistory) { (msgText, isModel) ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = if (isModel) Arrangement.Start else Arrangement.End,
                            verticalAlignment = Alignment.Bottom
                        ) {
                            if (isModel) {
                                Box(
                                    modifier = Modifier
                                        .size(28.dp)
                                        .clip(CircleShape)
                                        .background(EmeraldAccent.copy(alpha = 0.14f))
                                        .border(1.dp, EmeraldAccent.copy(alpha = 0.25f), CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Face,
                                        contentDescription = "Advisor AI",
                                        tint = EmeraldAccent,
                                        modifier = Modifier.size(15.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                            }

                            Box(
                                modifier = Modifier
                                    .widthIn(max = 268.dp)
                                    .clip(
                                        RoundedCornerShape(
                                            topStart = 18.dp,
                                            topEnd = 18.dp,
                                            bottomStart = if (isModel) 4.dp else 18.dp,
                                            bottomEnd = if (isModel) 18.dp else 4.dp
                                        )
                                    )
                                    .then(
                                        if (isModel) {
                                            Modifier
                                                .background(ElevatedSurface)
                                                .border(
                                                    1.dp,
                                                    GlassCardBorder,
                                                    RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp, bottomStart = 4.dp, bottomEnd = 18.dp)
                                                )
                                        } else {
                                            Modifier.background(
                                                Brush.linearGradient(
                                                    colors = listOf(EmeraldAccent, Color(0xFF047857))
                                                )
                                            )
                                        }
                                    )
                                    .padding(horizontal = 13.dp, vertical = 10.dp)
                            ) {
                                Text(
                                    text = msgText,
                                    fontSize = 13.sp,
                                    color = if (isModel) PrimaryInk else WhiteText,
                                    lineHeight = 19.sp
                                )
                            }
                        }
                    }

                    if (isAnalyzing) {
                        item {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.Start,
                                verticalAlignment = Alignment.Bottom
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(28.dp)
                                        .clip(CircleShape)
                                        .background(EmeraldAccent.copy(alpha = 0.14f))
                                        .border(1.dp, EmeraldAccent.copy(alpha = 0.25f), CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Face,
                                        contentDescription = "Advisor AI",
                                        tint = EmeraldAccent,
                                        modifier = Modifier.size(15.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp, bottomStart = 4.dp, bottomEnd = 18.dp))
                                        .background(ElevatedSurface)
                                        .border(1.dp, GlassCardBorder, RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp, bottomStart = 4.dp, bottomEnd = 18.dp))
                                        .padding(horizontal = 14.dp, vertical = 10.dp)
                                ) {
                                    TypingIndicator()
                                }
                            }
                        }
                    }
                }

                // Horizontally Scrollable Suggestion Pills
                val displaySuggestions = if (chatSuggestions.isNotEmpty()) chatSuggestions else dynamicShortcuts
                HorizontalDivider(color = GlassCardBorder, modifier = Modifier.padding(vertical = 8.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(bottom = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    displaySuggestions.forEach { p ->
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .background(ElevatedSurface)
                                .border(1.dp, GlassCardBorder, RoundedCornerShape(999.dp))
                                .clickable(enabled = !isAnalyzing) {
                                    viewModel.sendMessageToAdvisor(p)
                                    focusManager.clearFocus()
                                }
                                .padding(horizontal = 12.dp, vertical = 7.dp)
                                .testTag("shortcut_$p")
                        ) {
                            Text(
                                text = p,
                                fontSize = 11.sp,
                                color = EmeraldAccent,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1
                            )
                        }
                    }
                }

                // Chat Input Composer Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = chatInputText,
                        onValueChange = { chatInputText = it },
                        placeholder = {
                            Text("Ask about budgets, goals, leaks...", fontSize = 12.sp, color = SlateMutedText)
                        },
                        maxLines = 4,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                        keyboardActions = KeyboardActions(onSend = { submitCurrentMessage() }),
                        modifier = Modifier
                            .weight(1f)
                            .onFocusChanged { isInputFocused = it.isFocused }
                            .testTag("chat_input"),
                        shape = RoundedCornerShape(22.dp),
                        textStyle = LocalTextStyle.current.copy(fontSize = 13.sp, color = PrimaryInk),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = EmeraldAccent,
                            unfocusedBorderColor = GlassCardBorder,
                            unfocusedContainerColor = ElevatedSurface,
                            focusedContainerColor = Color(0xFFFFFFFF)
                        )
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    val canSend = chatInputText.isNotBlank() && !isAnalyzing
                    IconButton(
                        onClick = { submitCurrentMessage() },
                        enabled = canSend,
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(if (canSend) EmeraldAccent else SlateMutedText.copy(alpha = 0.25f))
                            .testTag("send_chat_btn")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Send,
                            contentDescription = "Send",
                            tint = WhiteText,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}

// ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
// TAB 6: INVESTMENTS, CURRENCY CONVERTER, SECURITY & OTHER UTILITIES
// ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
@Composable
fun InvestmentsAndSettingsTab(
    viewModel: FinoraaxViewModel,
    investments: List<InvestmentEntity>,
    user: UserEntity?,
    onLogout: () -> Unit
) {
    var rawCurrencyVal by remember { mutableStateOf("100") }
    var selectedToCurrency by remember { mutableStateOf("EUR") }
    var convertedOutput by remember { mutableStateOf("") }
    var liveRates by remember { mutableStateOf<Map<String, Double>?>(null) }
    var isLoadingRates by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        isLoadingRates = true
        val rates = com.example.service.CurrencyClient.fetchRates()
        if (rates != null) {
            liveRates = rates
        }
        isLoadingRates = false
    }

    val totalInvestmentVal = investments.sumOf { it.currentAmount }
    val totalInvestmentsInit = investments.sumOf { it.initialAmount }
    val growthRate = if (totalInvestmentsInit > 0) ((totalInvestmentVal - totalInvestmentsInit) / totalInvestmentsInit) * 100 else 0.0

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
            .imePadding()
    ) {
        // Investment Profile Portfolio Panel
        Text("Active Growth Investment Portfolio", fontWeight = FontWeight.Bold, color = SagePrimaryText, fontSize = 15.sp, modifier = Modifier.padding(bottom = 8.dp))
        Card(
            modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
            colors = CardDefaults.cardColors(containerColor = SageWhiteCard),
            shape = RoundedCornerShape(20.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("PORTFOLIO NET METRIC VALUE", fontSize = 10.sp, color = SageSecondaryText, fontWeight = FontWeight.Bold)
                        Text("₹${"%,.2f".format(totalInvestmentVal)}", fontSize = 24.sp, fontWeight = FontWeight.Black, color = SagePrimaryText)
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(SageGreen.copy(alpha = 0.15f))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text("+${"%.1f".format(growthRate)}% Growth", color = SageGreen, fontSize = 11.sp, fontWeight = FontWeight.Black)
                    }
                }
                
                Spacer(modifier = Modifier.height(10.dp))
                PortfolioAllocationStrip(investments = investments)
                Spacer(modifier = Modifier.height(8.dp))

                // List individual investment assets
                investments.forEach { inv ->
                    val assetGrowth = ((inv.currentAmount - inv.initialAmount) / inv.initialAmount) * 100
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(inv.name, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = SagePrimaryText)
                            Text("${inv.type} • ${inv.units} units", fontSize = 10.sp, color = SageSecondaryText)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("₹${"%,.2f".format(inv.currentAmount)}", fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, color = SagePrimaryText)
                            Text("+${"%.1f".format(assetGrowth)}%", fontSize = 10.sp, color = SageGreen, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }

        // Live Local Currency Converter Widget
        Text("Interactive Currency Converter", fontWeight = FontWeight.Bold, color = SagePrimaryText, fontSize = 15.sp, modifier = Modifier.padding(bottom = 8.dp))
        Card(
            modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
            colors = CardDefaults.cardColors(containerColor = SageWhiteCard),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = rawCurrencyVal,
                        onValueChange = { rawCurrencyVal = it },
                        label = { Text("USD Base Amount", fontSize = 10.sp) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1.3f).testTag("currency_usd_input"),
                        shape = RoundedCornerShape(8.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = SagePrimaryText,
                            unfocusedTextColor = SagePrimaryText,
                            focusedBorderColor = SageGreen,
                            unfocusedBorderColor = SageSecondaryText.copy(alpha = 0.5f),
                            focusedContainerColor = SageWhiteCard,
                            unfocusedContainerColor = SageBackground,
                            focusedLabelColor = SageGreen,
                            unfocusedLabelColor = SageSecondaryText
                        )
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    
                    // Destination selector
                    val currencies = listOf("EUR", "INR", "GBP", "CAD")
                    var dropdownExpanded by remember { mutableStateOf(false) }
                    Box(modifier = Modifier.weight(0.8f)) {
                        Button(
                            onClick = { dropdownExpanded = true },
                            colors = ButtonDefaults.buttonColors(containerColor = ElevatedSurface),
                            border = BorderStroke(1.dp, GlassCardBorder),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth().height(44.dp)
                        ) {
                            Text(selectedToCurrency, color = SageGreen, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                        DropdownMenu(
                            expanded = dropdownExpanded,
                            onDismissRequest = { dropdownExpanded = false },
                            shape = RoundedCornerShape(16.dp),
                            containerColor = Color(0xECFFFFFF),
                            tonalElevation = 0.dp,
                            shadowElevation = 10.dp,
                            border = BorderStroke(1.dp, GlassCardBorder)
                        ) {
                            currencies.forEach { curr ->
                                DropdownMenuItem(
                                    text = { Text(curr, color = SagePrimaryText, fontSize = 12.sp) },
                                    onClick = {
                                        selectedToCurrency = curr
                                        dropdownExpanded = false
                                    }
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                Button(
                    onClick = {
                        val usd = rawCurrencyVal.toDoubleOrNull() ?: 100.0
                        val rateMap = liveRates
                        val rate = if (rateMap != null && rateMap.containsKey(selectedToCurrency)) {
                            rateMap[selectedToCurrency] ?: 1.0
                        } else {
                            when(selectedToCurrency) {
                                "EUR" -> 0.92
                                "INR" -> 83.45
                                "GBP" -> 0.79
                                "CAD" -> 1.37
                                else -> 1.0
                            }
                        }
                        val source = if (rateMap != null && rateMap.containsKey(selectedToCurrency)) "live online rates" else "offline rates"
                        convertedOutput = "$${"%,.2f".format(usd)} USD = ${"%,.2f".format(usd * rate)} $selectedToCurrency\n*(Using $source: $rate)"
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = SageGreen),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth().testTag("convert_currency_btn")
                ) {
                    if (isLoadingRates) {
                        CircularProgressIndicator(color = WhiteText, modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                    } else {
                        Text("Convert Live Rates", color = WhiteText, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }

                if (convertedOutput.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(convertedOutput, color = SageGreen, fontWeight = FontWeight.Bold, fontSize = 12.sp, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
                }
            }
        }

        // Vault & App Settings
        val clipboardManager = LocalClipboardManager.current
        val alertsEnabled by viewModel.alertsEnabledState.collectAsState()
        var editableName by remember(user?.name) { mutableStateOf(user?.name ?: "") }
        var settingsFeedback by remember { mutableStateOf("") }

        Text("Vault & App Settings", fontWeight = FontWeight.Bold, color = PrimaryInk, fontSize = 15.sp, modifier = Modifier.padding(bottom = 8.dp))

        // 1. Profile & Session Card
        Card(
            modifier = Modifier.fillMaxWidth().padding(bottom = 14.dp),
            colors = CardDefaults.cardColors(containerColor = GlassCardBackground),
            shape = RoundedCornerShape(18.dp),
            border = BorderStroke(1.dp, GlassCardBorder)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(EmeraldAccent.copy(alpha = 0.14f))
                            .border(1.dp, EmeraldAccent.copy(alpha = 0.28f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Person, contentDescription = null, tint = EmeraldAccent, modifier = Modifier.size(20.dp))
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(user?.name ?: "Finoraax Member", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = PrimaryInk)
                        Text(user?.email ?: "member@finoraax.local", fontSize = 11.sp, color = LightGrayText)
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .background(EmeraldAccent.copy(alpha = 0.12f))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text("AES-256", fontSize = 9.5.sp, fontWeight = FontWeight.Bold, color = EmeraldAccent)
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = editableName,
                        onValueChange = { editableName = it },
                        label = { Text("Display Name", fontSize = 11.sp) },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        textStyle = LocalTextStyle.current.copy(fontSize = 13.sp, color = PrimaryInk),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = EmeraldAccent,
                            unfocusedBorderColor = GlassCardBorder,
                            unfocusedContainerColor = ElevatedSurface,
                            focusedContainerColor = Color(0xFFFFFFFF)
                        )
                    )
                    Button(
                        onClick = { viewModel.updateDisplayName(editableName) { settingsFeedback = it } },
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldAccent, contentColor = WhiteText),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.height(50.dp)
                    ) {
                        Text("Save", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // 2. Security & Alert Preferences Card
        Card(
            modifier = Modifier.fillMaxWidth().padding(bottom = 14.dp),
            colors = CardDefaults.cardColors(containerColor = GlassCardBackground),
            shape = RoundedCornerShape(18.dp),
            border = BorderStroke(1.dp, GlassCardBorder)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("SECURITY & ALERTS", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = SlateMutedText, letterSpacing = 0.8.sp)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                        Text("Quick Biometric / PIN Unlock", fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = PrimaryInk)
                        Text("Keep device-level vault unlock preference synced", fontSize = 11.sp, color = LightGrayText)
                    }
                    Switch(
                        checked = user?.biometricEnabled == true,
                        onCheckedChange = { enabled ->
                            viewModel.setBiometricLockEnabled(enabled)
                            settingsFeedback = if (enabled) "Quick unlock enabled" else "Quick unlock disabled"
                        },
                        colors = SwitchDefaults.colors(checkedTrackColor = EmeraldAccent, checkedThumbColor = WhiteText)
                    )
                }

                HorizontalDivider(color = GlassCardBorder)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                        Text("Budget & High-Inflow Alerts", fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = PrimaryInk)
                        Text("Notify automatically when budget caps or spikes occur", fontSize = 11.sp, color = LightGrayText)
                    }
                    Switch(
                        checked = alertsEnabled,
                        onCheckedChange = { enabled ->
                            viewModel.setAlertsEnabled(enabled)
                            settingsFeedback = if (enabled) "Protection alerts enabled" else "Protection alerts paused"
                        },
                        colors = SwitchDefaults.colors(checkedTrackColor = EmeraldAccent, checkedThumbColor = WhiteText)
                    )
                }
            }
        }

        // 3. Cloud Sync, Export & Account Controls Card
        Card(
            modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
            colors = CardDefaults.cardColors(containerColor = GlassCardBackground),
            border = BorderStroke(1.dp, GlassCardBorder),
            shape = RoundedCornerShape(18.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("SYNC, BACKUP & ACCOUNT", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = SlateMutedText, letterSpacing = 0.8.sp)
                Text(
                    "Session Token: " + (user?.sessionToken?.take(14) ?: "Offline") + "...",
                    fontSize = 11.sp,
                    color = LightGrayText
                )

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = { viewModel.forceSyncNow { settingsFeedback = it } },
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldAccent, contentColor = WhiteText),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f).height(42.dp)
                    ) {
                        Text("Sync Cloud Now", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                    Button(
                        onClick = {
                            val csv = viewModel.buildLedgerCsvExport()
                            clipboardManager.setText(AnnotatedString(csv))
                            settingsFeedback = "Copied Ledger CSV to clipboard"
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = ElevatedSurface, contentColor = PrimaryInk),
                        border = BorderStroke(1.dp, GlassCardBorder),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f).height(42.dp)
                    ) {
                        Text("Copy CSV Backup", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }

                if (settingsFeedback.isNotEmpty()) {
                    Text(
                        text = settingsFeedback,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = EmeraldAccent,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                HorizontalDivider(color = GlassCardBorder)

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = {
                            viewModel.reseedDatabase()
                            settingsFeedback = "Sandbox data re-seeded locally"
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = ElevatedSurface, contentColor = EmeraldAccent),
                        border = BorderStroke(1.dp, GlassCardBorder),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f).height(40.dp)
                    ) {
                        Text("Reseed Sandbox", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                    Button(
                        onClick = onLogout,
                        colors = ButtonDefaults.buttonColors(containerColor = RubyRed.copy(alpha = 0.10f), contentColor = RubyRed),
                        border = BorderStroke(1.dp, RubyRed.copy(alpha = 0.28f)),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f).height(40.dp)
                    ) {
                        Text("Lock Vault", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

// ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
// MODAL DIALOGS: MANUAL TRANSACTION ADDER
// ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddTransactionDialog(
    onDismiss: () -> Unit,
    onSave: (type: String, category: String, amount: Double, date: String, note: String) -> Unit
) {
    var type by remember { mutableStateOf("EXPENSE") } // INCOME or EXPENSE
    var category by remember { mutableStateOf("Groceries") }
    var amount by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }
    var date by remember { mutableStateOf("2026-06-14") }
    var errorMessage by remember { mutableStateOf("") }

    val categoriesList = listOf("Groceries", "Dining", "Transport", "Utilities", "Entertainment", "Shopping", "Health & Fitness", "Salary", "Leaky Subscription", "Investment Returns", "Other")

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Log New Record Securely", fontWeight = FontWeight.Bold, color = SagePrimaryText) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Selector Row
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = { type = "INCOME"; if(category=="Groceries") category="Salary" },
                        colors = ButtonDefaults.buttonColors(containerColor = if(type == "INCOME") SageGreen else ElevatedSurface),
                        border = if (type == "INCOME") null else BorderStroke(1.dp, GlassCardBorder),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f).testTag("select_income")
                    ) {
                        Text("income", color = if(type == "INCOME") WhiteText else PrimaryInk, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                    Button(
                        onClick = { type = "EXPENSE"; if(category=="Salary") category="Groceries" },
                        colors = ButtonDefaults.buttonColors(containerColor = if(type == "EXPENSE") SageGreen else ElevatedSurface),
                        border = if (type == "EXPENSE") null else BorderStroke(1.dp, GlassCardBorder),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f).testTag("select_expense")
                    ) {
                        Text("expense", color = if(type == "EXPENSE") WhiteText else PrimaryInk, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }

                // Category Selection Dropdown
                var expandedDropdown by remember { mutableStateOf(false) }
                Column {
                    Text("Category", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = SageSecondaryText)
                    Button(
                        onClick = { expandedDropdown = true },
                        colors = ButtonDefaults.buttonColors(containerColor = ElevatedSurface),
                        border = BorderStroke(1.dp, GlassCardBorder),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().height(44.dp)
                    ) {
                        Text(category, color = SageGreen, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                    DropdownMenu(
                        expanded = expandedDropdown,
                        onDismissRequest = { expandedDropdown = false },
                        shape = RoundedCornerShape(16.dp),
                        containerColor = Color(0xECFFFFFF),
                        tonalElevation = 0.dp,
                        shadowElevation = 10.dp,
                        border = BorderStroke(1.dp, GlassCardBorder)
                    ) {
                        categoriesList.forEach { cat ->
                            DropdownMenuItem(
                                text = { Text(cat, color = SagePrimaryText) },
                                onClick = {
                                    category = cat
                                    expandedDropdown = false
                                }
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = amount,
                    onValueChange = { amount = it },
                    label = { Text("Amount (₹ INR)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth().testTag("add_tx_amount"),
                    shape = RoundedCornerShape(10.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = SageGreen,
                        unfocusedBorderColor = SageSecondaryText.copy(alpha = 0.5f),
                        unfocusedContainerColor = SageBackground,
                        focusedContainerColor = SageWhiteCard
                    )
                )

                OutlinedTextField(
                    value = date,
                    onValueChange = { date = it },
                    label = { Text("Date (YYYY-MM-DD)") },
                    placeholder = { Text("2026-06-14") },
                    modifier = Modifier.fillMaxWidth().testTag("add_tx_date"),
                    shape = RoundedCornerShape(10.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = SageGreen,
                        unfocusedBorderColor = SageSecondaryText.copy(alpha = 0.5f),
                        unfocusedContainerColor = SageBackground,
                        focusedContainerColor = SageWhiteCard
                    )
                )

                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("Short Description / Note") },
                    modifier = Modifier.fillMaxWidth().testTag("add_tx_note"),
                    shape = RoundedCornerShape(10.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = SageGreen,
                        unfocusedBorderColor = SageSecondaryText.copy(alpha = 0.5f),
                        unfocusedContainerColor = SageBackground,
                        focusedContainerColor = SageWhiteCard
                    )
                )

                if (errorMessage.isNotEmpty()) {
                    Text(errorMessage, color = AlertRed, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val doubleAmt = amount.toDoubleOrNull()
                    if (doubleAmt == null || doubleAmt <= 0) {
                        errorMessage = "Please input a positive numeric value for amount."
                    } else if (note.isBlank()) {
                        errorMessage = "Short description cannot be blank."
                    } else if (date.length != 10) {
                        errorMessage = "Please use YYYY-MM-DD date format."
                    } else {
                        onSave(type, category, doubleAmt, date, note)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = SageGreen),
                modifier = Modifier.testTag("submit_add_tx_btn")
            ) {
                Text("Log Transaction", color = WhiteText)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        },
        shape = RoundedCornerShape(22.dp),
        containerColor = Color(0xF2FFFFFF)
    )
}

// ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
// MODAL DIALOGS: SAVINGS GOAL ADDER
// ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
@Composable
fun AddSavingsGoalDialog(
    onDismiss: () -> Unit,
    onSave: (name: String, target: Double, current: Double, date: String, isEmergencyFund: Boolean) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var targetAmount by remember { mutableStateOf("") }
    var currentAmount by remember { mutableStateOf("0") }
    var targetDate by remember { mutableStateOf("2026-12-31") }
    var isEmergency by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Log New Wealth Goal", fontWeight = FontWeight.Bold, color = SagePrimaryText) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Goal Name (e.g. Europe Trip)") },
                    modifier = Modifier.fillMaxWidth().testTag("add_goal_name"),
                    shape = RoundedCornerShape(10.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = SageGreen,
                        unfocusedBorderColor = SageSecondaryText.copy(alpha = 0.5f),
                        unfocusedContainerColor = SageBackground,
                        focusedContainerColor = SageWhiteCard
                    )
                )

                OutlinedTextField(
                    value = targetAmount,
                    onValueChange = { targetAmount = it },
                    label = { Text("Target Goal (₹ INR)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth().testTag("add_goal_target_amt"),
                    shape = RoundedCornerShape(10.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = SageGreen,
                        unfocusedBorderColor = SageSecondaryText.copy(alpha = 0.5f),
                        unfocusedContainerColor = SageBackground,
                        focusedContainerColor = SageWhiteCard
                    )
                )

                OutlinedTextField(
                    value = currentAmount,
                    onValueChange = { currentAmount = it },
                    label = { Text("Starting Fund Cushion (₹ INR)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth().testTag("add_goal_current_amt"),
                    shape = RoundedCornerShape(10.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = SageGreen,
                        unfocusedBorderColor = SageSecondaryText.copy(alpha = 0.5f),
                        unfocusedContainerColor = SageBackground,
                        focusedContainerColor = SageWhiteCard
                    )
                )

                OutlinedTextField(
                    value = targetDate,
                    onValueChange = { targetDate = it },
                    label = { Text("Due Date (YYYY-MM-DD)") },
                    placeholder = { Text("2026-12-31") },
                    modifier = Modifier.fillMaxWidth().testTag("add_goal_due_date"),
                    shape = RoundedCornerShape(10.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = SageGreen,
                        unfocusedBorderColor = SageSecondaryText.copy(alpha = 0.5f),
                        unfocusedContainerColor = SageBackground,
                        focusedContainerColor = SageWhiteCard
                    )
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Checkbox(
                        checked = isEmergency,
                        onCheckedChange = { isEmergency = it }
                    )
                    Text("Is Emergency Backup Fund", fontSize = 12.sp, color = SagePrimaryText, fontWeight = FontWeight.SemiBold)
                }

                if (errorMessage.isNotEmpty()) {
                    Text(errorMessage, color = AlertRed, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val doubleTrg = targetAmount.toDoubleOrNull()
                    val doubleCur = currentAmount.toDoubleOrNull() ?: 0.0
                    if (name.isBlank()) {
                        errorMessage = "Goal name cannot be blank."
                    } else if (doubleTrg == null || doubleTrg <= 0) {
                        errorMessage = "Please enter positive target goal amount."
                    } else if (doubleCur < 0 || doubleCur > doubleTrg) {
                        errorMessage = "Starting fund must be between 0 and your target."
                    } else if (targetDate.length != 10) {
                        errorMessage = "Please use YYYY-MM-DD date format."
                    } else {
                        onSave(name, doubleTrg, doubleCur, targetDate, isEmergency)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = SageGreen),
                modifier = Modifier.testTag("submit_add_goal_btn")
            ) {
                Text("Establish Goal", color = WhiteText)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        },
        containerColor = SageWhiteCard
    )
}

// Additional color placeholders
val SunkenCardBgColor = ObsidianBackground
val ShieldColor = GoldPrimary
val IconsColor = GoldPrimary
val IconsSecondaryColor = MutedText
