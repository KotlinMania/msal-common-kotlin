// port-lint: source cache/utils/AccountEntityUtils.rs
package io.github.kotlinmania.msal.common.cache.utils.accountentityutils

import io.github.kotlinmania.msal.common.account.accountinfo.buildTenantProfile
import io.github.kotlinmania.msal.common.account.clientinfo.buildClientInfo
import io.github.kotlinmania.msal.common.account.tokenclaims.getTenantIdFromIdTokenClaims
import io.github.kotlinmania.msal.common.authority.authoritytype.AUTHORITY_TYPE
import io.github.kotlinmania.msal.common.authority.protocolmode.PROTOCOL_MODE
import io.github.kotlinmania.msal.common.error.clientautherror.createClientAuthError
import io.github.kotlinmania.msal.common.error.clientautherrorcodes.CLIENT_AUTH_ERROR_CODES_NS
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

/**
 * * Generate Account Id key component as per the schema: <homeAccountId>-<environment>
 * * @internal
 */
public fun generateAccountId(accountEntity: Value): Value {
    val accountId: Value = Value.arrayFrom(listOf(Value.from(getValue(accountEntity, Value.Str("homeAccountId"))), Value.from(getValue(accountEntity, Value.Str("environment")))))
    return toLowerCase(join(accountId, getValue(CONSTANTS_NS, Value.Str("CACHE_KEY_SEPARATOR"))))
}

/**
 * * Returns the AccountInfo interface for this account.
 * * @internal
 */
public fun getAccountInfo(accountEntity: Value): Value {
    var tenantProfiles: Value = run {
        val orL = Value.from(getValue(accountEntity, Value.Str("tenantProfiles")))
        if (isTrue(orL)) {
            orL
        } else {
            Value.from(Value.arrayNew())
        }
    }
    // Ensure at least the home tenant profile exists
    if (isEqual(Value.Int(tenantProfiles.len().toLong()), Value.Int(0L)) && isTrue(getValue(accountEntity, Value.Str("realm"))) && isTrue(getValue(accountEntity, Value.Str("localAccountId")))) {
        appendToArray(tenantProfiles, buildTenantProfile(getValue(accountEntity, Value.Str("homeAccountId")), getValue(accountEntity, Value.Str("localAccountId")), getValue(accountEntity, Value.Str("realm")), getValue(accountEntity, Value.Str("nativeAccountId")), Value.Null))
    }
    // Resolve nativeAccountId from the home tenant profile first, fall back to top-level (deprecated) for old cache entries
    val homeTenantProfile: Value = tenantProfiles.find({ tp: Value -> isEqual(getValue(tp, Value.Str("tenantId")), getValue(accountEntity, Value.Str("realm"))) })
    var nativeAccountId: Value = run {
        val orL1 = Value.from(getValue(homeTenantProfile, Value.Str("nativeAccountId")))
        if (isTrue(orL1)) {
            orL1
        } else {
            Value.from(getValue(accountEntity, Value.Str("nativeAccountId")))
        }
    }
    return run {
        val m87 = Value.mapNew()
        setValue(m87, Value.Str("homeAccountId"), Value.from(getValue(accountEntity, Value.Str("homeAccountId"))))
        setValue(m87, Value.Str("environment"), Value.from(getValue(accountEntity, Value.Str("environment"))))
        setValue(m87, Value.Str("tenantId"), Value.from(getValue(accountEntity, Value.Str("realm"))))
        setValue(m87, Value.Str("username"), Value.from(getValue(accountEntity, Value.Str("username"))))
        setValue(m87, Value.Str("localAccountId"), Value.from(getValue(accountEntity, Value.Str("localAccountId"))))
        setValue(m87, Value.Str("loginHint"), Value.from(getValue(accountEntity, Value.Str("loginHint"))))
        setValue(m87, Value.Str("name"), Value.from(getValue(accountEntity, Value.Str("name"))))
        setValue(m87, Value.Str("nativeAccountId"), Value.from(nativeAccountId.clone()))
        setValue(m87, Value.Str("authorityType"), Value.from(getValue(accountEntity, Value.Str("authorityType"))))
        setValue(m87, Value.Str("tenantProfiles"), Value.from(Value.mapNew()))
        setValue(m87, Value.Str("dataBoundary"), Value.from(getValue(accountEntity, Value.Str("dataBoundary"))))
        m87
    }
}

/**
 * * Returns true if the account entity is in single tenant format (outdated), false otherwise
 * * @internal
 */
