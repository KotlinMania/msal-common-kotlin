// port-lint: source response/ResponseHandler.rs
package io.github.kotlinmania.msal.common.response.responsehandler

import io.github.kotlinmania.msal.common.account.accountinfo.buildTenantProfile
import io.github.kotlinmania.msal.common.account.accountinfo.updateAccountTenantProfileData
import io.github.kotlinmania.msal.common.account.authtoken.extractTokenClaims
import io.github.kotlinmania.msal.common.account.authtoken.isKmsi
import io.github.kotlinmania.msal.common.account.tokenclaims.getTenantIdFromIdTokenClaims
import io.github.kotlinmania.msal.common.cache.persistence.tokencachecontext.TokenCacheContext
import io.github.kotlinmania.msal.common.cache.utils.accountentityutils.createAccountEntity
import io.github.kotlinmania.msal.common.cache.utils.accountentityutils.generateHomeAccountId
import io.github.kotlinmania.msal.common.cache.utils.accountentityutils.getAccountInfo
import io.github.kotlinmania.msal.common.cache.utils.cachehelpers.createAccessTokenEntity
import io.github.kotlinmania.msal.common.cache.utils.cachehelpers.createIdTokenEntity
import io.github.kotlinmania.msal.common.cache.utils.cachehelpers.createRefreshTokenEntity
import io.github.kotlinmania.msal.common.cache.utils.cachehelpers.serializeAttributeTokens
import io.github.kotlinmania.msal.common.crypto.dpopproofgenerator.DpopProofGenerator
import io.github.kotlinmania.msal.common.crypto.itokenbindingkeymanager.DEFAULT_TOKEN_BINDING_KEY_MANAGER
import io.github.kotlinmania.msal.common.crypto.poptokengenerator.PopTokenGenerator
import io.github.kotlinmania.msal.common.error.clientautherror.createClientAuthError
import io.github.kotlinmania.msal.common.error.clientautherrorcodes.CLIENT_AUTH_ERROR_CODES_NS
import io.github.kotlinmania.msal.common.error.interactionrequiredautherror.InteractionRequiredAuthError
import io.github.kotlinmania.msal.common.error.interactionrequiredautherror.isInteractionRequiredError
import io.github.kotlinmania.msal.common.error.servererror.ServerError
import io.github.kotlinmania.msal.common.request.scopeset.ScopeSet
import io.github.kotlinmania.msal.common.utils.constants.CONSTANTS_NS
import io.github.kotlinmania.msal.common.utils.protocolutils.parseRequestState
import io.github.kotlinmania.msal.common.utils.timeutils.toDateFromSeconds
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
 * @internal
 */
public typealias GenerateAuthenticationResultOptions = Value

//
// Retains the signing key for fresh proofs on deduplicated calls without
// exposing it on the public AuthenticationResult.
//
public val DPOP_KEY_ID_BY_AUTHENTICATION_RESULT: Value = Value.mapNew()

public fun getDpopNonceForRequest(dpopNonceProvider: Value, request: Value): Value {
    if (!isTrue(getValue(request, Value.Str("resourceRequestUri"))) || !isTrue(dpopNonceProvider)) {
        return Value.Null
    }
    return invokeMethod((dpopNonceProvider), "getDpopNonce", listOf(Value.from(getValue(request, Value.Str("resourceRequestUri"))), Value.from(getValue(request, Value.Str("correlationId")))))
}

