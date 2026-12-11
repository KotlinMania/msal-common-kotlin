// port-lint: source cache/interface/ICacheManager.rs
package io.github.kotlinmania.msal.common.cache.iface.icachemanager

import io.github.kotlinmania.rustlang.alloc.alloc.Global
import io.github.kotlinmania.rustlang.alloc.string.RustAllocString
import io.github.kotlinmania.rustlang.alloc.vec.Vec
import io.github.kotlinmania.tsruntime.*
import io.github.kotlinmania.tsruntime.AbortController
import io.github.kotlinmania.tsruntime.Buffer
import io.github.kotlinmania.tsruntime.Error
import io.github.kotlinmania.tsruntime.Headers
import io.github.kotlinmania.tsruntime.JSON
import io.github.kotlinmania.tsruntime.Math
import io.github.kotlinmania.tsruntime.Number
import io.github.kotlinmania.tsruntime.Object
import io.github.kotlinmania.tsruntime.Promise
import io.github.kotlinmania.tsruntime.URLSearchParams
import io.github.kotlinmania.tsruntime.Value
import io.github.kotlinmania.tsruntime.WeakMap
import io.github.kotlinmania.tsruntime.WeakSet

/**
 * @internal
 */
public interface ICacheManager {
    public fun getAccount(accountKey: RustAllocString, correlationId: RustAllocString): Value

    public fun setAccount(account: Value, correlationId: RustAllocString, kmsi: Boolean, apiId: Double)

    public fun getIdTokenCredential(idTokenKey: RustAllocString, correlationId: RustAllocString): Value

    public fun setIdTokenCredential(idToken: Value, correlationId: RustAllocString, kmsi: Boolean)

    public fun getAccessTokenCredential(accessTokenKey: RustAllocString, correlationId: RustAllocString): Value

    public fun setAccessTokenCredential(accessToken: Value, correlationId: RustAllocString, kmsi: Boolean, additionalCacheKeyHash: RustAllocString?)

    public fun getRefreshTokenCredential(refreshTokenKey: RustAllocString, correlationId: RustAllocString): Value

    public fun setRefreshTokenCredential(refreshToken: Value, correlationId: RustAllocString, kmsi: Boolean)

    public fun getAppMetadata(appMetadataKey: RustAllocString, correlationId: RustAllocString): Value

    public fun setAppMetadata(appMetadata: Value, correlationId: RustAllocString)

    public fun getServerTelemetry(serverTelemetryKey: RustAllocString, correlationId: RustAllocString): Value

    public fun setServerTelemetry(serverTelemetryKey: RustAllocString, serverTelemetry: Value, correlationId: RustAllocString)

    public fun getAuthorityMetadata(key: RustAllocString, correlationId: RustAllocString): Value

    public fun getAuthorityMetadataKeys(correlationId: RustAllocString): Vec<RustAllocString, Global>

    public fun setAuthorityMetadata(key: RustAllocString, value: Value, correlationId: RustAllocString)

    public fun getAuthorityMetadataByAlias(host: RustAllocString, correlationId: RustAllocString): Value

    public fun generateAuthorityMetadataCacheKey(authority: RustAllocString, correlationId: RustAllocString): RustAllocString

    public fun getThrottlingCache(throttlingCacheKey: RustAllocString, correlationId: RustAllocString): Value

    public fun setThrottlingCache(throttlingCacheKey: RustAllocString, throttlingCache: Value, correlationId: RustAllocString)

    public fun getAllAccounts(filter: Value, correlationId: RustAllocString): Vec<Value, Global>

    public fun saveCacheRecord(cacheRecord: Value, correlationId: RustAllocString, kmsi: Boolean, apiId: Double, storeInCache: Value)

    public fun getAccountsFilteredBy(filter: Value, correlationId: RustAllocString): Vec<Value, Global>

    public fun getAccountInfoFilteredBy(filter: Value, correlationId: RustAllocString): Value

    public fun removeAllAccounts(correlationId: RustAllocString)

    public fun removeAccount(account: Value, correlationId: RustAllocString)

    public fun removeAccountContext(account: Value, correlationId: RustAllocString)

    public fun removeIdToken(key: RustAllocString, correlationId: RustAllocString)

    public fun removeAccessToken(key: RustAllocString, correlationId: RustAllocString)

    public fun removeRefreshToken(key: RustAllocString, correlationId: RustAllocString)
}
