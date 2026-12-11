// port-lint: source cache/utils/CacheHelpers.rs
package io.github.kotlinmania.msal.common.cache.utils.cachehelpers

import io.github.kotlinmania.msal.common.account.authtoken.extractTokenClaims
import io.github.kotlinmania.msal.common.error.clientautherror.createClientAuthError
import io.github.kotlinmania.msal.common.error.clientautherrorcodes.CLIENT_AUTH_ERROR_CODES_NS
import io.github.kotlinmania.msal.common.utils.constants.CONSTANTS_NS
import io.github.kotlinmania.msal.common.utils.timeutils.nowSeconds
import io.github.kotlinmania.rustlang.alloc.string.RustAllocString
import io.github.kotlinmania.rustlang.core.clone.clone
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

/**
 * * Create IdTokenEntity
 * * @param homeAccountId
 * * @param authenticationResult
 * * @param clientId
 * * @param authority
 */
public fun createIdTokenEntity(homeAccountId: Value, environment: Value, idToken: Value, clientId: Value, tenantId: Value): Value {
    var idTokenEntity: Value = run {
        val m90 = Value.mapNew()
        setValue(m90, Value.Str("credentialType"), Value.from(getValue(getValue(CONSTANTS_NS, Value.Str("CredentialType")), Value.Str("ID_TOKEN"))))
        setValue(m90, Value.Str("homeAccountId"), Value.from(homeAccountId.clone()))
        setValue(m90, Value.Str("environment"), Value.from(environment.clone()))
        setValue(m90, Value.Str("clientId"), Value.from(clientId.clone()))
        setValue(m90, Value.Str("secret"), Value.from(idToken.clone()))
        setValue(m90, Value.Str("realm"), Value.from(tenantId.clone()))
        setValue(m90, Value.Str("lastUpdatedAt"), Value.from(Value.strFrom(RustAllocString.from("${Value.Int(dateNowMs())}"))))
        m90
    }
    return Value.Map(idTokenEntity)
}

/**
 * * Create AccessTokenEntity
 * * @param homeAccountId
 * * @param environment
 * * @param accessToken
 * * @param clientId
 * * @param tenantId
 * * @param scopes
 * * @param expiresOn
 * * @param extExpiresOn
 */
public fun createAccessTokenEntity(homeAccountId: Value, environment: Value, accessToken: Value, clientId: Value, tenantId: Value, scopes: Value, expiresOn: Value, extExpiresOn: Value, base64Decode: Value, correlationId: Value, refreshOn: Value, tokenType: Value, userAssertionHash: Value, keyId: Value, additionalCacheKeyComponents: Value): Value {
    var atEntity: Value = run {
        val m91 = Value.mapNew()
        setValue(m91, Value.Str("homeAccountId"), Value.from(homeAccountId.clone()))
        setValue(m91, Value.Str("credentialType"), Value.from(getValue(getValue(CONSTANTS_NS, Value.Str("CredentialType")), Value.Str("ACCESS_TOKEN"))))
        setValue(m91, Value.Str("secret"), Value.from(accessToken.clone()))
        setValue(m91, Value.Str("cachedAt"), Value.from(Value.strFrom(RustAllocString.from("${nowSeconds()}"))))
        setValue(m91, Value.Str("expiresOn"), Value.from(Value.strFrom(RustAllocString.from("$expiresOn"))))
        setValue(m91, Value.Str("extendedExpiresOn"), Value.from(Value.strFrom(RustAllocString.from("$extExpiresOn"))))
        setValue(m91, Value.Str("environment"), Value.from(environment.clone()))
        setValue(m91, Value.Str("clientId"), Value.from(clientId.clone()))
        setValue(m91, Value.Str("realm"), Value.from(tenantId.clone()))
        setValue(m91, Value.Str("target"), Value.from(scopes.clone()))
        setValue(m91, Value.Str("tokenType"), Value.from(run {
            val orL = Value.from(tokenType)
            if (isTrue(orL)) {
                orL
            } else {
                Value.from(getValue(getValue(CONSTANTS_NS, Value.Str("AuthenticationScheme")), Value.Str("BEARER")))
            }
        }))
        setValue(m91, Value.Str("lastUpdatedAt"), Value.from(Value.strFrom(RustAllocString.from("${Value.Int(dateNowMs())}"))))
        m91
    }
    if (isTrue(userAssertionHash)) {
        setValue(atEntity, Value.Str("userAssertionHash"), userAssertionHash)
    }
    if (isTrue(refreshOn)) {
        setValue(atEntity, Value.Str("refreshOn"), Value.strFrom(RustAllocString.from("$refreshOn")))
    }
    val normalizedTokenType: Value = toLowerCase(getValue(atEntity, Value.Str("tokenType")))
    //
    // Create Access Token With Auth Scheme instead of regular access token
    // Cast to lower to handle "bearer" from ADFS
    //
    if (!isEqual(toLowerCase(getValue(atEntity, Value.Str("tokenType"))), toLowerCase(getValue(getValue(CONSTANTS_NS, Value.Str("AuthenticationScheme")), Value.Str("BEARER"))))) {
        setValue(atEntity, Value.Str("credentialType"), getValue(getValue(CONSTANTS_NS, Value.Str("CredentialType")), Value.Str("ACCESS_TOKEN_WITH_AUTH_SCHEME")))
        run {
            val matchVal = (normalizedTokenType)
            when {
                matchVal == (getValue(getValue(CONSTANTS_NS, Value.Str("AuthenticationScheme")), Value.Str("POP"))) -> {
                    // Make sure keyId is present and add it to credential
                    val tokenClaims: Value = extractTokenClaims(accessToken, base64Decode, correlationId)
                    if (!isTrue(getValue(getValue(tokenClaims, Value.Str("cnf")), Value.Str("kid")))) {
                        jsThrow(createClientAuthError(getValue(CLIENT_AUTH_ERROR_CODES_NS, Value.Str("tokenClaimsCnfRequiredForSignedJwt")), correlationId, Value.Null))
                    }
                    setValue(atEntity, Value.Str("keyId"), getValue(getValue(tokenClaims, Value.Str("cnf")), Value.Str("kid")))
                }
                matchVal == (Value.Str("dpop")) -> {
                    if (!isTrue(keyId)) {
                        jsThrow(createClientAuthError(getValue(CLIENT_AUTH_ERROR_CODES_NS, Value.Str("keyIdMissing")), correlationId, Value.Null))
                    }
                    setValue(atEntity, Value.Str("keyId"), keyId)
                }
                matchVal == (getValue(getValue(CONSTANTS_NS, Value.Str("AuthenticationScheme")), Value.Str("SSH"))) -> {
                    setValue(atEntity, Value.Str("keyId"), keyId)
                }
                else -> {}
            }
        }
    }
    // Additional cache key components for cache isolation (e.g., FMI path)
    if (isTrue(additionalCacheKeyComponents) && isGreaterThan(Value.Int(objectKeys(additionalCacheKeyComponents).len().toLong()), Value.Int(0L))) {
        setValue(atEntity, Value.Str("additionalCacheKeyComponents"), additionalCacheKeyComponents)
    }
    return atEntity
}

