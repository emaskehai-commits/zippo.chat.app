package com.example.data.billing

import android.app.Activity
import android.content.Context
import android.util.Log
import com.android.billingclient.api.AcknowledgePurchaseParams
import com.android.billingclient.api.BillingClient
import com.android.billingclient.api.BillingClientStateListener
import com.android.billingclient.api.BillingFlowParams
import com.android.billingclient.api.BillingResult
import com.android.billingclient.api.PendingPurchasesParams
import com.android.billingclient.api.ProductDetails
import com.android.billingclient.api.Purchase
import com.android.billingclient.api.PurchasesUpdatedListener
import com.android.billingclient.api.QueryProductDetailsParams
import com.android.billingclient.api.QueryPurchasesParams
import com.android.billingclient.api.acknowledgePurchase
import com.android.billingclient.api.queryProductDetails
import com.android.billingclient.api.queryPurchasesAsync
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class VerificationPlanOption(
    val productId: String,
    val title: String,
    val subtitle: String,
    val fallbackDisplayPrice: String,
    val badgeTag: String? = null,
    val productDetails: ProductDetails? = null,
    val offerToken: String? = null
) {
    val displayPrice: String
        get() = productDetails
            ?.subscriptionOfferDetails
            ?.firstOrNull()
            ?.pricingPhases
            ?.pricingPhaseList
            ?.firstOrNull()
            ?.formattedPrice
            ?: fallbackDisplayPrice

    val isPlayProductReady: Boolean
        get() = productDetails != null && !offerToken.isNullOrBlank()
}

data class BillingUiState(
    val isPlayServiceConnected: Boolean = false,
    val isLoading: Boolean = false,
    val hasActiveSubscription: Boolean = false,
    val activePlanId: String = "none",
    val plans: List<VerificationPlanOption> = defaultPlanCatalog(),
    val statusMessage: String? = null
)

private fun defaultPlanCatalog(): List<VerificationPlanOption> = listOf(
    VerificationPlanOption(
        productId = ZippoBillingManager.PRODUCT_VERIFIED_MONTHLY,
        title = "Zippo Verified Monthly",
        subtitle = "Blue Verified Badge • Priority Support • Impersonation Shield",
        fallbackDisplayPrice = "$9.99 / month",
        badgeTag = "POPULAR"
    ),
    VerificationPlanOption(
        productId = ZippoBillingManager.PRODUCT_VERIFIED_ANNUAL,
        title = "Zippo Verified Annual",
        subtitle = "Save 25% billed yearly • Full Verified Creator Perks",
        fallbackDisplayPrice = "$89.99 / year",
        badgeTag = "BEST VALUE"
    )
)

