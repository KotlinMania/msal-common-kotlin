// port-lint: source cache/CacheManager.rs
package io.github.kotlinmania.msal.common.cache.cachemanager

import io.github.kotlinmania.msal.common.account.accountinfo.updateAccountTenantProfileData
import io.github.kotlinmania.msal.common.account.authtoken.extractTokenClaims
import io.github.kotlinmania.msal.common.authority.authoritymetadata.getAliasesFromStaticSources
import io.github.kotlinmania.msal.common.cache.utils.accountentityutils.getAccountInfo
import io.github.kotlinmania.msal.common.cache.utils.cachehelpers.serializeAttributeTokens
import io.github.kotlinmania.msal.common.error.autherror.AuthError
import io.github.kotlinmania.msal.common.error.cacheerror.createCacheError
import io.github.kotlinmania.msal.common.error.clientautherror.createClientAuthError
import io.github.kotlinmania.msal.common.error.clientautherrorcodes.CLIENT_AUTH_ERROR_CODES_NS
import io.github.kotlinmania.msal.common.packagemetadata.NAME
import io.github.kotlinmania.msal.common.packagemetadata.VERSION
import io.github.kotlinmania.msal.common.request.scopeset.ScopeSet
import io.github.kotlinmania.msal.common.utils.constants.CONSTANTS_NS
import io.github.kotlinmania.rustlang.alloc.string.RustAllocString
import io.github.kotlinmania.rustlang.core.clone.clone
import io.github.kotlinmania.rustlang.core.slice.asArray
import io.github.kotlinmania.rustlang.core.slice.len
import io.github.kotlinmania.rustlang.core.str.len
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

