// port-lint: source error/ClientConfigurationErrorCodes.rs
package io.github.kotlinmania.msal.common.error.clientconfigurationerrorcodes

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
public val REDIRECT_URI_EMPTY: Value = Value.Str("redirect_uri_empty")

public val CLAIMS_REQUEST_PARSING_ERROR: Value = Value.Str("claims_request_parsing_error")

public val AUTHORITY_URI_INSECURE: Value = Value.Str("authority_uri_insecure")

public val URL_PARSE_ERROR: Value = Value.Str("url_parse_error")

public val URL_EMPTY_ERROR: Value = Value.Str("empty_url_error")

public val EMPTY_INPUT_SCOPES_ERROR: Value = Value.Str("empty_input_scopes_error")

public val INVALID_CLAIMS: Value = Value.Str("invalid_claims")

public val TOKEN_REQUEST_EMPTY: Value = Value.Str("token_request_empty")

public val LOGOUT_REQUEST_EMPTY: Value = Value.Str("logout_request_empty")

public val INVALID_CODE_CHALLENGE_METHOD: Value = Value.Str("invalid_code_challenge_method")

public val PKCE_PARAMS_MISSING: Value = Value.Str("pkce_params_missing")

public val INVALID_CLOUD_DISCOVERY_METADATA: Value = Value.Str("invalid_cloud_discovery_metadata")

public val INVALID_AUTHORITY_METADATA: Value = Value.Str("invalid_authority_metadata")

public val UNTRUSTED_AUTHORITY: Value = Value.Str("untrusted_authority")

public val MISSING_SSH_JWK: Value = Value.Str("missing_ssh_jwk")

public val MISSING_SSH_KID: Value = Value.Str("missing_ssh_kid")

public val UNSUPPORTED_AUTHENTICATION_SCHEME: Value = Value.Str("unsupported_authentication_scheme")

public val MISSING_NONCE_AUTHENTICATION_HEADER: Value = Value.Str("missing_nonce_authentication_header")

public val INVALID_AUTHENTICATION_HEADER: Value = Value.Str("invalid_authentication_header")

public val CANNOT_SET_OIDC_OPTIONS: Value = Value.Str("cannot_set_OIDCOptions")

public val CANNOT_ALLOW_PLATFORM_BROKER: Value = Value.Str("cannot_allow_platform_broker")

public val AUTHORITY_MISMATCH: Value = Value.Str("authority_mismatch")

public val INVALID_REQUEST_METHOD_FOR_EAR: Value = Value.Str("invalid_request_method_for_EAR")

public val INVALID_PLATFORM_BROKER_CONFIGURATION: Value = Value.Str("invalid_platform_broker_configuration")

public val ISSUER_VALIDATION_FAILED: Value = Value.Str("issuer_validation_failed")

public val INVALID_RESPONSE_MODE: Value = Value.Str("invalid_response_mode")

public val INVALID_DPOP_HTM: Value = Value.Str("invalid_dpop_htm")

public val INVALID_DPOP_HTU: Value = Value.Str("invalid_dpop_htu")

public val INVALID_DPOP_NONCE: Value = Value.Str("invalid_dpop_nonce")

public val DPOP_MISSING_RESOURCE_CONTEXT: Value = Value.Str("dpop_missing_resource_context")

public val CLIENT_CONFIGURATION_ERROR_CODES_NS: Value =
    run {
        val m = Value.mapNew()
        setValue(m, Value.Str("redirectUriEmpty"), Value.from(REDIRECT_URI_EMPTY.clone()))
        setValue(m, Value.Str("claimsRequestParsingError"), Value.from(CLAIMS_REQUEST_PARSING_ERROR.clone()))
        setValue(m, Value.Str("authorityUriInsecure"), Value.from(AUTHORITY_URI_INSECURE.clone()))
        setValue(m, Value.Str("urlParseError"), Value.from(URL_PARSE_ERROR.clone()))
        setValue(m, Value.Str("urlEmptyError"), Value.from(URL_EMPTY_ERROR.clone()))
        setValue(m, Value.Str("emptyInputScopesError"), Value.from(EMPTY_INPUT_SCOPES_ERROR.clone()))
        setValue(m, Value.Str("invalidClaims"), Value.from(INVALID_CLAIMS.clone()))
        setValue(m, Value.Str("tokenRequestEmpty"), Value.from(TOKEN_REQUEST_EMPTY.clone()))
        setValue(m, Value.Str("logoutRequestEmpty"), Value.from(LOGOUT_REQUEST_EMPTY.clone()))
        setValue(m, Value.Str("invalidCodeChallengeMethod"), Value.from(INVALID_CODE_CHALLENGE_METHOD.clone()))
        setValue(m, Value.Str("pkceParamsMissing"), Value.from(PKCE_PARAMS_MISSING.clone()))
        setValue(m, Value.Str("invalidCloudDiscoveryMetadata"), Value.from(INVALID_CLOUD_DISCOVERY_METADATA.clone()))
        setValue(m, Value.Str("invalidAuthorityMetadata"), Value.from(INVALID_AUTHORITY_METADATA.clone()))
        setValue(m, Value.Str("untrustedAuthority"), Value.from(UNTRUSTED_AUTHORITY.clone()))
        setValue(m, Value.Str("missingSshJwk"), Value.from(MISSING_SSH_JWK.clone()))
        setValue(m, Value.Str("missingSshKid"), Value.from(MISSING_SSH_KID.clone()))
        setValue(m, Value.Str("unsupportedAuthenticationScheme"), Value.from(UNSUPPORTED_AUTHENTICATION_SCHEME.clone()))
        setValue(m, Value.Str("missingNonceAuthenticationHeader"), Value.from(MISSING_NONCE_AUTHENTICATION_HEADER.clone()))
        setValue(m, Value.Str("invalidAuthenticationHeader"), Value.from(INVALID_AUTHENTICATION_HEADER.clone()))
        setValue(m, Value.Str("cannotSetOIDCOptions"), Value.from(CANNOT_SET_OIDC_OPTIONS.clone()))
        setValue(m, Value.Str("cannotAllowPlatformBroker"), Value.from(CANNOT_ALLOW_PLATFORM_BROKER.clone()))
        setValue(m, Value.Str("authorityMismatch"), Value.from(AUTHORITY_MISMATCH.clone()))
        setValue(m, Value.Str("invalidRequestMethodForEAR"), Value.from(INVALID_REQUEST_METHOD_FOR_EAR.clone()))
        setValue(m, Value.Str("invalidPlatformBrokerConfiguration"), Value.from(INVALID_PLATFORM_BROKER_CONFIGURATION.clone()))
        setValue(m, Value.Str("issuerValidationFailed"), Value.from(ISSUER_VALIDATION_FAILED.clone()))
        setValue(m, Value.Str("invalidResponseMode"), Value.from(INVALID_RESPONSE_MODE.clone()))
        setValue(m, Value.Str("invalidDpopHtm"), Value.from(INVALID_DPOP_HTM.clone()))
        setValue(m, Value.Str("invalidDpopHtu"), Value.from(INVALID_DPOP_HTU.clone()))
        setValue(m, Value.Str("invalidDpopNonce"), Value.from(INVALID_DPOP_NONCE.clone()))
        setValue(m, Value.Str("dpopMissingResourceContext"), Value.from(DPOP_MISSING_RESOURCE_CONTEXT.clone()))
        m
    }
