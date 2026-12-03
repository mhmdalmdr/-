package com.example.model

import com.revenuecat.purchases.Package
import com.revenuecat.purchases.PackageType

const val PREMIUM_ENTITLEMENT_ID = "pro"
const val REVENUECAT_PLACEHOLDER_KEY = "REVENUECAT_API_KEY_DEFAULT_VALUE"

data class SubscriptionPackageUi(
    val identifier: String,
    val title: String,
    val description: String,
    val priceFormatted: String,
    val periodLabel: String,
    val badgeText: String? = null,
    val packageType: PackageType = PackageType.UNKNOWN,
    val rcPackage: Package? = null
)

data class SubscriptionUiState(
    val isSubscribed: Boolean = false,
    val isSdkConfigured: Boolean = false,
    val isLoadingOfferings: Boolean = false,
    val isPurchasing: Boolean = false,
    val isRestoring: Boolean = false,
    val activePlanTitle: String? = null,
    val expirationFormatted: String? = null,
    val packages: List<SubscriptionPackageUi> = emptyList(),
    val errorMessage: String? = null,
    val statusMessage: String? = null
)

data class PremiumFeatureBenefit(
    val titleAr: String,
    val descriptionAr: String
)

object PremiumFeaturesCatalog {
    val benefits = listOf(
        PremiumFeatureBenefit(
            titleAr = "المعلم الذكي والتوجيه التفاعلي غير المحدود",
            descriptionAr = "شروحات معمقة وإجابات فورية مخصصة للمنهج السوداني مع تحليل الصور والملفات."
        ),
        PremiumFeatureBenefit(
            titleAr = "مولّد الاختبارات الذكي (AI)",
            descriptionAr = "أنشئ اختبارات اختيار من متعدد في أي مادة وموضوع مع تلميحات تدريجية تقودك للحل."
        ),
        PremiumFeatureBenefit(
            titleAr = "مستشار التقدم وخطة المراجعة الشخصية",
            descriptionAr = "تحليل نقاط القوة والضعف وبناء خطة مراجعة ذكية بالذكاء الاصطناعي قبل الامتحانات."
        ),
        PremiumFeatureBenefit(
            titleAr = "المنتدى الطلابي بإشراف المعلم الذكي",
            descriptionAr = "اطرح أسئلتك وتفاعل مع زملائك مع تحقق ذكي وفوري من صحة الإجابات."
        )
    )
}