class ZippoBillingManager(
    context: Context,
    private val onEntitlementUpdated: (active: Boolean, planId: String) -> Unit
) : PurchasesUpdatedListener {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private val _state = MutableStateFlow(BillingUiState())
    val state: StateFlow<BillingUiState> = _state.asStateFlow()

    private val billingClient: BillingClient = BillingClient.newBuilder(context.applicationContext)
        .setListener(this)
        .enablePendingPurchases(
            PendingPurchasesParams.newBuilder()
                .enableOneTimeProducts()
                .enablePrepaidPlans()
                .build()
        )
        .enableAutoServiceReconnection()
        .build()

    fun startConnection() {
        if (billingClient.isReady) {
            refreshCatalogAndPurchases()
            return
        }
        _state.update { it.copy(isLoading = true) }
        billingClient.startConnection(object : BillingClientStateListener {
            override fun onBillingSetupFinished(billingResult: BillingResult) {
                if (billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
                    _state.update { it.copy(isPlayServiceConnected = true) }
                    refreshCatalogAndPurchases()
                } else {
                    Log.w(
                        TAG,
                        "Play Billing setup status=${billingResult.responseCode}: ${billingResult.debugMessage}"
                    )
                    _state.update {
                        it.copy(
                            isPlayServiceConnected = false,
                            isLoading = false,
                            statusMessage = "Google Play Billing unavailable on this device (${billingResult.debugMessage.ifBlank { "code ${billingResult.responseCode}" }})."
                        )
                    }
                }
            }

            override fun onBillingServiceDisconnected() {
                _state.update { it.copy(isPlayServiceConnected = false) }
            }
        })
    }

    fun refreshCatalogAndPurchases() {
        scope.launch {
            _state.update { it.copy(isLoading = true) }
            querySubscriptionCatalog()
            queryActiveSubscriptions()
            _state.update { it.copy(isLoading = false) }
        }
    }

    private suspend fun querySubscriptionCatalog() {
        val productList = listOf(
            QueryProductDetailsParams.Product.newBuilder()
                .setProductId(PRODUCT_VERIFIED_MONTHLY)
                .setProductType(BillingClient.ProductType.SUBS)
                .build(),
            QueryProductDetailsParams.Product.newBuilder()
                .setProductId(PRODUCT_VERIFIED_ANNUAL)
                .setProductType(BillingClient.ProductType.SUBS)
                .build()
        )
        val params = QueryProductDetailsParams.newBuilder()
            .setProductList(productList)
            .build()

        val result = billingClient.queryProductDetails(params)
        if (result.billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
            val detailsById = result.productDetailsList.orEmpty().associateBy { it.productId }
            val updatedPlans = defaultPlanCatalog().map { base ->
                val pd = detailsById[base.productId]
                val offer = pd?.subscriptionOfferDetails?.firstOrNull()
                base.copy(
                    productDetails = pd,
                    offerToken = offer?.offerToken
                )
            }
            val missingProducts = updatedPlans.none { it.isPlayProductReady }
            _state.update {
                it.copy(
                    plans = updatedPlans,
                    statusMessage = if (missingProducts) {
                        "Google Play Billing connected. Configure '$PRODUCT_VERIFIED_MONTHLY' & '$PRODUCT_VERIFIED_ANNUAL' in Play Console to enable live checkout."
                    } else {
                        null
                    }
                )
            }
        } else {
            _state.update {
                it.copy(
                    statusMessage = "Could not load Play Store plans (${result.billingResult.debugMessage.ifBlank { "try again" }})."
                )
            }
        }
    }

    suspend fun queryActiveSubscriptions() {
        val params = QueryPurchasesParams.newBuilder()
            .setProductType(BillingClient.ProductType.SUBS)
            .build()
        val purchasesResult = billingClient.queryPurchasesAsync(params)
        if (purchasesResult.billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
            processPurchases(purchasesResult.purchasesList, fromRestore = true)
        }
    }

    fun launchSubscriptionCheckout(
        activity: Activity,
        plan: VerificationPlanOption,
        obfuscatedUid: String?
    ) {
        if (!billingClient.isReady) {
            _state.update {
                it.copy(statusMessage = "Connecting to Google Play Store… please tap again in a moment.")
            }
            startConnection()
            return
        }

        val details = plan.productDetails
        val offerToken = plan.offerToken
        if (details == null || offerToken.isNullOrBlank()) {
            _state.update {
                it.copy(
                    statusMessage = "Subscription SKU '${plan.productId}' is not active in Google Play Console for this test build yet."
                )
            }
            return
        }

        val productParams = BillingFlowParams.ProductDetailsParams.newBuilder()
            .setProductDetails(details)
            .setOfferToken(offerToken)
            .build()

        val flowBuilder = BillingFlowParams.newBuilder()
            .setProductDetailsParamsList(listOf(productParams))

        if (!obfuscatedUid.isNullOrBlank()) {
            flowBuilder.setObfuscatedAccountId(obfuscatedUid.take(64))
        }

        val launchResult = billingClient.launchBillingFlow(activity, flowBuilder.build())
        if (launchResult.responseCode != BillingClient.BillingResponseCode.OK) {
            _state.update {
                it.copy(
                    statusMessage = "Google Play checkout could not start (${launchResult.debugMessage.ifBlank { "code ${launchResult.responseCode}" }})."
                )
            }
        }
    }

    override fun onPurchasesUpdated(
        billingResult: BillingResult,
        purchases: MutableList<Purchase>?
    ) {
        when (billingResult.responseCode) {
            BillingClient.BillingResponseCode.OK -> {
                scope.launch {
                    processPurchases(purchases.orEmpty(), fromRestore = false)
                }
            }
            BillingClient.BillingResponseCode.USER_CANCELED -> {
                _state.update { it.copy(statusMessage = "Subscription checkout cancelled.") }
            }
            else -> {
                _state.update {
                    it.copy(
                        statusMessage = "Play Billing returned: ${billingResult.debugMessage.ifBlank { "code ${billingResult.responseCode}" }}"
                    )
                }
            }
        }
    }

    private suspend fun processPurchases(purchases: List<Purchase>, fromRestore: Boolean) {
        val activePurchase = purchases.firstOrNull { purchase ->
            purchase.purchaseState == Purchase.PurchaseState.PURCHASED &&
                purchase.products.any {
                    it == PRODUCT_VERIFIED_MONTHLY || it == PRODUCT_VERIFIED_ANNUAL
                }
        }

        if (activePurchase != null) {
            if (!activePurchase.isAcknowledged) {
                val ackParams = AcknowledgePurchaseParams.newBuilder()
                    .setPurchaseToken(activePurchase.purchaseToken)
                    .build()
                val ackResult = billingClient.acknowledgePurchase(ackParams)
                if (ackResult.responseCode != BillingClient.BillingResponseCode.OK) {
                    _state.update {
                        it.copy(statusMessage = "Purchase pending acknowledgment (${ackResult.debugMessage}).")
                    }
                    return
                }
            }
            val planId = activePurchase.products.firstOrNull() ?: PRODUCT_VERIFIED_MONTHLY
            _state.update {
                it.copy(
                    hasActiveSubscription = true,
                    activePlanId = planId,
                    statusMessage = "Zippo Verified subscription active!"
                )
            }
            onEntitlementUpdated(true, planId)
        } else {
            val hasPending = purchases.any { it.purchaseState == Purchase.PurchaseState.PENDING }
            _state.update {
                it.copy(
                    hasActiveSubscription = false,
                    activePlanId = "none",
                    statusMessage = when {
                        hasPending -> "Your Google Play subscription payment is pending confirmation."
                        fromRestore && it.statusMessage == null -> "No active Zippo Verified subscription found on this Google Play account."
                        else -> it.statusMessage
                    }
                )
            }
            onEntitlementUpdated(false, "none")
        }
    }

    fun clearStatusMessage() {
        _state.update { it.copy(statusMessage = null) }
    }

    fun release() {
        if (billingClient.isReady) {
            billingClient.endConnection()
        }
        scope.cancel()
    }

    companion object {
        private const val TAG = "ZippoBilling"
        const val PRODUCT_VERIFIED_MONTHLY = "zippo_verified_monthly"
        const val PRODUCT_VERIFIED_ANNUAL = "zippo_verified_annual"
    }
}