public open class ResponseHandler(
    public var clientId: Value,
    public var cacheStorage: Value,
    public var cryptoObj: Value,
    public var tokenBindingKeyManager: Value,
    public var logger: Value,
    public var homeAccountIdentifier: Value,
    public var performanceClient: Value,
    public var serializableCache: Value,
    public var persistencePlugin: Value,
    public var dpopNonceProvider: Value,
) {
    public open fun clone(): ResponseHandler = ResponseHandler(clientId, cacheStorage, cryptoObj, tokenBindingKeyManager, logger, homeAccountIdentifier, performanceClient, serializableCache, persistencePlugin, dpopNonceProvider)

    override fun toString(): String = "ResponseHandler(clientId=$clientId, cacheStorage=$cacheStorage, cryptoObj=$cryptoObj, tokenBindingKeyManager=$tokenBindingKeyManager, logger=$logger, homeAccountIdentifier=$homeAccountIdentifier, performanceClient=$performanceClient, serializableCache=$serializableCache, persistencePlugin=$persistencePlugin, dpopNonceProvider=$dpopNonceProvider)"

    public open fun constructor(args: List<Value>) {
        val clientId: Value = getArg(args, 0, Value.Null)
        val cacheStorage: Value = getArg(args, 1, Value.Null)
        val cryptoObj: Value = getArg(args, 2, Value.Null)
        val logger: Value = getArg(args, 3, Value.Null)
        val performanceClient: Value = getArg(args, 4, Value.Null)
        val serializableCache: Value = getArg(args, 5, Value.Null)
        val persistencePlugin: Value = getArg(args, 6, Value.Null)
        val tokenBindingKeyManager: Value = getArg(args, 7, DEFAULT_TOKEN_BINDING_KEY_MANAGER)
        val dpopNonceProvider: Value = getArg(args, 8, Value.Null)
        this.clientId = clientId
        this.cacheStorage = cacheStorage
        this.cryptoObj = cryptoObj
        this.tokenBindingKeyManager = tokenBindingKeyManager
        this.logger = logger
        this.performanceClient = performanceClient
        this.serializableCache = serializableCache
        this.persistencePlugin = persistencePlugin
        this.dpopNonceProvider = dpopNonceProvider
    }

    /**
     * * Function which validates server authorization token response.
     * * @param serverResponse
     * * @param correlationId
     * * @param refreshAccessToken
     */
    public open fun validateTokenResponse(serverResponse: Value, correlationId: Value, refreshAccessToken: Value) {
        // Check for error
        if (isTrue(getValue(serverResponse, Value.Str("error"))) || isTrue(getValue(serverResponse, Value.Str("error_description"))) || isTrue(getValue(serverResponse, Value.Str("suberror")))) {
            var errString: Value =
                Value.strFrom(RustAllocString.from("Error(s): " + (run {
                    val orL = Value.from(getValue(serverResponse, Value.Str("error_codes")))
                    if (isTrue(orL)) {
                        orL
                    } else {
                        Value.from(getValue(CONSTANTS_NS, Value.Str("NOT_AVAILABLE")))
                    }
                }) + " - Timestamp: " + (run {
                    val orL1 = Value.from(getValue(serverResponse, Value.Str("timestamp")))
                    if (isTrue(orL1)) {
                        orL1
                    } else {
                        Value.from(getValue(CONSTANTS_NS, Value.Str("NOT_AVAILABLE")))
                    }
                }) + " - Description: " + (run {
                    val orL2 = Value.from(getValue(serverResponse, Value.Str("error_description")))
                    if (isTrue(orL2)) {
                        orL2
                    } else {
                        Value.from(getValue(CONSTANTS_NS, Value.Str("NOT_AVAILABLE")))
                    }
                }) + " - Correlation ID: " + (run {
                    val orL3 = Value.from(getValue(serverResponse, Value.Str("correlation_id")))
                    if (isTrue(orL3)) {
                        orL3
                    } else {
                        Value.from(getValue(CONSTANTS_NS, Value.Str("NOT_AVAILABLE")))
                    }
                }) + " - Trace ID: " + (run {
                    val orL4 = Value.from(getValue(serverResponse, Value.Str("trace_id")))
                    if (isTrue(orL4)) {
                        orL4
                    } else {
                        Value.from(getValue(CONSTANTS_NS, Value.Str("NOT_AVAILABLE")))
                    }
                })))
            var serverErrorNo: Value =
                (if (isTrue(Value.Int(getValue(serverResponse, Value.Str("error_codes")).len().toLong()))) {
                    ((getValue(serverResponse, Value.Str("error_codes"))
                        .asArray())?.let({ arr -> arr.get(0) }) ?: Value.Null)
                } else {
                    Value.Null
                })
            var serverError =
                Value.from(ServerError.new(listOf(Value.from(run {
                    val orL5 = Value.from(getValue(serverResponse, Value.Str("error")))
                    if (isTrue(orL5)) {
                        orL5
                    } else {
                        Value.from(Value.Str(""))
                    }
                }), Value.from(run {
                    val orL6 = Value.from(getValue(serverResponse, Value.Str("correlation_id")))
                    if (isTrue(orL6)) {
                        orL6
                    } else {
                        Value.from(Value.Str(""))
                    }
                }), Value.from(errString), Value.from(getValue(serverResponse, Value.Str("suberror"))), Value.from(serverErrorNo), Value.from(getValue(serverResponse, Value.Str("status"))))))
            // check if 500 error
            if (refreshAccessToken.asBool() == true && isTrue(getValue(serverResponse, Value.Str("status"))) && isGreaterThanOrEqual(getValue(serverResponse, Value.Str("status")), getValue(CONSTANTS_NS, Value.Str("HTTP_SERVER_ERROR_RANGE_START"))) && isLessThanOrEqual(getValue(serverResponse, Value.Str("status")), getValue(CONSTANTS_NS, Value.Str("HTTP_SERVER_ERROR_RANGE_END")))) {
                this.logger.warning(Value.strFrom(RustAllocString.from("executeTokenRequest:validateTokenResponse - AAD is currently unavailable and the access token is unable to be refreshed.\n$serverError")), correlationId)
                return
            } else if (refreshAccessToken.asBool() == true && isTrue(getValue(serverResponse, Value.Str("status"))) && isGreaterThanOrEqual(getValue(serverResponse, Value.Str("status")), getValue(CONSTANTS_NS, Value.Str("HTTP_CLIENT_ERROR_RANGE_START"))) && isLessThanOrEqual(getValue(serverResponse, Value.Str("status")), getValue(CONSTANTS_NS, Value.Str("HTTP_CLIENT_ERROR_RANGE_END")))) {
                this.logger.warning(Value.strFrom(RustAllocString.from("executeTokenRequest:validateTokenResponse - AAD is currently available but is unable to refresh the access token.\n$serverError")), correlationId)
                return
            }
            if (isTrue(isInteractionRequiredError(getValue(serverResponse, Value.Str("error")), getValue(serverResponse, Value.Str("error_description")), getValue(serverResponse, Value.Str("suberror"))))) {
                jsThrow(Value.from(InteractionRequiredAuthError.new(listOf(Value.from(run {
                    val orL7 = Value.from(getValue(serverResponse, Value.Str("error")))
                    if (isTrue(orL7)) {
                        orL7
                    } else {
                        Value.from(Value.Str(""))
                    }
                }), Value.from(run {
                    val orL8 = Value.from(getValue(serverResponse, Value.Str("correlation_id")))
                    if (isTrue(orL8)) {
                        orL8
                    } else {
                        Value.from(Value.Str(""))
                    }
                }), Value.from(getValue(serverResponse, Value.Str("error_description"))), Value.from(getValue(serverResponse, Value.Str("suberror"))), Value.from(run {
                    val orL9 = Value.from(getValue(serverResponse, Value.Str("timestamp")))
                    if (isTrue(orL9)) {
                        orL9
                    } else {
                        Value.from(Value.Str(""))
                    }
                }), Value.from(run {
                    val orL10 = Value.from(getValue(serverResponse, Value.Str("trace_id")))
                    if (isTrue(orL10)) {
                        orL10
                    } else {
                        Value.from(Value.Str(""))
                    }
                }), Value.from(run {
                    val orL11 = Value.from(getValue(serverResponse, Value.Str("claims")))
                    if (isTrue(orL11)) {
                        orL11
                    } else {
                        Value.from(Value.Str(""))
                    }
                }), Value.from(serverErrorNo)))))
            }
            jsThrow(serverError)
        }
    }

    /**
     * * Returns a constructed token response based on given string. Also manages the cache updates and cleanups.
     * * @param serverTokenResponse
     * * @param authority
     */
    public open fun handleServerTokenResponse(serverTokenResponse: Value, authority: Value, reqTimestamp: Value, request: Value, apiId: Value, authCodePayload: Value, userAssertionHash: Value, handlingRefreshTokenResponse: Value, forceCacheRefreshTokenResponse: Value, serverRequestId: Value, additionalCacheKeyComponents: Value): Value {
        // create an idToken object (not entity)
        var idTokenClaims: Value = Value.Null
        if (isTrue(getValue(serverTokenResponse, Value.Str("id_token")))) {
            idTokenClaims = extractTokenClaims(run {
                val orL = Value.from(getValue(serverTokenResponse, Value.Str("id_token")))
                if (isTrue(orL)) {
                    orL
                } else {
                    Value.from(Value.Str(""))
                }
            }, getValue(this.cryptoObj, Value.Str("base64Decode")), getValue(request, Value.Str("correlationId")))
        }
        //
        // Callers opt in to strict nonce-presence validation by including
        // the nonce property, even when its value is undefined.
        //
        if (isTrue(authCodePayload) && isTrue(authCodePayload.hasOwnProperty(Value.Str("nonce")))) {
            val expectedNonce: Value = getValue(authCodePayload, Value.Str("nonce"))
            val tokenNonce: Value = getValue(idTokenClaims, Value.Str("nonce"))
            // Warn when the ID Token nonce cannot be bound to the request.
            if ((tokenNonce != Value.Null) && (expectedNonce == Value.Null)) {
                this.logger.warning(Value.Str("Authorization code response contains an ID Token nonce, but no expected nonce was supplied. Rejecting the response."), getValue(request, Value.Str("correlationId")))
                jsThrow(createClientAuthError(getValue(CLIENT_AUTH_ERROR_CODES_NS, Value.Str("nonceMismatch")), getValue(request, Value.Str("correlationId")), Value.Null))
            }
            // If the request supplies a nonce, the ID Token value must be a matching string.
            if (
                (expectedNonce != Value.Null) &&
                    isTrue((!when (expectedNonce) {
                        is Value.Str -> true
                        else -> false
                    } ||
                    !when (tokenNonce) {
                        is Value.Str -> true
                        else -> false
                    } || !isEqual(expectedNonce, tokenNonce)))
            ) {
                jsThrow(createClientAuthError(getValue(CLIENT_AUTH_ERROR_CODES_NS, Value.Str("nonceMismatch")), getValue(request, Value.Str("correlationId")), Value.Null))
            }
        }
        // generate homeAccountId
        this.homeAccountIdentifier = generateHomeAccountId(run {
            val orL1 = Value.from(getValue(serverTokenResponse, Value.Str("client_info")))
            if (isTrue(orL1)) {
                orL1
            } else {
                Value.from(Value.Str(""))
            }
        }, getValue(authority, Value.Str("authorityType")), this.logger, this.cryptoObj, getValue(request, Value.Str("correlationId")), idTokenClaims)
        // save the response tokens
        var requestStateObj: Value = Value.Null
        if (!!isTrue(authCodePayload) && !!isTrue(getValue(authCodePayload, Value.Str("state")))) {
            requestStateObj = parseRequestState(getValue(this.cryptoObj, Value.Str("base64Decode")), getValue(authCodePayload, Value.Str("state")), getValue(request, Value.Str("correlationId")))
        }
        // Add keyId from request to serverTokenResponse if defined
        setValue(serverTokenResponse, Value.Str("key_id"), run {
            val orL2 = Value.from(isTrue(getValue(serverTokenResponse, Value.Str("key_id"))) || isTrue(getValue(request, Value.Str("dpopJkt"))) || isTrue(getValue(request, Value.Str("sshKid"))))
            if (isTrue(orL2)) {
                orL2
            } else {
                Value.from(Value.Null)
            }
        })
        if (isEqual(getValue(request, Value.Str("authenticationScheme")), getValue(getValue(CONSTANTS_NS, Value.Str("AuthenticationScheme")), Value.Str("DPOP")))) {
            if (!isEqual(toLowerCase(getValue(serverTokenResponse, Value.Str("token_type"))), toLowerCase(getValue(getValue(CONSTANTS_NS, Value.Str("AuthenticationScheme")), Value.Str("DPOP"))))) {
                this.performanceClient.addFields(run {
                    val m232 = Value.mapNew()
                    setValue(m232, Value.Str("dpopTokenTypeMismatch"), Value.from(getValue(serverTokenResponse, Value.Str("token_type"))))
                    m232
                }, getValue(request, Value.Str("correlationId")))
                jsThrow(createClientAuthError(getValue(CLIENT_AUTH_ERROR_CODES_NS, Value.Str("dpopTokenTypeMismatch")), getValue(request, Value.Str("correlationId")), Value.Null))
            }
            setValue(serverTokenResponse, Value.Str("token_type"), getValue(getValue(CONSTANTS_NS, Value.Str("AuthenticationScheme")), Value.Str("DPOP")))
        }
        // Compute components once for entity storage (fallback if hash not provided by client)
        val attributeTokenPartition: Value = serializeAttributeTokens(getValue(request, Value.Str("attributeTokens")))
        var cacheKeyComponents: Value =
            coalesce(additionalCacheKeyComponents, ((if (isTrue(attributeTokenPartition)) {
                run {
                    val m2341 = Value.mapNew()
                    setValue(m2341, Value.Str("attribute_tokens"), Value.from(attributeTokenPartition.clone()))
                    m2341
                }
            } else {
                Value.Null
            })))
        val cacheRecord: Value = this.generateCacheRecord(serverTokenResponse, authority.clone(), reqTimestamp, request.clone(), idTokenClaims.clone(), userAssertionHash, authCodePayload, cacheKeyComponents)
        var cacheContext: Value = Value.Null
        if (isTrue(this.persistencePlugin) && isTrue(this.serializableCache)) {
            this.logger.verbose(Value.Str("Persistence enabled, calling beforeCacheAccess"), getValue(request, Value.Str("correlationId")))
            cacheContext = TokenCacheContext.new(listOf(Value.from(this.serializableCache), Value.from(Value.Bool(true))))
            invokeMethod((this.persistencePlugin), "beforeCacheAccess", listOf(Value.from(cacheContext)))
        }
        //
        // When saving a refreshed tokens to the cache, it is expected that the account that was used is present in the cache.
        // If not present, we should return null, as it's the case that another application called removeAccount in between
        // the calls to getAllAccounts and acquireTokenSilent. We should not overwrite that removal, unless explicitly flagged by
        // the developer, as in the case of refresh token flow used in ADAL Node to MSAL Node migration.
        //
        if (handlingRefreshTokenResponse.asBool() == true && !(forceCacheRefreshTokenResponse.asBool() == true) && isTrue(getValue(cacheRecord, Value.Str("account")))) {
            var cachedAccounts: Value =
                invokeMethod((this.cacheStorage), "getAllAccounts", listOf(Value.from(run {
                    val m235 = Value.mapNew()
                    setValue(m235, Value.Str("homeAccountId"), Value.from(getValue(getValue(cacheRecord, Value.Str("account")), Value.Str("homeAccountId"))))
                    setValue(m235, Value.Str("environment"), Value.from(getValue(getValue(cacheRecord, Value.Str("account")), Value.Str("environment"))))
                    m235
                }), Value.from(getValue(request, Value.Str("correlationId")))))
            if (isLessThan(Value.Int(cachedAccounts.len().toLong()), Value.Int(1L))) {
                this.logger.warning(Value.Str("Account used to refresh tokens not in persistence, refreshed tokens will not be stored in the cache"), getValue(request, Value.Str("correlationId")))
                this.performanceClient.addFields(run {
                    val m236 = Value.mapNew()
                    setValue(m236, Value.Str("acntLoggedOut"), Value.from(Value.Bool(true)))
                    m236
                }, getValue(request, Value.Str("correlationId")))
                return ResponseHandler.generateAuthenticationResult(this.cryptoObj, authority, cacheRecord, Value.Bool(false), request, this.performanceClient, run {
                    val m238 = Value.mapNew()
                    setValue(m238, Value.Str("idTokenClaims"), Value.from(idTokenClaims.clone()))
                    setValue(m238, Value.Str("requestState"), Value.from(requestStateObj.clone()))
                    setValue(m238, Value.Str("requestId"), Value.from(serverRequestId.clone()))
                    setValue(m238, Value.Str("tokenBindingKeyManager"), Value.from(this.tokenBindingKeyManager))
                    setValue(m238, Value.Str("dpopNonceProvider"), Value.from(this.dpopNonceProvider))
                    m238
                })
            }
        }
        invokeMethod((this.cacheStorage), "saveCacheRecord", listOf(Value.from(cacheRecord), Value.from(getValue(request, Value.Str("correlationId"))), Value.from(isKmsi(run {
            val orL3 = Value.from(idTokenClaims)
            if (isTrue(orL3)) {
                orL3
            } else {
                Value.from(Value.mapNew())
            }
        })), Value.from(apiId), Value.from(getValue(request, Value.Str("storeInCache")))))
        if (isTrue(this.persistencePlugin) && isTrue(this.serializableCache) && isTrue(cacheContext)) {
            this.logger.verbose(Value.Str("Persistence enabled, calling afterCacheAccess"), getValue(request, Value.Str("correlationId")))
            invokeMethod((this.persistencePlugin), "afterCacheAccess", listOf(Value.from(cacheContext)))
        }
        return ResponseHandler.generateAuthenticationResult(this.cryptoObj, authority, cacheRecord, Value.Bool(false), request, this.performanceClient, run {
            val m239 = Value.mapNew()
            setValue(m239, Value.Str("idTokenClaims"), Value.from(idTokenClaims.clone()))
            setValue(m239, Value.Str("requestState"), Value.from(requestStateObj.clone()))
            setValue(m239, Value.Str("serverTokenResponse"), Value.from(serverTokenResponse.clone()))
            setValue(m239, Value.Str("requestId"), Value.from(serverRequestId.clone()))
            setValue(m239, Value.Str("tokenBindingKeyManager"), Value.from(this.tokenBindingKeyManager))
            setValue(m239, Value.Str("dpopNonceProvider"), Value.from(this.dpopNonceProvider))
            m239
        })
    }

    /**
     * * Generates CacheRecord
     * * @param serverTokenResponse
     * * @param idTokenObj
     * * @param authority
     */
    public open fun generateCacheRecord(serverTokenResponse: Value, authority: Value, reqTimestamp: Value, request: Value, idTokenClaims: Value, userAssertionHash: Value, authCodePayload: Value, additionalCacheKeyComponents: Value): Value {
        val env: Value = invokeMethod((authority), "getPreferredCache", listOf())
        if (!isTrue(env)) {
            jsThrow(createClientAuthError(getValue(CLIENT_AUTH_ERROR_CODES_NS, Value.Str("invalidCacheEnvironment")), getValue(request, Value.Str("correlationId")), Value.Null))
        }
        val claimsTenantId: Value = getTenantIdFromIdTokenClaims(idTokenClaims)
        // IdToken: non AAD scenarios can have empty realm
        var cachedIdToken: Value = Value.Null
        var cachedAccount: Value = Value.Null
        if (isTrue(getValue(serverTokenResponse, Value.Str("id_token"))) && !!isTrue(idTokenClaims)) {
            cachedIdToken = createIdTokenEntity(this.homeAccountIdentifier, env, getValue(serverTokenResponse, Value.Str("id_token")), this.clientId, run {
                val orL = Value.from(claimsTenantId)
                if (isTrue(orL)) {
                    orL
                } else {
                    Value.from(Value.Str(""))
                }
            })
            cachedAccount = buildAccountToCache(this.cacheStorage, authority, this.homeAccountIdentifier, getValue(this.cryptoObj, Value.Str("base64Decode")), getValue(request, Value.Str("correlationId")), idTokenClaims, getValue(serverTokenResponse, Value.Str("client_info")), env, claimsTenantId, authCodePayload, Value.Null, this.logger, this.performanceClient)
        }
        // AccessToken
        var cachedAccessToken: Value = Value.Null
        if (isTrue(getValue(serverTokenResponse, Value.Str("access_token")))) {
            // If scopes not returned in server response, use request scopes
            var responseScopes: Value =
                (if (isTrue(getValue(serverTokenResponse, Value.Str("scope")))) {
                    ScopeSet.fromString(getValue(serverTokenResponse, Value.Str("scope")), getValue(request, Value.Str("correlationId")))
                } else {
                    ScopeSet.new(listOf(Value.from(run {
                        val orL1 = Value.from(getValue(request, Value.Str("scopes")))
                        if (isTrue(orL1)) {
                            orL1
                        } else {
                            Value.from(Value.arrayNew())
                        }
                    }), Value.from(getValue(request, Value.Str("correlationId")))))
                })
            //
            // Use timestamp calculated before request
            // Server may return timestamps as strings, parse to numbers if so.
            //
            var expiresIn: Value = run {
                val orL2 =
                    Value.from(((if (
                        when (getValue(serverTokenResponse, Value.Str("expires_in"))) {
                            is Value.Str -> true
                            else -> false
                        }
                    ) {
                        parseInt(getValue(serverTokenResponse, Value.Str("expires_in")), Value.Int(10L))
                    } else {
                        getValue(serverTokenResponse, Value.Str("expires_in"))
                    })))
                if (isTrue(orL2)) {
                    orL2
                } else {
                    Value.from(Value.Int(0L))
                }
            }
            var extExpiresIn: Value = run {
                val orL3 =
                    Value.from(((if (
                        when (getValue(serverTokenResponse, Value.Str("ext_expires_in"))) {
                            is Value.Str -> true
                            else -> false
                        }
                    ) {
                        parseInt(getValue(serverTokenResponse, Value.Str("ext_expires_in")), Value.Int(10L))
                    } else {
                        getValue(serverTokenResponse, Value.Str("ext_expires_in"))
                    })))
                if (isTrue(orL3)) {
                    orL3
                } else {
                    Value.from(Value.Int(0L))
                }
            }
            var refreshIn: Value = run {
                val orL4 =
                    Value.from(((if (
                        when (getValue(serverTokenResponse, Value.Str("refresh_in"))) {
                            is Value.Str -> true
                            else -> false
                        }
                    ) {
                        parseInt(getValue(serverTokenResponse, Value.Str("refresh_in")), Value.Int(10L))
                    } else {
                        getValue(serverTokenResponse, Value.Str("refresh_in"))
                    })))
                if (isTrue(orL4)) {
                    orL4
                } else {
                    Value.from(Value.Null)
                }
            }
            val tokenExpirationSeconds: Value = add(reqTimestamp, expiresIn)
            val extendedTokenExpirationSeconds: Value = add(tokenExpirationSeconds, extExpiresIn)
            var refreshOnSeconds: Value =
                (if (isTrue(refreshIn) && isGreaterThan(refreshIn, Value.Int(0L))) {
                    add(reqTimestamp, refreshIn)
                } else {
                    Value.Null
                })
            // non AAD scenarios can have empty realm
            cachedAccessToken = createAccessTokenEntity(this.homeAccountIdentifier, env, getValue(serverTokenResponse, Value.Str("access_token")), this.clientId, run {
                val orL5 = Value.from(isTrue(claimsTenantId) || isTrue(getValueK(authority, "tenant")))
                if (isTrue(orL5)) {
                    orL5
                } else {
                    Value.from(Value.Str(""))
                }
            }, invokeMethod((responseScopes), "printScopes", listOf()), tokenExpirationSeconds, extendedTokenExpirationSeconds, getValue(this.cryptoObj, Value.Str("base64Decode")), getValue(request, Value.Str("correlationId")), refreshOnSeconds, getValue(serverTokenResponse, Value.Str("token_type")), userAssertionHash, getValue(serverTokenResponse, Value.Str("key_id")), additionalCacheKeyComponents)
            // Set resource (to be used for MCP scenarios)
            var resource: Value = run {
                val orL6 = Value.from(getValue(request, Value.Str("resource")))
                if (isTrue(orL6)) {
                    orL6
                } else {
                    Value.from(Value.Null)
                }
            }
            if (isTrue(resource)) {
                setValue(cachedAccessToken, Value.Str("resource"), resource)
            }
        }
        // refreshToken
        var cachedRefreshToken: Value = Value.Null
        if (isTrue(getValue(serverTokenResponse, Value.Str("refresh_token")))) {
            var rtExpiresOn: Value = Value.Null
            if (isTrue(getValue(serverTokenResponse, Value.Str("refresh_token_expires_in")))) {
                var rtExpiresIn: Value =
                    (if (
                        when (getValue(serverTokenResponse, Value.Str("refresh_token_expires_in"))) {
                            is Value.Str -> true
                            else -> false
                        }
                    ) {
                        parseInt(getValue(serverTokenResponse, Value.Str("refresh_token_expires_in")), Value.Int(10L))
                    } else {
                        getValue(serverTokenResponse, Value.Str("refresh_token_expires_in"))
                    })
                rtExpiresOn = add(reqTimestamp, rtExpiresIn)
                this.performanceClient.addFields(run {
                    val m240 = Value.mapNew()
                    setValue(m240, Value.Str("ntwkRtExpiresOnSeconds"), Value.from(rtExpiresOn.clone()))
                    m240
                }, getValue(request, Value.Str("correlationId")))
            }
            cachedRefreshToken = createRefreshTokenEntity(this.homeAccountIdentifier, env, getValue(serverTokenResponse, Value.Str("refresh_token")), this.clientId, getValue(serverTokenResponse, Value.Str("foci")), userAssertionHash, rtExpiresOn)
        }
        // appMetadata
        var cachedAppMetadata: Value = Value.Null
        if (isTrue(getValue(serverTokenResponse, Value.Str("foci")))) {
            cachedAppMetadata = run {
                val m244 = Value.mapNew()
                setValue(m244, Value.Str("clientId"), Value.from(this.clientId))
                setValue(m244, Value.Str("environment"), Value.from(env.clone()))
                setValue(m244, Value.Str("familyId"), Value.from(getValue(serverTokenResponse, Value.Str("foci"))))
                m244
            }
        }
        return run {
            val m245 = Value.mapNew()
            setValue(m245, Value.Str("account"), Value.from(cachedAccount.clone()))
            setValue(m245, Value.Str("idToken"), Value.from(cachedIdToken.clone()))
            setValue(m245, Value.Str("accessToken"), Value.from(cachedAccessToken.clone()))
            setValue(m245, Value.Str("refreshToken"), Value.from(cachedRefreshToken.clone()))
            setValue(m245, Value.Str("appMetadata"), Value.from(cachedAppMetadata.clone()))
            m245
        }
    }

    public companion object {
        public fun newInstance(args: List<Value>): ResponseHandler {
            val instance = ResponseHandler(clientId = Value.Null, cacheStorage = Value.Null, cryptoObj = Value.Null, tokenBindingKeyManager = Value.Null, logger = Value.Null, homeAccountIdentifier = Value.Null, performanceClient = Value.Null, serializableCache = Value.Null, persistencePlugin = Value.Null, dpopNonceProvider = Value.Null)
            instance.constructor(args)
            return instance
        }

        public fun new(args: List<Value>): Value {
            val instance = ResponseHandler.newInstance(args)
            val inv =
                { m: Value, a: Value ->
                    when (m.toJsString()) {
                        "validateTokenResponse" -> {
                            instance.validateTokenResponse(getValue(a, Value.Int(0L)), getValue(a, Value.Int(1L)), getValue(a, Value.Int(2L)))
                            Value.Null
                        }
                        "handleServerTokenResponse" -> Value.from(instance.handleServerTokenResponse(getValue(a, Value.Int(0L)), getValue(a, Value.Int(1L)), getValue(a, Value.Int(2L)), getValue(a, Value.Int(3L)), getValue(a, Value.Int(4L)), getValue(a, Value.Int(5L)), getValue(a, Value.Int(6L)), getValue(a, Value.Int(7L)), getValue(a, Value.Int(8L)), getValue(a, Value.Int(9L)), getValue(a, Value.Int(10L))))
                        "generateCacheRecord" -> Value.from(instance.generateCacheRecord(getValue(a, Value.Int(0L)), getValue(a, Value.Int(1L)), getValue(a, Value.Int(2L)), getValue(a, Value.Int(3L)), getValue(a, Value.Int(4L)), getValue(a, Value.Int(5L)), getValue(a, Value.Int(6L)), getValue(a, Value.Int(7L))))
                        else -> Value.Null
                    }
                }
            val get =
                { k: Value ->
                    when (k.toJsString()) {
                        "clientId" -> instance.clientId.clone()
                        "cacheStorage" -> instance.cacheStorage.clone()
                        "cryptoObj" -> instance.cryptoObj.clone()
                        "tokenBindingKeyManager" -> instance.tokenBindingKeyManager.clone()
                        "logger" -> instance.logger.clone()
                        "homeAccountIdentifier" -> instance.homeAccountIdentifier.clone()
                        "performanceClient" -> instance.performanceClient.clone()
                        "serializableCache" -> instance.serializableCache.clone()
                        "persistencePlugin" -> instance.persistencePlugin.clone()
                        "dpopNonceProvider" -> instance.dpopNonceProvider.clone()
                        else -> Value.Null
                    }
                }
            val set =
                { k: Value, v: Value ->
                    when (k.toJsString()) {
                        "clientId" -> {
                            instance.clientId = v
                        }
                        "cacheStorage" -> {
                            instance.cacheStorage = v
                        }
                        "cryptoObj" -> {
                            instance.cryptoObj = v
                        }
                        "tokenBindingKeyManager" -> {
                            instance.tokenBindingKeyManager = v
                        }
                        "logger" -> {
                            instance.logger = v
                        }
                        "homeAccountIdentifier" -> {
                            instance.homeAccountIdentifier = v
                        }
                        "performanceClient" -> {
                            instance.performanceClient = v
                        }
                        "serializableCache" -> {
                            instance.serializableCache = v
                        }
                        "persistencePlugin" -> {
                            instance.persistencePlugin = v
                        }
                        "dpopNonceProvider" -> {
                            instance.dpopNonceProvider = v
                        }
                        else -> {}
                    }
                }
            return makeTsObject(instance, inv, get, set)
        }

        /**
         * * Creates an @AuthenticationResult from @CacheRecord , @IdToken , and a boolean that states whether or not the result is from cache.
         * *
         * * Optionally takes a state string that is set as-is in the response.
         * *
         * * @param cacheRecord
         * * @param idTokenObj
         * * @param fromTokenCache
         * * @param stateString
         */
        public fun generateAuthenticationResult(cryptoObj: Value, authority: Value, cacheRecord: Value, fromTokenCache: Value, request: Value, performanceClient: Value, options: Value): Value {
            var options1 = options
            if (isNull(options1)) {
                options1 = Value.from(Value.mapNew())
            }
            val objDestr246: Value = options1
            val idTokenClaims: Value = getValue(objDestr246, Value.Str("idTokenClaims"))
            val requestState: Value = getValue(objDestr246, Value.Str("requestState"))
            val serverTokenResponse: Value = getValue(objDestr246, Value.Str("serverTokenResponse"))
            val requestId: Value = getValue(objDestr246, Value.Str("requestId"))
            val tokenBindingKeyManager: Value = coalesce(getValue(objDestr246, Value.Str("tokenBindingKeyManager")), (DEFAULT_TOKEN_BINDING_KEY_MANAGER))
            val dpopNonceProvider: Value = getValue(objDestr246, Value.Str("dpopNonceProvider"))
            var accessToken: Value = Value.Str("")
            var responseScopes: Value = Value.arrayNew()
            var expiresOn: Value = Value.Null
            var extExpiresOn: Value = Value.Null
            var refreshOn: Value = Value.Null
            var familyId: Value = Value.Str("")
            var dpopProof: Value = Value.Null
            var cachedAccessTokenType: Value = run {
                val orL = Value.from(getValue(getValue(cacheRecord, Value.Str("accessToken")), Value.Str("tokenType")))
                if (isTrue(orL)) {
                    orL
                } else {
                    Value.from(Value.Str(""))
                }
            }
            val isDpopAccessToken: Value = Value.from(isEqual(toLowerCase(cachedAccessTokenType), toLowerCase(getValue(getValue(CONSTANTS_NS, Value.Str("AuthenticationScheme")), Value.Str("DPOP")))))
            var resultTokenType: Value =
                (if (isTrue(isDpopAccessToken)) {
                    getValue(getValue(CONSTANTS_NS, Value.Str("AuthenticationScheme")), Value.Str("DPOP"))
                } else {
                    cachedAccessTokenType.clone()
                })
            if (isTrue(getValue(cacheRecord, Value.Str("accessToken")))) {
                //
                // if the request object has `popKid` property, `signPopToken` will be set to false and
                // the token will be returned unsigned
                //
                if (isEqual(getValue(getValue(cacheRecord, Value.Str("accessToken")), Value.Str("tokenType")), getValue(getValue(CONSTANTS_NS, Value.Str("AuthenticationScheme")), Value.Str("POP"))) && !isTrue(getValue(request, Value.Str("popKid")))) {
                    val popTokenGenerator = PopTokenGenerator.new(listOf(Value.from(cryptoObj), Value.from(tokenBindingKeyManager), Value.from(performanceClient)))
                    val objDestr247: Value = getValue(cacheRecord, Value.Str("accessToken"))
                    val secret: Value = getValue(objDestr247, Value.Str("secret"))
                    val keyId: Value = getValue(objDestr247, Value.Str("keyId"))
                    if (!isTrue(keyId)) {
                        jsThrow(createClientAuthError(getValue(CLIENT_AUTH_ERROR_CODES_NS, Value.Str("keyIdMissing")), getValue(request, Value.Str("correlationId")), Value.Null))
                    }
                    accessToken = invokeMethod((popTokenGenerator), "signPopToken", listOf(Value.from(secret), Value.from(keyId), Value.from(request)))
                } else {
                    accessToken = getValue(getValue(cacheRecord, Value.Str("accessToken")), Value.Str("secret"))
                }
                if (isTrue(isDpopAccessToken)) {
                    if (!isTrue(getValue(getValue(cacheRecord, Value.Str("accessToken")), Value.Str("keyId")))) {
                        jsThrow(createClientAuthError(getValue(CLIENT_AUTH_ERROR_CODES_NS, Value.Str("keyIdMissing")), getValue(request, Value.Str("correlationId")), Value.Null))
                    }
                    val dpopProofGenerator = DpopProofGenerator.new(listOf(Value.from(cryptoObj), Value.from(tokenBindingKeyManager)))
                    val dpopNonce: Value = getDpopNonceForRequest(dpopNonceProvider, request)
                    performanceClient.addFields(run {
                        val m248 = Value.mapNew()
                        setValue(m248, Value.Str("dpopNonceAppliedToProof"), Value.from(Value.Bool(isTrue((dpopNonce)))))
                        m248
                    }, getValue(request, Value.Str("correlationId")))
                    dpopProof = invokeMethod((dpopProofGenerator), "generateResourceProof", listOf(Value.from(run {
                        val m252 = Value.mapNew()
                        setValue(m252, Value.Str("htu"), Value.from(getValue(request, Value.Str("resourceRequestUri"))))
                        setValue(m252, Value.Str("htm"), Value.from(getValue(request, Value.Str("resourceRequestMethod"))))
                        setValue(m252, Value.Str("nonce"), Value.from(dpopNonce.clone()))
                        setValue(m252, Value.Str("accessToken"), Value.from(getValue(getValue(cacheRecord, Value.Str("accessToken")), Value.Str("secret"))))
                        m252
                    }), Value.from(getValue(getValue(cacheRecord, Value.Str("accessToken")), Value.Str("keyId"))), Value.from(getValue(request, Value.Str("correlationId")))))
                }
                responseScopes = invokeMethod((ScopeSet.fromString(getValue(getValue(cacheRecord, Value.Str("accessToken")), Value.Str("target")), getValue(request, Value.Str("correlationId")))), "asArray", listOf())
                // Access token expiresOn cached in seconds, converting to Date for AuthenticationResult
                expiresOn = toDateFromSeconds(getValue(getValue(cacheRecord, Value.Str("accessToken")), Value.Str("expiresOn")))
                extExpiresOn = toDateFromSeconds(getValue(getValue(cacheRecord, Value.Str("accessToken")), Value.Str("extendedExpiresOn")))
                if (isTrue(getValue(getValue(cacheRecord, Value.Str("accessToken")), Value.Str("refreshOn")))) {
                    refreshOn = toDateFromSeconds(getValue(getValue(cacheRecord, Value.Str("accessToken")), Value.Str("refreshOn")))
                }
            }
            if (isTrue(getValue(cacheRecord, Value.Str("appMetadata")))) {
                familyId = (if (isEqual(getValue(getValue(cacheRecord, Value.Str("appMetadata")), Value.Str("familyId")), getValue(CONSTANTS_NS, Value.Str("THE_FAMILY_ID")))) {
                    getValue(CONSTANTS_NS, Value.Str("THE_FAMILY_ID"))
                } else {
                    Value.Str("")
                })
            }
            var uid: Value = run {
                val orL1 = Value.from(isTrue(getValue(idTokenClaims, Value.Str("oid"))) || isTrue(getValue(idTokenClaims, Value.Str("sub"))))
                if (isTrue(orL1)) {
                    orL1
                } else {
                    Value.from(Value.Str(""))
                }
            }
            var tid: Value = run {
                val orL2 = Value.from(getValue(idTokenClaims, Value.Str("tid")))
                if (isTrue(orL2)) {
                    orL2
                } else {
                    Value.from(Value.Str(""))
                }
            }
            //
            // Surface the sovereign enclave for telemetry. This runs for both freshly acquired
            // and cache-served tokens because SilentFlowClient shares this method, so the field
            // is present on silent requests that never hit the network.
            //
            val regionSubScope: Value = getValue(idTokenClaims, Value.Str("tenant_region_sub_scope"))
            if (
                when (regionSubScope) {
                    is Value.Str -> true
                    else -> false
                }
            ) {
                performanceClient.addFields(run {
                    val m253 = Value.mapNew()
                    setValue(m253, Value.Str("regionSubScope"), Value.from(regionSubScope.clone()))
                    m253
                }, getValue(request, Value.Str("correlationId")))
            }
            // for hybrid + native bridge enablement, send back the native account Id
            if (isTrue(getValue(serverTokenResponse, Value.Str("spa_accountid"))) && !!isTrue(getValue(cacheRecord, Value.Str("account")))) {
                // Set on deprecated top-level for downgrade compat
                setValue(getValue(cacheRecord, Value.Str("account")), Value.Str("nativeAccountId"), getValue(serverTokenResponse, Value.Str("spa_accountid")))
                // Set on the matching tenant profile (source of truth)
                var targetTenantId: Value = run {
                    val orL3 = Value.from(tid)
                    if (isTrue(orL3)) {
                        orL3
                    } else {
                        Value.from(getValue(getValue(cacheRecord, Value.Str("account")), Value.Str("realm")))
                    }
                }
                if (isTrue(getValue(getValue(cacheRecord, Value.Str("account")), Value.Str("tenantProfiles")))) {
                    val matchingProfile: Value = getValue(getValue(cacheRecord, Value.Str("account")), Value.Str("tenantProfiles")).find({ tp: Value -> isEqual(getValue(tp, Value.Str("tenantId")), targetTenantId) })
                    if (isTrue(matchingProfile)) {
                        setValue(matchingProfile, Value.Str("nativeAccountId"), getValue(serverTokenResponse, Value.Str("spa_accountid")))
                    }
                }
            }
            var accountInfo: Value =
                (if (isTrue(getValue(cacheRecord, Value.Str("account")))) {
                    updateAccountTenantProfileData(getAccountInfo(getValue(cacheRecord, Value.Str("account"))), Value.Null, idTokenClaims, getValue(getValue(cacheRecord, Value.Str("idToken")), Value.Str("secret")))
                } else {
                    Value.Null
                })
            var authenticationResult: Value = run {
                val m255 = Value.mapNew()
                setValue(m255, Value.Str("authority"), Value.from(getValueK(authority, "canonicalAuthority")))
                setValue(m255, Value.Str("uniqueId"), Value.from(uid.clone()))
                setValue(m255, Value.Str("tenantId"), Value.from(tid.clone()))
                setValue(m255, Value.Str("scopes"), Value.from(responseScopes.clone()))
                setValue(m255, Value.Str("account"), Value.from(accountInfo.clone()))
                setValue(m255, Value.Str("idToken"), Value.from(run {
                    val orL4 = Value.from(getValue(getValue(cacheRecord, Value.Str("idToken")), Value.Str("secret")))
                    if (isTrue(orL4)) {
                        orL4
                    } else {
                        Value.from(Value.Str(""))
                    }
                }))
                setValue(m255, Value.Str("idTokenClaims"), Value.from(run {
                    val orL5 = Value.from(idTokenClaims)
                    if (isTrue(orL5)) {
                        orL5
                    } else {
                        Value.from(Value.mapNew())
                    }
                }))
                setValue(m255, Value.Str("accessToken"), Value.from(accessToken.clone()))
                setValue(m255, Value.Str("dpopProof"), Value.from(dpopProof.clone()))
                setValue(m255, Value.Str("fromCache"), Value.from(fromTokenCache.clone()))
                setValue(m255, Value.Str("expiresOn"), Value.from(expiresOn.clone()))
                setValue(m255, Value.Str("extExpiresOn"), Value.from(extExpiresOn.clone()))
                setValue(m255, Value.Str("refreshOn"), Value.from(refreshOn.clone()))
                setValue(m255, Value.Str("correlationId"), Value.from(getValue(request, Value.Str("correlationId"))))
                setValue(m255, Value.Str("requestId"), Value.from(run {
                    val orL6 = Value.from(requestId)
                    if (isTrue(orL6)) {
                        orL6
                    } else {
                        Value.from(Value.Str(""))
                    }
                }))
                setValue(m255, Value.Str("familyId"), Value.from(familyId.clone()))
                setValue(m255, Value.Str("tokenType"), Value.from(resultTokenType.clone()))
                setValue(m255, Value.Str("state"), Value.from((if (isTrue(requestState)) {
                    getValue(requestState, Value.Str("userRequestState"))
                } else {
                    Value.Str("")
                })))
                setValue(m255, Value.Str("cloudGraphHostName"), Value.from(run {
                    val orL7 = Value.from(getValue(getValue(cacheRecord, Value.Str("account")), Value.Str("cloudGraphHostName")))
                    if (isTrue(orL7)) {
                        orL7
                    } else {
                        Value.from(Value.Str(""))
                    }
                }))
                setValue(m255, Value.Str("msGraphHost"), Value.from(run {
                    val orL8 = Value.from(getValue(getValue(cacheRecord, Value.Str("account")), Value.Str("msGraphHost")))
                    if (isTrue(orL8)) {
                        orL8
                    } else {
                        Value.from(Value.Str(""))
                    }
                }))
                setValue(m255, Value.Str("code"), Value.from(getValue(serverTokenResponse, Value.Str("spa_code"))))
                setValue(m255, Value.Str("fromPlatformBroker"), Value.from(Value.Bool(false)))
                m255
            }
            if (isTrue(isDpopAccessToken) && isTrue(getValue(getValue(cacheRecord, Value.Str("accessToken")), Value.Str("keyId")))) {
                ResponseHandler.setDpopKeyId(authenticationResult, getValue(getValue(cacheRecord, Value.Str("accessToken")), Value.Str("keyId")))
            }
            return authenticationResult
        }

        /**
         * * Retains an MSAL-owned DPoP key for fresh proofs on deduplicated calls.
         * * @internal
         */
        public fun setDpopKeyId(authenticationResult: Value, keyId: Value) {
            DPOP_KEY_ID_BY_AUTHENTICATION_RESULT.set(authenticationResult, keyId)
        }

        /**
         * * Returns whether MSAL can generate another proof for this result.
         * * @internal
         */
        public fun hasDpopKeyId(authenticationResult: Value): Value = DPOP_KEY_ID_BY_AUTHENTICATION_RESULT.has(authenticationResult)

        /**
         * * Generates a fresh resource proof for a previously constructed DPoP result.
         * * @internal
         */
        public fun generateDpopResourceProof(cryptoObj: Value, authenticationResult: Value, request: Value, performanceClient: Value, options: Value): Value {
            var options1 = options
            if (isNull(options1)) {
                options1 = Value.from(Value.mapNew())
            }
            val keyId: Value = DPOP_KEY_ID_BY_AUTHENTICATION_RESULT.get(authenticationResult)
            if (!isTrue(keyId)) {
                jsThrow(createClientAuthError(getValue(CLIENT_AUTH_ERROR_CODES_NS, Value.Str("keyIdMissing")), getValue(request, Value.Str("correlationId")), Value.Null))
            }
            val dpopNonce: Value = getDpopNonceForRequest(getValue(options1, Value.Str("dpopNonceProvider")), request)
            performanceClient.addFields(run {
                val m256 = Value.mapNew()
                setValue(m256, Value.Str("dpopNonceAppliedToProof"), Value.from(Value.Bool(isTrue((dpopNonce)))))
                m256
            }, getValue(request, Value.Str("correlationId")))
            return invokeMethod((DpopProofGenerator.new(listOf(Value.from(cryptoObj), Value.from(coalesce(getValue(options1, Value.Str("tokenBindingKeyManager")), DEFAULT_TOKEN_BINDING_KEY_MANAGER))))), "generateResourceProof", listOf(Value.from(run {
                val m258 = Value.mapNew()
                setValue(m258, Value.Str("htu"), Value.from(getValue(request, Value.Str("resourceRequestUri"))))
                setValue(m258, Value.Str("htm"), Value.from(getValue(request, Value.Str("resourceRequestMethod"))))
                setValue(m258, Value.Str("nonce"), Value.from(dpopNonce.clone()))
                setValue(m258, Value.Str("accessToken"), Value.from(getValue(authenticationResult, Value.Str("accessToken"))))
                m258
            }), Value.from(keyId), Value.from(getValue(request, Value.Str("correlationId")))))
        }
    }
}

