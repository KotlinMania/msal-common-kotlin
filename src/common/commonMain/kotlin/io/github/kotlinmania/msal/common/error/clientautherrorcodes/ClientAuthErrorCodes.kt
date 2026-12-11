// port-lint: source error/ClientAuthErrorCodes.rs
package io.github.kotlinmania.msal.common.error.clientautherrorcodes

import io.github.kotlinmania.rustlang.core.clone.clone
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

//
// Copyright (c) Microsoft Corporation. All rights reserved.
// Licensed under the MIT License.
//
public val CLIENT_INFO_DECODING_ERROR: Value = Value.Str("client_info_decoding_error")

public val CLIENT_INFO_EMPTY_ERROR: Value = Value.Str("client_info_empty_error")

public val TOKEN_PARSING_ERROR: Value = Value.Str("token_parsing_error")

public val NULL_OR_EMPTY_TOKEN: Value = Value.Str("null_or_empty_token")

public val ENDPOINT_RESOLUTION_ERROR: Value = Value.Str("endpoints_resolution_error")

public val NETWORK_ERROR: Value = Value.Str("network_error")

public val OPEN_ID_CONFIG_ERROR: Value = Value.Str("openid_config_error")

public val HASH_NOT_DESERIALIZED: Value = Value.Str("hash_not_deserialized")

public val INVALID_STATE: Value = Value.Str("invalid_state")

public val STATE_MISMATCH: Value = Value.Str("state_mismatch")

public val STATE_NOT_FOUND: Value = Value.Str("state_not_found")

public val NONCE_MISMATCH: Value = Value.Str("nonce_mismatch")

public val MULTIPLE_MATCHING_TOKENS: Value = Value.Str("multiple_matching_tokens")

public val MULTIPLE_MATCHING_APP_METADATA: Value = Value.Str("multiple_matching_appMetadata")

public val REQUEST_CANNOT_BE_MADE: Value = Value.Str("request_cannot_be_made")

public val CANNOT_REMOVE_EMPTY_SCOPE: Value = Value.Str("cannot_remove_empty_scope")

public val CANNOT_APPEND_SCOPE_SET: Value = Value.Str("cannot_append_scopeset")

public val EMPTY_INPUT_SCOPE_SET: Value = Value.Str("empty_input_scopeset")

public val NO_ACCOUNT_IN_SILENT_REQUEST: Value = Value.Str("no_account_in_silent_request")

public val INVALID_CACHE_RECORD: Value = Value.Str("invalid_cache_record")

public val INVALID_CACHE_ENVIRONMENT: Value = Value.Str("invalid_cache_environment")

public val NO_ACCOUNT_FOUND: Value = Value.Str("no_account_found")

public val NO_CRYPTO_OBJECT: Value = Value.Str("no_crypto_object")

public val UNEXPECTED_CREDENTIAL_TYPE: Value = Value.Str("unexpected_credential_type")

public val DPOP_TOKEN_TYPE_MISMATCH: Value = Value.Str("dpop_token_type_mismatch")

public val TOKEN_REFRESH_REQUIRED: Value = Value.Str("token_refresh_required")

public val TOKEN_CLAIMS_CNF_REQUIRED_FOR_SIGNED_JWT: Value = Value.Str("token_claims_cnf_required_for_signedjwt")

public val AUTHORIZATION_CODE_MISSING_FROM_SERVER_RESPONSE: Value = Value.Str("authorization_code_missing_from_server_response")

public val BINDING_KEY_NOT_REMOVED: Value = Value.Str("binding_key_not_removed")

public val END_SESSION_ENDPOINT_NOT_SUPPORTED: Value = Value.Str("end_session_endpoint_not_supported")

public val KEY_ID_MISSING: Value = Value.Str("key_id_missing")

public val NO_NETWORK_CONNECTIVITY: Value = Value.Str("no_network_connectivity")

public val USER_CANCELED: Value = Value.Str("user_canceled")

public val METHOD_NOT_IMPLEMENTED: Value = Value.Str("method_not_implemented")

public val NESTED_APP_AUTH_BRIDGE_DISABLED: Value = Value.Str("nested_app_auth_bridge_disabled")

public val PLATFORM_BROKER_ERROR: Value = Value.Str("platform_broker_error")

public val RESOURCE_PARAMETER_REQUIRED: Value = Value.Str("resource_parameter_required")

public val MISPLACED_RESOURCE_PARAM: Value = Value.Str("misplaced_resource_parameter")

