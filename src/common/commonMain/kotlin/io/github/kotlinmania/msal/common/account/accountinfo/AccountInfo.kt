// port-lint: source account/AccountInfo.rs
package io.github.kotlinmania.msal.common.account.accountinfo

import io.github.kotlinmania.msal.common.account.authtoken.isKmsi
import io.github.kotlinmania.rustlang.alloc.string.RustAllocString
import io.github.kotlinmania.rustlang.core.clone.clone
import io.github.kotlinmania.rustlang.core.slice.asArray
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

public typealias DataBoundary = RustAllocString

/**
 * * Account object with the following signature:
 * * - homeAccountId          - Home account identifier for this account object
 * * - environment            - Entity which issued the token represented by the domain of the issuer (e.g. login.microsoftonline.com)
 * * - tenantId               - Full tenant or organizational id that this account belongs to
 * * - username               - preferredUsername claim of the idToken that represents this account
 * * - upn                    - The user's UPN used to populate the account username in cases where preferredUsername is not present in the ID token claims.
 * * - localAccountId         - Local, tenant-specific account identifer for this account object, usually used in legacy cases
 * * - name                   - Full name for the account, including given name and family name
 * * - idToken                - raw ID token
 * * - idTokenClaims          - Object contains claims from ID token
 * * - nativeAccountId        - The user's native account ID
 * * - tenantProfiles         - Map of tenant profile objects for each tenant that the account has authenticated with in the browser
 * * - dataBoundary           - Data boundary extracted from clientInfo
 */
public typealias AccountInfo = Value

/**
 * * Account details that vary across tenants for the same user
 */
public typealias TenantProfile = Value

public typealias ActiveAccountFilters = Value

/**
 * * Returns true if tenantId matches the utid portion of homeAccountId
 * * @param tenantId
 * * @param homeAccountId
 * * @returns
 */
public fun tenantIdMatchesHomeTenant(tenantId: Value, homeAccountId: Value): Value =
    Value.from((run {
        val andL = Value.from(!!isTrue(tenantId) && !!isTrue(homeAccountId))
        if (isTrue(andL)) {
            Value.from(isEqual(tenantId, ((split(homeAccountId, Value.Str("."))
                .asArray())?.let({ arr -> arr.get(1) }) ?: Value.Null)))
        } else {
            andL
        }
    }))

/**
 * * Build tenant profile
 * * @param homeAccountId - Home account identifier for this account object
 * * @param localAccountId - Local account identifer for this account object
 * * @param tenantId - Full tenant or organizational id that this account belongs to
 * * @param nativeAccountId - Native account identifier for this tenant
 * * @param idTokenClaims - Claims from the ID token
 * * @returns
 */