/**
 * @internal
 */
public fun buildAccountToCache(cacheStorage: Value, authority: Value, homeAccountId: Value, base64Decode: Value, correlationId: Value, idTokenClaims: Value, clientInfo: Value, environment: Value, claimsTenantId: Value, authCodePayload: Value, nativeAccountId: Value, logger: Value, performanceClient: Value): Value {
    logger.verbose(Value.Str("setCachedAccount called"), correlationId)
    //
    // Check if base account is already cached. Filter by homeAccountId (identifies
    // the user's home identity) and environment (identifies the cloud) — the two
    // tenant-agnostic properties that uniquely locate a base AccountEntity.
    //
    var accountEnvironment: Value = run {
        val orL = Value.from(environment)
        if (isTrue(orL)) {
            orL
        } else {
            Value.from(invokeMethod((authority), "getPreferredCache", listOf()))
        }
    }
    var matchedAccounts: Value =
        invokeMethod((cacheStorage), "getAccountsFilteredBy", listOf(Value.from(run {
            val m259 = Value.mapNew()
            setValue(m259, Value.Str("homeAccountId"), Value.from(homeAccountId.clone()))
            setValue(m259, Value.Str("environment"), Value.from(accountEnvironment.clone()))
            m259
        }), Value.from(correlationId)))
    performanceClient.addFields(run {
        val m260 = Value.mapNew()
        setValue(m260, Value.Str("cacheMatchedAccounts"), Value.from(Value.Int(matchedAccounts.len().toLong())))
        m260
    }, correlationId)
    if (isGreaterThan(Value.Int(matchedAccounts.len().toLong()), Value.Int(1L))) {
        //
        // Base accounts are expected to be unique for a given homeAccountId in normal cache usage.
        // If multiple matches exist, ignore the cache hit rather than arbitrarily choosing one.
        //
        logger.warning(Value.Str("Multiple base accounts matched homeAccountId. Ignoring cached account and creating a new base account."), correlationId)
    }
    var cachedAccount: Value =
        (if (isEqual(Value.Int(matchedAccounts.len().toLong()), Value.Int(1L))) {
            ((matchedAccounts
                .asArray())?.let({ arr -> arr.get(0) }) ?: Value.Null)
        } else {
            Value.Null
        })
    var baseAccount: Value = run {
        val orL1 = Value.from(cachedAccount)
        if (isTrue(orL1)) {
            orL1
        } else {
            Value.from(createAccountEntity(run {
                val m262 = Value.mapNew()
                setValue(m262, Value.Str("homeAccountId"), Value.from(homeAccountId.clone()))
                setValue(m262, Value.Str("idTokenClaims"), Value.from(idTokenClaims.clone()))
                setValue(m262, Value.Str("clientInfo"), Value.from(clientInfo.clone()))
                setValue(m262, Value.Str("environment"), Value.from(environment.clone()))
                setValue(m262, Value.Str("cloudGraphHostName"), Value.from(getValue(authCodePayload, Value.Str("cloud_graph_host_name"))))
                setValue(m262, Value.Str("msGraphHost"), Value.from(getValue(authCodePayload, Value.Str("msgraph_host"))))
                setValue(m262, Value.Str("nativeAccountId"), Value.from(nativeAccountId.clone()))
                m262
            }, authority, correlationId, base64Decode))
        }
    }
    var tenantProfiles: Value = run {
        val orL2 = Value.from(getValue(baseAccount, Value.Str("tenantProfiles")))
        if (isTrue(orL2)) {
            orL2
        } else {
            Value.from(Value.arrayNew())
        }
    }
    var tenantId: Value = run {
        val orL3 = Value.from(claimsTenantId)
        if (isTrue(orL3)) {
            orL3
        } else {
            Value.from(getValue(baseAccount, Value.Str("realm")))
        }
    }
    if (
        isTrue(tenantId) &&
            !isTrue(tenantProfiles.find(closure@{ tenantProfile: Value ->
                return@closure Value.from(isEqual(getValue(tenantProfile, Value.Str("tenantId")), tenantId))
            }))
    ) {
        val newTenantProfile: Value = buildTenantProfile(homeAccountId, getValue(baseAccount, Value.Str("localAccountId")), tenantId, nativeAccountId, idTokenClaims)
        appendToArray(tenantProfiles, newTenantProfile)
    }
    setValue(baseAccount, Value.Str("tenantProfiles"), tenantProfiles)
    return baseAccount
}