public fun isSingleTenant(accountEntity: Value): Value = Value.from(!isTrue(getValue(accountEntity, Value.Str("tenantProfiles"))))

/**
 * * Build Account cache from IdToken, clientInfo and authority/policy. Associated with AAD.
 * * @param accountDetails
 * * @internal
 */
public fun createAccountEntity(accountDetails: Value, authority: Value, correlationId: Value, base64Decode: Value): Value {
    var authorityType: Value = Value.Null
    if (isEqual(getValue(authority, Value.Str("authorityType")), getValue(AUTHORITY_TYPE, Value.Str("Adfs")))) {
        authorityType = getValue(CONSTANTS_NS, Value.Str("CACHE_ACCOUNT_TYPE_ADFS"))
    } else if (isEqual(getValue(authority, Value.Str("protocolMode")), getValue(PROTOCOL_MODE, Value.Str("OIDC")))) {
        authorityType = getValue(CONSTANTS_NS, Value.Str("CACHE_ACCOUNT_TYPE_GENERIC"))
    } else {
        authorityType = getValue(CONSTANTS_NS, Value.Str("CACHE_ACCOUNT_TYPE_MSSTS"))
    }
    var clientInfo: Value = Value.Null
    var dataBoundary: Value = Value.Null
    if (isTrue(getValue(accountDetails, Value.Str("clientInfo"))) && isTrue(base64Decode)) {
        clientInfo = buildClientInfo(getValue(accountDetails, Value.Str("clientInfo")), base64Decode)
        if (isTrue(getValue(clientInfo, Value.Str("xms_tdbr")))) {
            dataBoundary = (if (isEqual(getValue(clientInfo, Value.Str("xms_tdbr")), Value.Str("EU"))) {
                Value.Str("EU")
            } else {
                Value.Str("None")
            })
        }
    }
    var env: Value = run {
        val orL = Value.from(getValue(accountDetails, Value.Str("environment")))
        if (isTrue(orL)) {
            orL
        } else {
            Value.from((isTrue(authority) && isTrue(invokeMethod((authority), "getPreferredCache", listOf()))))
        }
    }
    if (!isTrue(env)) {
        jsThrow(createClientAuthError(getValue(CLIENT_AUTH_ERROR_CODES_NS, Value.Str("invalidCacheEnvironment")), correlationId, Value.Null))
    }
    //
    // In B2C scenarios the emails claim is used instead of preferredUsername and it is an array.
    // In most cases it will contain a single email. This field should not be relied upon if a custom
    // policy is configured to return more than 1 email.
    //
    var preferredUsername: Value = run {
        val orL1 = Value.from(getValue(getValue(accountDetails, Value.Str("idTokenClaims")), Value.Str("preferred_username")))
        if (isTrue(orL1)) {
            orL1
        } else {
            Value.from(getValue(getValue(accountDetails, Value.Str("idTokenClaims")), Value.Str("upn")))
        }
    }
    var email: Value =
        (if (isTrue(getValue(getValue(accountDetails, Value.Str("idTokenClaims")), Value.Str("emails")))) {
            ((getValue(getValue(accountDetails, Value.Str("idTokenClaims")), Value.Str("emails"))
                .asArray())?.let({ arr -> arr.get(0) }) ?: Value.Null)
        } else {
            Value.Null
        })
    var username: Value = run {
        val orL2 = Value.from(isTrue(preferredUsername) || isTrue(email))
        if (isTrue(orL2)) {
            orL2
        } else {
            Value.from(Value.Str(""))
        }
    }
    val loginHint: Value = getValue(getValue(accountDetails, Value.Str("idTokenClaims")), Value.Str("login_hint"))
    var realm: Value = run {
        val orL3 = Value.from(isTrue(getValue(clientInfo, Value.Str("utid"))) || isTrue(getTenantIdFromIdTokenClaims(getValue(accountDetails, Value.Str("idTokenClaims")))))
        if (isTrue(orL3)) {
            orL3
        } else {
            Value.from(Value.Str(""))
        }
    }
    // non-AAD scenarios can have empty realm
    // How do you account for MSA CID here?
    var localAccountId: Value = run {
        val orL4 = Value.from(isTrue(getValue(clientInfo, Value.Str("uid"))) || isTrue(getValue(getValue(accountDetails, Value.Str("idTokenClaims")), Value.Str("oid"))) || isTrue(getValue(getValue(accountDetails, Value.Str("idTokenClaims")), Value.Str("sub"))))
        if (isTrue(orL4)) {
            orL4
        } else {
            Value.from(Value.Str(""))
        }
    }
    var tenantProfiles: Value = Value.Null
    if (isTrue(getValue(accountDetails, Value.Str("tenantProfiles")))) {
        tenantProfiles = getValue(accountDetails, Value.Str("tenantProfiles"))
    } else {
        val tenantProfile: Value = buildTenantProfile(getValue(accountDetails, Value.Str("homeAccountId")), localAccountId, realm, getValue(accountDetails, Value.Str("nativeAccountId")), getValue(accountDetails, Value.Str("idTokenClaims")))
        tenantProfiles = Value.arrayFrom(listOf(Value.from(tenantProfile)))
    }
    return run {
        val m88 = Value.mapNew()
        setValue(m88, Value.Str("homeAccountId"), Value.from(getValue(accountDetails, Value.Str("homeAccountId"))))
        setValue(m88, Value.Str("environment"), Value.from(env.clone()))
        setValue(m88, Value.Str("realm"), Value.from(realm.clone()))
        setValue(m88, Value.Str("localAccountId"), Value.from(localAccountId.clone()))
        setValue(m88, Value.Str("username"), Value.from(username.clone()))
        setValue(m88, Value.Str("authorityType"), Value.from(authorityType.clone()))
        setValue(m88, Value.Str("loginHint"), Value.from(loginHint.clone()))
        setValue(m88, Value.Str("clientInfo"), Value.from(getValue(accountDetails, Value.Str("clientInfo"))))
        setValue(m88, Value.Str("name"), Value.from(run {
            val orL5 = Value.from(getValue(getValue(accountDetails, Value.Str("idTokenClaims")), Value.Str("name")))
            if (isTrue(orL5)) {
                orL5
            } else {
                Value.from(Value.Str(""))
            }
        }))
        setValue(m88, Value.Str("lastModificationTime"), Value.from(Value.Null))
        setValue(m88, Value.Str("lastModificationApp"), Value.from(Value.Null))
        setValue(m88, Value.Str("cloudGraphHostName"), Value.from(getValue(accountDetails, Value.Str("cloudGraphHostName"))))
        setValue(m88, Value.Str("msGraphHost"), Value.from(getValue(accountDetails, Value.Str("msGraphHost"))))
        setValue(m88, Value.Str("nativeAccountId"), Value.from(getValue(accountDetails, Value.Str("nativeAccountId"))))
        setValue(m88, Value.Str("tenantProfiles"), Value.from(tenantProfiles.clone()))
        setValue(m88, Value.Str("dataBoundary"), Value.from(dataBoundary.clone()))
        m88
    }
}

