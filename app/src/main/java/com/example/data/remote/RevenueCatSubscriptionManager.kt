package com.example.data.remote

import android.app.Activity
import android.content.Context
import android.util.Log
import com.example.BuildConfig
import com.example.model.PREMIUM_ENTITLEMENT_ID
import com.example.model.REVENUECAT_PLACEHOLDER_KEY
import com.example.model.SubscriptionPackageUi
import com.example.model.SubscriptionUiState
import com.revenuecat.purchases.CustomerInfo
import com.revenuecat.purchases.LogLevel
import com.revenuecat.purchases.Offerings
import com.revenuecat.purchases.Package
import com.revenuecat.purchases.PackageType
import com.revenuecat.purchases.PurchaseParams
import com.revenuecat.purchases.Purchases
import com.revenuecat.purchases.PurchasesConfiguration
import com.revenuecat.purchases.getCustomerInfoWith
import com.revenuecat.purchases.getOfferingsWith
import com.revenuecat.purchases.interfaces.UpdatedCustomerInfoListener
import com.revenuecat.purchases.logInWith
import com.revenuecat.purchases.logOutWith
import com.revenuecat.purchases.purchaseWith
import com.revenuecat.purchases.restorePurchasesWith
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private const val TAG = "RevenueCatManager"

object RevenueCatSubscriptionManager {

    private val _state = MutableStateFlow(SubscriptionUiState())
    val state: StateFlow<SubscriptionUiState> = _state.asStateFlow()

    @Volatile
    private var lastSyncedUserId: String? = null

    @Synchronized
    fun initialize(context: Context) {
        val apiKey = BuildConfig.REVENUECAT_API_KEY.trim()
        if (!isValidApiKey(apiKey)) {
            Log.i(TAG, "REVENUECAT_API_KEY is not configured; keeping premium features locked until configured.")
            _state.update {
                it.copy(
                    isSdkConfigured = false,
                    isLoadingOfferings = false,
                    isSubscribed = false
                )
            }
            return
        }

        if (_state.value.isSdkConfigured && isPurchasesConfiguredSafe()) {
            return
        }

        runCatching {
            Purchases.logLevel = if (BuildConfig.DEBUG) LogLevel.DEBUG else LogLevel.WARN
            if (!Purchases.isConfigured) {
                Purchases.configure(
                    PurchasesConfiguration.Builder(context.applicationContext, apiKey).build()
                )
            }
            Purchases.sharedInstance.updatedCustomerInfoListener = UpdatedCustomerInfoListener { customerInfo ->
                applyCustomerInfo(customerInfo)
            }
            _state.update { it.copy(isSdkConfigured = true, errorMessage = null) }
            refreshCustomerInfo()
            fetchOfferings()
        }.onFailure { error ->
            Log.e(TAG, "Failed to initialize RevenueCat SDK", error)
            _state.update {
                it.copy(
                    isSdkConfigured = false,
                    isLoadingOfferings = false,
                    errorMessage = "تعذر تهيئة خدمة الاشتراكات حالياً."
                )
            }
        }
    }

    fun refreshCustomerInfo() {
        if (!_state.value.isSdkConfigured || !isPurchasesConfiguredSafe()) return
        runCatching {
            Purchases.sharedInstance.getCustomerInfoWith(
                onError = { error ->
                    Log.w(TAG, "Failed to refresh CustomerInfo: ${error.message}")
                },
                onSuccess = { customerInfo ->
                    applyCustomerInfo(customerInfo)
                }
            )
        }.onFailure { error ->
            Log.e(TAG, "Error requesting CustomerInfo", error)
        }
    }

    fun fetchOfferings() {
        val apiKey = BuildConfig.REVENUECAT_API_KEY.trim()
        if (!isValidApiKey(apiKey) || !isPurchasesConfiguredSafe()) {
            _state.update {
                it.copy(
                    isSdkConfigured = false,
                    isLoadingOfferings = false
                )
            }
            return
        }

        _state.update { it.copy(isLoadingOfferings = true, errorMessage = null) }
        runCatching {
            Purchases.sharedInstance.getOfferingsWith(
                onError = { error ->
                    Log.w(TAG, "Failed to fetch offerings: ${error.message}")
                    _state.update {
                        it.copy(
                            isLoadingOfferings = false,
                            errorMessage = "تعذر تحميل باقات الاشتراك حالياً: ${error.message}"
                        )
                    }
                },
                onSuccess = { offerings ->
                    val mapped = mapOfferings(offerings)
                    _state.update {
                        it.copy(
                            isLoadingOfferings = false,
                            packages = mapped,
                            errorMessage = if (mapped.isEmpty()) {
                                "لا توجد باقات اشتراك منشورة حالياً في RevenueCat Offering."
                            } else {
                                null
                            }
                        )
                    }
                }
            )
        }.onFailure { error ->
            Log.e(TAG, "Exception while loading RevenueCat offerings", error)
            _state.update {
                it.copy(
                    isLoadingOfferings = false,
                    errorMessage = "حدث خطأ أثناء تحميل الباقات."
                )
            }
        }
    }