/**
 * * Create RefreshTokenEntity
 * * @param homeAccountId
 * * @param authenticationResult
 * * @param clientId
 * * @param authority
 */
public fun createRefreshTokenEntity(homeAccountId: Value, environment: Value, refreshToken: Value, clientId: Value, familyId: Value, userAssertionHash: Value, expiresOn: Value): Value {
    var rtEntity: Value = run {
        val m92 = Value.mapNew()
        setValue(m92, Value.Str("credentialType"), Value.from(getValue(getValue(CONSTANTS_NS, Value.Str("CredentialType")), Value.Str("REFRESH_TOKEN"))))
        setValue(m92, Value.Str("homeAccountId"), Value.from(homeAccountId.clone()))
        setValue(m92, Value.Str("environment"), Value.from(environment.clone()))
        setValue(m92, Value.Str("clientId"), Value.from(clientId.clone()))
        setValue(m92, Value.Str("secret"), Value.from(refreshToken.clone()))
        setValue(m92, Value.Str("lastUpdatedAt"), Value.from(Value.strFrom(RustAllocString.from("${Value.Int(dateNowMs())}"))))
        m92
    }
    if (isTrue(userAssertionHash)) {
        setValue(rtEntity, Value.Str("userAssertionHash"), userAssertionHash)
    }
    if (isTrue(familyId)) {
        setValue(rtEntity, Value.Str("familyId"), familyId)
    }
    if (isTrue(expiresOn)) {
        setValue(rtEntity, Value.Str("expiresOn"), Value.strFrom(RustAllocString.from("$expiresOn")))
    }
    return rtEntity
}

public fun isCredentialEntity(entity: Value): Value =
    Value.from((run {
        val andL = Value.from(isTrue(entity.hasOwnProperty(Value.Str("homeAccountId"))) && isTrue(entity.hasOwnProperty(Value.Str("environment"))) && isTrue(entity.hasOwnProperty(Value.Str("credentialType"))) && isTrue(entity.hasOwnProperty(Value.Str("clientId"))))
        if (isTrue(andL)) {
            Value.from(entity.hasOwnProperty(Value.Str("secret")))
        } else {
            andL
        }
    }))

/**
 * * Validates an entity: checks for all expected params
 * * @param entity
 */
