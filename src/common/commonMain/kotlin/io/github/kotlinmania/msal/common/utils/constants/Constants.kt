// port-lint: source utils/Constants.rs
package io.github.kotlinmania.msal.common.utils.constants

import io.github.kotlinmania.rustlang.alloc.string.RustAllocString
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
public val SKU: Value = Value.Str("msal.js.common")

// default authority
public val DEFAULT_AUTHORITY: Value = Value.Str("https://login.microsoftonline.com/common/")

public val DEFAULT_AUTHORITY_HOST: Value = Value.Str("login.microsoftonline.com")

public val DEFAULT_COMMON_TENANT: Value = Value.Str("common")

// ADFS String
public val ADFS: Value = Value.Str("adfs")

// Default AAD Instance Discovery Endpoint
public val AAD_INSTANCE_DISCOVERY_ENDPT: Value = Value.strFrom(RustAllocString.from("${DEFAULT_AUTHORITY}discovery/instance?api-version=1.1&authorization_endpoint="))

// CIAM URL
public val CIAM_AUTH_URL: Value = Value.Str(".ciamlogin.com")

public val AAD_TENANT_DOMAIN_SUFFIX: Value = Value.Str(".onmicrosoft.com")

// Resource delimiter - used for certain cache entries
public val RESOURCE_DELIM: Value = Value.Str("|")

// Consumer UTID
public val CONSUMER_UTID: Value = Value.Str("9188040d-6c67-4c5b-b112-36a304b66dad")

// Default scopes
public val OPENID_SCOPE: Value = Value.Str("openid")

public val PROFILE_SCOPE: Value = Value.Str("profile")

public val OFFLINE_ACCESS_SCOPE: Value = Value.Str("offline_access")

public val EMAIL_SCOPE: Value = Value.Str("email")

public val CODE_GRANT_TYPE: Value = Value.Str("authorization_code")

public val S256_CODE_CHALLENGE_METHOD: Value = Value.Str("S256")

public val URL_FORM_CONTENT_TYPE: Value = Value.Str("application/x-www-form-urlencoded;charset=utf-8")

public val AUTHORIZATION_PENDING: Value = Value.Str("authorization_pending")

public val NOT_APPLICABLE: Value = Value.Str("N/A")

public val NOT_AVAILABLE: Value = Value.Str("Not Available")

public val FORWARD_SLASH: Value = Value.Str("/")

public val IMDS_ENDPOINT: Value = Value.Str("http://169.254.169.254/metadata/instance/compute")

public val IMDS_VERSION: Value = Value.Str("2021-02-01")

public val IMDS_TIMEOUT: Value = Value.Int(2000L)

public val AZURE_REGION_AUTO_DISCOVER_FLAG: Value = Value.Str("TryAutoDetect")

public val REGIONAL_AUTH_PUBLIC_CLOUD_SUFFIX: Value = Value.Str("login.microsoft.com")

public val KNOWN_PUBLIC_CLOUDS: Value =
    Value.arrayFrom(listOf(
        Value.from(Value.Str("login.microsoftonline.com")),
        Value.from(Value.Str("login.windows.net")),
        Value.from(Value.Str("login.microsoft.com")),
        Value.from(Value.Str("sts.windows.net")),
    ))

public val SHR_NONCE_VALIDITY: Value = Value.Int(240L)

public val INVALID_INSTANCE: Value = Value.Str("invalid_instance")

public val HTTP_SUCCESS: Value = Value.Int(200L)

public val HTTP_SUCCESS_RANGE_START: Value = Value.Int(200L)

public val HTTP_SUCCESS_RANGE_END: Value = Value.Int(299L)

public val HTTP_REDIRECT: Value = Value.Int(302L)

public val HTTP_CLIENT_ERROR: Value = Value.Int(400L)

public val HTTP_CLIENT_ERROR_RANGE_START: Value = Value.Int(400L)

public val HTTP_BAD_REQUEST: Value = Value.Int(400L)

public val HTTP_UNAUTHORIZED: Value = Value.Int(401L)

public val HTTP_NOT_FOUND: Value = Value.Int(404L)

public val HTTP_REQUEST_TIMEOUT: Value = Value.Int(408L)

public val HTTP_GONE: Value = Value.Int(410L)

public val HTTP_TOO_MANY_REQUESTS: Value = Value.Int(429L)

public val HTTP_CLIENT_ERROR_RANGE_END: Value = Value.Int(499L)

public val HTTP_SERVER_ERROR: Value = Value.Int(500L)