/**
 * * Creates an AccountEntity object from AccountInfo
 * * @param accountInfo
 * * @param cloudGraphHostName
 * * @param msGraphHost
 * * @returns
 * * @internal
 */
public fun createAccountEntityFromAccountInfo(accountInfo: Value, cloudGraphHostName: Value, msGraphHost: Value): Value {
    // Serialize tenant profiles map into an array
    var tenantProfiles: Value =
        arrayFromIter(run {
            val orL = Value.from(getValue(accountInfo, Value.Str("tenantProfiles")).values())
            if (isTrue(orL)) {
                orL
            } else {
                Value.from(Value.arrayNew())
            }
        })
    // Ensure at least the home tenant profile exists
    if (isEqual(Value.Int(tenantProfiles.len().toLong()), Value.Int(0L)) && isTrue(getValue(accountInfo, Value.Str("tenantId"))) && isTrue(getValue(accountInfo, Value.Str("localAccountId")))) {
        appendToArray(tenantProfiles, buildTenantProfile(getValue(accountInfo, Value.Str("homeAccountId")), getValue(accountInfo, Value.Str("localAccountId")), getValue(accountInfo, Value.Str("tenantId")), getValue(accountInfo, Value.Str("nativeAccountId")), getValue(accountInfo, Value.Str("idTokenClaims"))))
    } else if (isTrue(getValue(accountInfo, Value.Str("nativeAccountId")))) {
        // Ensure nativeAccountId is set on the matching tenant profile
        val matchingProfile: Value = tenantProfiles.find({ tp: Value -> isEqual(getValue(tp, Value.Str("tenantId")), getValue(accountInfo, Value.Str("tenantId"))) })
        if (isTrue(matchingProfile) && !isTrue(getValue(matchingProfile, Value.Str("nativeAccountId")))) {
            setValue(matchingProfile, Value.Str("nativeAccountId"), getValue(accountInfo, Value.Str("nativeAccountId")))
        }
    }
    return run {
        val m89 = Value.mapNew()
        setValue(m89, Value.Str("authorityType"), Value.from(run {
            val orL1 = Value.from(getValue(accountInfo, Value.Str("authorityType")))
            if (isTrue(orL1)) {
                orL1
            } else {
                Value.from(getValue(CONSTANTS_NS, Value.Str("CACHE_ACCOUNT_TYPE_GENERIC")))
            }
        }))
        setValue(m89, Value.Str("homeAccountId"), Value.from(getValue(accountInfo, Value.Str("homeAccountId"))))
        setValue(m89, Value.Str("localAccountId"), Value.from(getValue(accountInfo, Value.Str("localAccountId"))))
        setValue(m89, Value.Str("nativeAccountId"), Value.from(getValue(accountInfo, Value.Str("nativeAccountId"))))
        setValue(m89, Value.Str("realm"), Value.from(getValue(accountInfo, Value.Str("tenantId"))))
        setValue(m89, Value.Str("environment"), Value.from(getValue(accountInfo, Value.Str("environment"))))
        setValue(m89, Value.Str("username"), Value.from(getValue(accountInfo, Value.Str("username"))))
        setValue(m89, Value.Str("loginHint"), Value.from(getValue(accountInfo, Value.Str("loginHint"))))
        setValue(m89, Value.Str("name"), Value.from(getValue(accountInfo, Value.Str("name"))))
        setValue(m89, Value.Str("cloudGraphHostName"), Value.from(cloudGraphHostName.clone()))
        setValue(m89, Value.Str("msGraphHost"), Value.from(msGraphHost.clone()))
        setValue(m89, Value.Str("tenantProfiles"), Value.from(tenantProfiles.clone()))
        setValue(m89, Value.Str("dataBoundary"), Value.from(getValue(accountInfo, Value.Str("dataBoundary"))))
        m89
    }
}