    fun purchasePackage(activity: Activity, packageUi: SubscriptionPackageUi) {
        val rcPackage = packageUi.rcPackage
        if (!_state.value.isSdkConfigured || !isPurchasesConfiguredSafe() || rcPackage == null) {
            _state.update {
                it.copy(
                    errorMessage = "يجب إعداد مفتاح RevenueCat وربط باقات Google Play قبل إتمام الشراء."
                )
            }
            return
        }
        if (_state.value.isPurchasing) return

        _state.update { it.copy(isPurchasing = true, errorMessage = null, statusMessage = null) }
        runCatching {
            val params = PurchaseParams.Builder(activity, rcPackage).build()
            Purchases.sharedInstance.purchaseWith(
                purchaseParams = params,
                onError = { error, userCancelled ->
                    Log.w(TAG, "Purchase failed (cancelled=$userCancelled): ${error.message}")
                    _state.update {
                        it.copy(
                            isPurchasing = false,
                            errorMessage = if (userCancelled) null else "لم تكتمل عملية الاشتراك: ${error.message}"
                        )
                    }
                },
                onSuccess = { _, customerInfo ->
                    val active = applyCustomerInfo(customerInfo)
                    _state.update {
                        it.copy(
                            isPurchasing = false,
                            statusMessage = if (active) {
                                "تم تفعيل اشتراك المعلم الذكي Pro بنجاح! جميع الميزات الذكية مفتوحة الآن."
                            } else {
                                "تمت معالجة الطلب، وجارٍ تحديث حالة الاشتراك..."
                            }
                        )
                    }
                }
            )
        }.onFailure { error ->
            Log.e(TAG, "Purchase launch error", error)
            _state.update {
                it.copy(
                    isPurchasing = false,
                    errorMessage = "تعذر بدء نافذة الدفع عبر Google Play."
                )
            }
        }
    }

    fun restorePurchases() {
        if (!_state.value.isSdkConfigured || !isPurchasesConfiguredSafe()) {
            _state.update {
                it.copy(
                    errorMessage = "خدمة الاشتراكات غير مهيأة بعد بمفتاح RevenueCat."
                )
            }
            return
        }
        if (_state.value.isRestoring) return

        _state.update { it.copy(isRestoring = true, errorMessage = null, statusMessage = null) }
        runCatching {
            Purchases.sharedInstance.restorePurchasesWith(
                onError = { error ->
                    Log.w(TAG, "Restore purchases failed: ${error.message}")
                    _state.update {
                        it.copy(
                            isRestoring = false,
                            errorMessage = "تعذر استعادة المشتريات: ${error.message}"
                        )
                    }
                },
                onSuccess = { customerInfo ->
                    val active = applyCustomerInfo(customerInfo)
                    _state.update {
                        it.copy(
                            isRestoring = false,
                            statusMessage = if (active) {
                                "تمت استعادة اشتراكك بنجاح! استمتع بكامل المزايا."
                            } else {
                                "لم يتم العثور على اشتراكات نشطة مرتبطة بحساب Google Play الحالي."
                            }
                        )
                    }
                }
            )
        }.onFailure { error ->
            Log.e(TAG, "Restore purchases exception", error)
            _state.update {
                it.copy(
                    isRestoring = false,
                    errorMessage = "حدث خطأ أثناء استعادة المشتريات."
                )
            }
        }
    }

    fun syncUserIdentity(uid: String?) {
        if (!_state.value.isSdkConfigured || !isPurchasesConfiguredSafe()) return
        val normalized = uid?.takeIf { it.isNotBlank() }
        if (normalized == lastSyncedUserId) return

        runCatching {
            if (normalized != null) {
                Purchases.sharedInstance.logInWith(
                    appUserID = normalized,
                    onError = { error ->
                        Log.w(TAG, "RevenueCat logIn failed: ${error.message}")
                    },
                    onSuccess = { customerInfo, _ ->
                        lastSyncedUserId = normalized
                        applyCustomerInfo(customerInfo)
                    }
                )
            } else if (!Purchases.sharedInstance.isAnonymous) {
                Purchases.sharedInstance.logOutWith(
                    onError = { error ->
                        Log.w(TAG, "RevenueCat logOut failed: ${error.message}")
                    },
                    onSuccess = { customerInfo ->
                        lastSyncedUserId = null
                        applyCustomerInfo(customerInfo)
                    }
                )
            }
        }.onFailure { error ->
            Log.w(TAG, "Failed to sync user identity with RevenueCat", error)
        }
    }

