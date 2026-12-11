// port-lint: source telemetry/performance/PerformanceEvents.rs
package io.github.kotlinmania.msal.common.telemetry.performance.performanceevents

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

/**
 * * Time spent sending/waiting for the response of a request to the token endpoint
 */
public val NETWORK_CLIENT_SEND_POST_REQUEST_ASYNC: Value = Value.Str("networkClientSendPostRequestAsync")

public val REFRESH_TOKEN_CLIENT_EXECUTE_POST_TO_TOKEN_ENDPOINT: Value = Value.Str("refreshTokenClientExecutePostToTokenEndpoint")

public val AUTHORIZATION_CODE_CLIENT_EXECUTE_POST_TO_TOKEN_ENDPOINT: Value = Value.Str("authorizationCodeClientExecutePostToTokenEndpoint")

/**
 * * Time spent on the network for refresh token acquisition
 */
public val REFRESH_TOKEN_CLIENT_EXECUTE_TOKEN_REQUEST: Value = Value.Str("refreshTokenClientExecuteTokenRequest")

/**
 * * Time taken for acquiring refresh token , records RT size
 */
public val REFRESH_TOKEN_CLIENT_ACQUIRE_TOKEN: Value = Value.Str("refreshTokenClientAcquireToken")

/**
 * * Time taken for acquiring cached refresh token
 */
public val REFRESH_TOKEN_CLIENT_ACQUIRE_TOKEN_WITH_CACHED_REFRESH_TOKEN: Value = Value.Str("refreshTokenClientAcquireTokenWithCachedRefreshToken")

/**
 * * Helper function to create token request body in RefreshTokenClient (msal-common).
 */
public val REFRESH_TOKEN_CLIENT_CREATE_TOKEN_REQUEST_BODY: Value = Value.Str("refreshTokenClientCreateTokenRequestBody")

public val SILENT_FLOW_CLIENT_GENERATE_RESULT_FROM_CACHE_RECORD: Value = Value.Str("silentFlowClientGenerateResultFromCacheRecord")

/**
 * * getAuthCodeUrl API (msal-browser and msal-node).
 */
public val GET_AUTH_CODE_URL: Value = Value.Str("getAuthCodeUrl")

/**
 * * Functions from InteractionHandler (msal-browser)
 */
public val HANDLE_CODE_RESPONSE_FROM_SERVER: Value = Value.Str("handleCodeResponseFromServer")

/**
 * * APIs in Authorization Code Client (msal-common)
 */
public val AUTH_CLIENT_EXECUTE_TOKEN_REQUEST: Value = Value.Str("authClientExecuteTokenRequest")

public val AUTH_CLIENT_CREATE_TOKEN_REQUEST_BODY: Value = Value.Str("authClientCreateTokenRequestBody")

public val UPDATE_TOKEN_ENDPOINT_AUTHORITY: Value = Value.Str("updateTokenEndpointAuthority")

/**
 * * Generate functions in PopTokenGenerator (msal-common)
 */
public val POP_TOKEN_GENERATE_CNF: Value = Value.Str("popTokenGenerateCnf")

/**
 * * handleServerTokenResponse API in ResponseHandler (msal-common)
 */
public val HANDLE_SERVER_TOKEN_RESPONSE: Value = Value.Str("handleServerTokenResponse")

/**
 * * Authority functions
 */
public val AUTHORITY_RESOLVE_ENDPOINTS_ASYNC: Value = Value.Str("authorityResolveEndpointsAsync")

public val AUTHORITY_GET_CLOUD_DISCOVERY_METADATA_FROM_NETWORK: Value = Value.Str("authorityGetCloudDiscoveryMetadataFromNetwork")

public val AUTHORITY_UPDATE_CLOUD_DISCOVERY_METADATA: Value = Value.Str("authorityUpdateCloudDiscoveryMetadata")

public val AUTHORITY_GET_ENDPOINT_METADATA_FROM_NETWORK: Value = Value.Str("authorityGetEndpointMetadataFromNetwork")

public val AUTHORITY_UPDATE_ENDPOINT_METADATA: Value = Value.Str("authorityUpdateEndpointMetadata")

public val AUTHORITY_UPDATE_METADATA_WITH_REGIONAL_INFORMATION: Value = Value.Str("authorityUpdateMetadataWithRegionalInformation")

/**
 * * Region Discovery functions
 */
public val REGION_DISCOVERY_DETECT_REGION: Value = Value.Str("regionDiscoveryDetectRegion")

public val REGION_DISCOVERY_GET_REGION_FROM_IMDS: Value = Value.Str("regionDiscoveryGetRegionFromIMDS")

public val REGION_DISCOVERY_GET_CURRENT_VERSION: Value = Value.Str("regionDiscoveryGetCurrentVersion")

/**
 * * Cache operations
 */
public val CACHE_MANAGER_GET_REFRESH_TOKEN: Value = Value.Str("cacheManagerGetRefreshToken")

public val SET_USER_DATA: Value = Value.Str("setUserData")

