// port-lint: source cache/utils/CacheTypes.rs
package io.github.kotlinmania.msal.common.cache.utils.cachetypes

import io.github.kotlinmania.rustlang.alloc.string.RustAllocString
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
public typealias AccountCache = MutableMap<RustAllocString, Value>

/**
 * @internal
 */
public typealias IdTokenCache = MutableMap<RustAllocString, Value>

/**
 * @internal
 */
public typealias AccessTokenCache = MutableMap<RustAllocString, Value>

/**
 * @internal
 */
public typealias RefreshTokenCache = MutableMap<RustAllocString, Value>

/**
 * @internal
 */
public typealias AppMetadataCache = MutableMap<RustAllocString, Value>

/**
 * * Object type of all accepted cache types
 * * @internal
 */
public typealias ValidCacheType = Value

/**
 * * Object type of all credential types
 * * @internal
 */
public typealias ValidCredentialType = Value

/**
 * * Account:	<homeAccountId>-<environment>-<realm*>
 */
public typealias AccountFilter = Value

public typealias TenantProfileFilter = Value

/**
 * * Credential: <homeAccountId*>-<environment>-<credentialType>-<clientId>-<realm*>-<target*>-<scheme*>
 */
public typealias CredentialFilter = Value

/**
 * * AppMetadata: appmetadata-<environment>-<clientId>
 */
public typealias AppMetadataFilter = Value

public typealias TokenKeys = Value