    fun dismissFeedback() {
        _state.update { it.copy(errorMessage = null, statusMessage = null) }
    }

    private fun applyCustomerInfo(customerInfo: CustomerInfo): Boolean {
        val preferred = customerInfo.entitlements[PREMIUM_ENTITLEMENT_ID]
        val activeEntitlement = if (preferred?.isActive == true) {
            preferred
        } else {
            customerInfo.entitlements.active.values.firstOrNull()
        }
        val isSubscribed = activeEntitlement?.isActive == true
        val planTitle = activeEntitlement?.productIdentifier?.let { productId ->
            _state.value.packages.firstOrNull {
                it.rcPackage?.product?.id == productId
            }?.title ?: "المعلم الذكي Pro"
        }
        val expirationText = activeEntitlement?.expirationDate?.let { formatExpirationDate(it) }

        _state.update {
            it.copy(
                isSubscribed = isSubscribed,
                activePlanTitle = if (isSubscribed) (planTitle ?: "المعلم الذكي Pro") else null,
                expirationFormatted = if (isSubscribed) expirationText else null
            )
        }
        return isSubscribed
    }

    private fun isPurchasesConfiguredSafe(): Boolean =
        runCatching { Purchases.isConfigured }.getOrDefault(false)

    fun isValidApiKey(rawKey: String?): Boolean {
        val trimmed = rawKey?.trim().orEmpty()
        return trimmed.isNotEmpty() &&
            trimmed != REVENUECAT_PLACEHOLDER_KEY &&
            !trimmed.contains("YOUR_", ignoreCase = true)
    }

    fun evaluateActiveEntitlement(
        entitlementStatusMap: Map<String, Boolean>,
        preferredEntitlementId: String = PREMIUM_ENTITLEMENT_ID
    ): Boolean {
        if (entitlementStatusMap[preferredEntitlementId] == true) return true
        return entitlementStatusMap.values.any { it }
    }

    fun mapOfferings(offerings: Offerings): List<SubscriptionPackageUi> {
        val available = offerings.current?.availablePackages ?: return emptyList()
        return available.map { pkg -> mapPackage(pkg) }
    }

    fun mapPackage(pkg: Package): SubscriptionPackageUi {
        val product = pkg.product
        val (periodLabel, badge) = when (pkg.packageType) {
            PackageType.ANNUAL -> "سنوياً" to "الأكثر توفيراً"
            PackageType.SIX_MONTH -> "كل 6 أشهر" to null
            PackageType.THREE_MONTH -> "كل 3 أشهر" to null
            PackageType.TWO_MONTH -> "كل شهرين" to null
            PackageType.MONTHLY -> "شهرياً" to "مرن"
            PackageType.WEEKLY -> "أسبوعياً" to null
            PackageType.LIFETIME -> "مدى الحياة" to "دفعة واحدة"
            else -> "اشتراك مميز" to null
        }
        val cleanTitle = product.title.ifBlank {
            when (pkg.packageType) {
                PackageType.ANNUAL -> "الباقة السنوية — المعلم الذكي Pro"
                PackageType.MONTHLY -> "الباقة الشهرية — المعلم الذكي Pro"
                PackageType.LIFETIME -> "باقة مدى الحياة — المعلم الذكي Pro"
                else -> "باقة المعلم الذكي Pro"
            }
        }
        return SubscriptionPackageUi(
            identifier = pkg.identifier,
            title = cleanTitle,
            description = product.description.ifBlank { "وصول كامل إلى جميع مزايا الذكاء الاصطناعي والشهادة السودانية" },
            priceFormatted = product.price.formatted,
            periodLabel = periodLabel,
            badgeText = badge,
            packageType = pkg.packageType,
            rcPackage = pkg
        )
    }

    private fun formatExpirationDate(date: Date): String {
        return runCatching {
            SimpleDateFormat("yyyy/MM/dd", Locale.getDefault()).format(date)
        }.getOrDefault("")
    }
}