public open class CacheManager(
    public var clientId: Value,
    public var cryptoImpl: Value,
    public var tokenBindingKeyManager: Value,
    public var commonLogger: Value,
    public var staticAuthorityOptions: Value,
    public var performanceClient: Value,
    public var selfRef: Value,
) {
    public open fun clone(): CacheManager = CacheManager(clientId, cryptoImpl, tokenBindingKeyManager, commonLogger, staticAuthorityOptions, performanceClient, selfRef)

    override fun toString(): String = "CacheManager(clientId=$clientId, cryptoImpl=$cryptoImpl, tokenBindingKeyManager=$tokenBindingKeyManager, commonLogger=$commonLogger, staticAuthorityOptions=$staticAuthorityOptions, performanceClient=$performanceClient, selfRef=$selfRef)"

    public open fun constructor(args: List<Value>) {
        val clientId: Value = getArg(args, 0, Value.Null)
        val cryptoImpl: Value = getArg(args, 1, Value.Null)
        val logger: Value = getArg(args, 2, Value.Null)
        val performanceClient: Value = getArg(args, 3, Value.Null)
        val staticAuthorityOptions: Value = getArg(args, 4, Value.Null)
        val tokenBindingKeyManager: Value = getArg(args, 5, Value.Null)
        this.clientId = clientId
        this.cryptoImpl = cryptoImpl
        this.tokenBindingKeyManager = tokenBindingKeyManager
        this.commonLogger = invokeMethod((logger), "clone", listOf(Value.from(NAME), Value.from(VERSION)))
        this.staticAuthorityOptions = staticAuthorityOptions
        this.performanceClient = performanceClient
    }

    public open fun getAccount(accountKey: Value, correlationId: Value): Value = invokeMethod(this.selfRef, "getAccount", listOf(Value.from(accountKey), Value.from(correlationId)))

    public open fun setAccount(account: Value, correlationId: Value, kmsi: Value, apiId: Value) {
        invokeMethod(this.selfRef, "setAccount", listOf(Value.from(account), Value.from(correlationId), Value.from(kmsi), Value.from(apiId)))
    }

    public open fun getIdTokenCredential(idTokenKey: Value, correlationId: Value): Value = invokeMethod(this.selfRef, "getIdTokenCredential", listOf(Value.from(idTokenKey), Value.from(correlationId)))

    public open fun setIdTokenCredential(idToken: Value, correlationId: Value, kmsi: Value) {
        invokeMethod(this.selfRef, "setIdTokenCredential", listOf(Value.from(idToken), Value.from(correlationId), Value.from(kmsi)))
    }

    public open fun getAccessTokenCredential(accessTokenKey: Value, correlationId: Value): Value = invokeMethod(this.selfRef, "getAccessTokenCredential", listOf(Value.from(accessTokenKey), Value.from(correlationId)))

    public open fun setAccessTokenCredential(accessToken: Value, correlationId: Value, kmsi: Value, additionalCacheKeyHash: Value) {
        invokeMethod(this.selfRef, "setAccessTokenCredential", listOf(Value.from(accessToken), Value.from(correlationId), Value.from(kmsi), Value.from(additionalCacheKeyHash)))
    }

    public open fun getRefreshTokenCredential(refreshTokenKey: Value, correlationId: Value): Value = invokeMethod(this.selfRef, "getRefreshTokenCredential", listOf(Value.from(refreshTokenKey), Value.from(correlationId)))

    public open fun setRefreshTokenCredential(refreshToken: Value, correlationId: Value, kmsi: Value) {
        invokeMethod(this.selfRef, "setRefreshTokenCredential", listOf(Value.from(refreshToken), Value.from(correlationId), Value.from(kmsi)))
    }

    public open fun getAppMetadata(appMetadataKey: Value, correlationId: Value): Value = invokeMethod(this.selfRef, "getAppMetadata", listOf(Value.from(appMetadataKey), Value.from(correlationId)))

    public open fun setAppMetadata(appMetadata: Value, correlationId: Value) {
        invokeMethod(this.selfRef, "setAppMetadata", listOf(Value.from(appMetadata), Value.from(correlationId)))
    }

    public open fun getServerTelemetry(serverTelemetryKey: Value, correlationId: Value): Value = invokeMethod(this.selfRef, "getServerTelemetry", listOf(Value.from(serverTelemetryKey), Value.from(correlationId)))

    public open fun setServerTelemetry(serverTelemetryKey: Value, serverTelemetry: Value, correlationId: Value) {
        invokeMethod(this.selfRef, "setServerTelemetry", listOf(Value.from(serverTelemetryKey), Value.from(serverTelemetry), Value.from(correlationId)))
    }

    public open fun getAuthorityMetadata(key: Value, correlationId: Value): Value = invokeMethod(this.selfRef, "getAuthorityMetadata", listOf(Value.from(key), Value.from(correlationId)))

    public open fun getAuthorityMetadataKeys(): Value = invokeMethod(this.selfRef, "getAuthorityMetadataKeys", listOf())

    public open fun setAuthorityMetadata(key: Value, value: Value, correlationId: Value) {
        invokeMethod(this.selfRef, "setAuthorityMetadata", listOf(Value.from(key), Value.from(value), Value.from(correlationId)))
    }

    public open fun getThrottlingCache(throttlingCacheKey: Value, correlationId: Value): Value = invokeMethod(this.selfRef, "getThrottlingCache", listOf(Value.from(throttlingCacheKey), Value.from(correlationId)))

    public open fun setThrottlingCache(throttlingCacheKey: Value, throttlingCache: Value, correlationId: Value) {
        invokeMethod(this.selfRef, "setThrottlingCache", listOf(Value.from(throttlingCacheKey), Value.from(throttlingCache), Value.from(correlationId)))
    }

    public open fun removeItem(key: Value, correlationId: Value) {
        invokeMethod(this.selfRef, "removeItem", listOf(Value.from(key), Value.from(correlationId)))
    }

    public open fun getKeys(): Value = invokeMethod(this.selfRef, "getKeys", listOf())

    public open fun getAccountKeys(): Value = invokeMethod(this.selfRef, "getAccountKeys", listOf())

    public open fun getTokenKeys(): Value = invokeMethod(this.selfRef, "getTokenKeys", listOf())

    public open fun generateCredentialKey(credential: Value, additionalCacheKeyHash: Value): Value = invokeMethod(this.selfRef, "generateCredentialKey", listOf(Value.from(credential), Value.from(additionalCacheKeyHash)))

    public open fun generateAccountKey(account: Value): Value = invokeMethod(this.selfRef, "generateAccountKey", listOf(Value.from(account)))

    /**
     * * Returns all the accounts in the cache that match the optional filter. If no filter is provided, all accounts are returned.
     * * @param accountFilter - (Optional) filter to narrow down the accounts returned
     * * @returns Array of AccountInfo objects in cache
     */
    public open fun getAllAccounts(accountFilter: Value, correlationId: Value): Value {
        var accountFilter1 = accountFilter
        if (isNull(accountFilter1)) {
            accountFilter1 = Value.from(Value.mapNew())
        }
        return this.buildTenantProfiles(this.getAccountsFilteredBy(accountFilter1.clone(), correlationId.clone()), correlationId.clone(), accountFilter1.clone())
    }

    /**
     * * Gets first tenanted AccountInfo object found based on provided filters
     */
    public open fun getAccountInfoFilteredBy(accountFilter: Value, correlationId: Value): Value {
        if (isEqual(Value.Int(objectKeys(accountFilter).len().toLong()), Value.Int(0L)) || isTrue(objectValues(accountFilter).every({ value: Value -> Value.Bool((value == Value.Null) || (value == Value.Null) || isEqual(value, Value.Str(""))) }))) {
            this.commonLogger.warning(Value.Str("getAccountInfoFilteredBy: Account filter is empty or invalid, returning null"), correlationId)
            return Value.Null
        }
        val allAccounts: Value = this.getAllAccounts(accountFilter, correlationId)
        if (isGreaterThan(Value.Int(allAccounts.len().toLong()), Value.Int(1L))) {
            // If one or more accounts are found, prioritize accounts that have an ID token
            var sortedAccounts: Value =
                allAccounts.sort(
                    closure@{ a: Value, b: Value ->
                        var aHasClaims: Value =
                            (if (isTrue(getValue(a, Value.Str("idTokenClaims")))) {
                                Value.Int(1L)
                            } else {
                                Value.Int(0L)
                            })
                        var bHasClaims: Value =
                            (if (isTrue(getValue(b, Value.Str("idTokenClaims")))) {
                                Value.Int(1L)
                            } else {
                                Value.Int(0L)
                            })
                        return@closure subtract(bHasClaims, aHasClaims)
                    },
                )
            return ((sortedAccounts
                .asArray())?.let({ arr -> arr.get(0) }) ?: Value.Null)
        } else if (isEqual(Value.Int(allAccounts.len().toLong()), Value.Int(1L))) {
            return ((allAccounts
                .asArray())?.let({ arr -> arr.get(0) }) ?: Value.Null)
        } else {
            return Value.Null
        }
        return Value.Null
    }

    /**
     * * Returns a single matching
     * * @param accountFilter
     * * @returns
     */
    public open fun getBaseAccountInfo(accountFilter: Value, correlationId: Value): Value {
        val accountEntities: Value = this.getAccountsFilteredBy(accountFilter, correlationId)
        if (isGreaterThan(Value.Int(accountEntities.len().toLong()), Value.Int(0L))) {
            return getAccountInfo(((accountEntities
                .asArray())?.let({ arr -> arr.get(0) }) ?: Value.Null))
        } else {
            return Value.Null
        }
        return Value.Null
    }

    /**
     * * Matches filtered account entities with cached ID tokens that match the tenant profile-specific account filters
     * * and builds the account info objects from the matching ID token's claims
     * * @param cachedAccounts
     * * @param accountFilter
     * * @returns Array of AccountInfo objects that match account and tenant profile filters
     */
    public open fun buildTenantProfiles(cachedAccounts: Value, correlationId: Value, accountFilter: Value): Value {
        return invokeMethod((cachedAccounts), "flatMap", listOf(Value.from(closure1@{ accountEntity: Value ->
            return@closure1 this.getTenantProfilesFromAccountEntity(accountEntity, correlationId.clone(), getValue(accountFilter, Value.Str("tenantId")), accountFilter.clone())
        })))
    }

    public open fun getTenantedAccountInfoByFilter(accountInfo: Value, tokenKeys: Value, tenantProfile: Value, correlationId: Value, tenantProfileFilter: Value): Value {
        var tenantedAccountInfo: Value = Value.Null
        var idTokenClaims: Value = Value.Null
        if (isTrue(tenantProfileFilter)) {
            if (!(this.tenantProfileMatchesFilter(tenantProfile.clone(), tenantProfileFilter.clone()).asBool() == true)) {
                return Value.Null
            }
        }
        val idToken: Value = this.getIdToken(accountInfo.clone(), correlationId.clone(), tokenKeys, getValue(tenantProfile, Value.Str("tenantId")))
        if (isTrue(idToken)) {
            idTokenClaims = extractTokenClaims(getValue(idToken, Value.Str("secret")), getValue(this.cryptoImpl, Value.Str("base64Decode")), correlationId)
            if (!(this.idTokenClaimsMatchTenantProfileFilter(idTokenClaims.clone(), tenantProfileFilter).asBool() == true)) {
                return Value.Null
            }
        }
        // Expand tenant profile into account info based on matching tenant profile and if available matching ID token claims
        tenantedAccountInfo = updateAccountTenantProfileData(accountInfo, tenantProfile, idTokenClaims, getValue(idToken, Value.Str("secret")))
        return tenantedAccountInfo
    }

    public open fun getTenantProfilesFromAccountEntity(accountEntity: Value, correlationId: Value, targetTenantId: Value, tenantProfileFilter: Value): Value {
        val accountInfo: Value = getAccountInfo(accountEntity)
        var searchTenantProfiles: Value = run {
            val orL = Value.from(getValue(accountInfo, Value.Str("tenantProfiles")))
            if (isTrue(orL)) {
                orL
            } else {
                Value.from(Value.mapNew())
            }
        }
        val tokenKeys: Value = this.getTokenKeys()
        // If a tenant ID was provided, only return the tenant profile for that tenant ID if it exists
        if (isTrue(targetTenantId)) {
            val tenantProfile: Value = searchTenantProfiles.get(targetTenantId)
            if (isTrue(tenantProfile)) {
                // Reduce search field to just this tenant profile
                searchTenantProfiles = Value.mapNew()
            } else {
                return Value.arrayNew()
            }
        }
        val matchingTenantProfiles: Value = Value.arrayNew()
        searchTenantProfiles.forEach({ tenantProfile1: Value ->
            var tenantedAccountInfo: Value = this.getTenantedAccountInfoByFilter(accountInfo.clone(), tokenKeys.clone(), tenantProfile1, correlationId.clone(), tenantProfileFilter.clone())
            if (isTrue(tenantedAccountInfo)) {
                appendToArray(matchingTenantProfiles, tenantedAccountInfo)
            }
        })
        return matchingTenantProfiles
    }

    public open fun tenantProfileMatchesFilter(tenantProfile: Value, tenantProfileFilter: Value): Value {
        if (!!isTrue(getValue(tenantProfileFilter, Value.Str("localAccountId"))) && !(this.matchLocalAccountIdFromTenantProfile(tenantProfile.clone(), getValue(tenantProfileFilter, Value.Str("localAccountId"))).asBool() == true)) {
            return Value.Bool(false)
        }
        if (!!isTrue(getValue(tenantProfileFilter, Value.Str("name"))) && !isTrue((isEqual(getValue(tenantProfile, Value.Str("name")), getValue(tenantProfileFilter, Value.Str("name")))))) {
            return Value.Bool(false)
        }
        if ((getValue(tenantProfileFilter, Value.Str("isHomeTenant")) != Value.Null) && !isTrue((isEqual(getValue(tenantProfile, Value.Str("isHomeTenant")), getValue(tenantProfileFilter, Value.Str("isHomeTenant")))))) {
            return Value.Bool(false)
        }
        if (!!isTrue(getValue(tenantProfileFilter, Value.Str("username"))) && !(this.matchUsername(getValue(tenantProfile, Value.Str("username")), getValue(tenantProfileFilter, Value.Str("username"))).asBool() == true) && !(this.matchUsername(getValue(tenantProfile, Value.Str("upn")), getValue(tenantProfileFilter, Value.Str("username"))).asBool() == true)) {
            return Value.Bool(false)
        }
        if (!!isTrue(getValue(tenantProfileFilter, Value.Str("loginHint"))) && !(this.matchLoginHintWithTenantProfile(tenantProfile.clone(), getValue(tenantProfileFilter, Value.Str("loginHint"))).asBool() == true)) {
            return Value.Bool(false)
        }
        if (!!isTrue(getValue(tenantProfileFilter, Value.Str("upn"))) && !isTrue((isEqual(getValue(tenantProfile, Value.Str("upn")), getValue(tenantProfileFilter, Value.Str("upn")))))) {
            return Value.Bool(false)
        }
        if (!!isTrue(getValue(tenantProfileFilter, Value.Str("nativeAccountId"))) && !isEqual(getValue(tenantProfile, Value.Str("nativeAccountId")), getValue(tenantProfileFilter, Value.Str("nativeAccountId")))) {
            return Value.Bool(false)
        }
        return Value.Bool(true)
    }

    public open fun idTokenClaimsMatchTenantProfileFilter(idTokenClaims: Value, tenantProfileFilter: Value): Value {
        // Tenant Profile filtering
        if (isTrue(tenantProfileFilter)) {
            if (!!isTrue(getValue(tenantProfileFilter, Value.Str("localAccountId"))) && !(this.matchLocalAccountIdFromTokenClaims(idTokenClaims.clone(), getValue(tenantProfileFilter, Value.Str("localAccountId"))).asBool() == true)) {
                return Value.Bool(false)
            }
            if (!!isTrue(getValue(tenantProfileFilter, Value.Str("loginHint"))) && !(this.matchLoginHintFromTokenClaims(idTokenClaims.clone(), getValue(tenantProfileFilter, Value.Str("loginHint"))).asBool() == true)) {
                return Value.Bool(false)
            }
            if (!!isTrue(getValue(tenantProfileFilter, Value.Str("username"))) && !(this.matchUsername(getValue(idTokenClaims, Value.Str("preferred_username")), getValue(tenantProfileFilter, Value.Str("username"))).asBool() == true) && !(this.matchUsername(getValue(idTokenClaims, Value.Str("upn")), getValue(tenantProfileFilter, Value.Str("username"))).asBool() == true)) {
                return Value.Bool(false)
            }
            if (!!isTrue(getValue(tenantProfileFilter, Value.Str("name"))) && !(this.matchName(idTokenClaims.clone(), getValue(tenantProfileFilter, Value.Str("name"))).asBool() == true)) {
                return Value.Bool(false)
            }
            if (!!isTrue(getValue(tenantProfileFilter, Value.Str("sid"))) && !(this.matchSid(idTokenClaims, getValue(tenantProfileFilter, Value.Str("sid"))).asBool() == true)) {
                return Value.Bool(false)
            }
        }
        return Value.Bool(true)
    }

    /**
     * * saves a cache record
     * * @param cacheRecord (CacheRecord)
     * * @param storeInCache (?StoreInCache)
     * * @param correlationId (?string) correlation id
     */
    public open fun saveCacheRecord(cacheRecord: Value, correlationId: Value, kmsi: Value, apiId: Value, storeInCache: Value) {
        if (!isTrue(cacheRecord)) {
            jsThrow(createClientAuthError(getValue(CLIENT_AUTH_ERROR_CODES_NS, Value.Str("invalidCacheRecord")), correlationId, Value.Null))
        }
        val tryResult =
            tsTry({
                if (!!isTrue(getValue(cacheRecord, Value.Str("account")))) {
                    this.setAccount(getValue(cacheRecord, Value.Str("account")), correlationId.clone(), kmsi.clone(), apiId)
                }
                if (!!isTrue(getValue(cacheRecord, Value.Str("idToken"))) && !isEqual(getValue(storeInCache, Value.Str("idToken")), Value.Bool(false))) {
                    this.setIdTokenCredential(getValue(cacheRecord, Value.Str("idToken")), correlationId.clone(), kmsi.clone())
                }
                if (!!isTrue(getValue(cacheRecord, Value.Str("accessToken"))) && !isEqual(getValue(storeInCache, Value.Str("accessToken")), Value.Bool(false))) {
                    this.saveAccessToken(getValue(cacheRecord, Value.Str("accessToken")), correlationId.clone(), kmsi.clone())
                }
                if (!!isTrue(getValue(cacheRecord, Value.Str("refreshToken"))) && !isEqual(getValue(storeInCache, Value.Str("refreshToken")), Value.Bool(false))) {
                    this.setRefreshTokenCredential(getValue(cacheRecord, Value.Str("refreshToken")), correlationId.clone(), kmsi)
                }
                if (!!isTrue(getValue(cacheRecord, Value.Str("appMetadata")))) {
                    this.setAppMetadata(getValue(cacheRecord, Value.Str("appMetadata")), correlationId.clone())
                }
            })
        if (tryResult != null) {
            val tryErr = tryResult
            val e: Value = tryErr.clone()
            this.commonLogger.error(Value.Str("CacheManager.saveCacheRecord: failed"), correlationId)
            if (isTrue(isInstance(e, AuthError))) {
                jsThrow(e)
            } else {
                jsThrow(createCacheError(e))
            }
        }
    }

    /**
     * * saves access token credential
     * * @param credential - the access token entity to save
     * * @param correlationId - unique identifier for the request
     * * @param kmsi - keep me signed in flag
     */
    public open fun saveAccessToken(credential: Value, correlationId: Value, kmsi: Value) {
        // Compute hash from components on the entity itself — no need to thread externally.
        var additionalCacheKeyHash: Value = Value.Null
        if (isTrue(getValue(credential, Value.Str("additionalCacheKeyComponents"))) && isGreaterThan(Value.Int(objectKeys(getValue(credential, Value.Str("additionalCacheKeyComponents"))).len().toLong()), Value.Int(0L))) {
            additionalCacheKeyHash = invokeMethod((this.cryptoImpl), "hashString", listOf(Value.from(jsonStringify(getValue(credential, Value.Str("additionalCacheKeyComponents"))))))
        }
        var accessTokenFilter: Value = run {
            val m53 = Value.mapNew()
            setValue(m53, Value.Str("clientId"), Value.from(getValue(credential, Value.Str("clientId"))))
            setValue(m53, Value.Str("credentialType"), Value.from(getValue(credential, Value.Str("credentialType"))))
            setValue(m53, Value.Str("environment"), Value.from(getValue(credential, Value.Str("environment"))))
            setValue(m53, Value.Str("homeAccountId"), Value.from(getValue(credential, Value.Str("homeAccountId"))))
            setValue(m53, Value.Str("realm"), Value.from(getValue(credential, Value.Str("realm"))))
            setValue(m53, Value.Str("tokenType"), Value.from(getValue(credential, Value.Str("tokenType"))))
            m53
        }
        val tokenKeys: Value = this.getTokenKeys()
        val currentScopes: Value = ScopeSet.fromString(getValue(credential, Value.Str("target")), correlationId)
        val accessTokenKeysToRemove: Value = Value.arrayNew()
        getValue(tokenKeys, Value.Str("accessToken")).forEach(
            closure2@{ key: Value ->
                if (!(this.accessTokenKeyMatchesFilter(key.clone(), accessTokenFilter.clone(), Value.Bool(false)).asBool() == true)) {
                    return@closure2
                }
                var tokenEntity: Value = this.getAccessTokenCredential(key.clone(), correlationId.clone())
                if (isTrue(tokenEntity) && this.credentialMatchesFilter(tokenEntity.clone(), accessTokenFilter.clone(), correlationId.clone()).asBool() == true) {
                    val tokenScopeSet: Value = ScopeSet.fromString(getValue(tokenEntity, Value.Str("target")), correlationId)
                    if (isTrue(invokeMethod((tokenScopeSet), "intersectingScopeSets", listOf(Value.from(currentScopes))))) {
                        appendToArray(accessTokenKeysToRemove, key)
                    }
                }
            },
        )
        for (key in iterValues((accessTokenKeysToRemove))) {
            this.removeAccessTokenAndTokenBindingKey(key.clone(), correlationId.clone(), getValue(credential, Value.Str("keyId")))
        }
        this.setAccessTokenCredential(credential, correlationId.clone(), kmsi, additionalCacheKeyHash)
    }

    /**
     * * Retrieve account entities matching all provided tenant-agnostic filters; if no filter is set, get all account entities in the cache
     * * Not checking for casing as keys are all generated in lower case, remember to convert to lower case if object properties are compared
     * * @param accountFilter - An object containing Account properties to filter by
     */
    public open fun getAccountsFilteredBy(accountFilter: Value, correlationId: Value): Value {
        val allAccountKeys: Value = this.getAccountKeys()
        val matchingAccounts: Value = Value.arrayNew()
        allAccountKeys.forEach(
            closure3@{ cacheKey: Value ->
                var entity: Value = this.getAccount(cacheKey, correlationId.clone())
                // Match base account fields
                if (!isTrue(entity)) {
                    return@closure3
                }
                if (!!isTrue(getValue(accountFilter, Value.Str("homeAccountId"))) && !(this.matchHomeAccountId(entity.clone(), getValue(accountFilter, Value.Str("homeAccountId"))).asBool() == true)) {
                    return@closure3
                }
                if (!!isTrue(getValue(accountFilter, Value.Str("environment"))) && !(this.matchEnvironment(entity.clone(), getValue(accountFilter, Value.Str("environment")), correlationId.clone()).asBool() == true)) {
                    return@closure3
                }
                if (!!isTrue(getValue(accountFilter, Value.Str("realm"))) && !(this.matchRealm(entity.clone(), getValue(accountFilter, Value.Str("realm"))).asBool() == true)) {
                    return@closure3
                }
                if (!!isTrue(getValue(accountFilter, Value.Str("authorityType"))) && !(this.matchAuthorityType(entity.clone(), getValue(accountFilter, Value.Str("authorityType"))).asBool() == true)) {
                    return@closure3
                }
                // If at least one tenant profile matches the tenant profile filter, add the account to the list of matching accounts
                var tenantProfileFilter: Value = run {
                    val m54 = Value.mapNew()
                    setValue(m54, Value.Str("localAccountId"), Value.from(getValue(accountFilter, Value.Str("localAccountId"))))
                    setValue(m54, Value.Str("name"), Value.from(getValue(accountFilter, Value.Str("name"))))
                    setValue(m54, Value.Str("username"), Value.from(getValue(accountFilter, Value.Str("username"))))
                    setValue(m54, Value.Str("loginHint"), Value.from(getValue(accountFilter, Value.Str("loginHint"))))
                    setValue(m54, Value.Str("upn"), Value.from(getValue(accountFilter, Value.Str("upn"))))
                    setValue(m54, Value.Str("nativeAccountId"), Value.from(getValue(accountFilter, Value.Str("nativeAccountId"))))
                    m54
                }
                var matchingTenantProfiles: Value =
                    getValue(entity, Value.Str("tenantProfiles")).filter(
                        closure4@{ tenantProfile: Value ->
                            return@closure4 this.tenantProfileMatchesFilter(tenantProfile, tenantProfileFilter.clone())
                        },
                    )
                if (isTrue(matchingTenantProfiles) && isEqual(Value.Int(matchingTenantProfiles.len().toLong()), Value.Int(0L))) {
                    return@closure3
                }
                appendToArray(matchingAccounts, entity)
            },
        )
        return matchingAccounts
    }

    /**
     * * Returns whether or not the given credential entity matches the filter
     * * @param entity
     * * @param filter
     * * @param correlationId
     * * @returns
     */
    public open fun credentialMatchesFilter(entity: Value, filter: Value, correlationId: Value): Value {
        if (!!isTrue(getValue(filter, Value.Str("clientId"))) && !(this.matchClientId(entity.clone(), getValue(filter, Value.Str("clientId"))).asBool() == true)) {
            return Value.Bool(false)
        }
        if (!!isTrue(getValue(filter, Value.Str("userAssertionHash"))) && !(this.matchUserAssertionHash(entity.clone(), getValue(filter, Value.Str("userAssertionHash"))).asBool() == true)) {
            return Value.Bool(false)
        }
        //
        // homeAccountId can be undefined, and we want to filter out cached items that have a homeAccountId of ""
        // because we don't want a clientCredential request to return a cached token that has a homeAccountId
        //
        if (
            when (getValue(filter, Value.Str("homeAccountId"))) {
                is Value.Str -> true
                else -> false
            } && !(this.matchHomeAccountId(entity.clone(), getValue(filter, Value.Str("homeAccountId"))).asBool() == true)
        ) {
            return Value.Bool(false)
        }
        if (!!isTrue(getValue(filter, Value.Str("environment"))) && !(this.matchEnvironment(entity.clone(), getValue(filter, Value.Str("environment")), correlationId.clone()).asBool() == true)) {
            return Value.Bool(false)
        }
        if (!!isTrue(getValue(filter, Value.Str("realm"))) && !(this.matchRealm(entity.clone(), getValue(filter, Value.Str("realm"))).asBool() == true)) {
            return Value.Bool(false)
        }
        if (!!isTrue(getValue(filter, Value.Str("credentialType"))) && !(this.matchCredentialType(entity.clone(), getValue(filter, Value.Str("credentialType"))).asBool() == true)) {
            return Value.Bool(false)
        }
        if (!!isTrue(getValue(filter, Value.Str("familyId"))) && !(this.matchFamilyId(entity.clone(), getValue(filter, Value.Str("familyId"))).asBool() == true)) {
            return Value.Bool(false)
        }
        //
        // idTokens do not have "target", target specific refreshTokens do exist for some types of authentication
        // Resource specific refresh tokens case will be added when the support is deemed necessary
        //
        if (!!isTrue(getValue(filter, Value.Str("target"))) && !isTrue(this.matchTarget(entity.clone(), getValue(filter, Value.Str("target")), correlationId))) {
            return Value.Bool(false)
        }
        // Access Token with Auth Scheme specific matching
        if (isEqual(getValue(entity, Value.Str("credentialType")), getValue(getValue(CONSTANTS_NS, Value.Str("CredentialType")), Value.Str("ACCESS_TOKEN_WITH_AUTH_SCHEME")))) {
            if (!(this.matchAccessTokenWithAuthScheme(entity.clone(), filter.clone()).asBool() == true)) {
                return Value.Bool(false)
            }
        }
        // Additional cache key components matching (bidirectional isolation)
        val entityComponents: Value = getValue(entity, Value.Str("additionalCacheKeyComponents"))
        val filterComponents: Value = getValue(filter, Value.Str("additionalCacheKeyComponents"))
        var entityHasComponents: Value = run {
            val andL = Value.from(!!isTrue(entityComponents))
            if (isTrue(andL)) {
                Value.from(isGreaterThan(Value.Int(objectKeys(entityComponents).len().toLong()), Value.Int(0L)))
            } else {
                andL
            }
        }
        var filterHasComponents: Value = run {
            val andL1 = Value.from(!!isTrue(filterComponents))
            if (isTrue(andL1)) {
                Value.from(isGreaterThan(Value.Int(objectKeys(filterComponents).len().toLong()), Value.Int(0L)))
            } else {
                andL1
            }
        }
        if (!isEqual(entityHasComponents, filterHasComponents)) {
            return Value.Bool(false)
        }
        if (entityHasComponents.asBool() == true && filterHasComponents.asBool() == true) {
            val entityKeys: Value = objectKeys(entityComponents).sort()
            val filterKeys: Value = objectKeys(filterComponents).sort()
            if (!isEqual(Value.Int(entityKeys.len().toLong()), Value.Int(filterKeys.len().toLong()))) {
                return Value.Bool(false)
            }
            run {
                var i: Long = 0L
                var forFirst0: Boolean = true
                while (run {
                    if (!forFirst0) {
                        i += 1L
                    }
                    forFirst0 = false
                    (i.toDouble()) < (Value.Int(entityKeys.len().toLong()).asF64() ?: Double.NaN)
                }) {
                    if (!isEqual(getValue(entityKeys, Value.Int(i)), getValue(filterKeys, Value.Int(i))) || !isEqual(getValue(entityComponents, getValue(entityKeys, Value.Int(i))), getValue(filterComponents, getValue(filterKeys, Value.Int(i))))) {
                        return Value.Bool(false)
                    }
                }
            }
        }
        return Value.Bool(true)
    }

    /**
     * * retrieve appMetadata matching all provided filters; if no filter is set, get all appMetadata
     * * @param filter
     * * @param correlationId
     */
    public open fun getAppMetadataFilteredBy(filter: Value, correlationId: Value): Value {
        val allCacheKeys: Value = this.getKeys()
        val matchingAppMetadata: Value = Value.mapNew()
        allCacheKeys.forEach(
            closure5@{ cacheKey: Value ->
                // don't parse any non-appMetadata type cache entities
                if (!(this.isAppMetadata(cacheKey.clone()).asBool() == true)) {
                    return@closure5
                }
                // Attempt retrieval
                var entity: Value = this.getAppMetadata(cacheKey.clone(), correlationId.clone())
                if (!isTrue(entity)) {
                    return@closure5
                }
                if (!!isTrue(getValue(filter, Value.Str("environment"))) && !(this.matchEnvironment(entity.clone(), getValue(filter, Value.Str("environment")), correlationId.clone()).asBool() == true)) {
                    return@closure5
                }
                if (!!isTrue(getValue(filter, Value.Str("clientId"))) && !(this.matchClientId(entity.clone(), getValue(filter, Value.Str("clientId"))).asBool() == true)) {
                    return@closure5
                }
                addElementToObject(matchingAppMetadata, cacheKey, entity.clone())
            },
        )
        return matchingAppMetadata
    }

    /**
     * * retrieve authorityMetadata that contains a matching alias
     * * @param host
     * * @param correlationId
     */
    public open fun getAuthorityMetadataByAlias(host: Value, correlationId: Value): Value {
        val allCacheKeys: Value = this.getAuthorityMetadataKeys()
        var matchedEntity: Value = Value.Null
        allCacheKeys.forEach(
            closure6@{ cacheKey: Value ->
                // don't parse any non-authorityMetadata type cache entities
                if (!(this.isAuthorityMetadata(cacheKey.clone()).asBool() == true) || isEqual(indexOf(cacheKey, this.clientId), Value.Int(-1L))) {
                    return@closure6
                }
                // Attempt retrieval
                var entity: Value = this.getAuthorityMetadata(cacheKey, correlationId.clone())
                if (!isTrue(entity)) {
                    return@closure6
                }
                if (isEqual(indexOf(getValue(entity, Value.Str("aliases")), host), Value.Int(-1L))) {
                    return@closure6
                }
                matchedEntity = entity
            },
        )
        return matchedEntity
    }

    /**
     * * Removes all accounts and related tokens from cache.
     */
    public open fun removeAllAccounts(correlationId: Value) {
        val accounts: Value = this.getAllAccounts(Value.mapNew(), correlationId.clone())
        accounts.forEach({ account: Value ->
            this.removeAccount(account, correlationId.clone())
        })
    }

    /**
     * * Removes the account and related tokens for a given account key
     * * @param account
     */
    public open fun removeAccount(account: Value, correlationId: Value) {
        val accountKeys: Value = this.getAccountKeys()
        var keyFilter: Value =
            Value.from(closure7@{ key: Value ->
                return@closure7 (run {
                    val andL = Value.from(Value.Bool(contains(key, getValue(account, Value.Str("homeAccountId")))))
                    if (isTrue(andL)) {
                        Value.from(Value.Bool(contains(key, getValue(account, Value.Str("environment")))))
                    } else {
                        andL
                    }
                })
            })
        getValue(this.getTokenKeys(), Value.Str("idToken")).filter(keyFilter).forEach({ key: Value ->
            this.removeIdToken(key, correlationId.clone())
        })
        this.removeAccountContext(account.clone(), correlationId.clone())
        accountKeys.filter(keyFilter).forEach({ key: Value ->
            this.removeItem(key, correlationId.clone())
            this.performanceClient.incrementFields(run {
                val m57 = Value.mapNew()
                setValue(m57, Value.Str("accountsRemoved"), Value.from(Value.Int(1L)))
                m57
            }, correlationId)
        })
    }

    /**
     * * Removes access and refresh tokens associated with the provided account,
     * * preserving the account and its ID tokens.
     * * @param account
     */
    public open fun removeAccountContext(account: Value, correlationId: Value) {
        val allTokenKeys: Value = this.getTokenKeys()
        var keyFilter: Value =
            Value.from(closure8@{ key: Value ->
                return@closure8 (run {
                    val andL = Value.from(Value.Bool(contains(key, getValue(account, Value.Str("homeAccountId")))))
                    if (isTrue(andL)) {
                        Value.from(Value.Bool(contains(key, getValue(account, Value.Str("environment")))))
                    } else {
                        andL
                    }
                })
            })
        getValue(allTokenKeys, Value.Str("accessToken")).filter(keyFilter).forEach({ key: Value ->
            this.removeAccessToken(key, correlationId.clone())
        })
        getValue(allTokenKeys, Value.Str("refreshToken")).filter(keyFilter).forEach({ key: Value ->
            this.removeRefreshToken(key, correlationId.clone())
        })
    }

    /**
     * * returns a boolean if the given credential is removed
     * * @param key
     * * @param correlationId
     */
    public open fun removeAccessToken(key: Value, correlationId: Value) {
        val credential: Value = this.removeAccessTokenCredential(key, correlationId.clone())
        if (isTrue(credential)) {
            run {
                this.removeTokenBindingKeyForCredential(credential.clone(), correlationId.clone(), Value.Null)
                Value.Null
            }
        }
    }

    /**
     * * Removes an access token and waits for any unreferenced token-binding key
     * * cleanup. Internal callers that require deterministic cleanup should use
     * * this method instead of the synchronous public cache contract.
     */
    public open fun removeAccessTokenAndTokenBindingKey(key: Value, correlationId: Value, preservedKeyId: Value) {
        val credential: Value = this.removeAccessTokenCredential(key, correlationId.clone())
        if (isTrue(credential)) {
            this.removeTokenBindingKeyForCredential(credential, correlationId, preservedKeyId)
        }
    }

    public open fun removeAccessTokenCredential(key: Value, correlationId: Value): Value {
        val credential: Value = this.getAccessTokenCredential(key.clone(), correlationId.clone())
        if (!isTrue(credential)) {
            return Value.Null
        }
        this.removeItem(key, correlationId.clone())
        this.performanceClient.incrementFields(run {
            val m63 = Value.mapNew()
            setValue(m63, Value.Str("accessTokensRemoved"), Value.from(Value.Int(1L)))
            m63
        }, correlationId)
        return credential
    }

    public open fun removeTokenBindingKeyForCredential(credential: Value, correlationId: Value, preservedKeyId: Value) {
        // Remove Token Binding Key from key store for token-bound access token credentials
        if (isEqual(toLowerCase(getValue(credential, Value.Str("credentialType"))), toLowerCase(getValue(getValue(CONSTANTS_NS, Value.Str("CredentialType")), Value.Str("ACCESS_TOKEN_WITH_AUTH_SCHEME"))))) {
            val tokenType: Value = toLowerCase(getValue(credential, Value.Str("tokenType")))
            run {
                val matchVal = (tokenType)
                when {
                    matchVal == (getValue(getValue(CONSTANTS_NS, Value.Str("AuthenticationScheme")), Value.Str("POP"))) -> {}
                    matchVal == (toLowerCase(getValue(getValue(CONSTANTS_NS, Value.Str("AuthenticationScheme")), Value.Str("DPOP")))) -> {
                        run {
                            val accessTokenWithAuthSchemeEntity: Value = credential.clone()
                            val kid: Value = getValue(accessTokenWithAuthSchemeEntity, Value.Str("keyId"))
                            if (isTrue(kid) && !isEqual(kid, preservedKeyId) && !isTrue(this.isTokenBindingKeyReferenced(kid.clone(), correlationId.clone()))) {
                                val tryResult =
                                    tsTry({
                                        invokeMethod((this.tokenBindingKeyManager), "removeTokenBindingKey", listOf(Value.from(kid), Value.from(correlationId)))
                                    })
                                if (tryResult != null) {
                                    this.commonLogger.error(Value.Str("Failed to remove token binding key"), correlationId)
                                    this.performanceClient.incrementFields(run {
                                        val m65 = Value.mapNew()
                                        setValue(m65, Value.Str("removeTokenBindingKeyFailure"), Value.from(Value.Int(1L)))
                                        m65
                                    }, correlationId)
                                }
                            }
                        }
                    }
                    else -> {}
                }
            }
        }
    }

    public open fun isTokenBindingKeyReferenced(keyId: Value, correlationId: Value): Value {
        return getValue(this.getTokenKeys(), Value.Str("accessToken")).some(
            closure9@{ accessTokenKey: Value ->
                var accessToken: Value = this.getAccessTokenCredential(accessTokenKey, correlationId.clone())
                return@closure9 Value.from(isEqual(getValue(accessToken, Value.Str("keyId")), keyId))
            },
        )
    }

    /**
     * * Removes all app metadata objects from cache.
     */
    public open fun removeAppMetadata(correlationId: Value): Value {
        val allCacheKeys: Value = this.getKeys()
        allCacheKeys.forEach({ cacheKey: Value ->
            if (this.isAppMetadata(cacheKey.clone()).asBool() == true) {
                this.removeItem(cacheKey, correlationId.clone())
            }
        })
        return Value.Bool(true)
    }

    /**
     * * Retrieve IdTokenEntity from cache
     * * @param account (AccountInfo)
     * * @param tokenKeys (?TokenKeys)
     * * @param targetRealm (?string)
     * * @param performanceClient (?IPerformanceClient)
     * * @param correlationId (?string)
     */
    public open fun getIdToken(account: Value, correlationId: Value, tokenKeys: Value, targetRealm: Value): Value {
        this.commonLogger.trace(Value.Str("CacheManager - getIdToken called"), correlationId)
        var idTokenFilter: Value = run {
            val m67 = Value.mapNew()
            setValue(m67, Value.Str("homeAccountId"), Value.from(getValue(account, Value.Str("homeAccountId"))))
            setValue(m67, Value.Str("environment"), Value.from(getValue(account, Value.Str("environment"))))
            setValue(m67, Value.Str("credentialType"), Value.from(getValue(getValue(CONSTANTS_NS, Value.Str("CredentialType")), Value.Str("ID_TOKEN"))))
            setValue(m67, Value.Str("clientId"), Value.from(this.clientId))
            setValue(m67, Value.Str("realm"), Value.from(targetRealm.clone()))
            m67
        }
        val idTokenMap: Value = this.getIdTokensByFilter(Value.Map(idTokenFilter), correlationId.clone(), tokenKeys)
        val numIdTokens: Value = getValue(idTokenMap, Value.Str("size"))
        if (isLessThan(numIdTokens, Value.Int(1L))) {
            this.commonLogger.info(Value.Str("CacheManager:getIdToken - No token found"), correlationId)
            return Value.Null
        } else if (isGreaterThan(numIdTokens, Value.Int(1L))) {
            var tokensToBeRemoved: Value = idTokenMap.clone()
            // Multiple tenant profiles and no tenant specified, pick home account
            if (!isTrue(targetRealm)) {
                val homeIdTokenMap = Value.mapNew()
                idTokenMap.forEach({ idToken: Value, key: Value ->
                    if (isEqual(getValue(idToken, Value.Str("realm")), getValue(account, Value.Str("tenantId")))) {
                        homeIdTokenMap.set(key, idToken)
                    }
                })
                val numHomeIdTokens: Value = getValue(homeIdTokenMap, Value.Str("size"))
                if (isLessThan(numHomeIdTokens, Value.Int(1L))) {
                    this.commonLogger.info(Value.Str("CacheManager:getIdToken - Multiple ID tokens found for account but none match account entity tenant id, returning first result"), correlationId)
                    return coalesce(getValue(idTokenMap.values().next(), Value.Str("value")), Value.Null)
                } else if (isEqual(numHomeIdTokens, Value.Int(1L))) {
                    this.commonLogger.info(Value.Str("CacheManager:getIdToken - Multiple ID tokens found for account, defaulting to home tenant profile"), correlationId)
                    return coalesce(getValue(homeIdTokenMap.values().next(), Value.Str("value")), Value.Null)
                } else {
                    // Multiple ID tokens for home tenant profile, remove all and return null
                    tokensToBeRemoved = homeIdTokenMap.clone()
                }
            }
            // Multiple tokens for a single tenant profile, remove all and return null
            this.commonLogger.info(Value.Str("CacheManager:getIdToken - Multiple matching ID tokens found, clearing them"), correlationId)
            tokensToBeRemoved.forEach({ idToken: Value, key: Value ->
                this.removeIdToken(key, correlationId.clone())
            })
            this.performanceClient.addFields(run {
                val m68 = Value.mapNew()
                setValue(m68, Value.Str("multiMatchedID"), Value.from(getValue(idTokenMap, Value.Str("size"))))
                m68
            }, correlationId)
            return Value.Null
        }
        this.commonLogger.info(Value.Str("CacheManager:getIdToken - Returning ID token"), correlationId)
        return coalesce(getValue(idTokenMap.values().next(), Value.Str("value")), Value.Null)
    }

    /**
     * * Gets all idTokens matching the given filter
     * * @param filter
     * * @returns
     */
    public open fun getIdTokensByFilter(filter: Value, correlationId: Value, tokenKeys: Value): Value {
        var idTokenKeys: Value = run {
            val orL = Value.from((isTrue(tokenKeys) && isTrue(getValue(tokenKeys, Value.Str("idToken")))))
            if (isTrue(orL)) {
                orL
            } else {
                Value.from(getValue(this.getTokenKeys(), Value.Str("idToken")))
            }
        }
        val idTokens = Value.mapNew()
        idTokenKeys.forEach(
            closure10@{ key: Value ->
                if (
                    !(this
                        .idTokenKeyMatchesFilter(key.clone(), run {
                            val m70 = Value.mapNew()
                            setValue(m70, Value.Str("clientId"), Value.from(this.clientId))
                            mergeObject(m70, (filter))
                            m70
                        })
                        .asBool() == true)
                ) {
                    return@closure10
                }
                var idToken: Value = this.getIdTokenCredential(key.clone(), correlationId.clone())
                if (isTrue(idToken) && this.credentialMatchesFilter(idToken.clone(), filter.clone(), correlationId.clone()).asBool() == true) {
                    idTokens.set(key, idToken)
                }
            },
        )
        return idTokens
    }

    /**
     * * Validate the cache key against filter before retrieving and parsing cache value
     * * @param key
     * * @param filter
     * * @returns
     */
    public open fun idTokenKeyMatchesFilter(inputKey: Value, filter: Value): Value {
        val key: Value = toLowerCase(inputKey)
        if (isTrue(getValue(filter, Value.Str("clientId"))) && isEqual(indexOf(key, toLowerCase(getValue(filter, Value.Str("clientId")))), Value.Int(-1L))) {
            return Value.Bool(false)
        }
        if (isTrue(getValue(filter, Value.Str("homeAccountId"))) && isEqual(indexOf(key, toLowerCase(getValue(filter, Value.Str("homeAccountId")))), Value.Int(-1L))) {
            return Value.Bool(false)
        }
        return Value.Bool(true)
    }

    /**
     * * Removes idToken from the cache
     * * @param key
     */
    public open fun removeIdToken(key: Value, correlationId: Value) {
        this.removeItem(key, correlationId)
    }

    /**
     * * Removes refresh token from the cache
     * * @param key
     */
    public open fun removeRefreshToken(key: Value, correlationId: Value) {
        this.removeItem(key, correlationId)
    }

    /**
     * * Retrieve AccessTokenEntity from cache
     * * @param account (AccountInfo)
     * * @param request (BaseAuthRequest)
     * * @param tokenKeys (?TokenKeys)
     * * @param performanceClient (?IPerformanceClient)
     */
    public open fun getAccessToken(account: Value, request: Value, tokenKeys: Value, targetRealm: Value): Value {
        val correlationId: Value = getValue(request, Value.Str("correlationId"))
        this.commonLogger.trace(Value.Str("CacheManager - getAccessToken called"), correlationId)
        val scopes: Value = ScopeSet.createSearchScopes(getValue(request, Value.Str("scopes")), correlationId)
        var authScheme: Value = run {
            val orL = Value.from(getValue(request, Value.Str("authenticationScheme")))
            if (isTrue(orL)) {
                orL
            } else {
                Value.from(getValue(getValue(CONSTANTS_NS, Value.Str("AuthenticationScheme")), Value.Str("BEARER")))
            }
        }
        val normalizedAuthScheme: Value = toLowerCase(authScheme)
        //
        // Distinguish between Bearer and PoP/SSH token cache types
        // Cast to lowercase to handle "bearer" from ADFS
        //
        var credentialType: Value =
            (if (isTrue(authScheme) && !isEqual(toLowerCase(authScheme), toLowerCase(getValue(getValue(CONSTANTS_NS, Value.Str("AuthenticationScheme")), Value.Str("BEARER"))))) {
                getValue(getValue(CONSTANTS_NS, Value.Str("CredentialType")), Value.Str("ACCESS_TOKEN_WITH_AUTH_SCHEME"))
            } else {
                getValue(getValue(CONSTANTS_NS, Value.Str("CredentialType")), Value.Str("ACCESS_TOKEN"))
            })
        val attributeTokenPartition: Value = serializeAttributeTokens(getValue(request, Value.Str("attributeTokens")))
        var additionalCacheKeyComponents: Value =
            (if (isTrue(attributeTokenPartition)) {
                run {
                    val m79 = Value.mapNew()
                    setValue(m79, Value.Str("attribute_tokens"), Value.from(attributeTokenPartition.clone()))
                    m79
                }
            } else {
                Value.Null
            })
        var accessTokenFilter: Value = run {
            val m80 = Value.mapNew()
            setValue(m80, Value.Str("homeAccountId"), Value.from(getValue(account, Value.Str("homeAccountId"))))
            setValue(m80, Value.Str("environment"), Value.from(getValue(account, Value.Str("environment"))))
            setValue(m80, Value.Str("credentialType"), Value.from(credentialType.clone()))
            setValue(m80, Value.Str("clientId"), Value.from(this.clientId))
            setValue(m80, Value.Str("realm"), Value.from(run {
                val orL1 = Value.from(targetRealm)
                if (isTrue(orL1)) {
                    orL1
                } else {
                    Value.from(getValue(account, Value.Str("tenantId")))
                }
            }))
            setValue(m80, Value.Str("target"), Value.from(scopes.clone()))
            setValue(m80, Value.Str("tokenType"), Value.from(authScheme.clone()))
            setValue(m80, Value.Str("keyId"), Value.from((if (isEqual(authScheme, getValue(getValue(CONSTANTS_NS, Value.Str("AuthenticationScheme")), Value.Str("SSH")))) {
                getValue(request, Value.Str("sshKid"))
            } else {
                (if (isEqual(normalizedAuthScheme, toLowerCase(getValue(getValue(CONSTANTS_NS, Value.Str("AuthenticationScheme")), Value.Str("DPOP"))))) {
                    run {
                        val orL2 = Value.from(getValue(request, Value.Str("popKid")))
                        if (isTrue(orL2)) {
                            orL2
                        } else {
                            Value.from(getValue(request, Value.Str("dpopJkt")))
                        }
                    }
                } else {
                    Value.Null
                })
            })))
            setValue(m80, Value.Str("additionalCacheKeyComponents"), Value.from(additionalCacheKeyComponents.clone()))
            m80
        }
        var accessTokenKeys: Value = run {
            val orL3 = Value.from((isTrue(tokenKeys) && isTrue(getValue(tokenKeys, Value.Str("accessToken")))))
            if (isTrue(orL3)) {
                orL3
            } else {
                Value.from(getValue(this.getTokenKeys(), Value.Str("accessToken")))
            }
        }
        val accessTokens: Value = Value.arrayNew()
        val matchedKeys: Value = Value.arrayNew()
        accessTokenKeys.forEach({ key: Value ->
            // Validate key
            if (this.accessTokenKeyMatchesFilter(key.clone(), accessTokenFilter.clone(), Value.Bool(true)).asBool() == true) {
                val accessToken: Value = this.getAccessTokenCredential(key.clone(), correlationId.clone())
                // Validate value
                if (isTrue(accessToken) && this.credentialMatchesFilter(accessToken.clone(), accessTokenFilter.clone(), correlationId.clone()).asBool() == true) {
                    appendToArray(accessTokens, accessToken)
                    appendToArray(matchedKeys, key)
                }
            }
        })
        if (isLessThan(Value.Int(accessTokens.len().toLong()), Value.Int(1L))) {
            this.commonLogger.info(Value.Str("CacheManager:getAccessToken - No token found"), correlationId)
            return Value.Null
        } else if (isGreaterThan(Value.Int(accessTokens.len().toLong()), Value.Int(1L))) {
            this.commonLogger.info(Value.Str("CacheManager:getAccessToken - Multiple access tokens found, clearing them"), correlationId)
            matchedKeys.forEach({ key: Value ->
                this.removeAccessToken(key, correlationId.clone())
            })
            this.performanceClient.addFields(run {
                val m81 = Value.mapNew()
                setValue(m81, Value.Str("multiMatchedAT"), Value.from(Value.Int(accessTokens.len().toLong())))
                m81
            }, correlationId)
            return Value.Null
        }
        this.commonLogger.info(Value.Str("CacheManager:getAccessToken - Returning access token"), correlationId)
        return ((accessTokens
            .asArray())?.let({ arr -> arr.get(0) }) ?: Value.Null)
    }

    /**
     * * Validate the cache key against filter before retrieving and parsing cache value
     * * @param key
     * * @param filter
     * * @param keyMustContainAllScopes
     * * @returns
     */
    public open fun accessTokenKeyMatchesFilter(inputKey: Value, filter: Value, keyMustContainAllScopes: Value): Value {
        val key: Value = toLowerCase(inputKey)
        if (isTrue(getValue(filter, Value.Str("clientId"))) && isEqual(indexOf(key, toLowerCase(getValue(filter, Value.Str("clientId")))), Value.Int(-1L))) {
            return Value.Bool(false)
        }
        if (isTrue(getValue(filter, Value.Str("homeAccountId"))) && isEqual(indexOf(key, toLowerCase(getValue(filter, Value.Str("homeAccountId")))), Value.Int(-1L))) {
            return Value.Bool(false)
        }
        if (isTrue(getValue(filter, Value.Str("realm"))) && isEqual(indexOf(key, toLowerCase(getValue(filter, Value.Str("realm")))), Value.Int(-1L))) {
            return Value.Bool(false)
        }
        if (isTrue(getValue(filter, Value.Str("target")))) {
            val scopes: Value = invokeMethod((getValue(filter, Value.Str("target"))), "asArray", listOf())
            run {
                var i: Long = 0L
                var forFirst1: Boolean = true
                while (run {
                    if (!forFirst1) {
                        i += 1L
                    }
                    forFirst1 = false
                    (i.toDouble()) < (Value.Int(scopes.len().toLong()).asF64() ?: Double.NaN)
                }) {
                    if (keyMustContainAllScopes.asBool() == true && !isTrue((contains(key, toLowerCase(getValue(scopes, Value.Int(i))))))) {
                        return Value.Bool(false)
                    } else if (!(keyMustContainAllScopes.asBool() == true) && isTrue((contains(key, toLowerCase(getValue(scopes, Value.Int(i))))))) {
                        return Value.Bool(true)
                    }
                }
            }
        }
        return Value.Bool(true)
    }

    /**
     * * Gets all access tokens matching the filter
     * * @param filter
     * * @returns
     */
    public open fun getAccessTokensByFilter(filter: Value, correlationId: Value): Value {
        val tokenKeys: Value = this.getTokenKeys()
        val accessTokens: Value = Value.arrayNew()
        getValue(tokenKeys, Value.Str("accessToken")).forEach(
            closure11@{ key: Value ->
                if (!(this.accessTokenKeyMatchesFilter(key.clone(), filter.clone(), Value.Bool(true)).asBool() == true)) {
                    return@closure11
                }
                var accessToken: Value = this.getAccessTokenCredential(key, correlationId.clone())
                if (isTrue(accessToken) && this.credentialMatchesFilter(accessToken.clone(), filter.clone(), correlationId.clone()).asBool() == true) {
                    appendToArray(accessTokens, accessToken)
                }
            },
        )
        return accessTokens
    }

    /**
     * * Helper to retrieve the appropriate refresh token from cache
     * * @param account (AccountInfo)
     * * @param familyRT (boolean)
     * * @param tokenKeys (?TokenKeys)
     * * @param performanceClient (?IPerformanceClient)
     * * @param correlationId (?string)
     */
    public open fun getRefreshToken(account: Value, familyRT: Value, correlationId: Value, tokenKeys: Value): Value {
        this.commonLogger.trace(Value.Str("CacheManager - getRefreshToken called"), correlationId)
        var id: Value =
            (if (familyRT.asBool() == true) {
                getValue(CONSTANTS_NS, Value.Str("THE_FAMILY_ID"))
            } else {
                Value.Null
            })
        var refreshTokenFilter: Value = run {
            val m83 = Value.mapNew()
            setValue(m83, Value.Str("homeAccountId"), Value.from(getValue(account, Value.Str("homeAccountId"))))
            setValue(m83, Value.Str("environment"), Value.from(getValue(account, Value.Str("environment"))))
            setValue(m83, Value.Str("credentialType"), Value.from(getValue(getValue(CONSTANTS_NS, Value.Str("CredentialType")), Value.Str("REFRESH_TOKEN"))))
            setValue(m83, Value.Str("clientId"), Value.from(this.clientId))
            setValue(m83, Value.Str("familyId"), Value.from(id.clone()))
            m83
        }
        var refreshTokenKeys: Value = run {
            val orL = Value.from((isTrue(tokenKeys) && isTrue(getValue(tokenKeys, Value.Str("refreshToken")))))
            if (isTrue(orL)) {
                orL
            } else {
                Value.from(getValue(this.getTokenKeys(), Value.Str("refreshToken")))
            }
        }
        val refreshTokens: Value = Value.arrayNew()
        refreshTokenKeys.forEach({ key: Value ->
            // Validate key
            if (this.refreshTokenKeyMatchesFilter(key.clone(), refreshTokenFilter.clone()).asBool() == true) {
                val refreshToken: Value = this.getRefreshTokenCredential(key, correlationId.clone())
                // Validate value
                if (isTrue(refreshToken) && this.credentialMatchesFilter(refreshToken.clone(), refreshTokenFilter.clone(), correlationId.clone()).asBool() == true) {
                    appendToArray(refreshTokens, refreshToken)
                }
            }
        })
        val numRefreshTokens: Value = Value.Int(refreshTokens.len().toLong())
        if (isLessThan(numRefreshTokens, Value.Int(1L))) {
            this.commonLogger.info(Value.Str("CacheManager:getRefreshToken - No refresh token found."), correlationId)
            return Value.Null
        }
        // address the else case after remove functions address environment aliases
        if (isGreaterThan(numRefreshTokens, Value.Int(1L))) {
            this.performanceClient.addFields(run {
                val m84 = Value.mapNew()
                setValue(m84, Value.Str("multiMatchedRT"), Value.from(numRefreshTokens.clone()))
                m84
            }, correlationId)
        }
        this.commonLogger.info(Value.Str("CacheManager:getRefreshToken - returning refresh token"), correlationId)
        return ((refreshTokens
            .asArray())?.let({ arr -> arr.get(0) }) ?: Value.Null)
    }

    /**
     * * Validate the cache key against filter before retrieving and parsing cache value
     * * @param key
     * * @param filter
     */
    public open fun refreshTokenKeyMatchesFilter(inputKey: Value, filter: Value): Value {
        val key: Value = toLowerCase(inputKey)
        if (isTrue(getValue(filter, Value.Str("familyId"))) && isEqual(indexOf(key, toLowerCase(getValue(filter, Value.Str("familyId")))), Value.Int(-1L))) {
            return Value.Bool(false)
        }
        // If familyId is used, clientId is not in the key
        if (!isTrue(getValue(filter, Value.Str("familyId"))) && isTrue(getValue(filter, Value.Str("clientId"))) && isEqual(indexOf(key, toLowerCase(getValue(filter, Value.Str("clientId")))), Value.Int(-1L))) {
            return Value.Bool(false)
        }
        if (isTrue(getValue(filter, Value.Str("homeAccountId"))) && isEqual(indexOf(key, toLowerCase(getValue(filter, Value.Str("homeAccountId")))), Value.Int(-1L))) {
            return Value.Bool(false)
        }
        return Value.Bool(true)
    }

    /**
     * * Retrieve AppMetadataEntity from cache
     */
    public open fun readAppMetadataFromCache(environment: Value, correlationId: Value): Value {
        var appMetadataFilter: Value = run {
            val m86 = Value.mapNew()
            setValue(m86, Value.Str("environment"), Value.from(environment.clone()))
            setValue(m86, Value.Str("clientId"), Value.from(this.clientId))
            m86
        }
        val appMetadata: Value = this.getAppMetadataFilteredBy(Value.Map(appMetadataFilter), correlationId.clone())
        val appMetadataEntries: Value = objectKeys(appMetadata).map({ key: Value -> getValue(appMetadata, key) })
        val numAppMetadata: Value = Value.Int(appMetadataEntries.len().toLong())
        if (isLessThan(numAppMetadata, Value.Int(1L))) {
            return Value.Null
        } else if (isGreaterThan(numAppMetadata, Value.Int(1L))) {
            jsThrow(createClientAuthError(getValue(CLIENT_AUTH_ERROR_CODES_NS, Value.Str("multipleMatchingAppMetadata")), correlationId, Value.Null))
        }
        return ((appMetadataEntries
            .asArray())?.let({ arr -> arr.get(0) }) ?: Value.Null)
    }

    /**
     * * Return the familyId value associated  with FOCI
     * * @param environment
     * * @param clientId
     */
    public open fun isAppMetadataFOCI(environment: Value, correlationId: Value): Value {
        val appMetadata: Value = this.readAppMetadataFromCache(environment, correlationId)
        return Value.from(!!isTrue((isTrue(appMetadata) && isEqual(getValue(appMetadata, Value.Str("familyId")), getValue(CONSTANTS_NS, Value.Str("THE_FAMILY_ID"))))))
    }

    /**
     * * helper to match account ids
     * * @param value
     * * @param homeAccountId
     */
    public open fun matchHomeAccountId(entity: Value, homeAccountId: Value): Value =
        Value.from(!!isTrue((when (getValue(entity, Value.Str("homeAccountId"))) {
            is Value.Str -> true
            else -> false
        } && isEqual(homeAccountId, getValue(entity, Value.Str("homeAccountId"))))))

    /**
     * * helper to match account ids
     * * @param entity
     * * @param localAccountId
     * * @returns
     */
    public open fun matchLocalAccountIdFromTokenClaims(tokenClaims: Value, localAccountId: Value): Value {
        var idTokenLocalAccountId: Value = run {
            val orL = Value.from(getValue(tokenClaims, Value.Str("oid")))
            if (isTrue(orL)) {
                orL
            } else {
                Value.from(getValue(tokenClaims, Value.Str("sub")))
            }
        }
        return Value.from(isEqual(localAccountId, idTokenLocalAccountId))
    }

    public open fun matchLocalAccountIdFromTenantProfile(tenantProfile: Value, localAccountId: Value): Value = Value.from(isEqual(getValue(tenantProfile, Value.Str("localAccountId")), localAccountId))

    /**
     * * helper to match names
     * * @param entity
     * * @param name
     * * @returns true if the downcased name properties are present and match in the filter and the entity
     */
    public open fun matchName(claims: Value, name: Value): Value = Value.from(!!isTrue((isEqual(toLowerCase(NAME), toLowerCase(getValue(claims, Value.Str("name")))))))

    /**
     * * helper to match usernames
     * * @param entity
     * * @param username
     * * @returns
     */
    public open fun matchUsername(cachedUsername: Value, filterUsername: Value): Value =
        Value.from(!!isTrue((isTrue(cachedUsername) &&
            when (cachedUsername) {
                is Value.Str -> true
                else -> false
            } && isEqual(toLowerCase(filterUsername), toLowerCase(cachedUsername)))))

    /**
     * * helper to match loginhints
     * * @param entity
     * * @param loginHint
     * * @returns
     */
    public open fun matchLoginHintWithTenantProfile(tenantProfile: Value, loginHintFilter: Value): Value =
        Value.from((run {
            val orL = Value.from(isEqual(getValue(tenantProfile, Value.Str("loginHint")), loginHintFilter) || isEqual(getValue(tenantProfile, Value.Str("username")), loginHintFilter))
            if (isTrue(orL)) {
                orL
            } else {
                Value.from(isEqual(getValue(tenantProfile, Value.Str("upn")), loginHintFilter))
            }
        }))

    /**
     * * helper to match assertion
     * * @param value
     * * @param oboAssertion
     */
    public open fun matchUserAssertionHash(entity: Value, userAssertionHash: Value): Value = Value.from(!!isTrue((isTrue(getValue(entity, Value.Str("userAssertionHash"))) && isEqual(userAssertionHash, getValue(entity, Value.Str("userAssertionHash"))))))

    /**
     * * helper to match environment
     * * @param value
     * * @param environment
     */
    public open fun matchEnvironment(entity: Value, environment: Value, correlationId: Value): Value {
        // Check static authority options first for cases where authority metadata has not been resolved and cached yet
        if (isTrue(this.staticAuthorityOptions)) {
            val staticAliases: Value = getAliasesFromStaticSources(this.staticAuthorityOptions, this.commonLogger, correlationId)
            if (isTrue((contains(staticAliases, environment))) && isTrue((contains(staticAliases, getValue(entity, Value.Str("environment")))))) {
                return Value.Bool(true)
            }
        }
        // Query metadata cache if no static authority configuration has aliases that match enviroment
        val cloudMetadata: Value = this.getAuthorityMetadataByAlias(environment, correlationId)
        if (isTrue(cloudMetadata) && isGreaterThan(indexOf(getValue(cloudMetadata, Value.Str("aliases")), getValue(entity, Value.Str("environment"))), Value.Int(-1L))) {
            return Value.Bool(true)
        }
        return Value.Bool(false)
    }

    /**
     * * helper to match credential type
     * * @param entity
     * * @param credentialType
     */
    public open fun matchCredentialType(entity: Value, credentialType: Value): Value =
        (run {
            val andL = Value.from(getValue(entity, Value.Str("credentialType")))
            if (isTrue(andL)) {
                Value.from(isEqual(toLowerCase(credentialType), toLowerCase(getValue(entity, Value.Str("credentialType")))))
            } else {
                andL
            }
        })

    /**
     * * helper to match client ids
     * * @param entity
     * * @param clientId
     */
    public open fun matchClientId(entity: Value, clientId: Value): Value = Value.from(!!isTrue((isTrue(getValue(entity, Value.Str("clientId"))) && isEqual(clientId, getValue(entity, Value.Str("clientId"))))))

    /**
     * * helper to match family ids
     * * @param entity
     * * @param familyId
     */
    public open fun matchFamilyId(entity: Value, familyId: Value): Value = Value.from(!!isTrue((isTrue(getValue(entity, Value.Str("familyId"))) && isEqual(familyId, getValue(entity, Value.Str("familyId"))))))

    /**
     * * helper to match realm
     * * @param entity
     * * @param realm
     */
    public open fun matchRealm(entity: Value, realm: Value): Value = Value.from(!!isTrue((isEqual(toLowerCase(getValue(entity, Value.Str("realm"))), toLowerCase(realm)))))

    /**
     * * helper to match loginHint which can be either:
     * * 1. loginHint ID token claim
     * * 2. username in cached account object
     * * 3. upn in ID token claims
     * * @param entity
     * * @param loginHint
     * * @returns
     */
    public open fun matchLoginHintFromTokenClaims(tokenClaims: Value, loginHint: Value): Value {
        if (isEqual(getValue(tokenClaims, Value.Str("login_hint")), loginHint)) {
            return Value.Bool(true)
        }
        if (isEqual(getValue(tokenClaims, Value.Str("preferred_username")), loginHint)) {
            return Value.Bool(true)
        }
        if (isEqual(getValue(tokenClaims, Value.Str("upn")), loginHint)) {
            return Value.Bool(true)
        }
        // check login hint against list of emails in token claims
        if (isTrue(getValue(tokenClaims, Value.Str("emails"))) && isTrue((contains(getValue(tokenClaims, Value.Str("emails")), loginHint)))) {
            return Value.Bool(true)
        }
        return Value.Bool(false)
    }

    /**
     * * Helper to match sid
     * * @param entity
     * * @param sid
     * * @returns true if the sid claim is present and matches the filter
     */
    public open fun matchSid(idTokenClaims: Value, sid: Value): Value = Value.from(isEqual(getValue(idTokenClaims, Value.Str("sid")), sid))

    public open fun matchAuthorityType(entity: Value, authorityType: Value): Value = Value.from(!!isTrue((isTrue(getValue(entity, Value.Str("authorityType"))) && isEqual(toLowerCase(authorityType), toLowerCase(getValue(entity, Value.Str("authorityType")))))))

    /**
     * * Returns true if the target scopes are a subset of the current entity's scopes, false otherwise.
     * * @param entity
     * * @param target
     */
    public open fun matchTarget(entity: Value, target: Value, correlationId: Value): Value {
        var isNotAccessTokenCredential: Value = run {
            val andL = Value.from(!isEqual(getValue(entity, Value.Str("credentialType")), getValue(getValue(CONSTANTS_NS, Value.Str("CredentialType")), Value.Str("ACCESS_TOKEN"))))
            if (isTrue(andL)) {
                Value.from(!isEqual(getValue(entity, Value.Str("credentialType")), getValue(getValue(CONSTANTS_NS, Value.Str("CredentialType")), Value.Str("ACCESS_TOKEN_WITH_AUTH_SCHEME"))))
            } else {
                andL
            }
        }
        if (isTrue(isNotAccessTokenCredential) || !isTrue(getValue(entity, Value.Str("target")))) {
            return Value.Bool(false)
        }
        val entityScopeSet: Value = ScopeSet.fromString(getValue(entity, Value.Str("target")), correlationId)
        return invokeMethod((entityScopeSet), "containsScopeSet", listOf(Value.from(target)))
    }

    /**
     * * Returns true if the credential's tokenType or Authentication Scheme matches the one in the request, false otherwise
     * * @param entity
     * * @param tokenType
     */
    public open fun matchTokenType(entity: Value, tokenType: Value): Value = Value.from(!!isTrue((isTrue(getValue(entity, Value.Str("tokenType"))) && isEqual(toLowerCase(getValue(entity, Value.Str("tokenType"))), toLowerCase(tokenType)))))

    public open fun matchAccessTokenWithAuthScheme(entity: Value, filter: Value): Value {
        val normalizedFilterTokenType: Value = toLowerCase(getValue(filter, Value.Str("tokenType")))
        if (!!isTrue(getValue(filter, Value.Str("tokenType"))) && !(this.matchTokenType(entity.clone(), getValue(filter, Value.Str("tokenType"))).asBool() == true)) {
            return Value.Bool(false)
        }
        run {
            val matchVal = (normalizedFilterTokenType)
            when {
                matchVal == (Value.Str("dpop")) -> {}
                matchVal == (getValue(getValue(CONSTANTS_NS, Value.Str("AuthenticationScheme")), Value.Str("SSH"))) -> {
                    return this.matchKeyBoundAccessToken(entity, filter)
                }
                else -> {
                    return Value.Bool(true)
                }
            }
        }
        return Value.Null
    }

    public open fun matchKeyBoundAccessToken(entity: Value, filter: Value): Value {
        if (!isTrue(getValue(filter, Value.Str("keyId")))) {
            return Value.Bool(true)
        }
        return this.matchKeyId(entity, getValue(filter, Value.Str("keyId")))
    }

    /**
     * * Returns true if the credential's keyId matches the one in the request, false otherwise
     * * @param entity
     * * @param keyId
     */
    public open fun matchKeyId(entity: Value, keyId: Value): Value = Value.from(!!isTrue((isTrue(getValue(entity, Value.Str("keyId"))) && isEqual(getValue(entity, Value.Str("keyId")), keyId))))

    /**
     * * returns if a given cache entity is of the type appmetadata
     * * @param key
     */
    public open fun isAppMetadata(key: Value): Value = Value.from(!isEqual(indexOf(key, getValue(CONSTANTS_NS, Value.Str("APP_METADATA"))), Value.Int(-1L)))

    /**
     * * returns if a given cache entity is of the type authoritymetadata
     * * @param key
     */
    public open fun isAuthorityMetadata(key: Value): Value = Value.from(!isEqual(indexOf(key, getValue(CONSTANTS_NS, Value.Str("AUTHORITY_METADATA_CACHE_KEY"))), Value.Int(-1L)))

    /**
     * * returns cache key used for cloud instance metadata
     */
    public open fun generateAuthorityMetadataCacheKey(authority: Value): Value = Value.strFrom(RustAllocString.from((getValue(CONSTANTS_NS, Value.Str("AUTHORITY_METADATA_CACHE_KEY"))).toString() + "-" + (this.clientId) + "-" + authority))

    public companion object {
        public fun newInstance(args: List<Value>): CacheManager {
            val instance = CacheManager(clientId = Value.Null, cryptoImpl = Value.Null, tokenBindingKeyManager = Value.Null, commonLogger = Value.Null, staticAuthorityOptions = Value.Null, performanceClient = Value.Null, selfRef = Value.Null)
            instance.constructor(args)
            return instance
        }

        public fun new(args: List<Value>): Value {
            val instance = CacheManager.newInstance(args)
            val inv =
                { m: Value, a: Value ->
                    when (m.toJsString()) {
                        "getAccount" -> Value.from(instance.getAccount(getValue(a, Value.Int(0L)), getValue(a, Value.Int(1L))))
                        "setAccount" -> {
                            instance.setAccount(getValue(a, Value.Int(0L)), getValue(a, Value.Int(1L)), getValue(a, Value.Int(2L)), getValue(a, Value.Int(3L)))
                            Value.Null
                        }
                        "getIdTokenCredential" -> Value.from(instance.getIdTokenCredential(getValue(a, Value.Int(0L)), getValue(a, Value.Int(1L))))
                        "setIdTokenCredential" -> {
                            instance.setIdTokenCredential(getValue(a, Value.Int(0L)), getValue(a, Value.Int(1L)), getValue(a, Value.Int(2L)))
                            Value.Null
                        }
                        "getAccessTokenCredential" -> Value.from(instance.getAccessTokenCredential(getValue(a, Value.Int(0L)), getValue(a, Value.Int(1L))))
                        "setAccessTokenCredential" -> {
                            instance.setAccessTokenCredential(getValue(a, Value.Int(0L)), getValue(a, Value.Int(1L)), getValue(a, Value.Int(2L)), getValue(a, Value.Int(3L)))
                            Value.Null
                        }
                        "getRefreshTokenCredential" -> Value.from(instance.getRefreshTokenCredential(getValue(a, Value.Int(0L)), getValue(a, Value.Int(1L))))
                        "setRefreshTokenCredential" -> {
                            instance.setRefreshTokenCredential(getValue(a, Value.Int(0L)), getValue(a, Value.Int(1L)), getValue(a, Value.Int(2L)))
                            Value.Null
                        }
                        "getAppMetadata" -> Value.from(instance.getAppMetadata(getValue(a, Value.Int(0L)), getValue(a, Value.Int(1L))))
                        "setAppMetadata" -> {
                            instance.setAppMetadata(getValue(a, Value.Int(0L)), getValue(a, Value.Int(1L)))
                            Value.Null
                        }
                        "getServerTelemetry" -> Value.from(instance.getServerTelemetry(getValue(a, Value.Int(0L)), getValue(a, Value.Int(1L))))
                        "setServerTelemetry" -> {
                            instance.setServerTelemetry(getValue(a, Value.Int(0L)), getValue(a, Value.Int(1L)), getValue(a, Value.Int(2L)))
                            Value.Null
                        }
                        "getAuthorityMetadata" -> Value.from(instance.getAuthorityMetadata(getValue(a, Value.Int(0L)), getValue(a, Value.Int(1L))))
                        "getAuthorityMetadataKeys" -> Value.from(instance.getAuthorityMetadataKeys())
                        "setAuthorityMetadata" -> {
                            instance.setAuthorityMetadata(getValue(a, Value.Int(0L)), getValue(a, Value.Int(1L)), getValue(a, Value.Int(2L)))
                            Value.Null
                        }
                        "getThrottlingCache" -> Value.from(instance.getThrottlingCache(getValue(a, Value.Int(0L)), getValue(a, Value.Int(1L))))
                        "setThrottlingCache" -> {
                            instance.setThrottlingCache(getValue(a, Value.Int(0L)), getValue(a, Value.Int(1L)), getValue(a, Value.Int(2L)))
                            Value.Null
                        }
                        "removeItem" -> {
                            instance.removeItem(getValue(a, Value.Int(0L)), getValue(a, Value.Int(1L)))
                            Value.Null
                        }
                        "getKeys" -> Value.from(instance.getKeys())
                        "getAccountKeys" -> Value.from(instance.getAccountKeys())
                        "getTokenKeys" -> Value.from(instance.getTokenKeys())
                        "generateCredentialKey" -> Value.from(instance.generateCredentialKey(getValue(a, Value.Int(0L)), getValue(a, Value.Int(1L))))
                        "generateAccountKey" -> Value.from(instance.generateAccountKey(getValue(a, Value.Int(0L))))
                        "getAllAccounts" -> Value.from(instance.getAllAccounts(getValue(a, Value.Int(0L)), getValue(a, Value.Int(1L))))
                        "getAccountInfoFilteredBy" -> Value.from(instance.getAccountInfoFilteredBy(getValue(a, Value.Int(0L)), getValue(a, Value.Int(1L))))
                        "getBaseAccountInfo" -> Value.from(instance.getBaseAccountInfo(getValue(a, Value.Int(0L)), getValue(a, Value.Int(1L))))
                        "buildTenantProfiles" -> Value.from(instance.buildTenantProfiles(getValue(a, Value.Int(0L)), getValue(a, Value.Int(1L)), getValue(a, Value.Int(2L))))
                        "getTenantedAccountInfoByFilter" -> Value.from(instance.getTenantedAccountInfoByFilter(getValue(a, Value.Int(0L)), getValue(a, Value.Int(1L)), getValue(a, Value.Int(2L)), getValue(a, Value.Int(3L)), getValue(a, Value.Int(4L))))
                        "getTenantProfilesFromAccountEntity" -> Value.from(instance.getTenantProfilesFromAccountEntity(getValue(a, Value.Int(0L)), getValue(a, Value.Int(1L)), getValue(a, Value.Int(2L)), getValue(a, Value.Int(3L))))
                        "tenantProfileMatchesFilter" -> Value.from(instance.tenantProfileMatchesFilter(getValue(a, Value.Int(0L)), getValue(a, Value.Int(1L))))
                        "idTokenClaimsMatchTenantProfileFilter" -> Value.from(instance.idTokenClaimsMatchTenantProfileFilter(getValue(a, Value.Int(0L)), getValue(a, Value.Int(1L))))
                        "saveCacheRecord" -> {
                            instance.saveCacheRecord(getValue(a, Value.Int(0L)), getValue(a, Value.Int(1L)), getValue(a, Value.Int(2L)), getValue(a, Value.Int(3L)), getValue(a, Value.Int(4L)))
                            Value.Null
                        }
                        "saveAccessToken" -> {
                            instance.saveAccessToken(getValue(a, Value.Int(0L)), getValue(a, Value.Int(1L)), getValue(a, Value.Int(2L)))
                            Value.Null
                        }
                        "getAccountsFilteredBy" -> Value.from(instance.getAccountsFilteredBy(getValue(a, Value.Int(0L)), getValue(a, Value.Int(1L))))
                        "credentialMatchesFilter" -> Value.from(instance.credentialMatchesFilter(getValue(a, Value.Int(0L)), getValue(a, Value.Int(1L)), getValue(a, Value.Int(2L))))
                        "getAppMetadataFilteredBy" -> Value.from(instance.getAppMetadataFilteredBy(getValue(a, Value.Int(0L)), getValue(a, Value.Int(1L))))
                        "getAuthorityMetadataByAlias" -> Value.from(instance.getAuthorityMetadataByAlias(getValue(a, Value.Int(0L)), getValue(a, Value.Int(1L))))
                        "removeAllAccounts" -> {
                            instance.removeAllAccounts(getValue(a, Value.Int(0L)))
                            Value.Null
                        }
                        "removeAccount" -> {
                            instance.removeAccount(getValue(a, Value.Int(0L)), getValue(a, Value.Int(1L)))
                            Value.Null
                        }
                        "removeAccountContext" -> {
                            instance.removeAccountContext(getValue(a, Value.Int(0L)), getValue(a, Value.Int(1L)))
                            Value.Null
                        }
                        "removeAccessToken" -> {
                            instance.removeAccessToken(getValue(a, Value.Int(0L)), getValue(a, Value.Int(1L)))
                            Value.Null
                        }
                        "removeAccessTokenAndTokenBindingKey" -> {
                            instance.removeAccessTokenAndTokenBindingKey(getValue(a, Value.Int(0L)), getValue(a, Value.Int(1L)), getValue(a, Value.Int(2L)))
                            Value.Null
                        }
                        "removeAccessTokenCredential" -> Value.from(instance.removeAccessTokenCredential(getValue(a, Value.Int(0L)), getValue(a, Value.Int(1L))))
                        "removeTokenBindingKeyForCredential" -> {
                            instance.removeTokenBindingKeyForCredential(getValue(a, Value.Int(0L)), getValue(a, Value.Int(1L)), getValue(a, Value.Int(2L)))
                            Value.Null
                        }
                        "isTokenBindingKeyReferenced" -> Value.from(instance.isTokenBindingKeyReferenced(getValue(a, Value.Int(0L)), getValue(a, Value.Int(1L))))
                        "removeAppMetadata" -> Value.from(instance.removeAppMetadata(getValue(a, Value.Int(0L))))
                        "getIdToken" -> Value.from(instance.getIdToken(getValue(a, Value.Int(0L)), getValue(a, Value.Int(1L)), getValue(a, Value.Int(2L)), getValue(a, Value.Int(3L))))
                        "getIdTokensByFilter" -> Value.from(instance.getIdTokensByFilter(getValue(a, Value.Int(0L)), getValue(a, Value.Int(1L)), getValue(a, Value.Int(2L))))
                        "idTokenKeyMatchesFilter" -> Value.from(instance.idTokenKeyMatchesFilter(getValue(a, Value.Int(0L)), getValue(a, Value.Int(1L))))
                        "removeIdToken" -> {
                            instance.removeIdToken(getValue(a, Value.Int(0L)), getValue(a, Value.Int(1L)))
                            Value.Null
                        }
                        "removeRefreshToken" -> {
                            instance.removeRefreshToken(getValue(a, Value.Int(0L)), getValue(a, Value.Int(1L)))
                            Value.Null
                        }
                        "getAccessToken" -> Value.from(instance.getAccessToken(getValue(a, Value.Int(0L)), getValue(a, Value.Int(1L)), getValue(a, Value.Int(2L)), getValue(a, Value.Int(3L))))
                        "accessTokenKeyMatchesFilter" -> Value.from(instance.accessTokenKeyMatchesFilter(getValue(a, Value.Int(0L)), getValue(a, Value.Int(1L)), getValue(a, Value.Int(2L))))
                        "getAccessTokensByFilter" -> Value.from(instance.getAccessTokensByFilter(getValue(a, Value.Int(0L)), getValue(a, Value.Int(1L))))
                        "getRefreshToken" -> Value.from(instance.getRefreshToken(getValue(a, Value.Int(0L)), getValue(a, Value.Int(1L)), getValue(a, Value.Int(2L)), getValue(a, Value.Int(3L))))
                        "refreshTokenKeyMatchesFilter" -> Value.from(instance.refreshTokenKeyMatchesFilter(getValue(a, Value.Int(0L)), getValue(a, Value.Int(1L))))
                        "readAppMetadataFromCache" -> Value.from(instance.readAppMetadataFromCache(getValue(a, Value.Int(0L)), getValue(a, Value.Int(1L))))
                        "isAppMetadataFOCI" -> Value.from(instance.isAppMetadataFOCI(getValue(a, Value.Int(0L)), getValue(a, Value.Int(1L))))
                        "matchHomeAccountId" -> Value.from(instance.matchHomeAccountId(getValue(a, Value.Int(0L)), getValue(a, Value.Int(1L))))
                        "matchLocalAccountIdFromTokenClaims" -> Value.from(instance.matchLocalAccountIdFromTokenClaims(getValue(a, Value.Int(0L)), getValue(a, Value.Int(1L))))
                        "matchLocalAccountIdFromTenantProfile" -> Value.from(instance.matchLocalAccountIdFromTenantProfile(getValue(a, Value.Int(0L)), getValue(a, Value.Int(1L))))
                        "matchName" -> Value.from(instance.matchName(getValue(a, Value.Int(0L)), getValue(a, Value.Int(1L))))
                        "matchUsername" -> Value.from(instance.matchUsername(getValue(a, Value.Int(0L)), getValue(a, Value.Int(1L))))
                        "matchLoginHintWithTenantProfile" -> Value.from(instance.matchLoginHintWithTenantProfile(getValue(a, Value.Int(0L)), getValue(a, Value.Int(1L))))
                        "matchUserAssertionHash" -> Value.from(instance.matchUserAssertionHash(getValue(a, Value.Int(0L)), getValue(a, Value.Int(1L))))
                        "matchEnvironment" -> Value.from(instance.matchEnvironment(getValue(a, Value.Int(0L)), getValue(a, Value.Int(1L)), getValue(a, Value.Int(2L))))
                        "matchCredentialType" -> Value.from(instance.matchCredentialType(getValue(a, Value.Int(0L)), getValue(a, Value.Int(1L))))
                        "matchClientId" -> Value.from(instance.matchClientId(getValue(a, Value.Int(0L)), getValue(a, Value.Int(1L))))
                        "matchFamilyId" -> Value.from(instance.matchFamilyId(getValue(a, Value.Int(0L)), getValue(a, Value.Int(1L))))
                        "matchRealm" -> Value.from(instance.matchRealm(getValue(a, Value.Int(0L)), getValue(a, Value.Int(1L))))
                        "matchLoginHintFromTokenClaims" -> Value.from(instance.matchLoginHintFromTokenClaims(getValue(a, Value.Int(0L)), getValue(a, Value.Int(1L))))
                        "matchSid" -> Value.from(instance.matchSid(getValue(a, Value.Int(0L)), getValue(a, Value.Int(1L))))
                        "matchAuthorityType" -> Value.from(instance.matchAuthorityType(getValue(a, Value.Int(0L)), getValue(a, Value.Int(1L))))
                        "matchTarget" -> Value.from(instance.matchTarget(getValue(a, Value.Int(0L)), getValue(a, Value.Int(1L)), getValue(a, Value.Int(2L))))
                        "matchTokenType" -> Value.from(instance.matchTokenType(getValue(a, Value.Int(0L)), getValue(a, Value.Int(1L))))
                        "matchAccessTokenWithAuthScheme" -> Value.from(instance.matchAccessTokenWithAuthScheme(getValue(a, Value.Int(0L)), getValue(a, Value.Int(1L))))
                        "matchKeyBoundAccessToken" -> Value.from(instance.matchKeyBoundAccessToken(getValue(a, Value.Int(0L)), getValue(a, Value.Int(1L))))
                        "matchKeyId" -> Value.from(instance.matchKeyId(getValue(a, Value.Int(0L)), getValue(a, Value.Int(1L))))
                        "isAppMetadata" -> Value.from(instance.isAppMetadata(getValue(a, Value.Int(0L))))
                        "isAuthorityMetadata" -> Value.from(instance.isAuthorityMetadata(getValue(a, Value.Int(0L))))
                        "generateAuthorityMetadataCacheKey" -> Value.from(instance.generateAuthorityMetadataCacheKey(getValue(a, Value.Int(0L))))
                        else -> Value.Null
                    }
                }
            val get =
                { k: Value ->
                    when (k.toJsString()) {
                        "clientId" -> instance.clientId.clone()
                        "cryptoImpl" -> instance.cryptoImpl.clone()
                        "tokenBindingKeyManager" -> instance.tokenBindingKeyManager.clone()
                        "commonLogger" -> instance.commonLogger.clone()
                        "staticAuthorityOptions" -> instance.staticAuthorityOptions.clone()
                        "performanceClient" -> instance.performanceClient.clone()
                        else -> Value.Null
                    }
                }
            val set =
                { k: Value, v: Value ->
                    when (k.toJsString()) {
                        "clientId" -> {
                            instance.clientId = v
                        }
                        "cryptoImpl" -> {
                            instance.cryptoImpl = v
                        }
                        "tokenBindingKeyManager" -> {
                            instance.tokenBindingKeyManager = v
                        }
                        "commonLogger" -> {
                            instance.commonLogger = v
                        }
                        "staticAuthorityOptions" -> {
                            instance.staticAuthorityOptions = v
                        }
                        "performanceClient" -> {
                            instance.performanceClient = v
                        }
                        "__self" -> {
                            instance.selfRef = v
                        }
                        else -> {}
                    }
                }
            return makeTsObject(instance, inv, get, set)
        }

        /**
         * * Helper to convert serialized data to object
         * * @param obj
         * * @param json
         */
        public fun toObject(obj: Value, json: Value): Value {
            for (propertyName in iterKeys((json))) {
                addElementToObject(obj, propertyName, getValue(json, propertyName))
            }
            return obj
        }
    }
}

