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
fun FinoraaxBrandLogo(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val sx = size.width / 40f
        val sy = size.height / 40f

        val crest = Path().apply {
            moveTo(20f * sx, 2.5f * sy)
            lineTo(35f * sx, 9.2f * sy)
            lineTo(35f * sx, 21.2f * sy)
            cubicTo(35f * sx, 29.4f * sy, 28.6f * sx, 35.4f * sy, 20f * sx, 38f * sy)
            cubicTo(11.4f * sx, 35.4f * sy, 5f * sx, 29.4f * sy, 5f * sx, 21.2f * sy)
            lineTo(5f * sx, 9.2f * sy)
            close()
        }
        drawPath(
            path = crest,
            brush = Brush.linearGradient(
                colors = listOf(WhiteText, Color(0xFFF1F5F9)),
                start = Offset.Zero,
                end = Offset(size.width, size.height)
            )
        )
        drawPath(
            path = crest,
            color = CyanPrimary,
            style = Stroke(width = (1.6f * sx).coerceAtLeast(1.4f))
        )

        val monogramF = Path().apply {
            moveTo(11.6f * sx, 12.0f * sy)
            lineTo(23.6f * sx, 12.0f * sy)
            lineTo(21.6f * sx, 15.8f * sy)
            lineTo(16.0f * sx, 15.8f * sy)
            lineTo(16.0f * sx, 19.2f * sy)
            lineTo(21.4f * sx, 19.2f * sy)
            lineTo(19.6f * sx, 22.8f * sy)
            lineTo(16.0f * sx, 22.8f * sy)
            lineTo(16.0f * sx, 28.8f * sy)
            lineTo(11.6f * sx, 28.8f * sy)
            close()
        }
        drawPath(path = monogramF, color = Color(0xFF1D4ED8))

        val barLow = Path().apply {
            moveTo(18.8f * sx, 28.8f * sy)
            lineTo(18.8f * sx, 25.4f * sy)
            lineTo(22.0f * sx, 23.6f * sy)
            lineTo(22.0f * sx, 28.8f * sy)
            close()
        }
        drawPath(path = barLow, color = Color(0xFF60A5FA))

        val barHigh = Path().apply {
            moveTo(24.6f * sx, 28.8f * sy)
            lineTo(24.6f * sx, 20.2f * sy)
            lineTo(28.0f * sx, 17.6f * sy)
            lineTo(28.0f * sx, 28.8f * sy)
            close()
        }
        drawPath(path = barHigh, color = Color(0xFF2563EB))

        val aiPrism = Path().apply {
            moveTo(26.3f * sx, 11.4f * sy)
            lineTo(28.5f * sx, 13.7f * sy)
            lineTo(26.3f * sx, 16.0f * sy)
            lineTo(24.1f * sx, 13.7f * sy)
            close()
        }
        drawPath(path = aiPrism, color = Color(0xFF0284C7))
    }
}

@Composable
fun SplashScreen(onNext: () -> Unit) {
    LaunchedEffect(Unit) {
        kotlinx.coroutines.delay(300)
        onNext()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(WhiteText),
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
                    .background(WhiteText)
                    .border(1.5.dp, Color(0xFFBFDBFE), RoundedCornerShape(24.dp)),
                contentAlignment = Alignment.Center
            ) {
                FinoraaxBrandLogo(modifier = Modifier.size(66.dp))
            }
            Spacer(modifier = Modifier.height(24.dp))
            Text(
                text = "Finoraax",
                style = MaterialTheme.typography.headlineLarge,
                color = Color(0xFF1D4ED8),
                fontWeight = FontWeight.Bold,
                letterSpacing = 2.sp
            )
            Text(
                text = "Privacy-First Wealth Intelligence",
                style = MaterialTheme.typography.bodyMedium,
                color = SlateMutedText,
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

@Composable
private fun AuthAmbientBackdrop(content: @Composable BoxScope.() -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(SageBackground)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .blur(56.dp)
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(EmeraldAccent.copy(alpha = 0.18f), Color.Transparent),
                        center = Offset(size.width * 0.16f, size.height * 0.14f),
                        radius = size.width * 0.60f
                    ),
                    radius = size.width * 0.60f,
                    center = Offset(size.width * 0.16f, size.height * 0.14f)
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(CyanPrimary.copy(alpha = 0.14f), Color.Transparent),
                        center = Offset(size.width * 0.88f, size.height * 0.80f),
                        radius = size.width * 0.55f
                    ),
                    radius = size.width * 0.55f,
                    center = Offset(size.width * 0.88f, size.height * 0.80f)
                )
            }
        }
        content()
    }
}

@Composable
private fun AuthPinDotsIndicator(pinLength: Int) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        for (idx in 0 until 4) {
            val filled = idx < pinLength
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(5.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(if (filled) EmeraldAccent else GlassCardBorder)
            )
        }
    }
}