public val CLIENT_AUTH_ERROR_CODES_NS: Value =
    run {
        val m = Value.mapNew()
        setValue(m, Value.Str("clientInfoDecodingError"), Value.from(CLIENT_INFO_DECODING_ERROR.clone()))
        setValue(m, Value.Str("clientInfoEmptyError"), Value.from(CLIENT_INFO_EMPTY_ERROR.clone()))
        setValue(m, Value.Str("tokenParsingError"), Value.from(TOKEN_PARSING_ERROR.clone()))
        setValue(m, Value.Str("nullOrEmptyToken"), Value.from(NULL_OR_EMPTY_TOKEN.clone()))
        setValue(m, Value.Str("endpointResolutionError"), Value.from(ENDPOINT_RESOLUTION_ERROR.clone()))
        setValue(m, Value.Str("networkError"), Value.from(NETWORK_ERROR.clone()))
        setValue(m, Value.Str("openIdConfigError"), Value.from(OPEN_ID_CONFIG_ERROR.clone()))
        setValue(m, Value.Str("hashNotDeserialized"), Value.from(HASH_NOT_DESERIALIZED.clone()))
        setValue(m, Value.Str("invalidState"), Value.from(INVALID_STATE.clone()))
        setValue(m, Value.Str("stateMismatch"), Value.from(STATE_MISMATCH.clone()))
        setValue(m, Value.Str("stateNotFound"), Value.from(STATE_NOT_FOUND.clone()))
        setValue(m, Value.Str("nonceMismatch"), Value.from(NONCE_MISMATCH.clone()))
        setValue(m, Value.Str("multipleMatchingTokens"), Value.from(MULTIPLE_MATCHING_TOKENS.clone()))
        setValue(m, Value.Str("multipleMatchingAppMetadata"), Value.from(MULTIPLE_MATCHING_APP_METADATA.clone()))
        setValue(m, Value.Str("requestCannotBeMade"), Value.from(REQUEST_CANNOT_BE_MADE.clone()))
        setValue(m, Value.Str("cannotRemoveEmptyScope"), Value.from(CANNOT_REMOVE_EMPTY_SCOPE.clone()))
        setValue(m, Value.Str("cannotAppendScopeSet"), Value.from(CANNOT_APPEND_SCOPE_SET.clone()))
        setValue(m, Value.Str("emptyInputScopeSet"), Value.from(EMPTY_INPUT_SCOPE_SET.clone()))
        setValue(m, Value.Str("noAccountInSilentRequest"), Value.from(NO_ACCOUNT_IN_SILENT_REQUEST.clone()))
        setValue(m, Value.Str("invalidCacheRecord"), Value.from(INVALID_CACHE_RECORD.clone()))
        setValue(m, Value.Str("invalidCacheEnvironment"), Value.from(INVALID_CACHE_ENVIRONMENT.clone()))
        setValue(m, Value.Str("noAccountFound"), Value.from(NO_ACCOUNT_FOUND.clone()))
        setValue(m, Value.Str("noCryptoObject"), Value.from(NO_CRYPTO_OBJECT.clone()))
        setValue(m, Value.Str("unexpectedCredentialType"), Value.from(UNEXPECTED_CREDENTIAL_TYPE.clone()))
        setValue(m, Value.Str("dpopTokenTypeMismatch"), Value.from(DPOP_TOKEN_TYPE_MISMATCH.clone()))
        setValue(m, Value.Str("tokenRefreshRequired"), Value.from(TOKEN_REFRESH_REQUIRED.clone()))
        setValue(m, Value.Str("tokenClaimsCnfRequiredForSignedJwt"), Value.from(TOKEN_CLAIMS_CNF_REQUIRED_FOR_SIGNED_JWT.clone()))
        setValue(m, Value.Str("authorizationCodeMissingFromServerResponse"), Value.from(AUTHORIZATION_CODE_MISSING_FROM_SERVER_RESPONSE.clone()))
        setValue(m, Value.Str("bindingKeyNotRemoved"), Value.from(BINDING_KEY_NOT_REMOVED.clone()))
        setValue(m, Value.Str("endSessionEndpointNotSupported"), Value.from(END_SESSION_ENDPOINT_NOT_SUPPORTED.clone()))
        setValue(m, Value.Str("keyIdMissing"), Value.from(KEY_ID_MISSING.clone()))
        setValue(m, Value.Str("noNetworkConnectivity"), Value.from(NO_NETWORK_CONNECTIVITY.clone()))
        setValue(m, Value.Str("userCanceled"), Value.from(USER_CANCELED.clone()))
        setValue(m, Value.Str("methodNotImplemented"), Value.from(METHOD_NOT_IMPLEMENTED.clone()))
        setValue(m, Value.Str("nestedAppAuthBridgeDisabled"), Value.from(NESTED_APP_AUTH_BRIDGE_DISABLED.clone()))
        setValue(m, Value.Str("platformBrokerError"), Value.from(PLATFORM_BROKER_ERROR.clone()))
        setValue(m, Value.Str("resourceParameterRequired"), Value.from(RESOURCE_PARAMETER_REQUIRED.clone()))
        setValue(m, Value.Str("misplacedResourceParam"), Value.from(MISPLACED_RESOURCE_PARAM.clone()))
        m
    }
