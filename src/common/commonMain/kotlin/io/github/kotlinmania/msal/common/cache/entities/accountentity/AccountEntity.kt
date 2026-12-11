// port-lint: source cache/entities/AccountEntity.rs
package io.github.kotlinmania.msal.common.cache.entities.accountentity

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
 * * Type that defines required and optional parameters for an Account field (based on universal cache schema implemented by all MSALs).
 * *
 * * Key : Value Schema
 * *
 * * Key: <homeAccountId>-<environment>-<realm*>
 * *
 * * Value Schema:
 * * (
 * *      homeAccountId: home account identifier for the auth scheme,
 * *      environment: entity that issued the token, represented as a full host
 * *      realm: Full tenant or organizational identifier that the account belongs to
 * *      localAccountId: Original tenant-specific accountID, usually used for legacy cases
 * *      username: primary username that represents the user, usually corresponds to preferredUsername in the v2 endpt
 * *      authorityType: Accounts authority type as a string
 * *      name: Full name for the account, including given name and family name,
 * *      lastModificationTime: last time this entity was modified in the cache
 * *      lastModificationApp:
 * *      nativeAccountId: Account identifier on the native device
 * *      tenantProfiles: Array of tenant profile objects for each tenant that the account has authenticated with in the browser
 * * )
 * * @internal
 */
public typealias AccountEntity = Value