public fun buildTenantProfile(homeAccountId: Value, localAccountId: Value, tenantId: Value, nativeAccountId: Value, idTokenClaims: Value): Value {
    if (isTrue(idTokenClaims)) {
        val objDestr1: Value = idTokenClaims
        val oid: Value = getValue(objDestr1, Value.Str("oid"))
        val sub: Value = getValue(objDestr1, Value.Str("sub"))
        val tid: Value = getValue(objDestr1, Value.Str("tid"))
        val name: Value = getValue(objDestr1, Value.Str("name"))
        val tfp: Value = getValue(objDestr1, Value.Str("tfp"))
        val acr: Value = getValue(objDestr1, Value.Str("acr"))
        val preferredUsername: Value = getValue(objDestr1, Value.Str("preferred_username"))
        val upn: Value = getValue(objDestr1, Value.Str("upn"))
        val loginHint: Value = getValue(objDestr1, Value.Str("login_hint"))
        var tenantId1: Value = run {
            val orL = Value.from(isTrue(tid) || isTrue(tfp) || isTrue(acr))
            if (isTrue(orL)) {
                orL
            } else {
                Value.from(Value.Str(""))
            }
        }
        return Value.from(run {
            val m2 = Value.mapNew()
            setValue(m2, Value.Str("tenantId"), Value.from(tenantId1.clone()))
            setValue(m2, Value.Str("localAccountId"), Value.from(run {
                val orL1 = Value.from(isTrue(oid) || isTrue(sub))
                if (isTrue(orL1)) {
                    orL1
                } else {
                    Value.from(Value.Str(""))
                }
            }))
            setValue(m2, Value.Str("name"), Value.from(name.clone()))
            setValue(m2, Value.Str("username"), Value.from(run {
                val orL2 = Value.from(isTrue(preferredUsername) || isTrue(upn))
                if (isTrue(orL2)) {
                    orL2
                } else {
                    Value.from(Value.Str(""))
                }
            }))
            setValue(m2, Value.Str("loginHint"), Value.from(loginHint.clone()))
            setValue(m2, Value.Str("isHomeTenant"), Value.from(tenantIdMatchesHomeTenant(tenantId1, homeAccountId)))
            setValue(m2, Value.Str("upn"), Value.from(upn.clone()))
            mergeObject(m2, ((run {
                val andL1 = Value.from(nativeAccountId)
                if (isTrue(andL1)) {
                    Value.from(run {
                        val m31 = Value.mapNew()
                        setValue(m31, Value.Str("nativeAccountId"), Value.from(nativeAccountId.clone()))
                        m31
                    })
                } else {
                    andL1
                }
            })))
            m2
        })
    } else {
        return run {
            val m4 = Value.mapNew()
            setValue(m4, Value.Str("tenantId"), Value.from(tenantId.clone()))
            setValue(m4, Value.Str("localAccountId"), Value.from(localAccountId.clone()))
            setValue(m4, Value.Str("username"), Value.from(Value.Str("")))
            setValue(m4, Value.Str("isHomeTenant"), Value.from(tenantIdMatchesHomeTenant(tenantId, homeAccountId)))
            mergeObject(m4, ((run {
                val andL3 = Value.from(nativeAccountId)
                if (isTrue(andL3)) {
                    Value.from(run {
                        val m51 = Value.mapNew()
                        setValue(m51, Value.Str("nativeAccountId"), Value.from(nativeAccountId.clone()))
                        m51
                    })
                } else {
                    andL3
                }
            })))
            m4
        }
    }
    return Value.Null
}

/**
 * * Replaces account info that varies by tenant profile sourced from the ID token claims passed in with the tenant-specific account info
 * * @param baseAccountInfo
 * * @param idTokenClaims
 * * @returns
 */
public fun updateAccountTenantProfileData(baseAccountInfo: Value, tenantProfile: Value, idTokenClaims: Value, idTokenSecret: Value): Value {
    var updatedAccountInfo: Value = baseAccountInfo.clone()
    // Tenant Profile overrides passed in account info
    if (isTrue(tenantProfile)) {
        // eslint-disable-next-line @typescript-eslint/no-unused-vars
        val objDestr6: Value = tenantProfile
        getValue(objDestr6, Value.Str("isHomeTenant"))
        val tenantProfileOverride: Value = objDestr6.clone()
        updatedAccountInfo = run {
            val m9 = Value.mapNew()
            mergeObject(m9, (baseAccountInfo))
            mergeObject(m9, (tenantProfileOverride))
            m9
        }
    }
    // ID token claims override passed in account info and tenant profile
    if (isTrue(idTokenClaims)) {
        // Ignore isHomeTenant which is a utility property of tenant profile but not required in base account info
        // eslint-disable-next-line @typescript-eslint/no-unused-vars
        val objDestr10: Value = buildTenantProfile(getValue(baseAccountInfo, Value.Str("homeAccountId")), getValue(baseAccountInfo, Value.Str("localAccountId")), getValue(baseAccountInfo, Value.Str("tenantId")), getValue(updatedAccountInfo, Value.Str("nativeAccountId")), idTokenClaims)
        getValue(objDestr10, Value.Str("isHomeTenant"))
        val claimsSourcedTenantProfile: Value = objDestr10.clone()
        updatedAccountInfo = run {
            val m13 = Value.mapNew()
            mergeObject(m13, (updatedAccountInfo))
            mergeObject(m13, (claimsSourcedTenantProfile))
            setValue(m13, Value.Str("idTokenClaims"), Value.from(idTokenClaims.clone()))
            setValue(m13, Value.Str("idToken"), Value.from(idTokenSecret.clone()))
            setValue(m13, Value.Str("kmsi"), Value.from(isKmsi(idTokenClaims)))
            m13
        }
        return updatedAccountInfo
    }
    return updatedAccountInfo
}