public fun isAccessTokenEntity(entity: Value): Value {
    if (!isTrue(entity)) {
        return Value.Bool(false)
    }
    return Value.from((run {
        val andL = Value.from(isTrue(isCredentialEntity(entity)) && isTrue(entity.hasOwnProperty(Value.Str("realm"))) && isTrue(entity.hasOwnProperty(Value.Str("target"))))
        if (isTrue(andL)) {
            Value.from((isEqual(entity
                .asMap()
                .andThen({ m -> m.get("credentialType") })
                .cloned()
                .unwrapOr(Value.Null), getValue(getValue(CONSTANTS_NS, Value.Str("CredentialType")), Value.Str("ACCESS_TOKEN"))) ||
            isEqual(entity
                .asMap()
                .andThen({ m -> m.get("credentialType") })
                .cloned()
                .unwrapOr(Value.Null), getValue(getValue(CONSTANTS_NS, Value.Str("CredentialType")), Value.Str("ACCESS_TOKEN_WITH_AUTH_SCHEME")))))
        } else {
            andL
        }
    }))
}

/**
 * * Validates an entity: checks for all expected params
 * * @param entity
 */
public fun isIdTokenEntity(entity: Value): Value {
    if (!isTrue(entity)) {
        return Value.Bool(false)
    }
    return Value.from((run {
        val andL = Value.from(isTrue(isCredentialEntity(entity)) && isTrue(entity.hasOwnProperty(Value.Str("realm"))))
        if (isTrue(andL)) {
            Value.from(isEqual(entity
                .asMap()
                .andThen({ m -> m.get("credentialType") })
                .cloned()
                .unwrapOr(Value.Null), getValue(getValue(CONSTANTS_NS, Value.Str("CredentialType")), Value.Str("ID_TOKEN"))))
        } else {
            andL
        }
    }))
}

/**
 * * Validates an entity: checks for all expected params
 * * @param entity
 */
public fun isRefreshTokenEntity(entity: Value): Value {
    if (!isTrue(entity)) {
        return Value.Bool(false)
    }
    return (run {
        val andL = Value.from(isCredentialEntity(entity))
        if (isTrue(andL)) {
            Value.from(isEqual(entity
                .asMap()
                .andThen({ m -> m.get("credentialType") })
                .cloned()
                .unwrapOr(Value.Null), getValue(getValue(CONSTANTS_NS, Value.Str("CredentialType")), Value.Str("REFRESH_TOKEN"))))
        } else {
            andL
        }
    })
}

/**
 * * validates if a given cache entry is "Telemetry", parses <key,value>
 * * @param key
 * * @param entity
 */
public fun isServerTelemetryEntity(key: Value, entity: Value): Value {
    val validateKey: Value = Value.from(isEqual(indexOf(key, getValue(CONSTANTS_NS, Value.Str("SERVER_TELEM_CACHE_KEY"))), Value.Int(0L)))
    var validateEntity: Value = Value.Bool(true)
    if (isTrue(entity)) {
        validateEntity = run {
            val andL = Value.from(isTrue(entity.hasOwnProperty(Value.Str("failedRequests"))) && isTrue(entity.hasOwnProperty(Value.Str("errors"))))
            if (isTrue(andL)) {
                Value.from(entity.hasOwnProperty(Value.Str("cacheHits")))
            } else {
                andL
            }
        }
    }
    return run {
        val andL1 = Value.from(validateKey)
        if (isTrue(andL1)) {
            Value.from(validateEntity)
        } else {
            andL1
        }
    }
}

/**
 * * validates if a given cache entry is "Throttling", parses <key,value>
 * * @param key
 * * @param entity
 */
public fun isThrottlingEntity(key: Value, entity: Value): Value {
    var validateKey: Value = Value.Bool(false)
    if (isTrue(key)) {
        validateKey = Value.from(isEqual(indexOf(key, getValue(CONSTANTS_NS, Value.Str("THROTTLING_PREFIX"))), Value.Int(0L)))
    }
    var validateEntity: Value = Value.Bool(true)
    if (isTrue(entity)) {
        validateEntity = entity.hasOwnProperty(Value.Str("throttleTime"))
    }
    return run {
        val andL = Value.from(validateKey)
        if (isTrue(andL)) {
            Value.from(validateEntity)
        } else {
            andL
        }
    }
}

/**
 * * Generate AppMetadata Cache Key as per the schema: appmetadata-<environment>-<clientId>
 */
public fun generateAppMetadataKey(param0: Value): Value {
    val environment: Value = getValue(param0, Value.Str("environment"))
    val clientId: Value = getValue(param0, Value.Str("clientId"))
    val appMetaDataKeyArray: Value = Value.arrayFrom(listOf(Value.from(getValue(CONSTANTS_NS, Value.Str("APP_METADATA"))), Value.from(environment), Value.from(clientId)))
    return toLowerCase(join(appMetaDataKeyArray, getValue(CONSTANTS_NS, Value.Str("CACHE_KEY_SEPARATOR"))))
}