@Composable
private fun AuthBrandHeader() {
    Row(
        modifier = Modifier.fillMaxWidth().padding(bottom = 18.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            FinoraaxBrandLogo(modifier = Modifier.size(40.dp))
            Spacer(modifier = Modifier.width(10.dp))
            Text("Finoraax", fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF1D4ED8))
        }
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(999.dp))
                .background(EmeraldAccent.copy(alpha = 0.12f))
                .border(1.dp, EmeraldAccent.copy(alpha = 0.30f), RoundedCornerShape(999.dp))
                .padding(horizontal = 10.dp, vertical = 4.dp)
        ) {
            Text("AES-256 VAULT", fontSize = 9.5.sp, fontWeight = FontWeight.Bold, color = EmeraldAccent)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegisterScreen(onOnboardCompleted: (name: String, email: String, pin: String) -> Unit) {
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var pin by remember { mutableStateOf("") }
    var showPin by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf("") }

    AuthAmbientBackdrop {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp)
                .verticalScroll(rememberScrollState())
                .imePadding(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            AuthBrandHeader()

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = GlassCardBackground),
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(1.dp, GlassCardBorder)
            ) {
                Column(modifier = Modifier.padding(22.dp)) {
                    Text(
                        text = "Create Vault Account",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = PrimaryInk
                    )
                    Text(
                        text = "Initialize your encrypted profile & cloud sync key",
                        style = MaterialTheme.typography.bodySmall,
                        color = LightGrayText
                    )
                    Spacer(modifier = Modifier.height(20.dp))

                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Display Name") },
                        leadingIcon = { Icon(Icons.Default.Person, contentDescription = null, tint = SlateMutedText) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                        modifier = Modifier.fillMaxWidth().testTag("name_input"),
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = EmeraldAccent,
                            unfocusedBorderColor = GlassCardBorder,
                            unfocusedContainerColor = ElevatedSurface,
                            focusedContainerColor = Color(0xFFFFFFFF)
                        )
                    )
                    Spacer(modifier = Modifier.height(14.dp))

                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it },
                        label = { Text("Email Address") },
                        leadingIcon = { Icon(Icons.Default.Email, contentDescription = null, tint = SlateMutedText) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Next),
                        modifier = Modifier.fillMaxWidth().testTag("email_input"),
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = EmeraldAccent,
                            unfocusedBorderColor = GlassCardBorder,
                            unfocusedContainerColor = ElevatedSurface,
                            focusedContainerColor = Color(0xFFFFFFFF)
                        )
                    )
                    Spacer(modifier = Modifier.height(14.dp))

                    OutlinedTextField(
                        value = pin,
                        onValueChange = { if (it.length <= 4) pin = it },
                        label = { Text("Security PIN (4 digits)") },
                        leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null, tint = SlateMutedText) },
                        trailingIcon = {
                            Text(
                                text = if (showPin) "Hide" else "Show",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = EmeraldAccent,
                                modifier = Modifier.clickable { showPin = !showPin }.padding(horizontal = 8.dp)
                            )
                        },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Done),
                        visualTransformation = if (showPin) androidx.compose.ui.text.input.VisualTransformation.None else PasswordVisualTransformation(),
                        modifier = Modifier.fillMaxWidth().testTag("pin_input"),
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = EmeraldAccent,
                            unfocusedBorderColor = GlassCardBorder,
                            unfocusedContainerColor = ElevatedSurface,
                            focusedContainerColor = Color(0xFFFFFFFF)
                        )
                    )
                    AuthPinDotsIndicator(pinLength = pin.length)

                    if (errorMsg.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(RubyRed.copy(alpha = 0.08f))
                                .border(1.dp, RubyRed.copy(alpha = 0.25f), RoundedCornerShape(10.dp))
                                .padding(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            Text(text = errorMsg, color = RubyRed, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    Button(
                        onClick = {
                            if (name.isBlank() || email.isBlank() || pin.length != 4) {
                                errorMsg = "Please fill completely. PIN must be 4 digits."
                            } else {
                                onOnboardCompleted(name, email, pin)
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldAccent, contentColor = WhiteText),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("register_btn")
                    ) {
                        Text("Register Secure Vault", color = WhiteText, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = "SHA-256 local PIN protection · Real-time encrypted sync",
                fontSize = 11.sp,
                color = SlateMutedText
            )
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
    var showPin by remember { mutableStateOf(false) }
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

    val submitLogin = {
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
    }

    AuthAmbientBackdrop {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp)
                .verticalScroll(rememberScrollState())
                .imePadding(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            AuthBrandHeader()

            // Frosted Mode Switcher Pill
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 14.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(ElevatedSurface)
                    .border(1.dp, GlassCardBorder, RoundedCornerShape(16.dp))
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFFFFFFFF))
                        .border(1.dp, EmeraldAccent.copy(alpha = 0.25f), RoundedCornerShape(12.dp))
                        .padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Decrypt Vault", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = EmeraldAccent)
                }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onCreateAccountClick() }
                        .padding(vertical = 10.dp)
                        .testTag("go_to_create_account_btn"),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Create Account", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = LightGrayText)
                }
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = GlassCardBackground),
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(1.dp, GlassCardBorder)
            ) {
                Column(modifier = Modifier.padding(22.dp)) {
                    Text(
                        text = "Welcome Back",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = PrimaryInk
                    )
                    Text(
                        text = if (user != null) "Unlock your encrypted vault workspace" else "Sign in with your Finoraax account to sync",
                        style = MaterialTheme.typography.bodySmall,
                        color = LightGrayText
                    )
                    Spacer(modifier = Modifier.height(20.dp))

                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it },
                        enabled = lockoutTimeLeft == 0,
                        label = { Text("Email Address") },
                        leadingIcon = { Icon(Icons.Default.Email, contentDescription = null, tint = SlateMutedText) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Next),
                        modifier = Modifier.fillMaxWidth().testTag("login_email_input"),
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = EmeraldAccent,
                            unfocusedBorderColor = GlassCardBorder,
                            unfocusedContainerColor = ElevatedSurface,
                            focusedContainerColor = Color(0xFFFFFFFF)
                        )
                    )
                    Spacer(modifier = Modifier.height(14.dp))

                    OutlinedTextField(
                        value = pin,
                        onValueChange = { if (it.length <= 4) pin = it },
                        enabled = lockoutTimeLeft == 0,
                        label = { Text("Security PIN (4 digits)") },
                        leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null, tint = SlateMutedText) },
                        trailingIcon = {
                            Text(
                                text = if (showPin) "Hide" else "Show",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = EmeraldAccent,
                                modifier = Modifier.clickable { showPin = !showPin }.padding(horizontal = 8.dp)
                            )
                        },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Done),
                        keyboardActions = KeyboardActions(onDone = { if (lockoutTimeLeft == 0 && !isSigningIn) submitLogin() }),
                        visualTransformation = if (showPin) androidx.compose.ui.text.input.VisualTransformation.None else PasswordVisualTransformation(),
                        modifier = Modifier.fillMaxWidth().testTag("login_pin_input"),
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = EmeraldAccent,
                            unfocusedBorderColor = GlassCardBorder,
                            unfocusedContainerColor = ElevatedSurface,
                            focusedContainerColor = Color(0xFFFFFFFF)
                        )
                    )
                    AuthPinDotsIndicator(pinLength = pin.length)

                    if (displayedError.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(RubyRed.copy(alpha = 0.08f))
                                .border(1.dp, RubyRed.copy(alpha = 0.25f), RoundedCornerShape(10.dp))
                                .padding(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            Text(text = displayedError, color = RubyRed, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    Button(
                        onClick = submitLogin,
                        enabled = lockoutTimeLeft == 0 && !isSigningIn,
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldAccent, contentColor = WhiteText),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("login_submit_btn")
                    ) {
                        if (isSigningIn) {
                            CircularProgressIndicator(color = WhiteText, modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                        } else {
                            Text("Decrypt Vault", color = WhiteText, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = "End-to-end encrypted vault · 4-digit PIN protected",
                fontSize = 11.sp,
                color = SlateMutedText
            )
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
            contentWindowInsets = WindowInsets(0),
            topBar = {
            Column(modifier = Modifier.background(Color(0xEBFFFFFF))) {
                TopAppBar(
                    title = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            FinoraaxBrandLogo(modifier = Modifier.size(30.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Finoraax", fontWeight = FontWeight.Bold, color = Color(0xFF1D4ED8), letterSpacing = (-0.3).sp)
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
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = innerPadding.calculateTopPadding())
                .then(
                    if (activeTab == 5) {
                        Modifier
                            .windowInsetsPadding(WindowInsets.navigationBars)
                            .padding(bottom = 88.dp)
                    } else {
                        Modifier
                    }
                )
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
                4 -> TransactionInsightsTab(
                    transactions = transactions,
                    budgets = budgets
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

        // True Floating Frosted-Glass Pill Navigation Bar hovering cleanly over scrollable content
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(horizontal = 16.dp, vertical = 14.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(58.dp)
                    .shadow(
                        elevation = 24.dp,
                        shape = RoundedCornerShape(999.dp),
                        ambientColor = Color(0x330F172A),
                        spotColor = Color(0x332563EB)
                    )
                    .clip(RoundedCornerShape(999.dp))
                    .border(
                        width = 1.dp,
                        brush = Brush.verticalGradient(
                            colors = listOf(Color(0xFAFFFFFF), Color(0xAACBD5E1))
                        ),
                        shape = RoundedCornerShape(999.dp)
                    )
            ) {
                // Translucent blurred glass layer so scrolling cards flow softly underneath
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(
                                    Color(0xDCFFFFFF),
                                    Color(0xCCF0F9FF),
                                    Color(0xCCECFDF5)
                                )
                            )
                        )
                        .blur(20.dp)
                )

                val items = listOf(
                    Triple("Overview", Icons.Default.Home, 0),
                    Triple("Ledger", Icons.AutoMirrored.Filled.List, 1),
                    Triple("Budgets", Icons.Default.Star, 2),
                    Triple("Calendar", Icons.Default.DateRange, 3),
                    Triple("Insights", Icons.Default.Info, 4),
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
                        val itemWeight by animateFloatAsState(
                            targetValue = if (isSelected) 1.85f else 1f,
                            animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                            label = "tabWeight_$index"
                        )
                        val pillColor by animateColorAsState(
                            targetValue = if (isSelected) CyanPrimary.copy(alpha = 0.12f) else Color.Transparent,
                            label = "tabPill_$index"
                        )
                        val tintColor by animateColorAsState(
                            targetValue = if (isSelected) Color(0xFF1D4ED8) else SlateMutedText,
                            label = "tabTint_$index"
                        )

                        Box(
                            modifier = Modifier
                                .weight(itemWeight)
                                .fillMaxHeight()
                                .clip(RoundedCornerShape(999.dp))
                                .background(pillColor)
                                .then(
                                    if (isSelected) {
                                        Modifier.border(
                                            1.dp,
                                            CyanPrimary.copy(alpha = 0.28f),
                                            RoundedCornerShape(999.dp)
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
                                            text = label,
                                            color = Color(0xFF1D4ED8),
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
    val allSummary = budgets.firstOrNull { it.category.equals("All", ignoreCase = true) }
    val categoryBudgets = budgets.filterNot { it.category.equals("All", ignoreCase = true) }
    val totalsSource = when {
        allSummary != null && allSummary.limitAmount > 0 -> listOf(allSummary)
        categoryBudgets.isNotEmpty() -> categoryBudgets
        else -> budgets
    }
    val totalLimit = totalsSource.sumOf { it.limitAmount }
    val totalSpent = totalsSource.sumOf { it.spentAmount }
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
                subtitle = "True category utilization (% of cap used)",
                badgeText = "$overallPct% Used",
                isDanger = overallPct >= 100
            )
            if (budgets.isEmpty()) {
                Text("No budget caps active yet.", fontSize = 12.sp, color = LightGrayText)
            } else {
                val display = (if (categoryBudgets.isNotEmpty()) categoryBudgets else budgets)
                    .sortedByDescending { if (it.limitAmount > 0) it.spentAmount / it.limitAmount else 0.0 }
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    display.forEach { b ->
                        val pct = if (b.limitAmount > 0) ((b.spentAmount / b.limitAmount) * 100).toInt() else 0
                        val fillFraction = when {
                            pct <= 0 -> 0f
                            else -> (pct / 100f).coerceIn(0.03f, 1f)
                        }
                        val barColor = when {
                            pct >= 100 -> RubyRed
                            pct >= 85 -> YellowAccent
                            else -> EmeraldAccent
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = b.category,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = SagePrimaryText
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = "₹${"%,.0f".format(b.spentAmount)} / ₹${"%,.0f".format(b.limitAmount)}",
                                        fontSize = 11.sp,
                                        color = LightGrayText
                                    )
                                    Box(
                                        modifier = Modifier
                                            .background(barColor.copy(alpha = 0.14f), RoundedCornerShape(999.dp))
                                            .padding(horizontal = 7.dp, vertical = 2.dp)
                                    ) {
                                        Text(
                                            text = "$pct%",
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = barColor
                                        )
                                    }
                                }
                            }
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(10.dp)
                                    .clip(RoundedCornerShape(999.dp))
                                    .background(Color(0xFFE2E8F0))
                                    .border(1.dp, Color(0xFFCBD5E1), RoundedCornerShape(999.dp))
                            ) {
                                if (fillFraction > 0f) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxHeight()
                                            .fillMaxWidth(fillFraction)
                                            .clip(RoundedCornerShape(999.dp))
                                            .background(barColor)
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
            .padding(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 104.dp)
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

        // Spend Efficiency Summary Card (driven by transaction cash flow)
        val spendEfficiencyScore = remember(totalIncome, totalExpense) {
            when {
                totalIncome <= 0.0 && totalExpense <= 0.0 -> 100
                totalIncome <= 0.0 -> 30
                else -> (50 + ((totalIncome - totalExpense) / totalIncome) * 50).toInt().coerceIn(15, 100)
            }
        }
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
                    Text("Spend Efficiency Meter", fontWeight = FontWeight.Bold, color = WarmText, fontSize = 14.sp)
                    Text("Driven by savings rate & transaction discipline.", color = MutedText, fontSize = 11.sp)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = when {
                            spendEfficiencyScore >= 75 -> "Healthy Cash Flow"
                            spendEfficiencyScore >= 50 -> "Moderate Spend Pressure"
                            else -> "High Outflow Alert"
                        },
                        color = if (spendEfficiencyScore >= 75) JadeGreen else if (spendEfficiencyScore >= 50) YellowAccent else AlertRed,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                }
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.size(64.dp)
                ) {
                    Canvas(modifier = Modifier.size(54.dp)) {
                        val activeColor = if (spendEfficiencyScore >= 75) JadeGreen else if (spendEfficiencyScore >= 50) YellowAccent else AlertRed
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
                            sweepAngle = 3.6f * spendEfficiencyScore,
                            useCenter = false,
                            style = Stroke(10.dp.toPx(), cap = StrokeCap.Round)
                        )
                        // Solid inner progress arc
                        drawArc(
                            color = activeColor,
                            startAngle = -90f,
                            sweepAngle = 3.6f * spendEfficiencyScore,
                            useCenter = false,
                            style = Stroke(6.dp.toPx(), cap = StrokeCap.Round)
                        )
                    }
                    Text("$spendEfficiencyScore%", fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, color = WarmText)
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
            .imePadding(),
        contentPadding = PaddingValues(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 104.dp)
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
            .padding(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 104.dp)
    ) {
        // Budgeting section
        Text("June Budget Threshold Caps", fontWeight = FontWeight.Bold, color = SagePrimaryText, fontSize = 16.sp, modifier = Modifier.padding(bottom = 12.dp))
        BudgetUtilizationChartCard(budgets = budgets)
        
        if (budgets.isEmpty()) {
            Text("No active budget configurations. Add transaction items to test triggers.", color = SageSecondaryText, fontSize = 12.sp)
        } else {
            val orderedBudgets = budgets.sortedWith(
                compareByDescending<BudgetEntity> { it.category.equals("All", ignoreCase = true) }
                    .thenByDescending { if (it.limitAmount > 0) it.spentAmount / it.limitAmount else 0.0 }
            )
            orderedBudgets.forEach { b ->
                val isOverall = b.category.equals("All", ignoreCase = true)
                val pct = if (b.limitAmount > 0) ((b.spentAmount / b.limitAmount) * 100).toInt() else 0
                val barFraction = when {
                    pct <= 0 -> 0f
                    else -> (pct / 100f).coerceIn(0.03f, 1f)
                }
                val overspent = b.spentAmount > b.limitAmount
                val statusColor = when {
                    pct >= 100 -> AlertRed
                    pct >= 85 -> YellowAccent
                    else -> SageGreen
                }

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
                            Text(
                                text = if (isOverall) "All (Monthly Cap)" else b.category,
                                fontWeight = FontWeight.Bold,
                                color = SagePrimaryText,
                                fontSize = 14.sp
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = "₹${"%,.0f".format(b.spentAmount)} / ₹${"%,.0f".format(b.limitAmount)}",
                                    color = SagePrimaryText,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Box(
                                    modifier = Modifier
                                        .background(statusColor.copy(alpha = 0.14f), RoundedCornerShape(999.dp))
                                        .padding(horizontal = 8.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = "$pct%",
                                        color = statusColor,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(10.dp)
                                .clip(RoundedCornerShape(999.dp))
                                .background(Color(0xFFE2E8F0))
                                .border(1.dp, Color(0xFFCBD5E1), RoundedCornerShape(999.dp))
                        ) {
                            if (barFraction > 0f) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxHeight()
                                        .fillMaxWidth(barFraction)
                                        .clip(RoundedCornerShape(999.dp))
                                        .background(statusColor)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("$pct% utilized", fontSize = 11.sp, color = SageSecondaryText)
                            Text(
                                text = if (overspent) "Over by ₹${"%,.0f".format(b.spentAmount - b.limitAmount)}" else "₹${"%,.0f".format(b.limitAmount - b.spentAmount)} left",
                                color = if (overspent) AlertRed else SageGreen,
                                fontSize = 11.sp,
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
                val pct = if (g.targetAmount > 0) ((g.currentAmount / g.targetAmount) * 100).toInt() else 0
                val barFraction = when {
                    pct <= 0 -> 0f
                    else -> (pct / 100f).coerceIn(0.03f, 1f)
                }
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
                                Spacer(modifier = Modifier.width(8.dp))
                                Box(
                                    modifier = Modifier
                                        .background(SageGreen.copy(alpha = 0.14f), RoundedCornerShape(999.dp))
                                        .padding(horizontal = 8.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = "$pct%",
                                        color = SageGreen,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }
                            }
                            IconButton(onClick = { viewModel.deleteSavingsGoal(g.id) }) {
                                Icon(Icons.Default.Delete, contentDescription = "Delete", tint = AlertRed.copy(alpha = 0.5f), modifier = Modifier.size(16.dp))
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(10.dp)
                                .clip(RoundedCornerShape(999.dp))
                                .background(Color(0xFFE2E8F0))
                                .border(1.dp, Color(0xFFCBD5E1), RoundedCornerShape(999.dp))
                        ) {
                            if (barFraction > 0f) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxHeight()
                                        .fillMaxWidth(barFraction)
                                        .clip(RoundedCornerShape(999.dp))
                                        .background(SageGreen)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                "₹${"%,.0f".format(g.currentAmount)} of ₹${"%,.0f".format(g.targetAmount)} ($pct%)",
                                color = SageSecondaryText,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold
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
    val todayCal = remember { java.util.Calendar.getInstance() }
    val todayYear = todayCal.get(java.util.Calendar.YEAR)
    val todayMonth = todayCal.get(java.util.Calendar.MONTH) // 0-based
    val todayDay = todayCal.get(java.util.Calendar.DAY_OF_MONTH)
    val todayStr = remember {
        "%04d-%02d-%02d".format(Locale.US, todayYear, todayMonth + 1, todayDay)
    }

    var displayYear by remember { mutableStateOf(todayYear) }
    var displayMonth by remember { mutableStateOf(todayMonth) } // 0-based
    var selectedDay by remember { mutableStateOf(todayDay) }
    var showDayDialog by remember { mutableStateOf(false) }

    val monthPrefix = "%04d-%02d".format(Locale.US, displayYear, displayMonth + 1)
    val monthCal = remember(displayYear, displayMonth) {
        java.util.Calendar.getInstance().apply {
            set(displayYear, displayMonth, 1, 0, 0, 0)
            set(java.util.Calendar.MILLISECOND, 0)
        }
    }
    val daysInMonth = monthCal.getActualMaximum(java.util.Calendar.DAY_OF_MONTH)
    if (selectedDay > daysInMonth) selectedDay = daysInMonth
    val leadingBlanks = (monthCal.get(java.util.Calendar.DAY_OF_WEEK) - java.util.Calendar.MONDAY + 7) % 7
    val monthTitle = remember(displayYear, displayMonth) {
        SimpleDateFormat("MMMM yyyy", Locale.US).format(monthCal.time)
    }
    val shortMonthTitle = remember(displayYear, displayMonth) {
        SimpleDateFormat("MMM", Locale.US).format(monthCal.time)
    }

    val monthTransactions = remember(transactions, monthPrefix) {
        transactions.filter { it.date.trim().take(10).startsWith(monthPrefix) }
    }
    val monthInflow = monthTransactions.filter { it.type == "INCOME" }.sumOf { it.amount }
    val monthOutflow = monthTransactions.filter { it.type != "INCOME" }.sumOf { it.amount }
    val monthNet = monthInflow - monthOutflow
    val monthDueBills = bills.filter { !it.isPaid && it.dueDate.trim().take(10).startsWith(monthPrefix) }.sumOf { it.amount }

    fun getDayFlags(day: Int): Triple<Boolean, Boolean, Boolean> {
        val dateStr = "$monthPrefix-${day.toString().padStart(2, '0')}"
        val daysTx = transactions.filter { it.date.trim().take(10) == dateStr }
        val daysBills = bills.filter { it.dueDate.trim().take(10) == dateStr }
        return Triple(
            daysTx.any { it.type == "INCOME" },
            daysTx.any { it.type != "INCOME" },
            daysBills.isNotEmpty()
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 104.dp)
    ) {
        Text("Interactive Cash Flow Calendar", fontWeight = FontWeight.Bold, color = SagePrimaryText, fontSize = 16.sp)
        Text("Tap any date to inspect inflows, expenses, and upcoming bill dues", color = SageSecondaryText, fontSize = 11.sp, modifier = Modifier.padding(bottom = 12.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = SageWhiteCard),
            shape = RoundedCornerShape(20.dp),
            border = BorderStroke(1.dp, GlassCardBorder)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                // Month Navigation Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Surface(
                            onClick = {
                                if (displayMonth == 0) {
                                    displayMonth = 11
                                    displayYear -= 1
                                } else {
                                    displayMonth -= 1
                                }
                                selectedDay = 1
                            },
                            shape = CircleShape,
                            color = ElevatedSurface,
                            modifier = Modifier.size(32.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text("‹", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = SagePrimaryText)
                            }
                        }
                        Text(monthTitle, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp, color = SageGreen)
                        Surface(
                            onClick = {
                                if (displayMonth == 11) {
                                    displayMonth = 0
                                    displayYear += 1
                                } else {
                                    displayMonth += 1
                                }
                                selectedDay = 1
                            },
                            shape = CircleShape,
                            color = ElevatedSurface,
                            modifier = Modifier.size(32.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text("›", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = SagePrimaryText)
                            }
                        }
                    }

                    Surface(
                        onClick = {
                            displayYear = todayYear
                            displayMonth = todayMonth
                            selectedDay = todayDay
                        },
                        shape = RoundedCornerShape(999.dp),
                        color = SageGreen.copy(alpha = 0.12f),
                        border = BorderStroke(1.dp, SageGreen.copy(alpha = 0.3f))
                    ) {
                        Text(
                            "Today",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = SageGreen,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Monthly Cash-Flow Summary Ribbon
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        modifier = Modifier.weight(1f),
                        color = ElevatedSurface,
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Column(modifier = Modifier.padding(8.dp)) {
                            Text("INFLOW", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = SageSecondaryText)
                            Text("+₹${"%,.0f".format(monthInflow)}", fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, color = SageGreen, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                    Surface(
                        modifier = Modifier.weight(1f),
                        color = ElevatedSurface,
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Column(modifier = Modifier.padding(8.dp)) {
                            Text("OUTFLOW", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = SageSecondaryText)
                            Text("-₹${"%,.0f".format(monthOutflow)}", fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, color = AlertRed, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                    Surface(
                        modifier = Modifier.weight(1f),
                        color = ElevatedSurface,
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Column(modifier = Modifier.padding(8.dp)) {
                            Text("NET / BILLS", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = SageSecondaryText)
                            Text(
                                text = if (monthDueBills > 0) "Due ₹${"%,.0f".format(monthDueBills)}" else "${if (monthNet >= 0) "+" else "-"}₹${"%,.0f".format(kotlin.math.abs(monthNet))}",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (monthDueBills > 0) YellowAccent else if (monthNet >= 0) SageGreen else AlertRed,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Legend Row
                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(modifier = Modifier.size(8.dp).background(SageGreen, CircleShape))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Income", fontSize = 10.sp, color = SageSecondaryText)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(modifier = Modifier.size(8.dp).background(AlertRed, CircleShape))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Expense", fontSize = 10.sp, color = SageSecondaryText)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(modifier = Modifier.size(8.dp).background(YellowAccent, CircleShape))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Bill Due", fontSize = 10.sp, color = SageSecondaryText)
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Days of week banner
                val dayHeaders = listOf("Mo", "Tu", "We", "Th", "Fr", "Sa", "Su")
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    dayHeaders.forEach {
                        Text(it, fontWeight = FontWeight.Bold, color = SageSecondaryText, fontSize = 11.sp, modifier = Modifier.weight(1f), textAlign = TextAlign.Center)
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))

                val totalCells = leadingBlanks + daysInMonth
                val totalWeeks = (totalCells + 6) / 7

                for (w in 0 until totalWeeks) {
                    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                        for (d in 0 until 7) {
                            val cellIndex = w * 7 + d
                            val activeDay = cellIndex - leadingBlanks + 1
                            if (activeDay in 1..daysInMonth) {
                                val dateStr = "$monthPrefix-${activeDay.toString().padStart(2, '0')}"
                                val (hasInflow, hasOutflow, hasBill) = getDayFlags(activeDay)
                                val cellBgColor = when {
                                    hasInflow && !hasOutflow -> SoftSage.copy(alpha = 0.28f)
                                    hasOutflow -> AlertRed.copy(alpha = 0.12f)
                                    hasBill -> YellowAccent.copy(alpha = 0.22f)
                                    dateStr == todayStr -> SageGreen.copy(alpha = 0.1f)
                                    else -> Color.Transparent
                                }
                                val isSelected = selectedDay == activeDay

                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .aspectRatio(1f)
                                        .padding(2.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(cellBgColor)
                                        .border(
                                            width = if (isSelected) 2.dp else if (dateStr == todayStr) 1.dp else 0.dp,
                                            color = if (isSelected) SageGreen else if (dateStr == todayStr) YellowAccent else Color.Transparent,
                                            shape = RoundedCornerShape(10.dp)
                                        )
                                        .clickable {
                                            selectedDay = activeDay
                                            showDayDialog = true
                                        }
                                        .testTag("calendar_day_$activeDay"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Center
                                    ) {
                                        Text(
                                            text = activeDay.toString(),
                                            fontWeight = if (isSelected || dateStr == todayStr) FontWeight.ExtraBold else FontWeight.Medium,
                                            fontSize = 12.sp,
                                            color = if (isSelected) SageGreen else SagePrimaryText
                                        )
                                        if (hasInflow || hasOutflow || hasBill) {
                                            Spacer(modifier = Modifier.height(2.dp))
                                            Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                                if (hasInflow) Box(modifier = Modifier.size(4.dp).background(SageGreen, CircleShape))
                                                if (hasOutflow) Box(modifier = Modifier.size(4.dp).background(AlertRed, CircleShape))
                                                if (hasBill) Box(modifier = Modifier.size(4.dp).background(YellowAccent, CircleShape))
                                            }
                                        }
                                    }
                                }
                            } else {
                                Box(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Selected Day Drilldown Panel
        val targetDateStr = "$monthPrefix-${selectedDay.toString().padStart(2, '0')}"
        val dayTransactions = transactions.filter { it.date.trim().take(10) == targetDateStr }
        val dayBills = bills.filter { it.dueDate.trim().take(10) == targetDateStr }
        val dayInflow = dayTransactions.filter { it.type == "INCOME" }.sumOf { it.amount }
        val dayOutflow = dayTransactions.filter { it.type != "INCOME" }.sumOf { it.amount }

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = SageWhiteCard),
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, GlassCardBorder)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Cash Flow • $shortMonthTitle $selectedDay, $displayYear",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = SagePrimaryText
                    )
                    Text(
                        text = "+₹${"%,.0f".format(dayInflow)} / -₹${"%,.0f".format(dayOutflow)}",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (dayInflow >= dayOutflow) SageGreen else AlertRed
                    )
                }
                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                CalendarDayActivityList(
                    dayTransactions = dayTransactions,
                    dayBills = dayBills,
                    onPayBill = { billId -> viewModel.payBill(billId) }
                )
            }
        }

        if (showDayDialog) {
            AlertDialog(
                onDismissRequest = { showDayDialog = false },
                containerColor = SageWhiteCard,
                title = {
                    Column {
                        Text(
                            text = "Transactions • $shortMonthTitle $selectedDay, $displayYear",
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = SagePrimaryText
                        )
                        Text(
                            text = "In: +₹${"%,.0f".format(dayInflow)} • Out: -₹${"%,.0f".format(dayOutflow)}",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (dayInflow >= dayOutflow) SageGreen else AlertRed
                        )
                    }
                },
                text = {
                    Column(modifier = Modifier.heightIn(max = 360.dp).verticalScroll(rememberScrollState())) {
                        CalendarDayActivityList(
                            dayTransactions = dayTransactions,
                            dayBills = dayBills,
                            onPayBill = { billId -> viewModel.payBill(billId) }
                        )
                    }
                },
                confirmButton = {
                    TextButton(onClick = { showDayDialog = false }) {
                        Text("Close", color = SageGreen, fontWeight = FontWeight.Bold)
                    }
                }
            )
        }

        // Upcoming Bills Across All Months (Tap to jump to due date)
        if (bills.isNotEmpty()) {
            Spacer(modifier = Modifier.height(14.dp))
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = SageWhiteCard),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, GlassCardBorder)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Upcoming Bills (${bills.count { !it.isPaid }} unpaid)", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = SagePrimaryText)
                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                    bills.sortedBy { it.dueDate }.forEach { bill ->
                        val title = bill.name.takeIf { it.isNotBlank() && it != "null" } ?: bill.category.ifBlank { "Scheduled Bill" }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    val parts = bill.dueDate.split("-")
                                    if (parts.size == 3) {
                                        val y = parts[0].toIntOrNull()
                                        val m = parts[1].toIntOrNull()
                                        val d = parts[2].toIntOrNull()
                                        if (y != null && m != null && d != null && m in 1..12) {
                                            displayYear = y
                                            displayMonth = m - 1
                                            selectedDay = d
                                        }
                                    }
                                }
                                .padding(vertical = 6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(title, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = SagePrimaryText)
                                Text("Due ${bill.dueDate} • Tap to view on calendar", fontSize = 10.sp, color = SageSecondaryText)
                            }
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("₹${"%,.0f".format(bill.amount)}", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = if (bill.isPaid) SageGreen else AlertRed)
                                if (!bill.isPaid) {
                                    Button(
                                        onClick = { viewModel.payBill(bill.id) },
                                        colors = ButtonDefaults.buttonColors(containerColor = AlertRed),
                                        modifier = Modifier.height(28.dp),
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                                        shape = RoundedCornerShape(6.dp)
                                    ) {
                                        Text("Pay", color = WhiteText, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                    }
                                } else {
                                    Text("Paid", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = SageGreen)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CalendarDayActivityList(
    dayTransactions: List<TransactionEntity>,
    dayBills: List<BillEntity>,
    onPayBill: (Int) -> Unit
) {
    if (dayTransactions.isEmpty() && dayBills.isEmpty()) {
        Text("No transactions or bills scheduled on this day.", fontSize = 12.sp, color = SageSecondaryText)
        return
    }

    dayBills.forEach { b ->
        val title = b.name.takeIf { it.isNotBlank() && it != "null" } ?: b.category.ifBlank { "Scheduled Bill" }
        Row(
            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Icon(Icons.Default.DateRange, contentDescription = null, tint = YellowAccent, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Bill Due: $title", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = SagePrimaryText, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            Button(
                onClick = { onPayBill(b.id) },
                colors = ButtonDefaults.buttonColors(containerColor = if (b.isPaid) SoftSage else AlertRed),
                modifier = Modifier.height(28.dp),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                shape = RoundedCornerShape(6.dp),
                enabled = !b.isPaid
            ) {
                Text(if (b.isPaid) "Paid" else "Pay ₹${"%,.0f".format(b.amount)}", color = if (b.isPaid) SageGreen else WhiteText, fontSize = 10.sp, fontWeight = FontWeight.Bold)
            }
        }
    }

    dayTransactions.forEach { tx ->
        val cat = resolveLedgerCategory(tx.note, tx.category)
        val isIncome = tx.type == "INCOME"
        Row(
            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Icon(
                    imageVector = if (isIncome) Icons.Default.Add else Icons.Default.Close,
                    contentDescription = null,
                    tint = if (isIncome) SageGreen else AlertRed,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Column {
                    Text(tx.note.ifBlank { cat }, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = SagePrimaryText, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(cat, fontSize = 10.sp, color = SageSecondaryText)
                }
            }
            Text(
                text = (if (isIncome) "+" else "-") + "₹${"%,.2f".format(tx.amount)}",
                color = if (isIncome) SageGreen else AlertRed,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

// ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
// TAB 4: TRANSACTION ANALYSIS & RECOMMENDATIONS
// ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
private data class TransactionRecommendation(
    val title: String,
    val tag: String,
    val detail: String,
    val impact: String,
    val isWarning: Boolean
)

@Composable
fun TransactionInsightsTab(
    transactions: List<TransactionEntity>,
    budgets: List<BudgetEntity>
) {
    val totalInflow = transactions.filter { it.type == "INCOME" }.sumOf { it.amount }
    val expenses = transactions.filter { it.type == "EXPENSE" }
    val totalOutflow = expenses.sumOf { it.amount }
    val netSavings = totalInflow - totalOutflow
    val savingsRate = if (totalInflow > 0.0) ((netSavings / totalInflow) * 100).toInt() else 0
    val efficiencyScore = when {
        totalInflow <= 0.0 && totalOutflow <= 0.0 -> 100
        totalInflow <= 0.0 -> 30
        else -> (50 + (netSavings / totalInflow) * 50).toInt().coerceIn(15, 100)
    }
    val avgExpense = if (expenses.isNotEmpty()) totalOutflow / expenses.size else 0.0

    val rankedCategories = remember(expenses) {
        expenses.groupBy { resolveLedgerCategory(it.note, it.category) }
            .map { (cat, list) -> Triple(cat, list.size, list.sumOf { it.amount }) }
            .sortedByDescending { it.third }
    }

    val recommendations = remember(transactions, budgets, rankedCategories) {
        buildList {
            if (transactions.isEmpty()) {
                add(
                    TransactionRecommendation(
                        title = "Start Tracking Transactions",
                        tag = "Getting Started",
                        detail = "Log income or paste bank statement rows in Ledger so Finoraax can generate personalized recommendations.",
                        impact = "Unlock Insights",
                        isWarning = false
                    )
                )
            } else {
                if (totalInflow > 0.0 && savingsRate >= 25) {
                    val surplusAlloc = (netSavings * 0.20).coerceAtLeast(500.0)
                    add(
                        TransactionRecommendation(
                            title = "Healthy Surplus — Automate Goal Transfer",
                            tag = "Opportunity",
                            detail = "You saved $savingsRate% of income (₹${"%,.0f".format(netSavings)}). Moving ₹${"%,.0f".format(surplusAlloc)} into your Emergency Reserve accelerates long-term safety.",
                            impact = "+₹${"%,.0f".format(surplusAlloc)}/mo",
                            isWarning = false
                        )
                    )
                } else if (totalInflow > 0.0 && savingsRate < 20) {
                    val targetCut = (totalInflow * 0.20 - netSavings).coerceAtLeast(100.0)
                    add(
                        TransactionRecommendation(
                            title = "Savings Rate Below 20% Benchmark",
                            tag = "Priority",
                            detail = "Current savings rate is $savingsRate%. Trimming ₹${"%,.0f".format(targetCut)} in non-essential outflows restores a 20% monthly cushion.",
                            impact = "-₹${"%,.0f".format(targetCut)} target",
                            isWarning = true
                        )
                    )
                }

                if (rankedCategories.isNotEmpty() && totalOutflow > 0.0) {
                    val (topCat, _, topAmt) = rankedCategories.first()
                    val topShare = ((topAmt / totalOutflow) * 100).toInt()
                    if (topShare >= 30) {
                        val trim15 = topAmt * 0.15
                        add(
                            TransactionRecommendation(
                                title = "High Concentration in $topCat ($topShare%)",
                                tag = "Optimization",
                                detail = "$topCat accounts for ₹${"%,.0f".format(topAmt)} of outflow. Cutting $topCat by 15% unlocks ₹${"%,.0f".format(trim15)} per cycle (₹${"%,.0f".format(trim15 * 12)}/yr).",
                                impact = "Save ₹${"%,.0f".format(trim15 * 12)}/yr",
                                isWarning = true
                            )
                        )
                    }
                }

                val frequent = rankedCategories.maxByOrNull { it.second }
                if (frequent != null && frequent.second >= 3) {
                    add(
                        TransactionRecommendation(
                            title = "Frequent ${frequent.first} Activity (${frequent.second}x)",
                            tag = "Pattern",
                            detail = "${frequent.second} transactions in ${frequent.first} totaled ₹${"%,.0f".format(frequent.third)}. A weekly micro-cap prevents creeping accumulation.",
                            impact = "${frequent.second} entries",
                            isWarning = false
                        )
                    )
                }

                budgets.filter { it.category != "All" && it.limitAmount > 0 && it.spentAmount / it.limitAmount >= 0.85 }.forEach { b ->
                    val pct = ((b.spentAmount / b.limitAmount) * 100).toInt()
                    add(
                        TransactionRecommendation(
                            title = "${b.category} Budget at $pct% Capacity",
                            tag = if (b.spentAmount > b.limitAmount) "Overspent" else "Near Cap",
                            detail = "Spent ₹${"%,.0f".format(b.spentAmount)} of ₹${"%,.0f".format(b.limitAmount)}. Hold discretionary ${b.category} spend until next cycle.",
                            impact = "$pct% used",
                            isWarning = true
                        )
                    )
                }

                if (isEmpty()) {
                    add(
                        TransactionRecommendation(
                            title = "Balanced Cash-Flow Allocation",
                            tag = "Healthy",
                            detail = "Your transaction categories and budget caps look evenly balanced right now.",
                            impact = "On Track",
                            isWarning = false
                        )
                    )
                }
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 104.dp)
    ) {
        // Cash-Flow Efficiency Score Card
        Card(
            modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
            colors = CardDefaults.cardColors(containerColor = GlassCardBackground),
            shape = RoundedCornerShape(20.dp),
            border = BorderStroke(1.dp, GlassCardBorder)
        ) {
            Column(
                modifier = Modifier.padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("Cash-Flow Efficiency Score", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = PrimaryInk)
                Text(
                    text = if (totalInflow > 0) "Savings Rate: $savingsRate% · Avg Outflow: ₹${"%,.0f".format(avgExpense)}/tx"
                    else "Based on tracked inflows, outflows & category balance",
                    color = LightGrayText,
                    fontSize = 11.sp,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(16.dp))

                Box(contentAlignment = Alignment.Center, modifier = Modifier.size(100.dp)) {
                    val ringColor = when {
                        efficiencyScore >= 75 -> EmeraldAccent
                        efficiencyScore >= 50 -> YellowAccent
                        else -> RubyRed
                    }
                    Canvas(modifier = Modifier.size(90.dp)) {
                        drawArc(
                            color = ElevatedSurface,
                            startAngle = 0f,
                            sweepAngle = 360f,
                            useCenter = false,
                            style = Stroke(9.dp.toPx(), cap = StrokeCap.Round)
                        )
                        drawArc(
                            color = ringColor,
                            startAngle = -90f,
                            sweepAngle = 3.6f * efficiencyScore,
                            useCenter = false,
                            style = Stroke(9.dp.toPx(), cap = StrokeCap.Round)
                        )
                    }
                    Text("$efficiencyScore", fontSize = 28.sp, fontWeight = FontWeight.Black, color = PrimaryInk)
                }

                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = when {
                        efficiencyScore >= 75 -> "Strong Savings Trajectory"
                        efficiencyScore >= 50 -> "Room to Trim Variable Spend"
                        else -> "Outflow Exceeding Safe Cushion"
                    },
                    color = if (efficiencyScore >= 75) EmeraldAccent else if (efficiencyScore >= 50) YellowAccent else RubyRed,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
            }
        }

        // Ranked Top Spend Categories Card
        Card(
            modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
            colors = CardDefaults.cardColors(containerColor = GlassCardBackground),
            shape = RoundedCornerShape(20.dp),
            border = BorderStroke(1.dp, GlassCardBorder)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                AnalyticsHeaderRow(
                    title = "Top Spend Categories",
                    subtitle = "Ranked transaction outflow distribution",
                    badgeText = "Avg ₹${"%,.0f".format(avgExpense)}/tx"
                )
                if (rankedCategories.isEmpty() || totalOutflow <= 0.0) {
                    Text("Log expense transactions to view category rankings.", fontSize = 12.sp, color = LightGrayText)
                } else {
                    val topAmt = rankedCategories.first().third.coerceAtLeast(1.0)
                    rankedCategories.take(5).forEach { (cat, count, amt) ->
                        val ratio = (amt / topAmt).toFloat().coerceIn(0f, 1f)
                        val sharePct = ((amt / totalOutflow) * 100).toInt()
                        val catColor = ledgerCategoryColor(cat)
                        Column(modifier = Modifier.fillMaxWidth().padding(vertical = 5.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("$cat ($count tx)", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = PrimaryInk)
                                Text("₹${"%,.0f".format(amt)} ($sharePct%)", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = LightGrayText)
                            }
                            Spacer(modifier = Modifier.height(5.dp))
                            LinearProgressIndicator(
                                progress = { ratio },
                                modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(999.dp)),
                                color = catColor,
                                trackColor = ElevatedSurface
                            )
                        }
                    }
                }
            }
        }

        // Smart Transaction Recommendations Section
        Text("Smart Recommendations (${recommendations.size})", fontWeight = FontWeight.Bold, color = PrimaryInk, fontSize = 15.sp, modifier = Modifier.padding(bottom = 8.dp))

        recommendations.forEach { rec ->
            val accent = if (rec.isWarning) RubyRed else EmeraldAccent
            Card(
                modifier = Modifier.fillMaxWidth().padding(vertical = 5.dp),
                colors = CardDefaults.cardColors(containerColor = GlassCardBackground),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, if (rec.isWarning) RubyRed.copy(alpha = 0.28f) else GlassCardBorder)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(rec.title, fontWeight = FontWeight.Bold, color = PrimaryInk, fontSize = 13.5.sp, modifier = Modifier.weight(1f).padding(end = 8.dp))
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .background(accent.copy(alpha = 0.12f))
                                .padding(horizontal = 9.dp, vertical = 3.dp)
                        ) {
                            Text(rec.tag, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = accent)
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(rec.detail, fontSize = 11.5.sp, color = LightGrayText, lineHeight = 17.sp)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Estimated Impact: ${rec.impact}", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = accent)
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
            .padding(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 104.dp)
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
        var currentPinInput by remember { mutableStateOf("") }
        var newPinInput by remember { mutableStateOf("") }
        var confirmPinInput by remember { mutableStateOf("") }
        var pinFeedback by remember { mutableStateOf("") }
        var pinFeedbackIsError by remember { mutableStateOf(false) }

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

                HorizontalDivider(color = GlassCardBorder, modifier = Modifier.padding(vertical = 14.dp))
                Text("CHANGE 4-DIGIT VAULT PIN", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = SlateMutedText, letterSpacing = 0.8.sp)
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = currentPinInput,
                        onValueChange = { if (it.length <= 4 && it.all { c -> c.isDigit() }) currentPinInput = it },
                        label = { Text("Current", fontSize = 10.sp) },
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        textStyle = LocalTextStyle.current.copy(fontSize = 13.sp, color = PrimaryInk)
                    )
                    OutlinedTextField(
                        value = newPinInput,
                        onValueChange = { if (it.length <= 4 && it.all { c -> c.isDigit() }) newPinInput = it },
                        label = { Text("New PIN", fontSize = 10.sp) },
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        textStyle = LocalTextStyle.current.copy(fontSize = 13.sp, color = PrimaryInk)
                    )
                    OutlinedTextField(
                        value = confirmPinInput,
                        onValueChange = { if (it.length <= 4 && it.all { c -> c.isDigit() }) confirmPinInput = it },
                        label = { Text("Confirm", fontSize = 10.sp) },
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        textStyle = LocalTextStyle.current.copy(fontSize = 13.sp, color = PrimaryInk)
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Button(
                    onClick = {
                        viewModel.changeVaultPin(currentPinInput, newPinInput, confirmPinInput) { ok, msg ->
                            pinFeedback = msg
                            pinFeedbackIsError = !ok
                            if (ok) {
                                currentPinInput = ""
                                newPinInput = ""
                                confirmPinInput = ""
                                settingsFeedback = msg
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CyanPrimary, contentColor = WhiteText),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().height(42.dp)
                ) {
                    Text("Update Vault PIN", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
                if (pinFeedback.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = pinFeedback,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (pinFeedbackIsError) AlertRed else EmeraldAccent
                    )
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
