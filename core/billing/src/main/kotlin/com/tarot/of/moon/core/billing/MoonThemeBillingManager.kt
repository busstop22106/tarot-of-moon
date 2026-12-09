package com.tarot.of.moon.core.billing

import android.app.Activity
import android.content.Context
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
import com.tarot.of.moon.core.domain.MoonBillingState
import com.tarot.of.moon.core.domain.MoonThemeId
import com.tarot.of.moon.core.domain.MoonThemeProducts
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.util.concurrent.ConcurrentHashMap
import kotlin.coroutines.resume

class MoonThemeBillingManager(
    context: Context,
    private val scope: CoroutineScope,
    private val onGrantTheme: suspend (themeId: MoonThemeId, selectImmediately: Boolean) -> Unit,
    private val onGrantAllThemes: suspend (selectImmediately: Boolean) -> Unit,
) {
    private val appContext = context.applicationContext
    private val productDetailsById = ConcurrentHashMap<String, ProductDetails>()
    private val connectionMutex = Mutex()

    private val _billingState = MutableStateFlow(MoonBillingState())
    val billingState: StateFlow<MoonBillingState> = _billingState.asStateFlow()

    private val purchasesUpdatedListener = PurchasesUpdatedListener { billingResult, purchases ->
        scope.launch {
            handlePurchasesUpdate(billingResult, purchases)
        }
    }

    private val billingClient: BillingClient = BillingClient.newBuilder(appContext)
        .setListener(purchasesUpdatedListener)
        .enablePendingPurchases(
            PendingPurchasesParams.newBuilder()
                .enableOneTimeProducts()
                .build(),
        )
        .enableAutoServiceReconnection()
        .build()

    fun initialize() {
        scope.launch {
            if (ensureConnectedLocked()) {
                queryCatalogInternal()
                queryAndProcessPurchasesInternal(userInitiated = false)
            }
        }
    }

    fun refreshPurchases(userInitiated: Boolean = false) {
        if (userInitiated && _billingState.value.isQueryingCatalog) return
        scope.launch {
            if (userInitiated) {
                _billingState.update { it.copy(isQueryingCatalog = true, statusMessage = null) }
            }
            try {
                if (!ensureConnectedLocked()) {
                    if (userInitiated) {
                        _billingState.update {
                            it.copy(statusMessage = "Google Play 스토어에 연결할 수 없습니다. 잠시 후 다시 시도해 주세요.")
                        }
                    }
                    return@launch
                }
                if (productDetailsById.isEmpty()) {
                    queryCatalogInternal()
                }
                queryAndProcessPurchasesInternal(userInitiated = userInitiated)
            } finally {
                if (userInitiated) {
                    _billingState.update { it.copy(isQueryingCatalog = false) }
                }
            }
        }
    }

    fun launchThemePurchase(activity: Activity, themeId: MoonThemeId) {
        val productId = MoonThemeProducts.productIdFor(themeId) ?: return
        launchOneTimePurchase(activity, productId)
    }

    fun launchBundlePurchase(activity: Activity) {
        launchOneTimePurchase(activity, MoonThemeProducts.BUNDLE_PRODUCT_ID)
    }

    fun clearStatusMessage() {
        _billingState.update { it.copy(statusMessage = null) }
    }

    fun release() {
        runCatching { billingClient.endConnection() }
    }

    private fun launchOneTimePurchase(activity: Activity, productId: String) {
        if (_billingState.value.isPurchasing) return

        scope.launch {
            _billingState.update { it.copy(isPurchasing = true, statusMessage = null) }

            if (!ensureConnectedLocked()) {
                _billingState.update {
                    it.copy(
                        isPurchasing = false,
                        statusMessage = "Google Play 스토어에 연결할 수 없습니다. Play 스토어 로그인 및 네트워크를 확인해 주세요.",
                    )
                }
                return@launch
            }

            if (!productDetailsById.containsKey(productId)) {
                queryCatalogInternal()
            }

            val details = productDetailsById[productId]
            if (details == null) {
                _billingState.update {
                    it.copy(
                        isPurchasing = false,
                        statusMessage = "스토어에서 상품($productId) 정보를 찾을 수 없습니다. Play Console에 일회성 상품이 등록·활성화되어 있는지 확인해 주세요.",
                    )
                }
                return@launch
            }

            val offerToken = details.oneTimePurchaseOfferDetailsList
                ?.firstOrNull()
                ?.offerToken
                ?.takeIf { it.isNotBlank() }

            val productParamsBuilder = BillingFlowParams.ProductDetailsParams.newBuilder()
                .setProductDetails(details)
            if (offerToken != null) {
                productParamsBuilder.setOfferToken(offerToken)
            }

            val flowParams = BillingFlowParams.newBuilder()
                .setProductDetailsParamsList(listOf(productParamsBuilder.build()))
                .build()

            val launchResult = withContext(Dispatchers.Main) {
                billingClient.launchBillingFlow(activity, flowParams)
            }
            if (launchResult.responseCode != BillingClient.BillingResponseCode.OK) {
                _billingState.update {
                    it.copy(
                        isPurchasing = false,
                        statusMessage = if (launchResult.responseCode == BillingClient.BillingResponseCode.ITEM_ALREADY_OWNED) {
                            null
                        } else {
                            "결제창을 열지 못했습니다 (${formatBillingError(launchResult)})."
                        },
                    )
                }
                if (launchResult.responseCode == BillingClient.BillingResponseCode.ITEM_ALREADY_OWNED) {
                    queryAndProcessPurchasesInternal(userInitiated = true)
                }
            }
        }
    }

    private suspend fun ensureConnectedLocked(): Boolean = connectionMutex.withLock {
        if (billingClient.isReady) {
            _billingState.update { it.copy(isStoreAvailable = true) }
            return@withLock true
        }
        suspendCancellableCoroutine { cont ->
            billingClient.startConnection(object : BillingClientStateListener {
                override fun onBillingSetupFinished(billingResult: BillingResult) {
                    val ok = billingResult.responseCode == BillingClient.BillingResponseCode.OK
                    _billingState.update { it.copy(isStoreAvailable = ok) }
                    if (cont.isActive) cont.resume(ok)
                }

                override fun onBillingServiceDisconnected() {
                    _billingState.update { it.copy(isStoreAvailable = false) }
                    if (cont.isActive) cont.resume(false)
                }
            })
        }
    }

    private suspend fun queryCatalogInternal() {
        _billingState.update { it.copy(isQueryingCatalog = true) }
        val products = MoonThemeProducts.allOneTimeProductIds.map { id ->
            QueryProductDetailsParams.Product.newBuilder()
                .setProductId(id)
                .setProductType(BillingClient.ProductType.INAPP)
                .build()
        }
        val params = QueryProductDetailsParams.newBuilder()
            .setProductList(products)
            .build()

        val result = billingClient.queryProductDetails(params)
        if (result.billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
            val detailsList = result.productDetailsList.orEmpty()
            val priceMap = mutableMapOf<String, String>()
            val availableIds = mutableSetOf<String>()
            detailsList.forEach { details ->
                productDetailsById[details.productId] = details
                availableIds += details.productId
                val formattedPrice = details.oneTimePurchaseOfferDetailsList
                    ?.firstOrNull()
                    ?.formattedPrice
                    ?: details.oneTimePurchaseOfferDetails?.formattedPrice
                if (!formattedPrice.isNullOrBlank()) {
                    priceMap[details.productId] = formattedPrice
                }
            }
            _billingState.update {
                it.copy(
                    isQueryingCatalog = false,
                    formattedPrices = priceMap,
                    availableProductIds = availableIds,
                )
            }
        } else {
            _billingState.update { it.copy(isQueryingCatalog = false) }
        }
    }

    private suspend fun queryAndProcessPurchasesInternal(userInitiated: Boolean) {
        val params = QueryPurchasesParams.newBuilder()
            .setProductType(BillingClient.ProductType.INAPP)
            .build()
        val result = billingClient.queryPurchasesAsync(params)
        if (result.billingResult.responseCode != BillingClient.BillingResponseCode.OK) {
            if (userInitiated) {
                _billingState.update {
                    it.copy(statusMessage = "구매 내역을 조회하지 못했습니다 (${formatBillingError(result.billingResult)}).")
                }
            }
            return
        }

        var grantedAny = false
        var hasPending = false
        result.purchasesList.forEach { purchase ->
            when (purchase.purchaseState) {
                Purchase.PurchaseState.PURCHASED -> {
                    if (acknowledgeAndGrant(purchase, selectOnGrant = false)) {
                        grantedAny = true
                    }
                }
                Purchase.PurchaseState.PENDING -> {
                    hasPending = true
                }
            }
        }
        _billingState.update { state ->
            state.copy(
                isPurchasePending = hasPending,
                statusMessage = when {
                    userInitiated && grantedAny -> "구매 내역을 확인해 소장 중인 테마를 복원했습니다."
                    userInitiated && hasPending -> "승인 대기 중인 결제가 있습니다. 승인 완료 시 자동으로 열립니다."
                    userInitiated -> "복원할 새로운 구매 내역이 없습니다."
                    else -> state.statusMessage
                },
            )
        }
    }

    private suspend fun handlePurchasesUpdate(
        billingResult: BillingResult,
        purchases: List<Purchase>?,
    ) {
        when (billingResult.responseCode) {
            BillingClient.BillingResponseCode.OK -> {
                var pending = false
                purchases.orEmpty().forEach { purchase ->
                    when (purchase.purchaseState) {
                        Purchase.PurchaseState.PURCHASED -> acknowledgeAndGrant(purchase, selectOnGrant = true)
                        Purchase.PurchaseState.PENDING -> pending = true
                    }
                }
                _billingState.update {
                    it.copy(
                        isPurchasing = false,
                        isPurchasePending = pending,
                        statusMessage = if (pending) {
                            "결제 승인을 기다리는 중입니다. 승인 완료 시 테마가 자동으로 열립니다."
                        } else {
                            null
                        },
                    )
                }
            }
            BillingClient.BillingResponseCode.USER_CANCELED -> {
                _billingState.update { it.copy(isPurchasing = false) }
            }
            BillingClient.BillingResponseCode.ITEM_ALREADY_OWNED -> {
                _billingState.update { it.copy(isPurchasing = false) }
                queryAndProcessPurchasesInternal(userInitiated = true)
            }
            else -> {
                _billingState.update {
                    it.copy(
                        isPurchasing = false,
                        statusMessage = "결제 처리 중 오류가 발생했습니다 (${formatBillingError(billingResult)}).",
                    )
                }
            }
        }
    }

    private suspend fun acknowledgeAndGrant(
        purchase: Purchase,
        selectOnGrant: Boolean,
    ): Boolean {
        val entitlements = MoonPurchaseMapper.resolveEntitlements(purchase.products)
        if (!entitlements.hasAny) return false

        if (!purchase.isAcknowledged) {
            val ackParams = AcknowledgePurchaseParams.newBuilder()
                .setPurchaseToken(purchase.purchaseToken)
                .build()
            val ackResult = billingClient.acknowledgePurchase(ackParams)
            if (ackResult.responseCode != BillingClient.BillingResponseCode.OK) {
                _billingState.update {
                    it.copy(statusMessage = "구매 확인(Acknowledge)에 실패했습니다. 잠시 후 다시 시도해 주세요.")
                }
                return false
            }
        }

        if (entitlements.unlockAll) {
            onGrantAllThemes(selectOnGrant)
        }
        entitlements.unlockedThemes.forEach { themeId ->
            onGrantTheme(themeId, selectOnGrant)
        }
        return true
    }

    private fun formatBillingError(result: BillingResult): String =
        result.debugMessage.ifBlank { "응답 코드 ${result.responseCode}" }
}