public val HTTP_SERVER_ERROR_RANGE_START: Value = Value.Int(500L)

public val HTTP_SERVICE_UNAVAILABLE: Value = Value.Int(503L)

public val HTTP_GATEWAY_TIMEOUT: Value = Value.Int(504L)

public val HTTP_SERVER_ERROR_RANGE_END: Value = Value.Int(599L)

public val HTTP_MULTI_SIDED_ERROR: Value = Value.Int(600L)

public val HTTP_METHOD: Value =
    run {
        val m305 = Value.mapNew()
        setValue(m305, Value.Str("GET"), Value.from(Value.Str("GET")))
        setValue(m305, Value.Str("POST"), Value.from(Value.Str("POST")))
        m305
    }

public val OIDC_DEFAULT_SCOPES: Value = Value.arrayFrom(listOf(Value.from(OPENID_SCOPE), Value.from(PROFILE_SCOPE), Value.from(OFFLINE_ACCESS_SCOPE)))

public val OIDC_SCOPES: Value = Value.arrayFrom(listOf(Value.from(OIDC_DEFAULT_SCOPES), Value.from(EMAIL_SCOPE)))

/**
 * * Request header names
 */
public val HEADER_NAMES: Value =
    run {
        val m306 = Value.mapNew()
        setValue(m306, Value.Str("CONTENT_TYPE"), Value.from(Value.Str("Content-Type")))
        setValue(m306, Value.Str("CONTENT_LENGTH"), Value.from(Value.Str("Content-Length")))
        setValue(m306, Value.Str("DPOP"), Value.from(Value.Str("DPoP")))
        setValue(m306, Value.Str("RETRY_AFTER"), Value.from(Value.Str("Retry-After")))
        setValue(m306, Value.Str("CCS_HEADER"), Value.from(Value.Str("X-AnchorMailbox")))
        setValue(m306, Value.Str("WWWAuthenticate"), Value.from(Value.Str("WWW-Authenticate")))
        setValue(m306, Value.Str("AuthenticationInfo"), Value.from(Value.Str("Authentication-Info")))
        setValue(m306, Value.Str("X_MS_REQUEST_ID"), Value.from(Value.Str("x-ms-request-id")))
        setValue(m306, Value.Str("X_MS_HTTP_VERSION"), Value.from(Value.Str("x-ms-httpver")))
        m306
    }

/**
 * * Persistent cache keys MSAL which stay while user is logged in.
 */
public val PERSISTENT_CACHE_KEYS: Value =
    run {
        val m307 = Value.mapNew()
        setValue(m307, Value.Str("ACTIVE_ACCOUNT_FILTERS"), Value.from(Value.Str("active-account-filters")))
        m307
    }

/**
 * * String constants related to AAD Authority
 */
public val AAD_AUTHORITY: Value =
    run {
        val m308 = Value.mapNew()
        setValue(m308, Value.Str("COMMON"), Value.from(Value.Str("common")))
        setValue(m308, Value.Str("ORGANIZATIONS"), Value.from(Value.Str("organizations")))
        setValue(m308, Value.Str("CONSUMERS"), Value.from(Value.Str("consumers")))
        m308
    }

/**
 * * Claims request keys
 */
public val CLAIMS_REQUEST_KEYS: Value =
    run {
        val m309 = Value.mapNew()
        setValue(m309, Value.Str("ACCESS_TOKEN"), Value.from(Value.Str("access_token")))
        setValue(m309, Value.Str("XMS_CC"), Value.from(Value.Str("xms_cc")))
        setValue(m309, Value.Str("ID_TOKEN"), Value.from(Value.Str("id_token")))
        setValue(m309, Value.Str("SIGNIN_STATE"), Value.from(Value.Str("signin_state")))
        setValue(m309, Value.Str("LOGIN_HINT"), Value.from(Value.Str("login_hint")))
        setValue(m309, Value.Str("TENANT_REGION_SUB_SCOPE"), Value.from(Value.Str("tenant_region_sub_scope")))
        m309
    }

/**
 * * we considered making this "enum" in the request instead of string, however it looks like the allowed list of
 * * prompt values kept changing over past couple of years. There are some undocumented prompt values for some
 * * internal partners too, hence the choice of generic "string" type instead of the "enum"
 */