public open class DefaultStorageClass(
    public var superRef: Value,
) {
    public open fun clone(): DefaultStorageClass = DefaultStorageClass(superRef)

    override fun toString(): String = "DefaultStorageClass(superRef=$superRef)"

    public open fun setAccount() {
        jsThrow(createClientAuthError(getValue(CLIENT_AUTH_ERROR_CODES_NS, Value.Str("methodNotImplemented")), Value.Str(""), Value.Null))
    }

    public open fun getAccount(): Value {
        jsThrow(createClientAuthError(getValue(CLIENT_AUTH_ERROR_CODES_NS, Value.Str("methodNotImplemented")), Value.Str(""), Value.Null))
    }

    public open fun setIdTokenCredential() {
        jsThrow(createClientAuthError(getValue(CLIENT_AUTH_ERROR_CODES_NS, Value.Str("methodNotImplemented")), Value.Str(""), Value.Null))
    }

    public open fun getIdTokenCredential(): Value {
        jsThrow(createClientAuthError(getValue(CLIENT_AUTH_ERROR_CODES_NS, Value.Str("methodNotImplemented")), Value.Str(""), Value.Null))
    }

    public open fun setAccessTokenCredential() {
        jsThrow(createClientAuthError(getValue(CLIENT_AUTH_ERROR_CODES_NS, Value.Str("methodNotImplemented")), Value.Str(""), Value.Null))
    }

    public open fun getAccessTokenCredential(): Value {
        jsThrow(createClientAuthError(getValue(CLIENT_AUTH_ERROR_CODES_NS, Value.Str("methodNotImplemented")), Value.Str(""), Value.Null))
    }

    public open fun setRefreshTokenCredential() {
        jsThrow(createClientAuthError(getValue(CLIENT_AUTH_ERROR_CODES_NS, Value.Str("methodNotImplemented")), Value.Str(""), Value.Null))
    }

    public open fun getRefreshTokenCredential(): Value {
        jsThrow(createClientAuthError(getValue(CLIENT_AUTH_ERROR_CODES_NS, Value.Str("methodNotImplemented")), Value.Str(""), Value.Null))
    }

    public open fun setAppMetadata() {
        jsThrow(createClientAuthError(getValue(CLIENT_AUTH_ERROR_CODES_NS, Value.Str("methodNotImplemented")), Value.Str(""), Value.Null))
    }

    public open fun getAppMetadata(): Value {
        jsThrow(createClientAuthError(getValue(CLIENT_AUTH_ERROR_CODES_NS, Value.Str("methodNotImplemented")), Value.Str(""), Value.Null))
    }

    public open fun setServerTelemetry() {
        jsThrow(createClientAuthError(getValue(CLIENT_AUTH_ERROR_CODES_NS, Value.Str("methodNotImplemented")), Value.Str(""), Value.Null))
    }

    public open fun getServerTelemetry(): Value {
        jsThrow(createClientAuthError(getValue(CLIENT_AUTH_ERROR_CODES_NS, Value.Str("methodNotImplemented")), Value.Str(""), Value.Null))
    }

    public open fun setAuthorityMetadata() {
        jsThrow(createClientAuthError(getValue(CLIENT_AUTH_ERROR_CODES_NS, Value.Str("methodNotImplemented")), Value.Str(""), Value.Null))
    }

    public open fun getAuthorityMetadata(): Value {
        jsThrow(createClientAuthError(getValue(CLIENT_AUTH_ERROR_CODES_NS, Value.Str("methodNotImplemented")), Value.Str(""), Value.Null))
    }

    public open fun getAuthorityMetadataKeys(): Value {
        jsThrow(createClientAuthError(getValue(CLIENT_AUTH_ERROR_CODES_NS, Value.Str("methodNotImplemented")), Value.Str(""), Value.Null))
    }

    public open fun setThrottlingCache() {
        jsThrow(createClientAuthError(getValue(CLIENT_AUTH_ERROR_CODES_NS, Value.Str("methodNotImplemented")), Value.Str(""), Value.Null))
    }

    public open fun getThrottlingCache(): Value {
        jsThrow(createClientAuthError(getValue(CLIENT_AUTH_ERROR_CODES_NS, Value.Str("methodNotImplemented")), Value.Str(""), Value.Null))
    }

    public open fun removeItem(): Value {
        jsThrow(createClientAuthError(getValue(CLIENT_AUTH_ERROR_CODES_NS, Value.Str("methodNotImplemented")), Value.Str(""), Value.Null))
    }

    public open fun getKeys(): Value {
        jsThrow(createClientAuthError(getValue(CLIENT_AUTH_ERROR_CODES_NS, Value.Str("methodNotImplemented")), Value.Str(""), Value.Null))
    }

    public open fun getAccountKeys(): Value {
        jsThrow(createClientAuthError(getValue(CLIENT_AUTH_ERROR_CODES_NS, Value.Str("methodNotImplemented")), Value.Str(""), Value.Null))
    }

    public open fun getTokenKeys(): Value {
        jsThrow(createClientAuthError(getValue(CLIENT_AUTH_ERROR_CODES_NS, Value.Str("methodNotImplemented")), Value.Str(""), Value.Null))
    }

    // eslint-disable @typescript-eslint/no-unused-vars
    public open fun generateCredentialKey(credential: Value, hash: Value): Value {
        jsThrow(createClientAuthError(getValue(CLIENT_AUTH_ERROR_CODES_NS, Value.Str("methodNotImplemented")), Value.Str(""), Value.Null))
    }

    public open fun generateAccountKey(): Value {
        jsThrow(createClientAuthError(getValue(CLIENT_AUTH_ERROR_CODES_NS, Value.Str("methodNotImplemented")), Value.Str(""), Value.Null))
    }

    public companion object {
        public fun newInstance(args: List<Value>): DefaultStorageClass = DefaultStorageClass(superRef = Value.Null)

        public fun new(args: List<Value>): Value {
            val instance = DefaultStorageClass.newInstance(args)
            val inv =
                { m: Value, a: Value ->
                    when (m.toJsString()) {
                        "setAccount" -> {
                            instance.setAccount()
                            Value.Null
                        }
                        "getAccount" -> Value.from(instance.getAccount())
                        "setIdTokenCredential" -> {
                            instance.setIdTokenCredential()
                            Value.Null
                        }
                        "getIdTokenCredential" -> Value.from(instance.getIdTokenCredential())
                        "setAccessTokenCredential" -> {
                            instance.setAccessTokenCredential()
                            Value.Null
                        }
                        "getAccessTokenCredential" -> Value.from(instance.getAccessTokenCredential())
                        "setRefreshTokenCredential" -> {
                            instance.setRefreshTokenCredential()
                            Value.Null
                        }
                        "getRefreshTokenCredential" -> Value.from(instance.getRefreshTokenCredential())
                        "setAppMetadata" -> {
                            instance.setAppMetadata()
                            Value.Null
                        }
                        "getAppMetadata" -> Value.from(instance.getAppMetadata())
                        "setServerTelemetry" -> {
                            instance.setServerTelemetry()
                            Value.Null
                        }
                        "getServerTelemetry" -> Value.from(instance.getServerTelemetry())
                        "setAuthorityMetadata" -> {
                            instance.setAuthorityMetadata()
                            Value.Null
                        }
                        "getAuthorityMetadata" -> Value.from(instance.getAuthorityMetadata())
                        "getAuthorityMetadataKeys" -> Value.from(instance.getAuthorityMetadataKeys())
                        "setThrottlingCache" -> {
                            instance.setThrottlingCache()
                            Value.Null
                        }
                        "getThrottlingCache" -> Value.from(instance.getThrottlingCache())
                        "removeItem" -> Value.from(instance.removeItem())
                        "getKeys" -> Value.from(instance.getKeys())
                        "getAccountKeys" -> Value.from(instance.getAccountKeys())
                        "getTokenKeys" -> Value.from(instance.getTokenKeys())
                        "generateCredentialKey" -> Value.from(instance.generateCredentialKey(getValue(a, Value.Int(0L)), getValue(a, Value.Int(1L))))
                        "generateAccountKey" -> Value.from(instance.generateAccountKey())
                        else -> invokeMethodArr(instance.superRef, m, a)
                    }
                }
            val get =
                { k: Value ->
                    when (k.toJsString()) {
                        else -> getValue(instance.superRef, k)
                    }
                }
            val set =
                { k: Value, v: Value ->
                    when (k.toJsString()) {
                        else -> {
                            setValue(instance.superRef, k, v)
                        }
                    }
                }
            val obj = makeTsObject(instance.clone(), inv, get, set)
            setValue(instance.superRef, Value.Str("__self"), obj.clone())
            return obj
        }
    }
}