/**
 * * Generate HomeAccountId from server response
 * * @param serverClientInfo
 * * @param authType
 */
public fun generateHomeAccountId(serverClientInfo: Value, authType: Value, logger: Value, cryptoObj: Value, correlationId: Value, idTokenClaims: Value): Value {
    // ADFS does not have tid and does not set clientInfo
    if (!isEqual(authType, getValue(AUTHORITY_TYPE, Value.Str("Adfs")))) {
        // for cases where there is clientInfo
        if (isTrue(serverClientInfo)) {
            var tryRet10: Value = Value.Null
            var tryDidRet10: Boolean = false
            val tryResult =
                tsTry(closure@{
                    var clientInfo: Value = buildClientInfo(serverClientInfo, getValue(cryptoObj, Value.Str("base64Decode")))
                    if (isTrue(getValue(clientInfo, Value.Str("uid"))) && isTrue(getValue(clientInfo, Value.Str("utid")))) {
                        tryRet10 = Value.from(Value.strFrom(RustAllocString.from((getValue(clientInfo, Value.Str("uid"))).toString() + "." + (getValue(clientInfo, Value.Str("utid"))))))
                        tryDidRet10 = true
                        return@closure Value.Null
                    }
                })
            if (tryResult != null) {}
            if (tryDidRet10) {
                return tryRet10
            }
        }
        logger.warning(Value.Str("No client info in response"), correlationId)
    }
    return run {
        val orL = Value.from(getValue(idTokenClaims, Value.Str("sub")))
        if (isTrue(orL)) {
            orL
        } else {
            Value.from(Value.Str(""))
        }
    }
}

/**
 * * Validates an entity: checks for all expected params
 * * @param entity
 * * @internal
 */
public fun isAccountEntity(entity: Value): Value {
    if (!isTrue(entity)) {
        return Value.Bool(false)
    }
    return Value.from((run {
        val andL = Value.from(isTrue(entity.hasOwnProperty(Value.Str("homeAccountId"))) && isTrue(entity.hasOwnProperty(Value.Str("environment"))) && isTrue(entity.hasOwnProperty(Value.Str("realm"))) && isTrue(entity.hasOwnProperty(Value.Str("localAccountId"))) && isTrue(entity.hasOwnProperty(Value.Str("username"))))
        if (isTrue(andL)) {
            Value.from(entity.hasOwnProperty(Value.Str("authorityType")))
        } else {
            andL
        }
    }))
}

public val ACCOUNT_ENTITY_UTILS_NS: Value = Value.mapNew()