public val PROMPT_VALUE: Value =
    run {
        val m310 = Value.mapNew()
        setValue(m310, Value.Str("LOGIN"), Value.from(Value.Str("login")))
        setValue(m310, Value.Str("SELECT_ACCOUNT"), Value.from(Value.Str("select_account")))
        setValue(m310, Value.Str("CONSENT"), Value.from(Value.Str("consent")))
        setValue(m310, Value.Str("NONE"), Value.from(Value.Str("none")))
        setValue(m310, Value.Str("CREATE"), Value.from(Value.Str("create")))
        setValue(m310, Value.Str("NO_SESSION"), Value.from(Value.Str("no_session")))
        m310
    }

/**
 * * allowed values for codeVerifier
 */
public val CODE_CHALLENGE_METHOD_VALUES: Value =
    run {
        val m311 = Value.mapNew()
        setValue(m311, Value.Str("PLAIN"), Value.from(Value.Str("plain")))
        setValue(m311, Value.Str("S256"), Value.from(Value.Str("S256")))
        m311
    }

/**
 * * Allowed values for responseType
 */
public val O_AUTH_RESPONSE_TYPE: Value =
    run {
        val m312 = Value.mapNew()
        setValue(m312, Value.Str("CODE"), Value.from(Value.Str("code")))
        setValue(m312, Value.Str("IDTOKEN_TOKEN"), Value.from(Value.Str("id_token token")))
        setValue(m312, Value.Str("IDTOKEN_TOKEN_REFRESHTOKEN"), Value.from(Value.Str("id_token token refresh_token")))
        m312
    }

/**
 * * allowed values for responseMode
 */
public val RESPONSE_MODE: Value =
    run {
        val m313 = Value.mapNew()
        setValue(m313, Value.Str("QUERY"), Value.from(Value.Str("query")))
        setValue(m313, Value.Str("FRAGMENT"), Value.from(Value.Str("fragment")))
        setValue(m313, Value.Str("FORM_POST"), Value.from(Value.Str("form_post")))
        m313
    }

/**
 * * allowed grantType
 */
public val GRANT_TYPE: Value =
    run {
        val m314 = Value.mapNew()
        setValue(m314, Value.Str("IMPLICIT_GRANT"), Value.from(Value.Str("implicit")))
        setValue(m314, Value.Str("AUTHORIZATION_CODE_GRANT"), Value.from(Value.Str("authorization_code")))
        setValue(m314, Value.Str("CLIENT_CREDENTIALS_GRANT"), Value.from(Value.Str("client_credentials")))
        setValue(m314, Value.Str("RESOURCE_OWNER_PASSWORD_GRANT"), Value.from(Value.Str("password")))
        setValue(m314, Value.Str("REFRESH_TOKEN_GRANT"), Value.from(Value.Str("refresh_token")))
        setValue(m314, Value.Str("DEVICE_CODE_GRANT"), Value.from(Value.Str("device_code")))
        setValue(m314, Value.Str("JWT_BEARER"), Value.from(Value.Str("urn:ietf:params:oauth:grant-type:jwt-bearer")))
        setValue(m314, Value.Str("USER_FIC"), Value.from(Value.Str("user_fic")))
        m314
    }

/**
 * * Account types in Cache
 */
public val CACHE_ACCOUNT_TYPE_MSSTS: Value = Value.Str("MSSTS")

public val CACHE_ACCOUNT_TYPE_ADFS: Value = Value.Str("ADFS")

public val CACHE_ACCOUNT_TYPE_MSAV1: Value = Value.Str("MSA")

public val CACHE_ACCOUNT_TYPE_GENERIC: Value = Value.Str("Generic")

/**
 * * Separators used in cache
 */
public val CACHE_KEY_SEPARATOR: Value = Value.Str("-")

public val CLIENT_INFO_SEPARATOR: Value = Value.Str(".")

/**
 * * Credential Type stored in the cache
 */
public val CREDENTIAL_TYPE: Value =
    run {
        val m315 = Value.mapNew()
        setValue(m315, Value.Str("ID_TOKEN"), Value.from(Value.Str("IdToken")))
        setValue(m315, Value.Str("ACCESS_TOKEN"), Value.from(Value.Str("AccessToken")))
        setValue(m315, Value.Str("ACCESS_TOKEN_WITH_AUTH_SCHEME"), Value.from(Value.Str("AccessToken_With_AuthScheme")))
        setValue(m315, Value.Str("REFRESH_TOKEN"), Value.from(Value.Str("RefreshToken")))
        m315
    }

/**
 * * Combine all cache types
 */
