package com.example.ui.screens

import android.app.Activity
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.model.PremiumFeaturesCatalog
import com.example.model.SubscriptionPackageUi
import com.example.ui.components.PremiumSurfaceCard
import com.example.ui.components.SudXHeaderSurface
import com.example.ui.theme.SudXChampagneGold
import com.example.ui.theme.SudXCrimson
import com.example.ui.theme.SudXCrimsonSoft
import com.example.ui.theme.SudXEmerald
import com.example.ui.theme.SudXEmeraldDark
import com.example.ui.theme.SudXEmeraldSoft
import com.example.ui.theme.SudXGoldTint
import com.example.ui.theme.SudXMidnightNavy
import com.example.ui.theme.SudXRoyalNavy
import com.example.ui.theme.SudXSapphireSlate
import com.example.ui.theme.SudXSoftGold
import com.example.ui.theme.sudxCrimsonFg
import com.example.ui.theme.sudxCrimsonSoftBg
import com.example.ui.theme.sudxEmeraldFg
import com.example.ui.theme.sudxEmeraldSoftBg
import com.example.ui.theme.sudxGoldBorder
import com.example.ui.theme.sudxGoldFg
import com.example.ui.theme.sudxGoldTintBg
import com.example.viewmodel.TutorViewModel

@Composable
fun PaywallScreen(
    viewModel: TutorViewModel,
    lockedFeatureName: String? = null,
    onSubscribedUnlocked: () -> Unit = {},
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBack() }

    val subscriptionState by viewModel.subscriptionState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val activity = context as? Activity
    var selectedIndex by remember(subscriptionState.packages.size) { mutableIntStateOf(0) }

    LaunchedEffect(Unit) {
        if (subscriptionState.isSdkConfigured && subscriptionState.packages.isEmpty() && !subscriptionState.isLoadingOfferings) {
            viewModel.refreshSubscriptionOfferings()
        }
    }

    LaunchedEffect(subscriptionState.isSubscribed) {
        if (subscriptionState.isSubscribed && lockedFeatureName != null) {
            onSubscribedUnlocked()
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("paywall_screen")
    ) {
        SudXHeaderSurface {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("paywall_close_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "إغلاق شاشة الاشتراك",
                        tint = SudXGoldTint
                    )
                }

                Spacer(modifier = Modifier.width(6.dp))

                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(SudXChampagneGold.copy(alpha = 0.16f))
                        .border(1.dp, SudXChampagneGold.copy(alpha = 0.7f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.WorkspacePremium,
                        contentDescription = null,
                        tint = SudXChampagneGold,
                        modifier = Modifier.size(22.dp)
                    )
                }

                Spacer(modifier = Modifier.width(10.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "المعلم الذكي Pro • الاشتراك المميز",
                        style = MaterialTheme.typography.titleMedium,
                        color = SudXGoldTint,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = "افتح أدوات الذكاء الاصطناعي والاختبارات الموجهة",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFFE2E8F0)
                    )
                }
            }
        }

        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 680.dp),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 92.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Hero Banner Card
                item {
                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = SudXMidnightNavy,
                        border = BorderStroke(1.2.dp, SudXChampagneGold.copy(alpha = 0.75f)),
                        shadowElevation = 8.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    Brush.linearGradient(
                                        colors = listOf(SudXMidnightNavy, SudXRoyalNavy, SudXSapphireSlate)
                                    )
                                )
                                .padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .background(SudXChampagneGold.copy(alpha = 0.16f))
                                    .border(1.dp, SudXChampagneGold.copy(alpha = 0.65f), RoundedCornerShape(50))
                                    .padding(horizontal = 12.dp, vertical = 5.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = if (subscriptionState.isSubscribed) Icons.Default.Verified else Icons.Default.Lock,
                                        contentDescription = null,
                                        tint = SudXChampagneGold,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = if (subscriptionState.isSubscribed) "الاشتراك المميز نشط" else "عضوية المعلم الذكي Pro",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = SudXSoftGold,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            Text(
                                text = if (subscriptionState.isSubscribed) {
                                    "أنت مشترك في المعلم الذكي Pro"
                                } else {
                                    "تعلّم بذكاء وتفوّق في الشهادة السودانية"
                                },
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = SudXGoldTint,
                                textAlign = TextAlign.Center
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            Text(
                                text = if (subscriptionState.isSubscribed) {
                                    "جميع المزايا الذكية مفتوحة الآن في حسابك."
                                } else {
                                    "اشترك لفتح المساعد الذكي، مولّد الاختبارات الموجهة، مستشار التقدم الأكاديمي، والمنتدى الطلابي التفاعلي."
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color(0xFFE2E8F0),
                                textAlign = TextAlign.Center,
                                lineHeight = 22.sp
                            )
                        }
                    }
                }

                // Locked Feature Context Banner
                if (!lockedFeatureName.isNullOrBlank() && !subscriptionState.isSubscribed) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = sudxGoldTintBg(),
                            border = BorderStroke(1.dp, sudxGoldBorder()),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("paywall_locked_reason_banner")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Lock,
                                    contentDescription = "ميزة مقفولة",
                                    tint = sudxGoldFg(),
                                    modifier = Modifier.size(22.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = "«$lockedFeatureName» ميزة مميزة مقفولة حالياً. اشترك في المعلم الذكي Pro لفتحها فوراً.",
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    lineHeight = 20.sp
                                )
                            }
                        }
                    }
                }

                // Active Status Card when Subscribed
                if (subscriptionState.isSubscribed) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = sudxEmeraldSoftBg(),
                            border = BorderStroke(1.2.dp, SudXEmerald.copy(alpha = 0.55f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("paywall_active_status_card")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(18.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = "اشتراك نشط",
                                    tint = sudxEmeraldFg(),
                                    modifier = Modifier.size(30.dp)
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = subscriptionState.activePlanTitle ?: "اشتراك المعلم الذكي Pro نشط",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    val expiryText = subscriptionState.expirationFormatted?.takeIf { it.isNotBlank() }
                                        ?.let { "تاريخ التجديد أو الانتهاء: $it" }
                                        ?: "مُدار عبر Google Play و RevenueCat"
                                    Text(
                                        text = expiryText,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }

                // Included Premium Features List
                item {
                    PremiumSurfaceCard(cornerRadius = 20.dp) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = "ما الذي يفتحه الاشتراك المميز؟",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )

                            PremiumFeaturesCatalog.benefits.forEach { benefit ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .padding(top = 2.dp)
                                            .size(24.dp)
                                            .clip(CircleShape)
                                            .background(sudxGoldTintBg())
                                            .border(1.dp, sudxGoldBorder(), CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.AutoAwesome,
                                            contentDescription = null,
                                            tint = sudxGoldFg(),
                                            modifier = Modifier.size(14.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = benefit.titleAr,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = benefit.descriptionAr,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            lineHeight = 19.sp
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Packages & Purchase Section (if not yet subscribed)
                if (!subscriptionState.isSubscribed) {
                    item {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = "اختر باقة الاشتراك",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onBackground
                            )

                            if (!subscriptionState.isSdkConfigured) {
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = sudxCrimsonSoftBg(),
                                    border = BorderStroke(1.dp, sudxCrimsonFg().copy(alpha = 0.45f)),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("paywall_config_notice")
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(14.dp),
                                        verticalAlignment = Alignment.Top
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.ErrorOutline,
                                            contentDescription = null,
                                            tint = sudxCrimsonFg(),
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Text(
                                            text = "بوابة الدفع RevenueCat غير مهيأة بعد: أضف مفتاح REVENUECAT_API_KEY الخاص بتطبيقك في Google Play داخل لوحة الأسرار (Secrets) لعرض باقات الاشتراك الفعلية.",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = sudxCrimsonFg(),
                                            lineHeight = 20.sp
                                        )
                                    }
                                }
                            } else if (subscriptionState.isLoadingOfferings) {
                                PremiumSurfaceCard(cornerRadius = 18.dp) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(20.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.Center
                                    ) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(22.dp),
                                            strokeWidth = 2.5.dp,
                                            color = SudXChampagneGold
                                        )
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Text(
                                            text = "جاري تحميل باقات Google Play...",
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            } else if (subscriptionState.packages.isEmpty()) {
                                PremiumSurfaceCard(cornerRadius = 18.dp) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(18.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Text(
                                            text = "لم تظهر باقات من RevenueCat Offering بعد.",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            textAlign = TextAlign.Center
                                        )
                                        Text(
                                            text = "تأكد من إعداد Offering حالي (Current) وربط منتجات Google Play داخل لوحة RevenueCat ثم أعد المحاولة.",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            textAlign = TextAlign.Center
                                        )
                                        OutlinedButton(
                                            onClick = { viewModel.refreshSubscriptionOfferings() },
                                            modifier = Modifier
                                                .minimumInteractiveComponentSize()
                                                .testTag("paywall_refresh_button")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Refresh,
                                                contentDescription = null,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text("تحديث الباقات", fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            } else {
                                subscriptionState.packages.forEachIndexed { idx, pkg ->
                                    SubscriptionPackageCard(
                                        packageUi = pkg,
                                        isSelected = idx == selectedIndex,
                                        onClick = { selectedIndex = idx },
                                        testTag = "paywall_package_$idx"
                                    )
                                }

                                val chosenPackage = subscriptionState.packages.getOrNull(selectedIndex)
                                    ?: subscriptionState.packages.firstOrNull()

                                Spacer(modifier = Modifier.height(4.dp))

                                Button(
                                    onClick = {
                                        if (activity != null && chosenPackage != null) {
                                            viewModel.purchaseSubscriptionPackage(activity, chosenPackage)
                                        }
                                    },
                                    enabled = chosenPackage != null && activity != null && !subscriptionState.isPurchasing && !subscriptionState.isRestoring,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(54.dp)
                                        .minimumInteractiveComponentSize()
                                        .testTag("paywall_subscribe_button"),
                                    shape = RoundedCornerShape(16.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = SudXMidnightNavy,
                                        contentColor = SudXGoldTint
                                    )
                                ) {
                                    if (subscriptionState.isPurchasing) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(20.dp),
                                            strokeWidth = 2.dp,
                                            color = SudXChampagneGold
                                        )
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Text(
                                            text = "جاري فتح بوابة Google Play...",
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.ExtraBold
                                        )
                                    } else {
                                        Icon(
                                            imageVector = Icons.Default.WorkspacePremium,
                                            contentDescription = null,
                                            tint = SudXChampagneGold,
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = if (chosenPackage != null) {
                                                "اشترك الآن • ${chosenPackage.priceFormatted}"
                                            } else {
                                                "اشترك الآن"
                                            },
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = SudXGoldTint
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Feedback Banners (Error / Status)
                val feedbackError = subscriptionState.errorMessage
                val feedbackStatus = subscriptionState.statusMessage
                if (!feedbackError.isNullOrBlank() || !feedbackStatus.isNullOrBlank()) {
                    item {
                        val isErr = !feedbackError.isNullOrBlank()
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (isErr) SudXCrimsonSoft else SudXEmeraldSoft,
                            border = BorderStroke(
                                1.dp,
                                if (isErr) SudXCrimson.copy(alpha = 0.45f) else SudXEmerald.copy(alpha = 0.45f)
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("paywall_feedback_banner")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = if (isErr) Icons.Default.ErrorOutline else Icons.Default.CheckCircle,
                                    contentDescription = null,
                                    tint = if (isErr) SudXCrimson else SudXEmeraldDark,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = feedbackError ?: feedbackStatus.orEmpty(),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (isErr) SudXCrimson else SudXEmeraldDark,
                                    modifier = Modifier.weight(1f)
                                )
                                TextButton(onClick = { viewModel.dismissSubscriptionFeedback() }) {
                                    Text(
                                        text = "حسناً",
                                        fontWeight = FontWeight.Bold,
                                        color = if (isErr) SudXCrimson else SudXEmeraldDark
                                    )
                                }
                            }
                        }
                    }
                }

                // Restore Purchases & Terms Footer
                item {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = { viewModel.restorePurchases() },
                            enabled = !subscriptionState.isRestoring && !subscriptionState.isPurchasing,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, sudxGoldBorder()),
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize()
                                .testTag("paywall_restore_button")
                        ) {
                            if (subscriptionState.isRestoring) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    strokeWidth = 2.dp
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("جاري استعادة المشتريات...", fontWeight = FontWeight.Bold)
                            } else {
                                Icon(
                                    imageVector = Icons.Default.Restore,
                                    contentDescription = "استعادة المشتريات السابقة",
                                    tint = sudxGoldFg(),
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "استعادة المشتريات السابقة",
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }

                        Text(
                            text = "تُعالج الاشتراكات بشكل آمن عبر Google Play و RevenueCat، ويمكنك إلغاء التجديد في أي وقت من إعدادات متجر Google Play.",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                            lineHeight = 18.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SubscriptionPackageCard(
    packageUi: SubscriptionPackageUi,
    isSelected: Boolean,
    onClick: () -> Unit,
    testTag: String
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = if (isSelected) sudxGoldTintBg() else MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = if (isSelected) 1.6.dp else 1.dp,
            color = if (isSelected) SudXChampagneGold else MaterialTheme.colorScheme.outlineVariant
        ),
        shadowElevation = if (isSelected) 4.dp else 1.dp,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .minimumInteractiveComponentSize()
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(22.dp)
                    .clip(CircleShape)
                    .background(if (isSelected) SudXRoyalNavy else Color.Transparent)
                    .border(
                        width = 1.5.dp,
                        color = if (isSelected) SudXChampagneGold else MaterialTheme.colorScheme.outline,
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (isSelected) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = "مختار",
                        tint = SudXChampagneGold,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = packageUi.title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    if (!packageUi.badgeText.isNullOrBlank()) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(SudXRoyalNavy)
                                .padding(horizontal = 7.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = packageUi.badgeText,
                                style = MaterialTheme.typography.labelSmall,
                                color = SudXChampagneGold,
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.sp
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = packageUi.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    lineHeight = 18.sp
                )
            }

            Spacer(modifier = Modifier.width(10.dp))

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = packageUi.priceFormatted,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = sudxGoldFg()
                )
                Text(
                    text = packageUi.periodLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