public val PERFORMANCE_EVENTS_NS: Value =
    run {
        val m = Value.mapNew()
        setValue(m, Value.Str("NetworkClientSendPostRequestAsync"), Value.from(NETWORK_CLIENT_SEND_POST_REQUEST_ASYNC.clone()))
        setValue(m, Value.Str("RefreshTokenClientExecutePostToTokenEndpoint"), Value.from(REFRESH_TOKEN_CLIENT_EXECUTE_POST_TO_TOKEN_ENDPOINT.clone()))
        setValue(m, Value.Str("AuthorizationCodeClientExecutePostToTokenEndpoint"), Value.from(AUTHORIZATION_CODE_CLIENT_EXECUTE_POST_TO_TOKEN_ENDPOINT.clone()))
        setValue(m, Value.Str("RefreshTokenClientExecuteTokenRequest"), Value.from(REFRESH_TOKEN_CLIENT_EXECUTE_TOKEN_REQUEST.clone()))
        setValue(m, Value.Str("RefreshTokenClientAcquireToken"), Value.from(REFRESH_TOKEN_CLIENT_ACQUIRE_TOKEN.clone()))
        setValue(m, Value.Str("RefreshTokenClientAcquireTokenWithCachedRefreshToken"), Value.from(REFRESH_TOKEN_CLIENT_ACQUIRE_TOKEN_WITH_CACHED_REFRESH_TOKEN.clone()))
        setValue(m, Value.Str("RefreshTokenClientCreateTokenRequestBody"), Value.from(REFRESH_TOKEN_CLIENT_CREATE_TOKEN_REQUEST_BODY.clone()))
        setValue(m, Value.Str("SilentFlowClientGenerateResultFromCacheRecord"), Value.from(SILENT_FLOW_CLIENT_GENERATE_RESULT_FROM_CACHE_RECORD.clone()))
        setValue(m, Value.Str("GetAuthCodeUrl"), Value.from(GET_AUTH_CODE_URL.clone()))
        setValue(m, Value.Str("HandleCodeResponseFromServer"), Value.from(HANDLE_CODE_RESPONSE_FROM_SERVER.clone()))
        setValue(m, Value.Str("AuthClientExecuteTokenRequest"), Value.from(AUTH_CLIENT_EXECUTE_TOKEN_REQUEST.clone()))
        setValue(m, Value.Str("AuthClientCreateTokenRequestBody"), Value.from(AUTH_CLIENT_CREATE_TOKEN_REQUEST_BODY.clone()))
        setValue(m, Value.Str("UpdateTokenEndpointAuthority"), Value.from(UPDATE_TOKEN_ENDPOINT_AUTHORITY.clone()))
        setValue(m, Value.Str("PopTokenGenerateCnf"), Value.from(POP_TOKEN_GENERATE_CNF.clone()))
        setValue(m, Value.Str("HandleServerTokenResponse"), Value.from(HANDLE_SERVER_TOKEN_RESPONSE.clone()))
        setValue(m, Value.Str("AuthorityResolveEndpointsAsync"), Value.from(AUTHORITY_RESOLVE_ENDPOINTS_ASYNC.clone()))
        setValue(m, Value.Str("AuthorityGetCloudDiscoveryMetadataFromNetwork"), Value.from(AUTHORITY_GET_CLOUD_DISCOVERY_METADATA_FROM_NETWORK.clone()))
        setValue(m, Value.Str("AuthorityUpdateCloudDiscoveryMetadata"), Value.from(AUTHORITY_UPDATE_CLOUD_DISCOVERY_METADATA.clone()))
        setValue(m, Value.Str("AuthorityGetEndpointMetadataFromNetwork"), Value.from(AUTHORITY_GET_ENDPOINT_METADATA_FROM_NETWORK.clone()))
        setValue(m, Value.Str("AuthorityUpdateEndpointMetadata"), Value.from(AUTHORITY_UPDATE_ENDPOINT_METADATA.clone()))
        setValue(m, Value.Str("AuthorityUpdateMetadataWithRegionalInformation"), Value.from(AUTHORITY_UPDATE_METADATA_WITH_REGIONAL_INFORMATION.clone()))
        setValue(m, Value.Str("RegionDiscoveryDetectRegion"), Value.from(REGION_DISCOVERY_DETECT_REGION.clone()))
        setValue(m, Value.Str("RegionDiscoveryGetRegionFromIMDS"), Value.from(REGION_DISCOVERY_GET_REGION_FROM_IMDS.clone()))
        setValue(m, Value.Str("RegionDiscoveryGetCurrentVersion"), Value.from(REGION_DISCOVERY_GET_CURRENT_VERSION.clone()))
        setValue(m, Value.Str("CacheManagerGetRefreshToken"), Value.from(CACHE_MANAGER_GET_REFRESH_TOKEN.clone()))
        setValue(m, Value.Str("SetUserData"), Value.from(SET_USER_DATA.clone()))
        m
    }