public val CACHE_TYPE: Value =
    run {
        val m316 = Value.mapNew()
        setValue(m316, Value.Str("ADFS"), Value.from(Value.Int(1001L)))
        setValue(m316, Value.Str("MSA"), Value.from(Value.Int(1002L)))
        setValue(m316, Value.Str("MSSTS"), Value.from(Value.Int(1003L)))
        setValue(m316, Value.Str("GENERIC"), Value.from(Value.Int(1004L)))
        setValue(m316, Value.Str("ACCESS_TOKEN"), Value.from(Value.Int(2001L)))
        setValue(m316, Value.Str("REFRESH_TOKEN"), Value.from(Value.Int(2002L)))
        setValue(m316, Value.Str("ID_TOKEN"), Value.from(Value.Int(2003L)))
        setValue(m316, Value.Str("APP_METADATA"), Value.from(Value.Int(3001L)))
        setValue(m316, Value.Str("UNDEFINED"), Value.from(Value.Int(9999L)))
        m316
    }

/**
 * * More Cache related constants
 */
public val APP_METADATA: Value = Value.Str("appmetadata")

public val CLIENT_INFO: Value = Value.Str("client_info")

public val THE_FAMILY_ID: Value = Value.Str("1")

public val AUTHORITY_METADATA_CACHE_KEY: Value = Value.Str("authority-metadata")

public val AUTHORITY_METADATA_REFRESH_TIME_SECONDS: Value = multiply(Value.Int(3600L), Value.Int(24L))

// 24 Hours
public val AUTHORITY_METADATA_SOURCE: Value =
    run {
        val m317 = Value.mapNew()
        setValue(m317, Value.Str("CONFIG"), Value.from(Value.Str("config")))
        setValue(m317, Value.Str("CACHE"), Value.from(Value.Str("cache")))
        setValue(m317, Value.Str("NETWORK"), Value.from(Value.Str("network")))
        setValue(m317, Value.Str("HARDCODED_VALUES"), Value.from(Value.Str("hardcoded_values")))
        m317
    }

public val SERVER_TELEM_SCHEMA_VERSION: Value = Value.Int(5L)

public val SERVER_TELEM_MAX_CUR_HEADER_BYTES: Value = Value.Int(80L)

// ESTS limit is 100B, set to 80 to provide a 20B buffer
public val SERVER_TELEM_MAX_LAST_HEADER_BYTES: Value = Value.Int(330L)

// ESTS limit is 350B, set to 330 to provide a 20B buffer,
public val SERVER_TELEM_MAX_CACHED_ERRORS: Value = Value.Int(50L)

// Limit the number of errors that can be stored to prevent uncontrolled size gains
public val SERVER_TELEM_CACHE_KEY: Value = Value.Str("server-telemetry")

public val SERVER_TELEM_CATEGORY_SEPARATOR: Value = Value.Str("|")

public val SERVER_TELEM_VALUE_SEPARATOR: Value = Value.Str(",")

public val SERVER_TELEM_OVERFLOW_TRUE: Value = Value.Str("1")

public val SERVER_TELEM_OVERFLOW_FALSE: Value = Value.Str("0")

public val SERVER_TELEM_UNKNOWN_ERROR: Value = Value.Str("unknown_error")

/**
 * * Type of the authentication request
 */
public val AUTHENTICATION_SCHEME: Value =
    run {
        val m318 = Value.mapNew()
        setValue(m318, Value.Str("BEARER"), Value.from(Value.Str("Bearer")))
        setValue(m318, Value.Str("POP"), Value.from(Value.Str("pop")))
        setValue(m318, Value.Str("DPOP"), Value.from(Value.Str("DPoP")))
        setValue(m318, Value.Str("SSH"), Value.from(Value.Str("ssh-cert")))
        m318
    }

/**
 * * Constants related to throttling
 */
public val DEFAULT_THROTTLE_TIME_SECONDS: Value = Value.Int(60L)

// Default maximum time to throttle in seconds, overrides what the server sends back
public val DEFAULT_MAX_THROTTLE_TIME_SECONDS: Value = Value.Int(3600L)

// Prefix for storing throttling entries
public val THROTTLING_PREFIX: Value = Value.Str("throttling")

// Value assigned to the x-ms-lib-capability header to indicate to the server the library supports throttling
public val X_MS_LIB_CAPABILITY_VALUE: Value = Value.Str("retry-after, h429")

/**
 * * Errors
 */
public val INVALID_GRANT_ERROR: Value = Value.Str("invalid_grant")

public val CLIENT_MISMATCH_ERROR: Value = Value.Str("client_mismatch")

/**
 * * Password grant parameters
 */