//
// Validates an entity: checks for all expected params
// @param entity
//
public fun isAppMetadataEntity(key: Value, entity: Value): Value {
    if (!isTrue(entity)) {
        return Value.Bool(false)
    }
    return Value.from((run {
        val andL = Value.from(isEqual(indexOf(key, getValue(CONSTANTS_NS, Value.Str("APP_METADATA"))), Value.Int(0L)) && isTrue(entity.hasOwnProperty(Value.Str("clientId"))))
        if (isTrue(andL)) {
            Value.from(entity.hasOwnProperty(Value.Str("environment")))
        } else {
            andL
        }
    }))
}

/**
 * * Validates an entity: checks for all expected params
 * * @param entity
 */
public fun isAuthorityMetadataEntity(key: Value, entity: Value): Value {
    if (!isTrue(entity)) {
        return Value.Bool(false)
    }
    return Value.from((run {
        val andL = Value.from(isEqual(indexOf(key, getValue(CONSTANTS_NS, Value.Str("AUTHORITY_METADATA_CACHE_KEY"))), Value.Int(0L)) && isTrue(entity.hasOwnProperty(Value.Str("aliases"))) && isTrue(entity.hasOwnProperty(Value.Str("preferred_cache"))) && isTrue(entity.hasOwnProperty(Value.Str("preferred_network"))) && isTrue(entity.hasOwnProperty(Value.Str("canonical_authority"))) && isTrue(entity.hasOwnProperty(Value.Str("authorization_endpoint"))) && isTrue(entity.hasOwnProperty(Value.Str("token_endpoint"))) && isTrue(entity.hasOwnProperty(Value.Str("issuer"))) && isTrue(entity.hasOwnProperty(Value.Str("aliasesFromNetwork"))) && isTrue(entity.hasOwnProperty(Value.Str("endpointsFromNetwork"))) && isTrue(entity.hasOwnProperty(Value.Str("expiresAt"))))
        if (isTrue(andL)) {
            Value.from(entity.hasOwnProperty(Value.Str("jwks_uri")))
        } else {
            andL
        }
    }))
}

/**
 * * Reset the exiresAt value
 */
public fun generateAuthorityMetadataExpiresAt(): Value = (add(nowSeconds(), getValue(CONSTANTS_NS, Value.Str("AUTHORITY_METADATA_REFRESH_TIME_SECONDS"))))

/**
 * @internal
 */
public fun updateAuthorityEndpointMetadata(authorityMetadata: Value, updatedValues: Value, fromNetwork: Value) {
    setValue(authorityMetadata, Value.Str("authorization_endpoint"), getValue(updatedValues, Value.Str("authorization_endpoint")))
    setValue(authorityMetadata, Value.Str("token_endpoint"), getValue(updatedValues, Value.Str("token_endpoint")))
    setValue(authorityMetadata, Value.Str("end_session_endpoint"), getValue(updatedValues, Value.Str("end_session_endpoint")))
    setValue(authorityMetadata, Value.Str("issuer"), getValue(updatedValues, Value.Str("issuer")))
    setValue(authorityMetadata, Value.Str("endpointsFromNetwork"), fromNetwork)
    setValue(authorityMetadata, Value.Str("jwks_uri"), getValue(updatedValues, Value.Str("jwks_uri")))
}

/**
 * @internal
 */
public fun updateCloudDiscoveryMetadata(authorityMetadata: Value, updatedValues: Value, fromNetwork: Value) {
    setValue(authorityMetadata, Value.Str("aliases"), getValue(updatedValues, Value.Str("aliases")))
    setValue(authorityMetadata, Value.Str("preferred_cache"), getValue(updatedValues, Value.Str("preferred_cache")))
    setValue(authorityMetadata, Value.Str("preferred_network"), getValue(updatedValues, Value.Str("preferred_network")))
    setValue(authorityMetadata, Value.Str("aliasesFromNetwork"), fromNetwork)
}

/**
 * * Returns whether or not the data needs to be refreshed
 * * @internal
 */
public fun isAuthorityMetadataExpired(metadata: Value): Value = Value.from(isLessThanOrEqual(getValue(metadata, Value.Str("expiresAt")), nowSeconds()))

/**
 * * Serialize attribute tokens synchronously (sort and join).
 * * This is a sync-only operation for use at request construction time.
 * * @param attributeTokens - array of tokens
 * * @returns serialized partition string or undefined if no tokens
 */
public fun serializeAttributeTokens(attributeTokens: Value): Value {
    if (!isTrue(attributeTokens) || isEqual(Value.Int(attributeTokens.len().toLong()), Value.Int(0L))) {
        return Value.Null
    }
    return join(Value.arrayFrom(listOf(Value.from(attributeTokens))).sort(), Value.Str(" "))
}

public val CACHE_HELPERS_NS: Value = Value.mapNew()