public val PASSWORD_GRANT_CONSTANTS: Value =
    run {
        val m319 = Value.mapNew()
        setValue(m319, Value.Str("username"), Value.from(Value.Str("username")))
        setValue(m319, Value.Str("password"), Value.from(Value.Str("password")))
        m319
    }

/**
 * * Region Discovery Sources
 */
public val REGION_DISCOVERY_SOURCES: Value =
    run {
        val m320 = Value.mapNew()
        setValue(m320, Value.Str("FAILED_AUTO_DETECTION"), Value.from(Value.Str("1")))
        setValue(m320, Value.Str("INTERNAL_CACHE"), Value.from(Value.Str("2")))
        setValue(m320, Value.Str("ENVIRONMENT_VARIABLE"), Value.from(Value.Str("3")))
        setValue(m320, Value.Str("IMDS"), Value.from(Value.Str("4")))
        m320
    }

/**
 * * Region Discovery Outcomes
 */
public val REGION_DISCOVERY_OUTCOMES: Value =
    run {
        val m321 = Value.mapNew()
        setValue(m321, Value.Str("CONFIGURED_MATCHES_DETECTED"), Value.from(Value.Str("1")))
        setValue(m321, Value.Str("CONFIGURED_NO_AUTO_DETECTION"), Value.from(Value.Str("2")))
        setValue(m321, Value.Str("CONFIGURED_NOT_DETECTED"), Value.from(Value.Str("3")))
        setValue(m321, Value.Str("AUTO_DETECTION_REQUESTED_SUCCESSFUL"), Value.from(Value.Str("4")))
        setValue(m321, Value.Str("AUTO_DETECTION_REQUESTED_FAILED"), Value.from(Value.Str("5")))
        m321
    }

/**
 * * Specifies the reason for fetching the access token from the identity provider
 */
public val CACHE_OUTCOME: Value =
    run {
        val m322 = Value.mapNew()
        setValue(m322, Value.Str("NOT_APPLICABLE"), Value.from(Value.Str("0")))
        setValue(m322, Value.Str("FORCE_REFRESH_OR_CLAIMS"), Value.from(Value.Str("1")))
        setValue(m322, Value.Str("NO_CACHED_ACCESS_TOKEN"), Value.from(Value.Str("2")))
        setValue(m322, Value.Str("CACHED_ACCESS_TOKEN_EXPIRED"), Value.from(Value.Str("3")))
        setValue(m322, Value.Str("PROACTIVELY_REFRESHED"), Value.from(Value.Str("4")))
        m322
    }

public val JSON_WEB_TOKEN_TYPES: Value =
    run {
        val m323 = Value.mapNew()
        setValue(m323, Value.Str("Jwt"), Value.from(Value.Str("JWT")))
        setValue(m323, Value.Str("Jwk"), Value.from(Value.Str("JWK")))
        setValue(m323, Value.Str("Pop"), Value.from(Value.Str("pop")))
        setValue(m323, Value.Str("Dpop"), Value.from(Value.Str("dpop+jwt")))
        m323
    }

public val ONE_DAY_IN_MS: Value = Value.Int(86400000L)

// Token renewal offset default in seconds
public val DEFAULT_TOKEN_RENEWAL_OFFSET_SEC: Value = Value.Int(300L)

public val ENCODING_TYPES: Value =
    run {
        val m324 = Value.mapNew()
        setValue(m324, Value.Str("BASE64"), Value.from(Value.Str("base64")))
        setValue(m324, Value.Str("HEX"), Value.from(Value.Str("hex")))
        setValue(m324, Value.Str("UTF8"), Value.from(Value.Str("utf-8")))
        m324
    }

public val CONSTANTS_NS: Value =
    run {
        val m = Value.mapNew()
        setValue(m, Value.Str("SKU"), Value.from(SKU.clone()))
        setValue(m, Value.Str("DEFAULT_AUTHORITY"), Value.from(DEFAULT_AUTHORITY.clone()))
        setValue(m, Value.Str("DEFAULT_AUTHORITY_HOST"), Value.from(DEFAULT_AUTHORITY_HOST.clone()))
        setValue(m, Value.Str("DEFAULT_COMMON_TENANT"), Value.from(DEFAULT_COMMON_TENANT.clone()))
        setValue(m, Value.Str("ADFS"), Value.from(ADFS.clone()))
        setValue(m, Value.Str("AAD_INSTANCE_DISCOVERY_ENDPT"), Value.from(AAD_INSTANCE_DISCOVERY_ENDPT.clone()))
        setValue(m, Value.Str("CIAM_AUTH_URL"), Value.from(CIAM_AUTH_URL.clone()))
        setValue(m, Value.Str("AAD_TENANT_DOMAIN_SUFFIX"), Value.from(AAD_TENANT_DOMAIN_SUFFIX.clone()))
        setValue(m, Value.Str("RESOURCE_DELIM"), Value.from(RESOURCE_DELIM.clone()))
        setValue(m, Value.Str("CONSUMER_UTID"), Value.from(CONSUMER_UTID.clone()))
        setValue(m, Value.Str("OPENID_SCOPE"), Value.from(OPENID_SCOPE.clone()))
        setValue(m, Value.Str("PROFILE_SCOPE"), Value.from(PROFILE_SCOPE.clone()))
        setValue(m, Value.Str("OFFLINE_ACCESS_SCOPE"), Value.from(OFFLINE_ACCESS_SCOPE.clone()))
        setValue(m, Value.Str("EMAIL_SCOPE"), Value.from(EMAIL_SCOPE.clone()))
        setValue(m, Value.Str("CODE_GRANT_TYPE"), Value.from(CODE_GRANT_TYPE.clone()))
        setValue(m, Value.Str("S256_CODE_CHALLENGE_METHOD"), Value.from(S256_CODE_CHALLENGE_METHOD.clone()))
        setValue(m, Value.Str("URL_FORM_CONTENT_TYPE"), Value.from(URL_FORM_CONTENT_TYPE.clone()))
        setValue(m, Value.Str("AUTHORIZATION_PENDING"), Value.from(AUTHORIZATION_PENDING.clone()))
        setValue(m, Value.Str("NOT_APPLICABLE"), Value.from(NOT_APPLICABLE.clone()))
        setValue(m, Value.Str("NOT_AVAILABLE"), Value.from(NOT_AVAILABLE.clone()))
        setValue(m, Value.Str("FORWARD_SLASH"), Value.from(FORWARD_SLASH.clone()))
        setValue(m, Value.Str("IMDS_ENDPOINT"), Value.from(IMDS_ENDPOINT.clone()))
        setValue(m, Value.Str("IMDS_VERSION"), Value.from(IMDS_VERSION.clone()))
        setValue(m, Value.Str("IMDS_TIMEOUT"), Value.from(IMDS_TIMEOUT.clone()))
        setValue(m, Value.Str("AZURE_REGION_AUTO_DISCOVER_FLAG"), Value.from(AZURE_REGION_AUTO_DISCOVER_FLAG.clone()))
        setValue(m, Value.Str("REGIONAL_AUTH_PUBLIC_CLOUD_SUFFIX"), Value.from(REGIONAL_AUTH_PUBLIC_CLOUD_SUFFIX.clone()))
        setValue(m, Value.Str("KNOWN_PUBLIC_CLOUDS"), Value.from(KNOWN_PUBLIC_CLOUDS.clone()))
        setValue(m, Value.Str("SHR_NONCE_VALIDITY"), Value.from(SHR_NONCE_VALIDITY.clone()))
        setValue(m, Value.Str("INVALID_INSTANCE"), Value.from(INVALID_INSTANCE.clone()))
        setValue(m, Value.Str("HTTP_SUCCESS"), Value.from(HTTP_SUCCESS.clone()))
        setValue(m, Value.Str("HTTP_SUCCESS_RANGE_START"), Value.from(HTTP_SUCCESS_RANGE_START.clone()))
        setValue(m, Value.Str("HTTP_SUCCESS_RANGE_END"), Value.from(HTTP_SUCCESS_RANGE_END.clone()))
        setValue(m, Value.Str("HTTP_REDIRECT"), Value.from(HTTP_REDIRECT.clone()))
        setValue(m, Value.Str("HTTP_CLIENT_ERROR"), Value.from(HTTP_CLIENT_ERROR.clone()))
        setValue(m, Value.Str("HTTP_CLIENT_ERROR_RANGE_START"), Value.from(HTTP_CLIENT_ERROR_RANGE_START.clone()))
        setValue(m, Value.Str("HTTP_BAD_REQUEST"), Value.from(HTTP_BAD_REQUEST.clone()))
        setValue(m, Value.Str("HTTP_UNAUTHORIZED"), Value.from(HTTP_UNAUTHORIZED.clone()))
        setValue(m, Value.Str("HTTP_NOT_FOUND"), Value.from(HTTP_NOT_FOUND.clone()))
        setValue(m, Value.Str("HTTP_REQUEST_TIMEOUT"), Value.from(HTTP_REQUEST_TIMEOUT.clone()))
        setValue(m, Value.Str("HTTP_GONE"), Value.from(HTTP_GONE.clone()))
        setValue(m, Value.Str("HTTP_TOO_MANY_REQUESTS"), Value.from(HTTP_TOO_MANY_REQUESTS.clone()))
        setValue(m, Value.Str("HTTP_CLIENT_ERROR_RANGE_END"), Value.from(HTTP_CLIENT_ERROR_RANGE_END.clone()))
        setValue(m, Value.Str("HTTP_SERVER_ERROR"), Value.from(HTTP_SERVER_ERROR.clone()))
        setValue(m, Value.Str("HTTP_SERVER_ERROR_RANGE_START"), Value.from(HTTP_SERVER_ERROR_RANGE_START.clone()))
        setValue(m, Value.Str("HTTP_SERVICE_UNAVAILABLE"), Value.from(HTTP_SERVICE_UNAVAILABLE.clone()))
        setValue(m, Value.Str("HTTP_GATEWAY_TIMEOUT"), Value.from(HTTP_GATEWAY_TIMEOUT.clone()))
        setValue(m, Value.Str("HTTP_SERVER_ERROR_RANGE_END"), Value.from(HTTP_SERVER_ERROR_RANGE_END.clone()))
        setValue(m, Value.Str("HTTP_MULTI_SIDED_ERROR"), Value.from(HTTP_MULTI_SIDED_ERROR.clone()))
        setValue(m, Value.Str("HttpMethod"), Value.from(HTTP_METHOD.clone()))
        setValue(m, Value.Str("OIDC_DEFAULT_SCOPES"), Value.from(OIDC_DEFAULT_SCOPES.clone()))
        setValue(m, Value.Str("OIDC_SCOPES"), Value.from(OIDC_SCOPES.clone()))
        setValue(m, Value.Str("HeaderNames"), Value.from(HEADER_NAMES.clone()))
        setValue(m, Value.Str("PersistentCacheKeys"), Value.from(PERSISTENT_CACHE_KEYS.clone()))
        setValue(m, Value.Str("AADAuthority"), Value.from(AAD_AUTHORITY.clone()))
        setValue(m, Value.Str("ClaimsRequestKeys"), Value.from(CLAIMS_REQUEST_KEYS.clone()))
        setValue(m, Value.Str("PromptValue"), Value.from(PROMPT_VALUE.clone()))
        setValue(m, Value.Str("CodeChallengeMethodValues"), Value.from(CODE_CHALLENGE_METHOD_VALUES.clone()))
        setValue(m, Value.Str("OAuthResponseType"), Value.from(O_AUTH_RESPONSE_TYPE.clone()))
        setValue(m, Value.Str("ResponseMode"), Value.from(RESPONSE_MODE.clone()))
        setValue(m, Value.Str("GrantType"), Value.from(GRANT_TYPE.clone()))
        setValue(m, Value.Str("CACHE_ACCOUNT_TYPE_MSSTS"), Value.from(CACHE_ACCOUNT_TYPE_MSSTS.clone()))
        setValue(m, Value.Str("CACHE_ACCOUNT_TYPE_ADFS"), Value.from(CACHE_ACCOUNT_TYPE_ADFS.clone()))
        setValue(m, Value.Str("CACHE_ACCOUNT_TYPE_MSAV1"), Value.from(CACHE_ACCOUNT_TYPE_MSAV1.clone()))
        setValue(m, Value.Str("CACHE_ACCOUNT_TYPE_GENERIC"), Value.from(CACHE_ACCOUNT_TYPE_GENERIC.clone()))
        setValue(m, Value.Str("CACHE_KEY_SEPARATOR"), Value.from(CACHE_KEY_SEPARATOR.clone()))
        setValue(m, Value.Str("CLIENT_INFO_SEPARATOR"), Value.from(CLIENT_INFO_SEPARATOR.clone()))
        setValue(m, Value.Str("CredentialType"), Value.from(CREDENTIAL_TYPE.clone()))
        setValue(m, Value.Str("CacheType"), Value.from(CACHE_TYPE.clone()))
        setValue(m, Value.Str("APP_METADATA"), Value.from(APP_METADATA.clone()))
        setValue(m, Value.Str("CLIENT_INFO"), Value.from(CLIENT_INFO.clone()))
        setValue(m, Value.Str("THE_FAMILY_ID"), Value.from(THE_FAMILY_ID.clone()))
        setValue(m, Value.Str("AUTHORITY_METADATA_CACHE_KEY"), Value.from(AUTHORITY_METADATA_CACHE_KEY.clone()))
        setValue(m, Value.Str("AUTHORITY_METADATA_REFRESH_TIME_SECONDS"), Value.from(AUTHORITY_METADATA_REFRESH_TIME_SECONDS.clone()))
        setValue(m, Value.Str("AuthorityMetadataSource"), Value.from(AUTHORITY_METADATA_SOURCE.clone()))
        setValue(m, Value.Str("SERVER_TELEM_SCHEMA_VERSION"), Value.from(SERVER_TELEM_SCHEMA_VERSION.clone()))
        setValue(m, Value.Str("SERVER_TELEM_MAX_CUR_HEADER_BYTES"), Value.from(SERVER_TELEM_MAX_CUR_HEADER_BYTES.clone()))
        setValue(m, Value.Str("SERVER_TELEM_MAX_LAST_HEADER_BYTES"), Value.from(SERVER_TELEM_MAX_LAST_HEADER_BYTES.clone()))
        setValue(m, Value.Str("SERVER_TELEM_MAX_CACHED_ERRORS"), Value.from(SERVER_TELEM_MAX_CACHED_ERRORS.clone()))
        setValue(m, Value.Str("SERVER_TELEM_CACHE_KEY"), Value.from(SERVER_TELEM_CACHE_KEY.clone()))
        setValue(m, Value.Str("SERVER_TELEM_CATEGORY_SEPARATOR"), Value.from(SERVER_TELEM_CATEGORY_SEPARATOR.clone()))
        setValue(m, Value.Str("SERVER_TELEM_VALUE_SEPARATOR"), Value.from(SERVER_TELEM_VALUE_SEPARATOR.clone()))
        setValue(m, Value.Str("SERVER_TELEM_OVERFLOW_TRUE"), Value.from(SERVER_TELEM_OVERFLOW_TRUE.clone()))
        setValue(m, Value.Str("SERVER_TELEM_OVERFLOW_FALSE"), Value.from(SERVER_TELEM_OVERFLOW_FALSE.clone()))
        setValue(m, Value.Str("SERVER_TELEM_UNKNOWN_ERROR"), Value.from(SERVER_TELEM_UNKNOWN_ERROR.clone()))
        setValue(m, Value.Str("AuthenticationScheme"), Value.from(AUTHENTICATION_SCHEME.clone()))
        setValue(m, Value.Str("DEFAULT_THROTTLE_TIME_SECONDS"), Value.from(DEFAULT_THROTTLE_TIME_SECONDS.clone()))
        setValue(m, Value.Str("DEFAULT_MAX_THROTTLE_TIME_SECONDS"), Value.from(DEFAULT_MAX_THROTTLE_TIME_SECONDS.clone()))
        setValue(m, Value.Str("THROTTLING_PREFIX"), Value.from(THROTTLING_PREFIX.clone()))
        setValue(m, Value.Str("X_MS_LIB_CAPABILITY_VALUE"), Value.from(X_MS_LIB_CAPABILITY_VALUE.clone()))
        setValue(m, Value.Str("INVALID_GRANT_ERROR"), Value.from(INVALID_GRANT_ERROR.clone()))
        setValue(m, Value.Str("CLIENT_MISMATCH_ERROR"), Value.from(CLIENT_MISMATCH_ERROR.clone()))
        setValue(m, Value.Str("PasswordGrantConstants"), Value.from(PASSWORD_GRANT_CONSTANTS.clone()))
        setValue(m, Value.Str("RegionDiscoverySources"), Value.from(REGION_DISCOVERY_SOURCES.clone()))
        setValue(m, Value.Str("RegionDiscoveryOutcomes"), Value.from(REGION_DISCOVERY_OUTCOMES.clone()))
        setValue(m, Value.Str("CacheOutcome"), Value.from(CACHE_OUTCOME.clone()))
        setValue(m, Value.Str("JsonWebTokenTypes"), Value.from(JSON_WEB_TOKEN_TYPES.clone()))
        setValue(m, Value.Str("ONE_DAY_IN_MS"), Value.from(ONE_DAY_IN_MS.clone()))
        setValue(m, Value.Str("DEFAULT_TOKEN_RENEWAL_OFFSET_SEC"), Value.from(DEFAULT_TOKEN_RENEWAL_OFFSET_SEC.clone()))
        setValue(m, Value.Str("EncodingTypes"), Value.from(ENCODING_TYPES.clone()))
        m
    }
